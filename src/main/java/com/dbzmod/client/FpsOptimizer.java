package com.dbzmod.client;

import com.dbzmod.DBZMod;
import com.dbzmod.entity.DBZNpcEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DBZMod.MOD_ID, value = Dist.CLIENT)
public class FpsOptimizer {
    public static boolean turboMode = true;

    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event) {
        if (!turboMode) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        LivingEntity entity = event.getEntity();
        // Nunca oculta jogadores nem NPCs/chefes de Dragon Ball
        if (entity instanceof Player || entity instanceof DBZNpcEntity) return;

        // Oculta entidades comuns muito distantes (> 32 blocos) para economizar GPU no celular
        double distSqr = entity.distanceToSqr(mc.player);
        if (distSqr > 32.0 * 32.0) {
            event.setCanceled(true);
        }
    }
}
