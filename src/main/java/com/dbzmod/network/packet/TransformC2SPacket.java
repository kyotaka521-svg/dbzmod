package com.dbzmod.network.packet;

import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.capability.Transformation;
import com.dbzmod.network.ModMessages;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.network.NetworkEvent;
import org.joml.Vector3f;

import java.util.function.Supplier;

public class TransformC2SPacket {
    private final boolean up;
    private final int directOrdinal;

    public TransformC2SPacket(boolean up) {
        this.up = up;
        this.directOrdinal = -1;
    }

    public TransformC2SPacket(int directOrdinal) {
        this.up = true;
        this.directOrdinal = directOrdinal;
    }

    public TransformC2SPacket(FriendlyByteBuf buf) {
        this.up = buf.readBoolean();
        this.directOrdinal = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBoolean(up);
        buf.writeInt(directOrdinal);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            player.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                Transformation current = stats.getTransformation();
                Transformation target;
                if (directOrdinal >= 0 && directOrdinal < Transformation.values().length) {
                    target = Transformation.values()[directOrdinal];
                } else {
                    target = up ? current.next() : Transformation.BASE;
                }

                if (target == current) return;

                if (target != Transformation.BASE && stats.getCurrentKi() < 15.0f) {
                    player.displayClientMessage(Component.literal("§cKi insuficiente para transformar! Segure C para carregar Ki."), true);
                    return;
                }

                stats.setTransformation(target);
                stats.setTransformAnimTicks(45);

                if (target != Transformation.BASE && player.level() instanceof ServerLevel serverLevel) {
                    int c = target.getAuraColor();
                    float r = ((c >> 16) & 0xFF) / 255.0f;
                    float g = ((c >> 8) & 0xFF) / 255.0f;
                    float b = (c & 0xFF) / 255.0f;
                    DustParticleOptions dust = new DustParticleOptions(new Vector3f(r, g, b), 2.2f);
                    serverLevel.sendParticles(dust, player.getX(), player.getY() + 1.0, player.getZ(), 55, 0.8, 1.2, 0.8, 0.15);
                    serverLevel.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 0.5, player.getZ(), 3, 0.3, 0.2, 0.3, 0.0);
                    if (target.hasLightning()) {
                        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.1, player.getZ(), 35, 0.9, 1.3, 0.9, 0.2);
                    }
                    serverLevel.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.7f, 1.3f);
                    serverLevel.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9f, 1.2f);
                    player.displayClientMessage(Component.literal("§6§lTRANSFORMAÇÃO: §e" + target.getDisplayName() + " §7(x" + target.getMultiplier() + ")"), true);
                } else {
                    player.displayClientMessage(Component.literal("§7Retornou para a Forma Base."), true);
                }

                ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), player);
            });
        });
        context.setPacketHandled(true);
        return true;
    }
}
