package com.dbzmod.event;

import com.dbzmod.DBZMod;
import com.dbzmod.capability.PlayerStats;
import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.capability.Race;
import com.dbzmod.capability.Transformation;
import com.dbzmod.network.ModMessages;
import com.dbzmod.network.packet.SyncStatsS2CPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DBZMod.MOD_ID)
public class ModEvents {

    @SubscribeEvent
    public static void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            if (!event.getObject().getCapability(PlayerStatsProvider.PLAYER_STATS).isPresent()) {
                event.addCapability(new ResourceLocation(DBZMod.MOD_ID, "player_stats"), new PlayerStatsProvider());
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.register(PlayerStats.class);
    }

    @SubscribeEvent
    public static void onPlayerCloned(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(oldStore ->
                event.getEntity().getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(newStore ->
                        newStore.copyFrom(oldStore)));
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                applyStatAttributes(player, stats);
                syncToClient(player, stats);
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        player.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
            boolean dirty = false;

            if (stats.isChargingKi()) {
                float gain = 1.6f + (stats.getMnd() * 0.15f);
                stats.setCurrentKi(stats.getCurrentKi() + gain);
                dirty = true;
            } else {
                float passiveRegen = 0.08f + (stats.getMnd() * 0.02f);
                float drain = stats.getTransformation().getKiDrainPerTick();
                float net = passiveRegen - drain;
                if (net != 0f) {
                    stats.setCurrentKi(stats.getCurrentKi() + net);
                    if (stats.getCurrentKi() <= 0f && stats.getTransformation() != Transformation.BASE) {
                        stats.setTransformation(Transformation.BASE);
                        applyStatAttributes(player, stats);
                    }
                    dirty = true;
                }
            }

            if (stats.getRace() == Race.NAMEKIAN || stats.getRace() == Race.MAJIN) {
                if (player.tickCount % 60 == 0 && player.getHealth() < player.getMaxHealth()) {
                    player.heal(1.0f);
                }
            }

            if (dirty && player.tickCount % 4 == 0) {
                syncToClient(player, stats);
            }
        });
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer killer) {
            killer.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                int reward = Math.max(2, (int) (event.getEntity().getMaxHealth() / 8f));
                stats.addTp(reward);
                syncToClient(killer, stats);
            });
        }
    }

    public static void applyStatAttributes(ServerPlayer player, PlayerStats stats) {
        float mult = stats.getTransformation().getPowerMultiplier();

        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            double newHp = 20.0 + (stats.getCon() - 5) * 2.5;
            maxHealth.setBaseValue(newHp);
        }

        AttributeInstance attackDmg = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackDmg != null) {
            double newDmg = 1.0 + (stats.getStr() * 0.55) * mult;
            attackDmg.setBaseValue(newDmg);
        }

        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            double newSpeed = 0.1 + Math.min(0.18, (stats.getDex() - 5) * 0.004 * mult);
            speed.setBaseValue(newSpeed);
        }
    }

    public static void syncToClient(ServerPlayer player, PlayerStats stats) {
        CompoundTag tag = new CompoundTag();
        stats.saveNBTData(tag);
        ModMessages.sendToPlayer(new SyncStatsS2CPacket(tag), player);
    }
}
