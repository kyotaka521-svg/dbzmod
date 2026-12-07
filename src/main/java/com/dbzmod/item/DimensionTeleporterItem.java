package com.dbzmod.item;

import com.dbzmod.DBZMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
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
import net.minecraft.world.level.levelgen.Heightmap;

public class DimensionTeleporterItem extends Item {
    private final ResourceKey<Level> targetDimension;
    private final String destinationName;

    public DimensionTeleporterItem(Properties props, String dimensionPath, String destinationName) {
        super(props);
        this.targetDimension = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(DBZMod.MOD_ID, dimensionPath));
        this.destinationName = destinationName;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            MinecraftServer server = sp.getServer();
            if (server == null) return InteractionResultHolder.pass(stack);

            ResourceKey<Level> destKey = level.dimension().equals(targetDimension) ? Level.OVERWORLD : targetDimension;
            String destLabel = level.dimension().equals(targetDimension) ? "Terra (Overworld)" : destinationName;

            ServerLevel destLevel = server.getLevel(destKey);
            if (destLevel != null) {
                BlockPos spawn = destLevel.getSharedSpawnPos();
                destLevel.getChunk(spawn.getX() >> 4, spawn.getZ() >> 4);
                int y = destLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn.getX(), spawn.getZ());
                if (y < 5) y = 66;
                sp.teleportTo(destLevel, spawn.getX() + 0.5, y + 1.0, spawn.getZ() + 0.5, sp.getYRot(), sp.getXRot());
                destLevel.playSound(null, sp.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.8f, 1.2f);
                sp.displayClientMessage(Component.literal("§bTeleportado para: §e" + destLabel), true);
            } else {
                sp.displayClientMessage(Component.literal("§cDimensão não encontrada: " + destLabel), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
