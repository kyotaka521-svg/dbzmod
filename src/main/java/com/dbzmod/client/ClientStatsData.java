package com.dbzmod.client;

import com.dbzmod.capability.PlayerStats;
import net.minecraft.nbt.CompoundTag;

public class ClientStatsData {
    private static final PlayerStats STATS = new PlayerStats();

    public static void updateFromNbt(CompoundTag tag) {
        STATS.loadNBTData(tag);
    }

    public static PlayerStats get() {
        return STATS;
    }
}
