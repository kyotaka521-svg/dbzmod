package com.dbzmod.client.gui;

import com.dbzmod.capability.PlayerStats;
import com.dbzmod.capability.Quest;
import com.dbzmod.capability.Race;
import com.dbzmod.capability.Transformation;
import com.dbzmod.client.ClientStatsData;
import com.dbzmod.client.FpsOptimizer;
import com.dbzmod.network.ModMessages;
import com.dbzmod.network.packet.ClaimQuestC2SPacket;
import com.dbzmod.network.packet.SelectAppearanceC2SPacket;
import com.dbzmod.network.packet.SelectRaceC2SPacket;
import com.dbzmod.network.packet.TransformC2SPacket;
import com.dbzmod.network.packet.UpgradeStatC2SPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class StatusMenuScreen extends Screen {
    private int currentTab = 0; // 0 = Status, 1 = Missões, 2 = Forms, 3 = Visual
    private int page = 0;

    public StatusMenuScreen() {
        super(Component.literal("Dragon Ball Z - Menu de Guerreiro"));
    }

    private void rebuild() {
        this.clearWidgets();
        this.init();
    }

    @Override
    protected void init() {
        super.init();
        int centerX = this.width / 2;
        int startY = 40;

        this.addRenderableWidget(Button.builder(Component.literal(currentTab == 0 ? "§e[Status]" : "Status"), b -> {
            currentTab = 0; page = 0; rebuild();
        }).bounds(centerX - 185, 10, 62, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal(currentTab == 1 ? "§e[Missões]" : "Missões"), b -> {
            currentTab = 1; page = 0; rebuild();
        }).bounds(centerX - 120, 10, 66, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal(currentTab == 2 ? "§e[Forms]" : "Forms"), b -> {
            currentTab = 2; page = 0; rebuild();
        }).bounds(centerX - 51, 10, 60, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal(currentTab == 3 ? "§e[Visual]" : "Visual"), b -> {
            currentTab = 3; page = 0; rebuild();
        }).bounds(centerX + 12, 10, 60, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal(FpsOptimizer.turboMode ? "§aFPS:ON" : "§7FPS:OFF"), b -> {
            FpsOptimizer.turboMode = !FpsOptimizer.turboMode;
            if (FpsOptimizer.turboMode) FpsOptimizer.apply120FpsSettings();
            rebuild();
        }).bounds(centerX + 75, 10, 54, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§cFechar"), b -> this.onClose())
                .bounds(centerX + 132, 10, 52, 20).build());

        PlayerStats stats = ClientStatsData.getStats();

        if (currentTab == 0) {
            Race[] races = Race.values();
            for (int i = 0; i < races.length; i++) {
                final int idx = i;
                this.addRenderableWidget(Button.builder(Component.literal(races[i].getDisplayName()), b ->
                        ModMessages.sendToServer(new SelectRaceC2SPacket(idx)))
                        .bounds(centerX - 170, startY + 18 + i * 24, 130, 20).build());
            }

            String[] statKeys = {"STR", "DEX", "CON", "SPI", "MND"};
            for (int i = 0; i < statKeys.length; i++) {
                final String stat = statKeys[i];
                this.addRenderableWidget(Button.builder(Component.literal("+1"), b ->
                        ModMessages.sendToServer(new UpgradeStatC2SPacket(stat)))
                        .bounds(centerX + 130, startY + 18 + i * 24, 40, 20).build());
            }
        } else if (currentTab == 1) {
            Quest[] quests = Quest.values();
            int perPage = 4;
            int maxPage = Math.max(0, (quests.length - 1) / perPage);
            page = Math.min(page, maxPage);

            int start = page * perPage;
            int end = Math.min(quests.length, start + perPage);
            for (int i = start; i < end; i++) {
                final int qOrd = i;
                Quest q = quests[i];
                int row = i - start;
                int rowY = startY + 8 + row * 36;

                boolean claimed = stats.isQuestClaimed(q.getId());
                boolean ready = stats.isQuestReady(q);
                String btnLabel = claimed ? "§7Concluída" : (ready ? "§aResgatar +" + q.getRewardTp() + " TP" : "§8Em andamento");

                Button claimBtn = Button.builder(Component.literal(btnLabel), b ->
                        ModMessages.sendToServer(new ClaimQuestC2SPacket(qOrd)))
                        .bounds(centerX + 60, rowY + 4, 115, 20).build();
                claimBtn.active = ready;
                this.addRenderableWidget(claimBtn);
            }
            addPaginationButtons(centerX, maxPage);
        } else if (currentTab == 2) {
            Transformation[] forms = Transformation.values();
            int perPage = 5;
            int maxPage = Math.max(0, (forms.length - 1) / perPage);
            page = Math.min(page, maxPage);

            int start = page * perPage;
            int end = Math.min(forms.length, start + perPage);
            for (int i = start; i < end; i++) {
                final int fOrd = i;
                Transformation f = forms[i];
                int row = i - start;
                int rowY = startY + 8 + row * 30;

                boolean unlocked = f.isUnlocked(stats);
                boolean activeForm = stats.getTransformation() == f;
                String label = activeForm ? "§aAtiva" : (unlocked ? "§eTransformar" : "§cBloqueada");

                Button formBtn = Button.builder(Component.literal(label), b ->
                        ModMessages.sendToServer(new TransformC2SPacket(fOrd)))
                        .bounds(centerX + 75, rowY, 98, 20).build();
                formBtn.active = unlocked && !activeForm;
                this.addRenderableWidget(formBtn);
            }
            addPaginationButtons(centerX, maxPage);
        } else if (currentTab == 3) {
            this.addRenderableWidget(Button.builder(Component.literal("Trocar Cabelo"), b ->
                    ModMessages.sendToServer(new SelectAppearanceC2SPacket(0)))
                    .bounds(centerX + 40, startY + 20, 130, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("Trocar Cor Cabelo"), b ->
                    ModMessages.sendToServer(new SelectAppearanceC2SPacket(1)))
                    .bounds(centerX + 40, startY + 48, 130, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("Trocar Roupa"), b ->
                    ModMessages.sendToServer(new SelectAppearanceC2SPacket(2)))
                    .bounds(centerX + 40, startY + 76, 130, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("Trocar Cor Roupa"), b ->
                    ModMessages.sendToServer(new SelectAppearanceC2SPacket(3)))
                    .bounds(centerX + 40, startY + 104, 130, 20).build());
        }
    }

    private void addPaginationButtons(int centerX, int maxPage) {
        if (maxPage <= 0) return;
        Button prev = Button.builder(Component.literal("< Anterior"), b -> {
            if (page > 0) { page--; rebuild(); }
        }).bounds(centerX - 170, this.height - 40, 80, 18).build();
        prev.active = page > 0;
        this.addRenderableWidget(prev);

        Button next = Button.builder(Component.literal("Próxima >"), b -> {
            if (page < maxPage) { page++; rebuild(); }
        }).bounds(centerX + 90, this.height - 40, 80, 18).build();
        next.active = page < maxPage;
        this.addRenderableWidget(next);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        PlayerStats stats = ClientStatsData.getStats();
        int centerX = this.width / 2;
        int startY = 40;

        if (currentTab == 0) {
            guiGraphics.drawString(this.font, "Escolha sua Raça:", centerX - 170, startY + 4, 0xFFFF55);
            guiGraphics.drawString(this.font, "Atributos (TP: " + stats.getTp() + ")", centerX - 10, startY + 4, 0x55FFFF);
            guiGraphics.drawString(this.font, "Força (STR): " + stats.getStrength() + " (" + stats.getUpgradeCost(stats.getStrength()) + " TP)", centerX - 10, startY + 24, 0xFFFFFF);
            guiGraphics.drawString(this.font, "Agilidade (DEX): " + stats.getDexterity() + " (" + stats.getUpgradeCost(stats.getDexterity()) + " TP)", centerX - 10, startY + 48, 0xFFFFFF);
            guiGraphics.drawString(this.font, "Vida (CON): " + stats.getConstitution() + " (" + stats.getUpgradeCost(stats.getConstitution()) + " TP)", centerX - 10, startY + 72, 0xFFFFFF);
            guiGraphics.drawString(this.font, "Poder Ki (SPI): " + stats.getSpirit() + " (" + stats.getUpgradeCost(stats.getSpirit()) + " TP)", centerX - 10, startY + 96, 0xFFFFFF);
            guiGraphics.drawString(this.font, "Mente (MND): " + stats.getMind() + " (" + stats.getUpgradeCost(stats.getMind()) + " TP)", centerX - 10, startY + 120, 0xFFFFFF);
            String flightTxt = stats.isFlightUnlocked() ? "§aVoo [F]: Desbloqueado!" : "§cVoo [F]: Requer PL Base " + PlayerStats.FLIGHT_REQUIRED_PL;
            guiGraphics.drawString(this.font, flightTxt, centerX - 10, startY + 144, 0xFFFFFF);
        } else if (currentTab == 1) {
            Quest[] quests = Quest.values();
            int perPage = 4;
            int start = page * perPage;
            int end = Math.min(quests.length, start + perPage);
            for (int i = start; i < end; i++) {
                Quest q = quests[i];
                int row = i - start;
                int rowY = startY + 8 + row * 36;
                int prog = stats.getQuestProgress(q);
                guiGraphics.fill(centerX - 175, rowY - 2, centerX + 178, rowY + 30, 0x77000000);
                guiGraphics.drawString(this.font, q.getTitle() + " (" + prog + "/" + q.getTargetCount() + ")", centerX - 170, rowY + 1, 0xFFDD55);
                guiGraphics.drawString(this.font, q.getDescription(), centerX - 170, rowY + 11, 0xDDDDDD);
                guiGraphics.drawString(this.font, q.getUnlockHint(), centerX - 170, rowY + 20, 0x55FFAA);
            }
        } else if (currentTab == 2) {
            Transformation[] forms = Transformation.values();
            int perPage = 5;
            int start = page * perPage;
            int end = Math.min(forms.length, start + perPage);
            for (int i = start; i < end; i++) {
                Transformation f = forms[i];
                int row = i - start;
                int rowY = startY + 8 + row * 30;
                boolean unlocked = f.isUnlocked(stats);
                guiGraphics.fill(centerX - 175, rowY - 2, centerX + 176, rowY + 24, 0x77000000);
                guiGraphics.drawString(this.font, f.getDisplayName() + " (x" + f.getMultiplier() + ")", centerX - 170, rowY + 1, 0xFF000000 | f.getAuraColor());
                guiGraphics.drawString(this.font, f.getRequirementText(), centerX - 170, rowY + 12, unlocked ? 0x88FF88 : 0xFF8888);
            }
        } else if (currentTab == 3) {
            guiGraphics.drawString(this.font, "Personalização (" + stats.getRace().getDisplayName() + "):", centerX - 170, startY + 4, 0xFFFF55);
            guiGraphics.drawString(this.font, "Cabelo: " + stats.getHairStyle().getDisplayName(), centerX - 170, startY + 26, 0xFFFFFF);
            guiGraphics.drawString(this.font, "Cor do Cabelo: " + stats.getHairColor().getDisplayName(), centerX - 170, startY + 54, 0xFF000000 | stats.getHairColor().getRgb());
            guiGraphics.drawString(this.font, "Roupa: " + stats.getOutfitStyle().getDisplayName(), centerX - 170, startY + 82, 0xFFFFFF);
            guiGraphics.drawString(this.font, "Cor da Roupa: " + stats.getOutfitColor().getDisplayName(), centerX - 170, startY + 110, 0xFF000000 | stats.getOutfitColor().getRgb());
            guiGraphics.drawString(this.font, "§7* Ao transformar, o cabelo 3D muda para a cor da forma!", centerX - 170, startY + 140, 0xAAAAAA);
        }

        String footer = "Raça: " + stats.getRace().getDisplayName() + " | PL Base: " + stats.getBasePowerLevel() + " | PL Total: " + stats.getPowerLevel() + " | TP: " + stats.getTp();
        guiGraphics.drawCenteredString(this.font, footer, centerX, this.height - 16, 0xFFD700);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
