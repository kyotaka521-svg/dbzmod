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
                ModMessages.sendToServer(new ChargeKiC2SPacket(true));
                spawnChargingAnimationParticles(mc.player);
                if (mc.player.tickCount % 8 == 0) {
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
            DustParticleOptions dust = new DustParticleOptions(new Vector3f(r, g, b), 1.8f);

            // Anel de choque no chão expandindo ao redor do jogador
            double angle = (player.tickCount * 0.7) % (Math.PI * 2);
            for (int i = 0; i < 6; i++) {
                double a = angle + (i * Math.PI / 3.0);
                double radius = 0.7 + (player.tickCount % 10) * 0.12;
                double px = player.getX() + Math.cos(a) * radius;
                double pz = player.getZ() + Math.sin(a) * radius;
                player.level().addParticle(dust, px, player.getY() + 0.15, pz, 0, 0.18, 0);
                player.level().addParticle(ParticleTypes.CLOUD, px, player.getY() + 0.05, pz, Math.cos(a) * 0.08, 0.02, Math.sin(a) * 0.08);
            }
            // Coluna subindo ao redor do corpo
            for (int i = 0; i < 4; i++) {
                double ox = (player.getRandom().nextDouble() - 0.5) * 1.1;
                double oz = (player.getRandom().nextDouble() - 0.5) * 1.1;
                player.level().addParticle(dust, player.getX() + ox, player.getY() + player.getRandom().nextDouble() * 1.8, player.getZ() + oz, 0, 0.25, 0);
            }
        }

        @SubscribeEvent
        public static void onFovUpdate(ComputeFovModifierEvent event) {
            PlayerStats stats = ClientStatsData.getStats();
            if (stats.getTransformAnimTicks() > 0) {
                event.setNewFovModifier(event.getNewFovModifier() * 1.15f);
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
            float scale = charging ? 1.15f : 0.85f;
            if (animTicks > 0) scale += (animTicks / 45.0f) * 0.9f;

            poseStack.pushPose();
            Matrix4f mat = poseStack.last().pose();

            // Chamas de Aura 3D ao redor do personagem
            int blades = form.hasSpikyAura() || charging ? 8 : 6;
            for (int i = 0; i < blades; i++) {
                double a1 = (i * Math.PI * 2 / blades) + time * 0.12;
                double a2 = a1 + 0.45;
                float rad = 0.65f * scale;
                float topH = (2.1f + 0.35f * (float) Math.sin(time * 0.4 + i)) * (charging ? 1.25f : 1.0f);

                float x1 = (float) Math.cos(a1) * rad;
                float z1 = (float) Math.sin(a1) * rad;
                float x2 = (float) Math.cos(a2) * rad;
                float z2 = (float) Math.sin(a2) * rad;
                float tx = (float) Math.cos((a1 + a2) * 0.5) * (rad * 0.35f);
                float tz = (float) Math.sin((a1 + a2) * 0.5) * (rad * 0.35f);

                int alpha = charging ? 140 : 95;
                vc.vertex(mat, x1, 0.05f, z1).color(r, g, b, alpha).endVertex();
                vc.vertex(mat, x2, 0.05f, z2).color(r, g, b, alpha).endVertex();
                vc.vertex(mat, tx, topH, tz).color(255, 255, 255, 30).endVertex();
                vc.vertex(mat, tx, topH, tz).color(255, 255, 255, 30).endVertex();
            }

            // Brilho de cabelo / coroa de energia quando transformado
            if (form != Transformation.BASE) {
                float headY = 1.92f;
                for (int i = 0; i < 6; i++) {
                    double a = (i * Math.PI * 2 / 6) - time * 0.08;
                    float sx = (float) Math.cos(a) * 0.25f;
                    float sz = (float) Math.sin(a) * 0.25f;
                    vc.vertex(mat, sx, headY, sz).color(r, g, b, 170).endVertex();
                    vc.vertex(mat, -sx * 0.3f, headY, -sz * 0.3f).color(r, g, b, 170).endVertex();
                    vc.vertex(mat, sx * 1.6f, headY + 0.42f, sz * 1.6f).color(255, 255, 255, 110).endVertex();
                    vc.vertex(mat, sx * 1.6f, headY + 0.42f, sz * 1.6f).color(255, 255, 255, 110).endVertex();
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
