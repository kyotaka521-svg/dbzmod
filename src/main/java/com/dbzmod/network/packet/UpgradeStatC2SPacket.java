package com.dbzmod.network.packet;

import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.event.ModEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class UpgradeStatC2SPacket {
    private final String statName;

    public UpgradeStatC2SPacket(String statName) {
        this.statName = statName;
    }

    public UpgradeStatC2SPacket(FriendlyByteBuf buf) {
        this.statName = buf.readUtf();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeUtf(statName);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;

            player.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                int currentVal = switch (statName) {
                    case "STR" -> stats.getStr();
                    case "DEX" -> stats.getDex();
                    case "CON" -> stats.getCon();
                    case "SPI" -> stats.getSpi();
                    case "MND" -> stats.getMnd();
                    default -> -1;
                };
                if (currentVal < 0) return;

                int cost = stats.getUpgradeCost(currentVal);
                if (stats.getTp() < cost) return;

                stats.setTp(stats.getTp() - cost);
                switch (statName) {
                    case "STR" -> stats.setStr(currentVal + 1);
                    case "DEX" -> stats.setDex(currentVal + 1);
                    case "CON" -> stats.setCon(currentVal + 1);
                    case "SPI" -> stats.setSpi(currentVal + 1);
                    case "MND" -> stats.setMnd(currentVal + 1);
                }
                ModEvents.applyStatAttributes(player, stats);
                ModEvents.syncToClient(player, stats);
            });
        });
        return true;
    }
}
