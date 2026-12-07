package com.dbzmod.client.gui;

import com.dbzmod.capability.PlayerStats;
import com.dbzmod.capability.Race;
import com.dbzmod.client.ClientStatsData;
import com.dbzmod.network.ModMessages;
import com.dbzmod.network.packet.SelectRaceC2SPacket;
import com.dbzmod.network.packet.UpgradeStatC2SPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class StatusMenuScreen extends Screen {

    public StatusMenuScreen() {
        super(Component.literal("Dragon Ball Z - Status e Raça"));
    }

    @Override
    protected void init() {
        super.init();
        int centerX = this.width / 2;
        int startY = this.height / 2 - 80;

        PlayerStats stats = ClientStatsData.get();

        // Seção de Escolha de Raça
        Race[] selectableRaces = {Race.SAIYAN, Race.HUMAN, Race.NAMEKIAN, Race.ARCOSIAN, Race.MAJIN};
        int raceBtnX = centerX - 180;
        for (int i = 0; i < selectableRaces.length; i++) {
            Race r = selectableRaces[i];
            this.addRenderableWidget(Button.builder(Component.literal(r.getDisplayName()), btn -> {
                ModMessages.sendToServer(new SelectRaceC2SPacket(r));
            }).bounds(raceBtnX, startY + 25 + (i * 24), 130, 20).build());
        }

        // Seção de Upar Atributos
        String[] statKeys = {"STR", "DEX", "CON", "SPI", "MND"};
        int statBtnX = centerX + 125;
        for (int i = 0; i < statKeys.length; i++) {
            String key = statKeys[i];
            this.addRenderableWidget(Button.builder(Component.literal("+1"), btn -> {
                ModMessages.sendToServer(new UpgradeStatC2SPacket(key));
            }).bounds(statBtnX, startY + 25 + (i * 24), 40, 20).build());
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        int centerX = this.width / 2;
        int startY = this.height / 2 - 80;

        PlayerStats stats = ClientStatsData.get();

        guiGraphics.drawCenteredString(this.font, "§6§lDRAGON BALL Z - MENU DE GUERREIRO", centerX, startY - 25, 0xFFFFFF);
        guiGraphics.drawString(this.font, "§eEscolha sua Raça:", centerX - 180, startY + 8, 0xFFFFFF, true);

        guiGraphics.drawString(this.font, "§bAtributos (TP: §a" + stats.getTp() + "§b)", centerX - 15, startY + 8, 0xFFFFFF, true);

        drawStatRow(guiGraphics, "Força (STR)", stats.getStr(), stats.getUpgradeCost(stats.getStr()), centerX - 15, startY + 30);
        drawStatRow(guiGraphics, "Agilidade (DEX)", stats.getDex(), stats.getUpgradeCost(stats.getDex()), centerX - 15, startY + 54);
        drawStatRow(guiGraphics, "Vida (CON)", stats.getCon(), stats.getUpgradeCost(stats.getCon()), centerX - 15, startY + 78);
        drawStatRow(guiGraphics, "Poder Ki (SPI)", stats.getSpi(), stats.getUpgradeCost(stats.getSpi()), centerX - 15, startY + 102);
        drawStatRow(guiGraphics, "Mente (MND)", stats.getMnd(), stats.getUpgradeCost(stats.getMnd()), centerX - 15, startY + 126);

        guiGraphics.drawCenteredString(this.font,
                "§7Raça Atual: §f" + stats.getRace().getDisplayName() + "  |  §7Poder de Luta: §6" + stats.getPowerLevel(),
                centerX, startY + 162, 0xFFFFFF);

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    private void drawStatRow(GuiGraphics gui, String label, int val, int cost, int x, int y) {
        gui.drawString(this.font, label + ": §f" + val + " §7(" + cost + " TP)", x, y, 0xDDDDDD, true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
