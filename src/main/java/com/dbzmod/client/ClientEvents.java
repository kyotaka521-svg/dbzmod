package com.dbzmod.client;

import com.dbzmod.DBZMod;
import com.dbzmod.capability.PlayerStats;
import com.dbzmod.capability.Transformation;
import com.dbzmod.client.gui.StatusMenuScreen;
import com.dbzmod.client.renderer.DBZNpcRenderer;
import com.dbzmod.entity.ModEntities;
import com.dbzmod.network.ModMessages;
import com.dbzmod.network.packet.CastAbilityC2SPacket;
import com.dbzmod.network.packet.ChargeKiC2SPacket;
import com.dbzmod.network.packet.TransformC2SPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = DBZMod.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {
    private static boolean wasCharging = false;

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;

        if (KeyBindings.TRANSFORM.consumeClick()) {
            ModMessages.sendToServer(new TransformC2SPacket(false));
        }
        if (KeyBindings.REVERT.consumeClick()) {
            ModMessages.sendToServer(new TransformC2SPacket(true));
        }
        if (KeyBindings.OPEN_MENU.consumeClick()) {
            mc.setScreen(new StatusMenuScreen());
        }
        if (KeyBindings.FIRE_KI.consumeClick()) {
            ModMessages.sendToServer(new CastAbilityC2SPacket(false));
        }
        if (KeyBindings.CYCLE_POWER.consumeClick()) {
            ModMessages.sendToServer(new CastAbilityC2SPacket(true));
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) return;

        boolean chargingNow = KeyBindings.CHARGE_KI.isDown() && mc.screen == null;
        if (chargingNow != wasCharging) {
            wasCharging = chargingNow;
            ModMessages.sendToServer(new ChargeKiC2SPacket(chargingNow));
        }

        PlayerStats stats = ClientStatsData.get();
        Transformation form = stats.getTransformation();

        if (chargingNow || form != Transformation.BASE) {
            spawnAuraEffects(player, form, chargingNow);
        }

        if (chargingNow && player.tickCount % 8 == 0) {
            player.playSound(SoundEvents.BEACON_AMBIENT, 0.45f, 1.4f);
        }
    }

    private static void spawnAuraEffects(Player player, Transformation form, boolean charging) {
        Vector3f color = new Vector3f(form.getR(), form.getG(), form.getB());
        int count = charging ? 16 : 6;
        float scale = charging ? 1.8f : 1.3f;

        for (int i = 0; i < count; i++) {
            double angle = player.level().random.nextDouble() * Math.PI * 2.0;
            double radius = 0.55 + player.level().random.nextDouble() * 0.45;
            double px = player.getX() + Math.cos(angle) * radius;
            double pz = player.getZ() + Math.sin(angle) * radius;
            double py = player.getY() + player.level().random.nextDouble() * 2.0;

            player.level().addParticle(new DustParticleOptions(color, scale),
                    px, py, pz, 0.0, 0.14, 0.0);
        }

        if (form.hasLightning() && player.level().random.nextInt(3) == 0) {
            double px = player.getX() + (player.level().random.nextDouble() - 0.5) * 1.4;
            double py = player.getY() + player.level().random.nextDouble() * 1.9;
            double pz = player.getZ() + (player.level().random.nextDouble() - 0.5) * 1.4;
            player.level().addParticle(ParticleTypes.ELECTRIC_SPARK, px, py, pz, 0, 0.05, 0);
        }

        if (charging) {
            for (int i = 0; i < 4; i++) {
                double angle = (player.tickCount * 0.35 + i * (Math.PI / 2));
                double px = player.getX() + Math.cos(angle) * 1.35;
                double pz = player.getZ() + Math.sin(angle) * 1.35;
                player.level().addParticle(ParticleTypes.CLOUD, px, player.getY() + 0.1, pz,
                        Math.cos(angle) * 0.05, 0.02, Math.sin(angle) * 0.05);
            }
        }
    }

    @Mod.EventBusSubscriber(modid = DBZMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBusClientEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModEntities.KI_BLAST.get(), NoopRenderer::new);
            event.registerEntityRenderer(ModEntities.GOKU_NPC.get(), DBZNpcRenderer::new);
            event.registerEntityRenderer(ModEntities.ROSHI_NPC.get(), DBZNpcRenderer::new);
            event.registerEntityRenderer(ModEntities.PICCOLO_NPC.get(), DBZNpcRenderer::new);
            event.registerEntityRenderer(ModEntities.VEGETA_BOSS.get(), DBZNpcRenderer::new);
            event.registerEntityRenderer(ModEntities.FRIEZA_BOSS.get(), DBZNpcRenderer::new);
            event.registerEntityRenderer(ModEntities.BROLY_BOSS.get(), DBZNpcRenderer::new);
            event.registerEntityRenderer(ModEntities.BEERUS_BOSS.get(), DBZNpcRenderer::new);
        }
    }
}
