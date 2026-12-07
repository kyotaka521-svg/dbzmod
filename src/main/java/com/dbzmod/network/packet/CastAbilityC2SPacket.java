package com.dbzmod.network.packet;

import com.dbzmod.capability.KiPower;
import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.entity.KiBlastEntity;
import com.dbzmod.entity.ModEntities;
import com.dbzmod.network.ModMessages;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

public class CastAbilityC2SPacket {
    private final boolean cycleOnly;

    public CastAbilityC2SPacket(boolean cycleOnly) {
        this.cycleOnly = cycleOnly;
    }

    public CastAbilityC2SPacket(FriendlyByteBuf buf) {
        this.cycleOnly = buf.readBoolean();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBoolean(cycleOnly);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            player.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                if (cycleOnly) {
                    KiPower next = stats.getSelectedPower().next();
                    stats.setSelectedPower(next);
                    String lockTag = next.isUnlocked(stats) ? "§a[Liberado]" : "§c[Requer PL Base " + next.getRequiredBasePower() + "]";
                    player.displayClientMessage(Component.literal("§bPoder: §f" + next.getDisplayName() + " " + lockTag), true);
                    ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), player);
                    return;
                }

                KiPower power = stats.getSelectedPower();
                if (!power.isUnlocked(stats)) {
                    player.displayClientMessage(Component.literal("§cPoder bloqueado! Precisa de PL Base " + power.getRequiredBasePower() + " (Atual: " + stats.getBasePowerLevel() + ")"), true);
                    return;
                }
                if (stats.getCurrentKi() < power.getKiCost()) {
                    player.displayClientMessage(Component.literal("§cKi insuficiente para " + power.getDisplayName() + "!"), true);
                    return;
                }

                stats.setCurrentKi(stats.getCurrentKi() - power.getKiCost());

                if (power == KiPower.INSTANT_TRANSMISSION) {
                    HitResult hit = player.pick(36.0D, 0.0F, false);
                    Vec3 target = hit.getLocation();
                    if (player.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 25, 0.4, 0.8, 0.4, 0.2);
                    }
                    player.teleportTo(target.x, target.y + 0.5, target.z);
                    player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.2f);
                } else if (power == KiPower.EXPLOSIVE_WAVE) {
                    float dmg = (power.getBaseDamage() + stats.getSpirit() * 0.9f) * stats.getTransformation().getMultiplier();
                    AABB area = player.getBoundingBox().inflate(7.0);
                    List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != player);
                    for (LivingEntity target : targets) {
                        target.hurt(player.damageSources().magic(), dmg);
                        Vec3 push = target.position().subtract(player.position()).normalize().scale(1.6);
                        target.push(push.x, 0.5, push.z);
                    }
                    if (player.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, player.getX(), player.getY() + 0.8, player.getZ(), 2, 0.5, 0.3, 0.5, 0.0);
                    }
                    player.level().playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.9f, 1.2f);
                } else {
                    float damage = (power.getBaseDamage() + stats.getSpirit() * 0.9f) * stats.getTransformation().getMultiplier();
                    KiBlastEntity blast = new KiBlastEntity(ModEntities.KI_BLAST.get(), player, player.level(), damage, power.getColor(), power.getSize());
                    blast.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.9F, 0.4F);
                    player.level().addFreshEntity(blast);
                    player.level().playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.9f, 1.3f);
                }

                ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), player);
            });
        });
        context.setPacketHandled(true);
        return true;
    }
}
