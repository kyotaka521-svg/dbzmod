package com.dbzmod.item;

import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.network.ModMessages;
import com.dbzmod.network.packet.SyncStatsS2CPacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DragonBallItem extends Item {
    public DragonBallItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            if (stack.getCount() >= 7) {
                stack.shrink(7);
                sp.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                    stats.addTp(150);
                    stats.setCurrentKi(stats.getMaxKi());
                    ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), sp);
                });
                if (level instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, sp.getX(), sp.getY() + 1.5, sp.getZ(), 80, 1.0, 1.5, 1.0, 0.2);
                }
                level.playSound(null, sp.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.0f, 1.0f);
                sp.displayClientMessage(Component.literal("§6§lSHENLONG: §eSeu desejo foi concedido! (+150 TP e Ki Máximo)"), false);
            } else {
                sp.displayClientMessage(Component.literal("§eVocê precisa de 7 Esferas do Dragão no mesmo slot! (" + stack.getCount() + "/7)"), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
