package com.dbzmod.network.packet;

import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.capability.Race;
import com.dbzmod.network.ModMessages;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SelectRaceC2SPacket {
    private final int raceOrdinal;

    public SelectRaceC2SPacket(int raceOrdinal) {
        this.raceOrdinal = raceOrdinal;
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
            player.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                stats.setRace(races[raceOrdinal]);
                ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), player);
            });
        });
        context.setPacketHandled(true);
        return true;
    }
}
