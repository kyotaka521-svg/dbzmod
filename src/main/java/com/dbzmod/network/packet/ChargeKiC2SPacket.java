package com.dbzmod.network.packet;

import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.network.ModMessages;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ChargeKiC2SPacket {
    private final boolean charging;

    public ChargeKiC2SPacket(boolean charging) {
        this.charging = charging;
    }

    public ChargeKiC2SPacket(FriendlyByteBuf buf) {
        this.charging = buf.readBoolean();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBoolean(charging);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            player.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                stats.setChargingKi(charging);
                if (charging) {
                    float gain = 6.0f + (stats.getSpirit() * 0.8f);
                    stats.setCurrentKi(stats.getCurrentKi() + gain);
                }
                ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), player);
            });
        });
        context.setPacketHandled(true);
        return true;
    }
}
