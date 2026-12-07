package com.dbzmod.network.packet;

import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.capability.Transformation;
import com.dbzmod.event.ModEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

public class TransformC2SPacket {
    private final boolean revert;

    public TransformC2SPacket(boolean revert) {
        this.revert = revert;
    }

    public TransformC2SPacket(FriendlyByteBuf buf) {
        this.revert = buf.readBoolean();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBoolean(revert);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;

            player.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                if (revert) {
                    if (stats.getTransformation() != Transformation.BASE) {
                        stats.setTransformation(Transformation.BASE);
                        ModEvents.applyStatAttributes(player, stats);
                        ModEvents.syncToClient(player, stats);
                        player.displayClientMessage(Component.literal("§7Você voltou para a Forma Base."), true);
                    }
                    return;
                }

                List<Transformation> available = stats.getRace().getTransformations();
                int currentIdx = available.indexOf(stats.getTransformation());
                int nextIdx = currentIdx + 1;
                if (nextIdx >= available.size()) {
                    player.displayClientMessage(Component.literal("§eVocê já está na sua transformação máxima!"), true);
                    return;
                }

                Transformation next = available.get(nextIdx);
                int totalLevel = stats.getStr() + stats.getDex() + stats.getCon() + stats.getSpi() + stats.getMnd();
                if (totalLevel < next.getRequiredLevel()) {
                    player.displayClientMessage(Component.literal("§cNível insuficiente! Precisa de " + next.getRequiredLevel() + " pontos totais de atributo."), true);
                    return;
                }

                if (stats.getCurrentKi() < 25f) {
                    player.displayClientMessage(Component.literal("§cKi insuficiente para se transformar!"), true);
                    return;
                }

                stats.setTransformation(next);
                player.level().playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.8f, 1.3f);
                ModEvents.applyStatAttributes(player, stats);
                ModEvents.syncToClient(player, stats);
                player.displayClientMessage(Component.literal("§6§lTransformação ativada: " + next.getDisplayName() + "!"), true);
            });
        });
        return true;
    }
}
