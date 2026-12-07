package com.dbzmod.client.gui;

import com.dbzmod.DBZMod;
import com.dbzmod.capability.PlayerStats;
import com.dbzmod.client.ClientStatsData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DBZMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class HudOverlay {
    public static final IGuiOverlay HUD_KI_BAR = (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        PlayerStats stats = ClientStatsData.get();
        int x = 12;
        int y = 12;
        int barWidth = 140;
        int barHeight = 12;

        // Fundo da barra de Ki
        guiGraphics.fill(x - 1, y - 1, x + barWidth + 1, y + barHeight + 1, 0xAA000000);

        float ratio = Math.min(1.0f, stats.getCurrentKi() / Math.max(1f, stats.getMaxKi()));
        int filled = (int) (barWidth * ratio);
        int barColor = stats.isChargingKi() ? 0xFFFFD700 : 0xFF00CCFF;
        guiGraphics.fill(x, y, x + filled, y + barHeight, barColor);

        String kiText = String.format("KI: %.0f / %.0f", stats.getCurrentKi(), stats.getMaxKi());
        guiGraphics.drawString(mc.font, kiText, x + 4, y + 2, 0xFFFFFF, true);

        guiGraphics.drawString(mc.font, "Raça: " + stats.getRace().getDisplayName(), x, y + 18, 0xFFCCCCCC, true);
        guiGraphics.drawString(mc.font, "Forma: " + stats.getTransformation().getDisplayName(), x, y + 29, 0xFFFFD700, true);
        guiGraphics.drawString(mc.font, "Poder: " + stats.getSelectedPower().getDisplayName() + " (R)", x, y + 40, 0xFF66EEFF, true);
        guiGraphics.drawString(mc.font, "TP: " + stats.getTp() + " (Menu: V)", x, y + 51, 0xFF88FF88, true);
    };

    @SubscribeEvent
    public static void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("ki_hud", HUD_KI_BAR);
    }
}
