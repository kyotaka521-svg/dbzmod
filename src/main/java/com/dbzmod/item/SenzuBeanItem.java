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

public class SenzuBeanItem extends Item {
    public SenzuBeanItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            sp.setHealth(sp.getMaxHealth());
            sp.getFoodData().eat(20, 20.0f);
            sp.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                stats.setCurrentKi(stats.getMaxKi());
                ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), sp);
            });
            level.playSound(null, sp.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 1.0f, 1.2f);
            sp.displayClientMessage(Component.literal("§aSemente dos Deuses usada! Vida e Ki restaurados!"), true);
            if (!sp.isCreative()) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
