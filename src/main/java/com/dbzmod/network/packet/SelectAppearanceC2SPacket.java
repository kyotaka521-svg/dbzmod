package com.dbzmod.network.packet;

import com.dbzmod.capability.Appearance.ColorOption;
import com.dbzmod.capability.Appearance.HairStyle;
import com.dbzmod.capability.Appearance.OutfitStyle;
import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.network.ModMessages;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SelectAppearanceC2SPacket {
    private final int field; // 0=hairStyle, 1=hairColor, 2=outfitStyle, 3=outfitColor

    public SelectAppearanceC2SPacket(int field) {
        this.field = field;
    }

    public SelectAppearanceC2SPacket(FriendlyByteBuf buf) {
        this.field = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(field);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            player.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                switch (field) {
                    case 0: stats.setHairStyle(stats.getHairStyle().next()); break;
                    case 1: stats.setHairColor(stats.getHairColor().next()); break;
                    case 2: stats.setOutfitStyle(stats.getOutfitStyle().next()); break;
                    case 3: stats.setOutfitColor(stats.getOutfitColor().next()); break;
                }
                ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), player);
            });
        });
        context.setPacketHandled(true);
        return true;
    }
}
