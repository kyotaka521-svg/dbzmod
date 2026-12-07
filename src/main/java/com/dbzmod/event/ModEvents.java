package com.dbzmod.event;

import com.dbzmod.DBZMod;
import com.dbzmod.capability.PlayerStats;
import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.capability.Transformation;
import com.dbzmod.entity.DBZNpcEntity;
import com.dbzmod.entity.ModEntities;
import com.dbzmod.network.ModMessages;
import com.dbzmod.network.packet.SyncStatsS2CPacket;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = DBZMod.MOD_ID)
public class ModEvents {
    private static final UUID DBZ_STR_UUID = UUID.fromString("d2a4c710-1234-4a5b-9c8d-111111111101");
    private static final UUID DBZ_SPD_UUID = UUID.fromString("d2a4c710-1234-4a5b-9c8d-111111111102");
    private static final UUID DBZ_HP_UUID  = UUID.fromString("d2a4c710-1234-4a5b-9c8d-111111111103");
    private static final UUID DBZ_ARM_UUID = UUID.fromString("d2a4c710-1234-4a5b-9c8d-111111111104");

    @SubscribeEvent
    public static void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            if (!event.getObject().getCapability(PlayerStatsProvider.PLAYER_STATS).isPresent()) {
                event.addCapability(new ResourceLocation(DBZMod.MOD_ID, "player_stats"), new PlayerStatsProvider());
            }
        }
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
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            sp.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats ->
                    ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), sp));
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            String path = event.getTo().location().getPath();
            sp.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                if ("namek".equals(path)) stats.addQuestProgress("namek_journey", 1);
                if ("time_chamber".equals(path)) stats.addQuestProgress("time_chamber", 1);
                ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), sp);
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer sp)) return;

        sp.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
            Transformation form = stats.getTransformation();
            boolean changed = false;

            if (stats.getTransformAnimTicks() > 0) {
                stats.setTransformAnimTicks(stats.getTransformAnimTicks() - 1);
                changed = true;
            }

            if (stats.isFlying() && sp.getAbilities().flying && !sp.isCreative() && !sp.isSpectator()) {
                stats.setCurrentKi(stats.getCurrentKi() - 0.15f);
                if (stats.getCurrentKi() <= 0.0f) {
                    stats.setFlying(false);
                    sp.getAbilities().mayfly = false;
                    sp.getAbilities().flying = false;
                    sp.onUpdateAbilities();
                    changed = true;
                }
            }

            if (stats.isChargingKi() && sp.tickCount % 2 == 0) {
                float gain = 8.0f + (stats.getSpirit() * 1.1f);
                stats.setCurrentKi(stats.getCurrentKi() + gain);
            } else if (form != Transformation.BASE && !stats.isChargingKi()) {
                stats.setCurrentKi(stats.getCurrentKi() - form.getKiDrainPerTick());
                if (stats.getCurrentKi() <= 0.0f) {
                    stats.setTransformation(Transformation.BASE);
                    form = Transformation.BASE;
                    changed = true;
                }
            } else if (form == Transformation.BASE && !stats.isChargingKi() && sp.tickCount % 10 == 0) {
                stats.setCurrentKi(stats.getCurrentKi() + 2.5f);
            }

            if (sp.tickCount % 15 == 0 || changed) {
                applyStatModifiers(sp, stats);
                if (sp.getHealth() > sp.getMaxHealth()) {
                    sp.setHealth(sp.getMaxHealth());
                }
                ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), sp);
            }

            if (sp.level() instanceof ServerLevel sl && (stats.isChargingKi() || form != Transformation.BASE)) {
                if (sp.tickCount % 5 == 0) {
                    int c = form.getAuraColor();
                    float r = ((c >> 16) & 0xFF) / 255.0f;
                    float g = ((c >> 8) & 0xFF) / 255.0f;
                    float b = (c & 0xFF) / 255.0f;
                    DustParticleOptions dust = new DustParticleOptions(new Vector3f(r, g, b), stats.isChargingKi() ? 1.8f : 1.3f);
                    sl.sendParticles(dust, sp.getX(), sp.getY() + 0.9, sp.getZ(), stats.isChargingKi() ? 8 : 4, 0.45, 0.7, 0.45, 0.06);
                    if (form.hasLightning() && sp.tickCount % 6 == 0) {
                        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, sp.getX(), sp.getY() + 1.0, sp.getZ(), 4, 0.5, 0.8, 0.5, 0.08);
                    }
                }
            }
        });
    }

    private static void applyStatModifiers(ServerPlayer player, PlayerStats stats) {
        float mult = stats.getTransformation().getMultiplier();
        double bonusDmg = (stats.getStrength() * 0.4 * mult) - 2.0;
        double bonusSpeed = Math.min(0.35, (stats.getDexterity() * 0.004) + (mult - 1.0) * 0.012);
        double bonusHp = Math.max(0, (stats.getConstitution() - 7) * 2.0 + (mult - 1.0) * 2.0);
        double bonusArmor = Math.min(20.0, (mult - 1.0) * 1.5);

        updateModifier(player.getAttribute(Attributes.ATTACK_DAMAGE), DBZ_STR_UUID, "dbz_str", Math.max(0, bonusDmg));
        updateModifier(player.getAttribute(Attributes.MOVEMENT_SPEED), DBZ_SPD_UUID, "dbz_spd", Math.max(0, bonusSpeed));
        updateModifier(player.getAttribute(Attributes.MAX_HEALTH), DBZ_HP_UUID, "dbz_hp", Math.max(0, bonusHp));
        updateModifier(player.getAttribute(Attributes.ARMOR), DBZ_ARM_UUID, "dbz_arm", Math.max(0, bonusArmor));
    }

    private static void updateModifier(AttributeInstance attr, UUID uuid, String name, double value) {
        if (attr == null) return;
        AttributeModifier existing = attr.getModifier(uuid);
        if (existing != null) {
            if (Math.abs(existing.getAmount() - value) < 0.01) return;
            attr.removeModifier(uuid);
        }
        if (value > 0.01) {
            attr.addTransientModifier(new AttributeModifier(uuid, name, value, AttributeModifier.Operation.ADDITION));
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer sp) {
            sp.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                int gain = event.getEntity() instanceof DBZNpcEntity ? 35 : 5;
                stats.addTp(gain);
                stats.addQuestProgress("first_training", 1);

                if (event.getEntity() instanceof DBZNpcEntity npc) {
                    String type = npc.getNpcType();
                    if ("Vegeta".equalsIgnoreCase(type)) stats.addQuestProgress("saiyan_arrival", 1);
                    else if ("Freeza".equalsIgnoreCase(type)) stats.addQuestProgress("emperor_frieza", 1);
                    else if ("Broly".equalsIgnoreCase(type)) stats.addQuestProgress("legendary_broly", 1);
                    else if ("Bills".equalsIgnoreCase(type)) stats.addQuestProgress("god_of_destruction", 1);
                }

                ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), sp);
            });
        }
    }

    @Mod.EventBusSubscriber(modid = DBZMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBusEvents {
        @SubscribeEvent
        public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
            event.register(PlayerStats.class);
        }

        @SubscribeEvent
        public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
            event.put(ModEntities.DBZ_NPC.get(), DBZNpcEntity.createAttributes().build());
        }
    }
}
