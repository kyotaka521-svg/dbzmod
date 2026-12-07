package com.dbzmod.network.packet;

import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.capability.Race;
import com.dbzmod.capability.Transformation;
import com.dbzmod.event.ModEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SelectRaceC2SPacket {
    private final int raceOrdinal;

    public SelectRaceC2SPacket(Race race) {
        this.raceOrdinal = race.ordinal();
    }

    public SelectRaceC2SPacket(FriendlyByteBuf buf) {
        this.raceOrdinal = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(raceOrdinal);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            Race[] races = Race.values();
            if (raceOrdinal < 0 || raceOrdinal >= races.length) return;
            Race chosen = races[raceOrdinal];

            player.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                stats.setRace(chosen);
                stats.setTransformation(Transformation.BASE);
                stats.setStr(5 + chosen.getBonusStr());
                stats.setDex(5 + chosen.getBonusDex());
                stats.setCon(5 + chosen.getBonusCon());
                stats.setSpi(5 + chosen.getBonusSpi());
                stats.setMnd(5 + chosen.getBonusMnd());
                stats.setCurrentKi(stats.getMaxKi());
                ModEvents.applyStatAttributes(player, stats);
                ModEvents.syncToClient(player, stats);
                player.displayClientMessage(Component.literal("§aRaça selecionada: §l" + chosen.getDisplayName()), true);
            });
        });
        return true;
    }
}
