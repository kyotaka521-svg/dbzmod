package com.dbzmod.network.packet;

import com.dbzmod.capability.PlayerStats;
import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.network.ModMessages;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ToggleFlightC2SPacket {
    public ToggleFlightC2SPacket() {}
    public ToggleFlightC2SPacket(FriendlyByteBuf buf) {}
    public void toBytes(FriendlyByteBuf buf) {}

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            player.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                if (!stats.isFlightUnlocked()) {
                    player.displayClientMessage(Component.literal("§cVoo bloqueado! Precisa de PL Base " + PlayerStats.FLIGHT_REQUIRED_PL + " (Atual: " + stats.getBasePowerLevel() + ")"), true);
                    return;
                }
                boolean next = !stats.isFlying();
                stats.setFlying(next);
                if (!player.isCreative() && !player.isSpectator()) {
                    player.getAbilities().mayfly = next;
                    if (next) player.getAbilities().flying = true;
                    else player.getAbilities().flying = false;
                    player.onUpdateAbilities();
                }
                player.displayClientMessage(Component.literal(next ? "§bVoo de Ki ativado!" : "§7Voo de Ki desativado."), true);
                ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), player);
            });
        });
        context.setPacketHandled(true);
        return true;
    }
}
