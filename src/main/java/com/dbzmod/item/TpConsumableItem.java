package com.dbzmod.item;

import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.network.ModMessages;
import com.dbzmod.network.packet.SyncStatsS2CPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TpConsumableItem extends Item {
    private final int tpAmount;
    private final String message;

    public TpConsumableItem(Properties props, int tpAmount, String message) {
        super(props);
        this.tpAmount = tpAmount;
        this.message = message;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            sp.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                stats.addTp(tpAmount);
                stats.setCurrentKi(stats.getMaxKi());
                ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), sp);
            });
            sp.setHealth(sp.getMaxHealth());
            level.playSound(null, sp.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0f, 1.3f);
            sp.displayClientMessage(Component.literal("§e" + message + " §a(+" + tpAmount + " TP)"), true);
            if (!sp.isCreative()) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
