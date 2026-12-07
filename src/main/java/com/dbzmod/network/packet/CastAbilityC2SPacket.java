package com.dbzmod.network.packet;

import com.dbzmod.capability.KiPower;
import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.entity.KiBlastEntity;
import com.dbzmod.event.ModEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
                    KiPower[] powers = KiPower.values();
                    KiPower next = powers[(stats.getSelectedPower().ordinal() + 1) % powers.length];
                    stats.setSelectedPower(next);
                    ModEvents.syncToClient(player, stats);
                    player.displayClientMessage(Component.literal("§bPoder selecionado: §l" + next.getDisplayName()), true);
                    return;
                }

                KiPower power = stats.getSelectedPower();
                float cost = Math.max(5f, power.getKiCost() - (stats.getMnd() * 0.4f));
                if (stats.getCurrentKi() < cost) {
                    player.displayClientMessage(Component.literal("§cKi insuficiente para lançar " + power.getDisplayName() + "!"), true);
                    return;
                }

                stats.setCurrentKi(stats.getCurrentKi() - cost);

                if (power == KiPower.INSTANT_TRANSMISSION) {
                    Vec3 look = player.getLookAngle().scale(22.0);
                    Vec3 target = player.position().add(look);
                    if (player.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1, player.getZ(), 20, 0.3, 0.6, 0.3, 0.05);
                    }
                    player.teleportTo(target.x, target.y, target.z);
                    player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.2f);
                    ModEvents.syncToClient(player, stats);
                    return;
                }

                if (power == KiPower.DRAGON_FIST) {
                    Vec3 dash = player.getLookAngle().scale(1.8);
                    player.setDeltaMovement(dash.x, 0.35, dash.z);
                    player.hurtMarked = true;
                }

                float damage = (power.getBaseDamage() + stats.getSpi() * 0.85f) * stats.getTransformation().getPowerMultiplier();
                KiBlastEntity blast = new KiBlastEntity(player.level(), player, power, damage);
                blast.setPos(player.getX(), player.getEyeY() - 0.15, player.getZ());
                blast.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, power.getSpeed(), 0.4f);
                player.level().addFreshEntity(blast);

                player.level().playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0f, 0.8f);
                ModEvents.syncToClient(player, stats);
            });
        });
        return true;
    }
}
