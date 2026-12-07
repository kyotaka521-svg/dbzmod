package com.dbzmod.item;

import com.dbzmod.capability.PlayerStatsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ScouterItem extends Item {
    public ScouterItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            sp.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                sp.displayClientMessage(Component.literal("§a[Scouter] §fSeu Poder de Luta: §e" + stats.getPowerLevel() + " §7| Forma: §6" + stats.getTransformation().getDisplayName()), true);
            });
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
