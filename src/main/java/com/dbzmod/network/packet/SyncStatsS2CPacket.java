package com.dbzmod.network.packet;

import com.dbzmod.capability.PlayerStats;
import com.dbzmod.client.ClientStatsData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncStatsS2CPacket {
    private final CompoundTag data;

    public SyncStatsS2CPacket(PlayerStats stats) {
        this.data = new CompoundTag();
        stats.saveNBTData(this.data);
    }

    public SyncStatsS2CPacket(FriendlyByteBuf buf) {
        this.data = buf.readNbt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeNbt(data);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> ClientStatsData.load(this.data));
        context.setPacketHandled(true);
        return true;
    }
}
