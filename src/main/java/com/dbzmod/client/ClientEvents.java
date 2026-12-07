package com.dbzmod.client;

import com.dbzmod.DBZMod;
import com.dbzmod.capability.PlayerStats;
import com.dbzmod.capability.Transformation;
import com.dbzmod.client.gui.HudOverlay;
import com.dbzmod.client.gui.StatusMenuScreen;
import com.dbzmod.client.renderer.DBZNpcRenderer;
import com.dbzmod.client.renderer.KiBlastRenderer;
import com.dbzmod.entity.ModEntities;
import com.dbzmod.network.ModMessages;
import com.dbzmod.network.packet.CastAbilityC2SPacket;
import com.dbzmod.network.packet.ChargeKiC2SPacket;
import com.dbzmod.network.packet.TransformC2SPacket;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class ClientEvents {
    private static boolean wasCharging = false;

    @Mod.EventBusSubscriber(modid = DBZMod.MOD_ID, value = Dist.CLIENT)
    public static class ClientForgeEvents {

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) return;

            if (KeyBindings.MENU_KEY.consumeClick()) {
                mc.setScreen(new StatusMenuScreen());
            }
            if (KeyBindings.TRANSFORM_KEY.consumeClick()) {
                ModMessages.sendToServer(new TransformC2SPacket(true));
            }
            if (KeyBindings.REVERT_KEY.consumeClick()) {
                ModMessages.sendToServer(new TransformC2SPacket(false));
            }
            if (KeyBindings.CAST_POWER_KEY.consumeClick()) {
                ModMessages.sendToServer(new CastAbilityC2SPacket(false));
            }
            if (KeyBindings.CYCLE_POWER_KEY.consumeClick()) {
                ModMessages.sendToServer(new CastAbilityC2SPacket(true));
            }

            boolean isCharging = KeyBindings.CHARGE_KI_KEY.isDown();
            if (isCharging) {
                if (!wasCharging || mc.player.tickCount % 5 == 0) {
                    ModMessages.sendToServer(new ChargeKiC2SPacket(true));
                }
                if (mc.player.tickCount % 2 == 0) {
                    spawnChargingAnimationParticles(mc.player);
                }
                if (mc.player.tickCount % 10 == 0) {
                    mc.player.playSound(SoundEvents.BEACON_AMBIENT, 0.35f, 1.5f);
                }
                wasCharging = true;
            } else if (wasCharging) {
                ModMessages.sendToServer(new ChargeKiC2SPacket(false));
                wasCharging = false;
            }
        }

        private static void spawnChargingAnimationParticles(Player player) {
            PlayerStats stats = ClientStatsData.getStats();
            int c = stats.getTransformation().getAuraColor();
            float r = ((c >> 16) & 0xFF) / 255.0f;
            float g = ((c >> 8) & 0xFF) / 255.0f;
            float b = (c & 0xFF) / 255.0f;
            DustParticleOptions dust = new DustParticleOptions(new Vector3f(r, g, b), 1.6f);

            double angle = (player.tickCount * 0.7) % (Math.PI * 2);
            for (int i = 0; i < 4; i++) {
                double a = angle + (i * Math.PI / 2.0);
                double radius = 0.7 + (player.tickCount % 10) * 0.14;
                double px = player.getX() + Math.cos(a) * radius;
                double pz = player.getZ() + Math.sin(a) * radius;
                player.level().addParticle(dust, px, player.getY() + 0.15, pz, 0, 0.22, 0);
                player.level().addParticle(ParticleTypes.CLOUD, px, player.getY() + 0.05, pz, Math.cos(a) * 0.08, 0.02, Math.sin(a) * 0.08);
            }
            for (int i = 0; i < 2; i++) {
                double ox = (player.getRandom().nextDouble() - 0.5) * 1.0;
                double oz = (player.getRandom().nextDouble() - 0.5) * 1.0;
                player.level().addParticle(dust, player.getX() + ox, player.getY() + player.getRandom().nextDouble() * 1.8, player.getZ() + oz, 0, 0.25, 0);
            }
        }

        @SubscribeEvent
        public static void onFovUpdate(ComputeFovModifierEvent event) {
            PlayerStats stats = ClientStatsData.getStats();
            if (stats.getTransformAnimTicks() > 0) {
                event.setNewFovModifier(event.getNewFovModifier() * 1.16f);
            } else if (stats.isChargingKi()) {
                event.setNewFovModifier(event.getNewFovModifier() * 0.94f);
            }
        }

        @SubscribeEvent
        public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
            Player player = event.getEntity();
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || !player.getUUID().equals(mc.player.getUUID())) return;

            PlayerStats stats = ClientStatsData.getStats();
            Transformation form = stats.getTransformation();
            boolean charging = stats.isChargingKi();
            int animTicks = stats.getTransformAnimTicks();

            if (form == Transformation.BASE && !charging && animTicks <= 0) return;

            PoseStack poseStack = event.getPoseStack();
            MultiBufferSource bufferSource = event.getMultiBufferSource();
            VertexConsumer vc = bufferSource.getBuffer(RenderType.lightning());

            int col = form.getAuraColor();
            int r = (col >> 16) & 0xFF;
            int g = (col >> 8) & 0xFF;
            int b = col & 0xFF;

            float time = player.tickCount + event.getPartialTick();
            float scale = charging ? 1.2f : 0.9f;
            if (animTicks > 0) scale += (animTicks / 50.0f) * 1.0f;

            poseStack.pushPose();
            Matrix4f mat = poseStack.last().pose();

            int blades = form.hasSpikyAura() || charging ? 8 : 6;
            for (int i = 0; i < blades; i++) {
                double a1 = (i * Math.PI * 2 / blades) + time * 0.14;
                double a2 = a1 + 0.42;
                float rad = 0.65f * scale;
                float topH = (2.15f + 0.4f * (float) Math.sin(time * 0.45 + i)) * (charging ? 1.3f : 1.0f);

                float x1 = (float) Math.cos(a1) * rad;
                float z1 = (float) Math.sin(a1) * rad;
                float x2 = (float) Math.cos(a2) * rad;
                float z2 = (float) Math.sin(a2) * rad;
                float tx = (float) Math.cos((a1 + a2) * 0.5) * (rad * 0.3f);
                float tz = (float) Math.sin((a1 + a2) * 0.5) * (rad * 0.3f);

                int alpha = charging ? 145 : 95;
                vc.vertex(mat, x1, 0.05f, z1).color(r, g, b, alpha).endVertex();
                vc.vertex(mat, x2, 0.05f, z2).color(r, g, b, alpha).endVertex();
                vc.vertex(mat, tx, topH, tz).color(255, 255, 255, 35).endVertex();
                vc.vertex(mat, tx, topH, tz).color(255, 255, 255, 35).endVertex();
            }

            if (charging || animTicks > 0) {
                int ringSegs = 12;
                float ringRad = animTicks > 0 ? 0.8f + (50 - animTicks) * 0.06f : 0.75f + (time % 12) * 0.08f;
                for (int i = 0; i < ringSegs; i++) {
                    double a1 = i * Math.PI * 2 / ringSegs;
                    double a2 = (i + 1) * Math.PI * 2 / ringSegs;
                    float x1 = (float) Math.cos(a1) * ringRad;
                    float z1 = (float) Math.sin(a1) * ringRad;
                    float x2 = (float) Math.cos(a2) * ringRad;
                    float z2 = (float) Math.sin(a2) * ringRad;
                    vc.vertex(mat, x1, 0.08f, z1).color(r, g, b, 180).endVertex();
                    vc.vertex(mat, x2, 0.08f, z2).color(r, g, b, 180).endVertex();
                    vc.vertex(mat, x2 * 0.85f, 0.32f, z2 * 0.85f).color(255, 255, 255, 90).endVertex();
                    vc.vertex(mat, x1 * 0.85f, 0.32f, z1 * 0.85f).color(255, 255, 255, 90).endVertex();
                }
            }

            if (form != Transformation.BASE) {
                for (int i = 0; i < 3; i++) {
                    double orbAngle = time * 0.16 + i * (Math.PI * 2 / 3.0);
                    float ox = (float) Math.cos(orbAngle) * 0.85f;
                    float oz = (float) Math.sin(orbAngle) * 0.85f;
                    float oy = 1.05f + 0.3f * (float) Math.sin(time * 0.2 + i);
                    float s = 0.09f;
                    vc.vertex(mat, ox - s, oy - s, oz).color(r, g, b, 230).endVertex();
                    vc.vertex(mat, ox + s, oy - s, oz).color(r, g, b, 230).endVertex();
                    vc.vertex(mat, ox + s, oy + s, oz).color(255, 255, 255, 230).endVertex();
                    vc.vertex(mat, ox - s, oy + s, oz).color(255, 255, 255, 230).endVertex();
                }
            }

            if (form.hasLightning()) {
                for (int i = 0; i < 4; i++) {
                    double la = (i * Math.PI / 2.0) + Math.floor(time * 0.5) * 1.1;
                    float lx = (float) Math.cos(la) * 0.65f;
                    float lz = (float) Math.sin(la) * 0.65f;
                    float mx = (float) Math.cos(la + 0.4) * 0.85f;
                    float mz = (float) Math.sin(la + 0.4) * 0.85f;
                    vc.vertex(mat, lx, 0.2f, lz).color(180, 230, 255, 220).endVertex();
                    vc.vertex(mat, lx + 0.05f, 0.2f, lz + 0.05f).color(180, 230, 255, 220).endVertex();
                    vc.vertex(mat, mx + 0.05f, 1.1f, mz + 0.05f).color(255, 255, 255, 240).endVertex();
                    vc.vertex(mat, mx, 1.1f, mz).color(255, 255, 255, 240).endVertex();
                }
            }

            if (form != Transformation.BASE) {
                float headY = 1.92f;
                for (int i = 0; i < 6; i++) {
                    double a = (i * Math.PI * 2 / 6) - time * 0.08;
                    float sx = (float) Math.cos(a) * 0.25f;
                    float sz = (float) Math.sin(a) * 0.25f;
                    vc.vertex(mat, sx, headY, sz).color(r, g, b, 175).endVertex();
                    vc.vertex(mat, -sx * 0.3f, headY, -sz * 0.3f).color(r, g, b, 175).endVertex();
                    vc.vertex(mat, sx * 1.6f, headY + 0.45f, sz * 1.6f).color(255, 255, 255, 115).endVertex();
                    vc.vertex(mat, sx * 1.6f, headY + 0.45f, sz * 1.6f).color(255, 255, 255, 115).endVertex();
                }
            }

            poseStack.popPose();
        }
    }

    @Mod.EventBusSubscriber(modid = DBZMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ClientModBusEvents {
        @SubscribeEvent
        public static void onKeyRegister(RegisterKeyMappingsEvent event) {
            event.register(KeyBindings.MENU_KEY);
            event.register(KeyBindings.CHARGE_KI_KEY);
            event.register(KeyBindings.TRANSFORM_KEY);
            event.register(KeyBindings.REVERT_KEY);
            event.register(KeyBindings.CAST_POWER_KEY);
            event.register(KeyBindings.CYCLE_POWER_KEY);
        }

        @SubscribeEvent
        public static void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("dbz_hud", HudOverlay.HUD_OVERLAY);
        }

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModEntities.DBZ_NPC.get(), DBZNpcRenderer::new);
            event.registerEntityRenderer(ModEntities.KI_BLAST.get(), KiBlastRenderer::new);
        }
    }
}
