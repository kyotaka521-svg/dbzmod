package com.dbzmod.client;

import com.dbzmod.DBZMod;
import com.dbzmod.capability.Appearance.HairStyle;
import com.dbzmod.capability.Appearance.OutfitStyle;
import com.dbzmod.capability.PlayerStats;
import com.dbzmod.capability.Race;
import com.dbzmod.capability.Transformation;
import com.dbzmod.client.gui.HudOverlay;
import com.dbzmod.client.gui.StatusMenuScreen;
import com.dbzmod.client.renderer.DBZNpcRenderer;
import com.dbzmod.client.renderer.KiBlastRenderer;
import com.dbzmod.entity.ModEntities;
import com.dbzmod.network.ModMessages;
import com.dbzmod.network.packet.CastAbilityC2SPacket;
import com.dbzmod.network.packet.ChargeKiC2SPacket;
import com.dbzmod.network.packet.ToggleFlightC2SPacket;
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
            if (KeyBindings.FLY_KEY.consumeClick()) {
                ModMessages.sendToServer(new ToggleFlightC2SPacket());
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
            DustParticleOptions dust = new DustParticleOptions(new Vector3f(r, g, b), 1.7f);

            double angle = (player.tickCount * 0.7) % (Math.PI * 2);
            for (int i = 0; i < 4; i++) {
                double a = angle + (i * Math.PI / 2.0);
                double radius = 0.75 + (player.tickCount % 10) * 0.14;
                double px = player.getX() + Math.cos(a) * radius;
                double pz = player.getZ() + Math.sin(a) * radius;
                player.level().addParticle(dust, px, player.getY() + 0.15, pz, 0, 0.24, 0);
                player.level().addParticle(ParticleTypes.CLOUD, px, player.getY() + 0.05, pz, Math.cos(a) * 0.08, 0.02, Math.sin(a) * 0.08);
            }
            for (int i = 0; i < 2; i++) {
                double ox = (player.getRandom().nextDouble() - 0.5) * 1.0;
                double oz = (player.getRandom().nextDouble() - 0.5) * 1.0;
                player.level().addParticle(dust, player.getX() + ox, player.getY() + player.getRandom().nextDouble() * 1.9, player.getZ() + oz, 0, 0.26, 0);
            }
        }

        @SubscribeEvent
        public static void onFovUpdate(ComputeFovModifierEvent event) {
            PlayerStats stats = ClientStatsData.getStats();
            if (stats.getTransformAnimTicks() > 0) {
                event.setNewFovModifier(event.getNewFovModifier() * 1.18f);
            } else if (stats.isChargingKi()) {
                event.setNewFovModifier(event.getNewFovModifier() * 0.93f);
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

            PoseStack poseStack = event.getPoseStack();
            MultiBufferSource bufferSource = event.getMultiBufferSource();
            VertexConsumer vc = bufferSource.getBuffer(RenderType.lightning());
            poseStack.pushPose();
            Matrix4f mat = poseStack.last().pose();

            // 1. Roupa 3D personalizada sobre o torso/ombros
            render3DOutfit(vc, mat, stats);

            // 2. Cabelo 3D personalizado (muda para cor da forma quando transformado!)
            render3DHair(vc, mat, stats, form);

            // 3. Cauda Saiyajin 3D (se Saiyajin ou SSJ4/Oozaru)
            if (stats.getRace() == Race.SAIYAN || form == Transformation.SSJ4 || form == Transformation.OOZARU) {
                float tr = form == Transformation.SSJ4 ? 180 : 120;
                int cr = (int) tr, cg = 65, cb = 25;
                vc.vertex(mat, -0.04f, 0.85f, 0.16f).color(cr, cg, cb, 220).endVertex();
                vc.vertex(mat, 0.04f, 0.85f, 0.16f).color(cr, cg, cb, 220).endVertex();
                vc.vertex(mat, 0.18f, 0.95f, 0.55f).color(cr, cg, cb, 220).endVertex();
                vc.vertex(mat, 0.10f, 0.95f, 0.55f).color(cr, cg, cb, 220).endVertex();
            }

            if (form == Transformation.BASE && !charging && animTicks <= 0) {
                poseStack.popPose();
                return;
            }

            int col = form.getAuraColor();
            int r = (col >> 16) & 0xFF;
            int g = (col >> 8) & 0xFF;
            int b = col & 0xFF;

            float time = player.tickCount + event.getPartialTick();
            float scale = charging ? 1.25f : 0.92f;
            if (animTicks > 0) scale += (animTicks / 50.0f) * 1.15f;

            // 4. Dupla camada de chamas de Aura 3D
            int blades = form.hasSpikyAura() || charging ? 10 : 6;
            for (int i = 0; i < blades; i++) {
                double a1 = (i * Math.PI * 2 / blades) + time * 0.15;
                double a2 = a1 + 0.42;
                float rad = 0.65f * scale;
                float topH = (2.2f + 0.4f * (float) Math.sin(time * 0.45 + i)) * (charging ? 1.35f : 1.0f);

                float x1 = (float) Math.cos(a1) * rad;
                float z1 = (float) Math.sin(a1) * rad;
                float x2 = (float) Math.cos(a2) * rad;
                float z2 = (float) Math.sin(a2) * rad;
                float tx = (float) Math.cos((a1 + a2) * 0.5) * (rad * 0.3f);
                float tz = (float) Math.sin((a1 + a2) * 0.5) * (rad * 0.3f);

                int alpha = charging ? 150 : 100;
                vc.vertex(mat, x1, 0.05f, z1).color(r, g, b, alpha).endVertex();
                vc.vertex(mat, x2, 0.05f, z2).color(r, g, b, alpha).endVertex();
                vc.vertex(mat, tx, topH, tz).color(255, 255, 255, 45).endVertex();
                vc.vertex(mat, tx, topH, tz).color(255, 255, 255, 45).endVertex();
            }

            // 5. Duplo anel expansivo + pilar vertical de luz ao transformar/carregar Ki
            if (charging || animTicks > 0) {
                int ringSegs = 12;
                float ringRad = animTicks > 0 ? 0.8f + (50 - animTicks) * 0.07f : 0.75f + (time % 12) * 0.09f;
                for (int i = 0; i < ringSegs; i++) {
                    double a1 = i * Math.PI * 2 / ringSegs;
                    double a2 = (i + 1) * Math.PI * 2 / ringSegs;
                    float x1 = (float) Math.cos(a1) * ringRad;
                    float z1 = (float) Math.sin(a1) * ringRad;
                    float x2 = (float) Math.cos(a2) * ringRad;
                    float z2 = (float) Math.sin(a2) * ringRad;
                    vc.vertex(mat, x1, 0.08f, z1).color(r, g, b, 190).endVertex();
                    vc.vertex(mat, x2, 0.08f, z2).color(r, g, b, 190).endVertex();
                    vc.vertex(mat, x2 * 0.85f, 0.36f, z2 * 0.85f).color(255, 255, 255, 95).endVertex();
                    vc.vertex(mat, x1 * 0.85f, 0.36f, z1 * 0.85f).color(255, 255, 255, 95).endVertex();
                }

                if (animTicks > 0) {
                    float pr = 0.45f * (animTicks / 50.0f) + 0.15f;
                    vc.vertex(mat, -pr, 0.0f, 0).color(r, g, b, 120).endVertex();
                    vc.vertex(mat, pr, 0.0f, 0).color(r, g, b, 120).endVertex();
                    vc.vertex(mat, pr * 0.5f, 6.0f, 0).color(255, 255, 255, 20).endVertex();
                    vc.vertex(mat, -pr * 0.5f, 6.0f, 0).color(255, 255, 255, 20).endVertex();
                }
            }

            // 6. Orbes orbitando + Asas/Halo divino em formas avançadas
            if (form != Transformation.BASE) {
                for (int i = 0; i < 3; i++) {
                    double orbAngle = time * 0.16 + i * (Math.PI * 2 / 3.0);
                    float ox = (float) Math.cos(orbAngle) * 0.88f;
                    float oz = (float) Math.sin(orbAngle) * 0.88f;
                    float oy = 1.05f + 0.3f * (float) Math.sin(time * 0.2 + i);
                    float s = 0.09f;
                    vc.vertex(mat, ox - s, oy - s, oz).color(r, g, b, 230).endVertex();
                    vc.vertex(mat, ox + s, oy - s, oz).color(r, g, b, 230).endVertex();
                    vc.vertex(mat, ox + s, oy + s, oz).color(255, 255, 255, 230).endVertex();
                    vc.vertex(mat, ox - s, oy + s, oz).color(255, 255, 255, 230).endVertex();
                }
            }

            // 7. Raios 3D em zigue-zague
            if (form.hasLightning()) {
                for (int i = 0; i < 4; i++) {
                    double la = (i * Math.PI / 2.0) + Math.floor(time * 0.5) * 1.1;
                    float lx = (float) Math.cos(la) * 0.65f;
                    float lz = (float) Math.sin(la) * 0.65f;
                    float mx = (float) Math.cos(la + 0.45) * 0.9f;
                    float mz = (float) Math.sin(la + 0.45) * 0.9f;
                    float tx = (float) Math.cos(la + 0.1) * 0.55f;
                    float tz = (float) Math.sin(la + 0.1) * 0.55f;
                    vc.vertex(mat, lx, 0.2f, lz).color(180, 230, 255, 220).endVertex();
                    vc.vertex(mat, lx + 0.05f, 0.2f, lz + 0.05f).color(180, 230, 255, 220).endVertex();
                    vc.vertex(mat, mx + 0.05f, 1.05f, mz + 0.05f).color(255, 255, 255, 240).endVertex();
                    vc.vertex(mat, mx, 1.05f, mz).color(255, 255, 255, 240).endVertex();

                    vc.vertex(mat, mx, 1.05f, mz).color(255, 255, 255, 240).endVertex();
                    vc.vertex(mat, mx + 0.05f, 1.05f, mz + 0.05f).color(255, 255, 255, 240).endVertex();
                    vc.vertex(mat, tx + 0.05f, 1.9f, tz + 0.05f).color(r, g, b, 220).endVertex();
                    vc.vertex(mat, tx, 1.9f, tz).color(r, g, b, 220).endVertex();
                }
            }

            // 8. Halo & Asas Divinas 3D para formas de Deus/Anjo/Instinto/Ego
            if (form.hasDivineHalo()) {
                float haloY = 2.45f;
                int segs = 12;
                for (int i = 0; i < segs; i++) {
                    double a1 = (i * Math.PI * 2 / segs) + time * 0.05;
                    double a2 = ((i + 1) * Math.PI * 2 / segs) + time * 0.05;
                    float r1 = 0.42f, r2 = 0.48f;
                    vc.vertex(mat, (float) Math.cos(a1) * r1, haloY, (float) Math.sin(a1) * r1).color(r, g, b, 210).endVertex();
                    vc.vertex(mat, (float) Math.cos(a2) * r1, haloY, (float) Math.sin(a2) * r1).color(r, g, b, 210).endVertex();
                    vc.vertex(mat, (float) Math.cos(a2) * r2, haloY + 0.03f, (float) Math.sin(a2) * r2).color(255, 255, 255, 210).endVertex();
                    vc.vertex(mat, (float) Math.cos(a1) * r2, haloY + 0.03f, (float) Math.sin(a1) * r2).color(255, 255, 255, 210).endVertex();
                }
                float wingSpan = 1.25f + 0.1f * (float) Math.sin(time * 0.25);
                vc.vertex(mat, -0.1f, 1.35f, 0.22f).color(r, g, b, 170).endVertex();
                vc.vertex(mat, -wingSpan, 1.95f, 0.45f).color(255, 255, 255, 90).endVertex();
                vc.vertex(mat, -wingSpan * 0.75f, 0.95f, 0.35f).color(r, g, b, 120).endVertex();
                vc.vertex(mat, -0.1f, 1.05f, 0.22f).color(r, g, b, 170).endVertex();

                vc.vertex(mat, 0.1f, 1.35f, 0.22f).color(r, g, b, 170).endVertex();
                vc.vertex(mat, 0.1f, 1.05f, 0.22f).color(r, g, b, 170).endVertex();
                vc.vertex(mat, wingSpan * 0.75f, 0.95f, 0.35f).color(r, g, b, 120).endVertex();
                vc.vertex(mat, wingSpan, 1.95f, 0.45f).color(255, 255, 255, 90).endVertex();
            }

            poseStack.popPose();
        }

        private static void render3DOutfit(VertexConsumer vc, Matrix4f mat, PlayerStats stats) {
            int col = stats.getOutfitColor().getRgb();
            int r = (col >> 16) & 0xFF;
            int g = (col >> 8) & 0xFF;
            int b = col & 0xFF;

            // Colete/Peitoral frontal e traseiro em 3D sobre o torso
            float w = 0.28f;
            float y1 = 0.78f, y2 = 1.44f;
            float zf = -0.16f, zb = 0.16f;
            vc.vertex(mat, -w, y1, zf).color(r, g, b, 170).endVertex();
            vc.vertex(mat, w, y1, zf).color(r, g, b, 170).endVertex();
            vc.vertex(mat, w, y2, zf).color(r, g, b, 170).endVertex();
            vc.vertex(mat, -w, y2, zf).color(r, g, b, 170).endVertex();

            vc.vertex(mat, -w, y1, zb).color(r, g, b, 170).endVertex();
            vc.vertex(mat, -w, y2, zb).color(r, g, b, 170).endVertex();
            vc.vertex(mat, w, y2, zb).color(r, g, b, 170).endVertex();
            vc.vertex(mat, w, y1, zb).color(r, g, b, 170).endVertex();

            // Ombreiras Saiyajin 3D
            if (stats.getOutfitStyle() == OutfitStyle.SAIYAN_ARMOR) {
                vc.vertex(mat, -0.45f, 1.40f, -0.15f).color(255, 220, 90, 200).endVertex();
                vc.vertex(mat, -0.25f, 1.40f, -0.15f).color(255, 220, 90, 200).endVertex();
                vc.vertex(mat, -0.25f, 1.48f, 0.15f).color(255, 240, 160, 200).endVertex();
                vc.vertex(mat, -0.45f, 1.48f, 0.15f).color(255, 240, 160, 200).endVertex();

                vc.vertex(mat, 0.25f, 1.40f, -0.15f).color(255, 220, 90, 200).endVertex();
                vc.vertex(mat, 0.45f, 1.40f, -0.15f).color(255, 220, 90, 200).endVertex();
                vc.vertex(mat, 0.45f, 1.48f, 0.15f).color(255, 240, 160, 200).endVertex();
                vc.vertex(mat, 0.25f, 1.48f, 0.15f).color(255, 240, 160, 200).endVertex();
            }
        }

        private static void render3DHair(VertexConsumer vc, Matrix4f mat, PlayerStats stats, Transformation form) {
            HairStyle style = stats.getHairStyle();
            if (style == HairStyle.BALD && form == Transformation.BASE) return;

            int col = (form == Transformation.BASE) ? stats.getHairColor().getRgb() : form.getAuraColor();
            int r = (col >> 16) & 0xFF;
            int g = (col >> 8) & 0xFF;
            int b = col & 0xFF;

            float headY = 1.92f;
            int spikes = style == HairStyle.SHORT ? 4 : (style == HairStyle.ROYAL ? 5 : 7);
            float height = (style == HairStyle.LONG || form == Transformation.SSJ3) ? 0.58f : (form != Transformation.BASE ? 0.44f : 0.32f);

            for (int i = 0; i < spikes; i++) {
                double a = (i * Math.PI * 2 / spikes);
                float sx = (float) Math.cos(a) * 0.24f;
                float sz = (float) Math.sin(a) * 0.24f;
                vc.vertex(mat, sx, headY, sz).color(r, g, b, 210).endVertex();
                vc.vertex(mat, -sx * 0.25f, headY, -sz * 0.25f).color(r, g, b, 210).endVertex();
                vc.vertex(mat, sx * 1.55f, headY + height, sz * 1.55f).color(r, g, b, 175).endVertex();
                vc.vertex(mat, sx * 1.55f, headY + height, sz * 1.55f).color(r, g, b, 175).endVertex();
            }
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
            event.register(KeyBindings.FLY_KEY);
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
