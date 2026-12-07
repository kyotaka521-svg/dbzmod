package com.dbzmod.client.gui;

import com.dbzmod.capability.PlayerStats;
import com.dbzmod.capability.Race;
import com.dbzmod.capability.Transformation;
import com.dbzmod.client.ClientStatsData;
import com.dbzmod.network.ModMessages;
import com.dbzmod.network.packet.SelectRaceC2SPacket;
import com.dbzmod.network.packet.TransformC2SPacket;
import com.dbzmod.network.packet.UpgradeStatC2SPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class StatusMenuScreen extends Screen {
    private boolean showFormsTab = false;

    public StatusMenuScreen() {
        super(Component.literal("Dragon Ball Z - Menu de Guerreiro"));
    }

    @Override
    protected void init() {
        super.init();
        int centerX = this.width / 2;
        int startY = 44;

        // Botões de aba e fechar (ótimo para celular)
        this.addRenderableWidget(Button.builder(Component.literal(showFormsTab ? "Ver Raças & Status" : "Ver Transformações"), b -> {
            showFormsTab = !showFormsTab;
            this.clearWidgets();
            this.init();
        }).bounds(centerX - 160, 14, 150, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Fechar [ESC]"), b -> this.onClose())
                .bounds(centerX + 40, 14, 120, 20).build());

        if (!showFormsTab) {
            Race[] races = Race.values();
            for (int i = 0; i < races.length; i++) {
                final int idx = i;
                this.addRenderableWidget(Button.builder(Component.literal(races[i].getDisplayName()), b ->
                        ModMessages.sendToServer(new SelectRaceC2SPacket(idx)))
                        .bounds(centerX - 160, startY + 18 + i * 24, 130, 20).build());
            }

            String[] stats = {"STR", "DEX", "CON", "SPI", "MND"};
            for (int i = 0; i < stats.length; i++) {
                final String stat = stats[i];
                this.addRenderableWidget(Button.builder(Component.literal("+1"), b ->
                        ModMessages.sendToServer(new UpgradeStatC2SPacket(stat)))
                        .bounds(centerX + 125, startY + 18 + i * 24, 40, 20).build());
            }
        } else {
            Transformation[] forms = Transformation.values();
            int cols = 2;
            for (int i = 0; i < forms.length; i++) {
                final int ord = i;
                int col = i % cols;
                int row = i / cols;
                if (startY + 10 + row * 21 > this.height - 24) break;
                Transformation f = forms[i];
                this.addRenderableWidget(Button.builder(Component.literal(f.getDisplayName() + " (x" + f.getMultiplier() + ")"), b ->
                        ModMessages.sendToServer(new TransformC2SPacket(ord)))
                        .bounds(centerX - 175 + col * 180, startY + 8 + row * 21, 172, 18).build());
            }
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        PlayerStats stats = ClientStatsData.getStats();
        int centerX = this.width / 2;
        int startY = 44;

        if (!showFormsTab) {
            guiGraphics.drawString(this.font, "Escolha sua Raça:", centerX - 160, startY + 4, 0xFFFF55);
            guiGraphics.drawString(this.font, "Atributos (TP: " + stats.getTp() + ")", centerX + 5, startY + 4, 0x55FFFF);

            guiGraphics.drawString(this.font, "Força (STR): " + stats.getStrength() + " (" + stats.getUpgradeCost(stats.getStrength()) + " TP)", centerX + 5, startY + 24, 0xFFFFFF);
            guiGraphics.drawString(this.font, "Agilidade (DEX): " + stats.getDexterity() + " (" + stats.getUpgradeCost(stats.getDexterity()) + " TP)", centerX + 5, startY + 48, 0xFFFFFF);
            guiGraphics.drawString(this.font, "Vida (CON): " + stats.getConstitution() + " (" + stats.getUpgradeCost(stats.getConstitution()) + " TP)", centerX + 5, startY + 72, 0xFFFFFF);
            guiGraphics.drawString(this.font, "Poder Ki (SPI): " + stats.getSpirit() + " (" + stats.getUpgradeCost(stats.getSpirit()) + " TP)", centerX + 5, startY + 96, 0xFFFFFF);
            guiGraphics.drawString(this.font, "Mente (MND): " + stats.getMind() + " (" + stats.getUpgradeCost(stats.getMind()) + " TP)", centerX + 5, startY + 120, 0xFFFFFF);
        }

        String footer = "Raça: " + stats.getRace().getDisplayName() + " | Forma: " + stats.getTransformation().getDisplayName() + " | PL: " + stats.getPowerLevel();
        guiGraphics.drawCenteredString(this.font, footer, centerX, this.height - 16, 0xFFD700);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
