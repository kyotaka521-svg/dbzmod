package com.dbzmod.item;

import com.dbzmod.capability.PlayerStatsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.List;

public class ScouterItem extends Item {
    public ScouterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            AABB area = sp.getBoundingBox().inflate(25.0);
            List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class, area, e -> e != sp);
            nearby.stream()
                    .min(Comparator.comparingDouble(e -> e.distanceToSqr(sp)))
                    .ifPresentOrElse(target -> {
                        int power = Math.round(target.getMaxHealth() * 45);
                        sp.displayClientMessage(Component.literal("§a[Scouter] §f" + target.getName().getString()
                                + " §7| Vida: §c" + Math.round(target.getHealth())
                                + " §7| Poder de Luta: §6" + power), true);
                    }, () -> sp.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats ->
                            sp.displayClientMessage(Component.literal("§a[Scouter] §7Seu Poder de Luta atual: §6" + stats.getPowerLevel()), true)
                    ));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
