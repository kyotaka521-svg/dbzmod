package com.dbzmod.network.packet;

import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.network.ModMessages;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class UpgradeStatC2SPacket {
    private final String stat;

    public UpgradeStatC2SPacket(String stat) {
        this.stat = stat;
    }

    public UpgradeStatC2SPacket(FriendlyByteBuf buf) {
        this.stat = buf.readUtf();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeUtf(stat);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            player.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                if (stats.upgradeStat(stat)) {
                    ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), player);
                }
            });
        });
        context.setPacketHandled(true);
        return true;
    }
}
