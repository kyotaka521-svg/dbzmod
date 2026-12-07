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
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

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
                    player.displayClientMessage(Component.literal("§bPoder selecionado: §f" + next.getDisplayName() + " §7(" + next.getKiCost() + " Ki)"), true);
                    ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), player);
                    return;
                }

                KiPower power = stats.getSelectedPower();
                if (stats.getCurrentKi() < power.getKiCost()) {
                    player.displayClientMessage(Component.literal("§cKi insuficiente para " + power.getDisplayName() + "!"), true);
                    return;
                }

                stats.setCurrentKi(stats.getCurrentKi() - power.getKiCost());

                if (power == KiPower.INSTANT_TRANSMISSION) {
                    HitResult hit = player.pick(32.0D, 0.0F, false);
                    Vec3 target = hit.getLocation();
                    if (player.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.4, 0.8, 0.4, 0.2);
                    }
                    player.teleportTo(target.x, target.y + 0.5, target.z);
                    player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.2f);
                } else {
                    float damage = (power.getBaseDamage() + stats.getSpirit() * 0.9f) * stats.getTransformation().getMultiplier();
                    KiBlastEntity blast = new KiBlastEntity(ModEntities.KI_BLAST.get(), player, player.level(), damage, power.getColor(), power.getSize());
                    blast.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.85F, 0.5F);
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
