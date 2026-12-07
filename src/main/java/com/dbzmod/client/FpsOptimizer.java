package com.dbzmod.client;

import com.dbzmod.DBZMod;
import com.dbzmod.entity.DBZNpcEntity;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DBZMod.MOD_ID, value = Dist.CLIENT)
public class FpsOptimizer {
    public static boolean turboMode = true;
    private static boolean applied = false;

    public static void apply120FpsSettings() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options == null) return;
        mc.options.framerateLimit().set(120);
        mc.options.enableVsync().set(false);
        mc.options.graphicsMode().set(GraphicsStatus.FAST);
        mc.options.particles().set(ParticleStatus.DECREASED);
        mc.options.entityShadows().set(false);
        mc.options.cloudStatus().set(CloudStatus.OFF);
        mc.options.entityDistanceScaling().set(0.5D);
        mc.options.ambientOcclusion().set(false);
        mc.options.biomeBlendRadius().set(0);
        mc.options.mipmapLevels().set(0);
        mc.options.glintSpeed().set(0.0D);
        mc.options.glintStrength().set(0.0D);
        if (mc.options.renderDistance().get() > 6) {
            mc.options.renderDistance().set(6);
        }
        if (mc.options.simulationDistance().get() > 5) {
            mc.options.simulationDistance().set(5);
        }
        applied = true;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (turboMode && !applied) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null) {
                apply120FpsSettings();
            }
        }
    }

    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event) {
        if (!turboMode) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        LivingEntity entity = event.getEntity();
        if (entity instanceof Player || entity instanceof DBZNpcEntity) return;

        double distSqr = entity.distanceToSqr(mc.player);
        // 1. Oculta mobs comuns acima de 16 blocos
        if (distSqr > 16.0 * 16.0) {
            event.setCanceled(true);
            return;
        }
        // 2. Frustum/Back-culling: se o mob comum está atrás da câmera (> 6 blocos), não renderiza!
        if (distSqr > 6.0 * 6.0) {
            Vec3 look = mc.player.getLookAngle();
            Vec3 toEntity = entity.position().subtract(mc.player.position()).normalize();
            if (look.dot(toEntity) < -0.15) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onRenderNameTag(RenderNameTagEvent event) {
        if (!turboMode) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (event.getEntity() instanceof Player || event.getEntity() instanceof DBZNpcEntity) return;

        if (event.getEntity().distanceToSqr(mc.player) > 12.0 * 12.0) {
            event.setResult(Event.Result.DENY);
        }
    }
}
