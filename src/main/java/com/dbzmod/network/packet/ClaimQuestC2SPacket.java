package com.dbzmod.network.packet;

import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.capability.Quest;
import com.dbzmod.network.ModMessages;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ClaimQuestC2SPacket {
    private final int questOrdinal;

    public ClaimQuestC2SPacket(int questOrdinal) {
        this.questOrdinal = questOrdinal;
    }

    public ClaimQuestC2SPacket(FriendlyByteBuf buf) {
        this.questOrdinal = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(questOrdinal);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            Quest[] quests = Quest.values();
            if (questOrdinal < 0 || questOrdinal >= quests.length) return;
            Quest q = quests[questOrdinal];
            player.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                if (stats.claimQuest(q)) {
                    player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0f, 1.2f);
                    player.displayClientMessage(Component.literal("§aMissão concluída: §e" + q.getTitle() + " §a(+" + q.getRewardTp() + " TP)!"), true);
                    ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), player);
                }
            });
        });
        context.setPacketHandled(true);
        return true;
    }
}
