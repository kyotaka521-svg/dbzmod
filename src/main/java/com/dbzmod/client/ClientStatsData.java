package com.dbzmod.client;

import com.dbzmod.capability.PlayerStats;
import net.minecraft.nbt.CompoundTag;

public class ClientStatsData {
    private static final PlayerStats CLIENT_STATS = new PlayerStats();

    public static void load(CompoundTag tag) {
        if (tag != null) {
            CLIENT_STATS.loadNBTData(tag);
        }
    }

    public static PlayerStats getStats() {
        return CLIENT_STATS;
    }
}
