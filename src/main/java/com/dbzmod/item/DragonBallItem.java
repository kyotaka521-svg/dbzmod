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

public class DragonBallItem extends Item {
    public DragonBallItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            int count = sp.getInventory().countItem(this);
            if (count >= 7) {
                int toRemove = 7;
                for (int i = 0; i < sp.getInventory().getContainerSize() && toRemove > 0; i++) {
                    ItemStack slot = sp.getInventory().getItem(i);
                    if (slot.is(this)) {
                        int take = Math.min(toRemove, slot.getCount());
                        slot.shrink(take);
                        toRemove -= take;
                    }
                }
                sp.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                    stats.addTp(150);
                    stats.setCurrentKi(stats.getMaxKi());
                    ModEvents.syncToClient(sp, stats);
                });
                sp.setHealth(sp.getMaxHealth());
                sp.playSound(SoundEvents.ENDER_DRAGON_GROWL, 1.0f, 1.1f);
                sp.displayClientMessage(Component.literal("§6§lSHENLONG INVOCADO! Você recebeu +150 TP e cura total!"), false);
            } else {
                sp.displayClientMessage(Component.literal("§eVocê tem " + count + "/7 Esferas do Dragão para invocar Shenlong."), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
