package com.dbzmod.item;

import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.event.ModEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SenzuBeanItem extends Item {
    public SenzuBeanItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            sp.setHealth(sp.getMaxHealth());
            sp.getFoodData().eat(20, 20.0f);
            sp.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                stats.setCurrentKi(stats.getMaxKi());
                ModEvents.syncToClient(sp, stats);
            });
            sp.playSound(SoundEvents.PLAYER_LEVELUP, 0.8f, 1.4f);
            sp.displayClientMessage(Component.literal("§aSemente dos Deuses consumida! Vida e Ki 100% restaurados."), true);
            if (!sp.isCreative()) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
