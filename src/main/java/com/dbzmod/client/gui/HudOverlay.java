package com.dbzmod.client.gui;

import com.dbzmod.capability.PlayerStats;
import com.dbzmod.capability.Transformation;
import com.dbzmod.client.ClientStatsData;
import com.dbzmod.client.FpsOptimizer;
import com.dbzmod.entity.DBZNpcEntity;
import com.dbzmod.item.ModItems;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.ArrayList;
import java.util.List;

public class HudOverlay {
    private static final int MAP_RADIUS = 22;
    private static final int GRID_SIZE = MAP_RADIUS * 2 + 1; // 45
    private static DynamicTexture minimapTexture = null;
    private static ResourceLocation minimapLocation = null;
    private static int lastUpdateTick = -100;
    private static int lastMapX = Integer.MIN_VALUE;
    private static int lastMapZ = Integer.MIN_VALUE;
    private static int lastRadarTick = -100;
    private static final List<int[]> radarDots = new ArrayList<>();

    private static void ensureTexture() {
        if (minimapTexture == null) {
            minimapTexture = new DynamicTexture(GRID_SIZE, GRID_SIZE, true);
            minimapLocation = Minecraft.getInstance().getTextureManager().register("dbz_minimap", minimapTexture);
        }
    }

    public static final IGuiOverlay HUD_OVERLAY = (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;

        Player player = mc.player;
        PlayerStats stats = ClientStatsData.getStats();
        Transformation form = stats.getTransformation();

        // 1. Efeito visual na tela (1ª e 3ª pessoa) ao carregar Ki ou transformar
        if (stats.isChargingKi() || stats.getTransformAnimTicks() > 0) {
            int color = form.getAuraColor();
            float pulse = (float) (0.5 + 0.5 * Math.sin((player.tickCount + partialTick) * 0.45));
            int alpha = stats.getTransformAnimTicks() > 0 ? (int) (75 * pulse) : (int) (45 * pulse);
            int argb = (alpha << 24) | (color & 0xFFFFFF);
            int border = 6;
            guiGraphics.fill(0, 0, screenWidth, border, argb);
            guiGraphics.fill(0, screenHeight - border, screenWidth, screenHeight, argb);
            guiGraphics.fill(0, 0, border, screenHeight, argb);
            guiGraphics.fill(screenWidth - border, 0, screenWidth, screenHeight, argb);
        }

        // 2. Painel de Status (canto superior esquerdo)
        int x = 10;
        int y = 10;
        int barW = 135;
        int barH = 11;

        float maxKi = Math.max(1.0f, stats.getMaxKi());
        float pct = Math.min(1.0f, stats.getCurrentKi() / maxKi);

        guiGraphics.fill(x - 2, y - 2, x + barW + 2, y + barH + 2, 0xAA000000);
        int barColor = 0xFF000000 | (form == Transformation.BASE ? 0x22BBFF : form.getAuraColor());
        guiGraphics.fill(x, y, x + (int) (barW * pct), y + barH, barColor);
        guiGraphics.drawString(mc.font, "KI: " + (int) stats.getCurrentKi() + " / " + (int) maxKi, x + 4, y + 2, 0xFFFFFF);

        guiGraphics.drawString(mc.font, "Raça: " + stats.getRace().getDisplayName(), x, y + 16, 0xEEEEEE);
        guiGraphics.drawString(mc.font, "Forma: " + form.getDisplayName() + " (x" + form.getMultiplier() + ")", x, y + 27, 0xFF000000 | form.getAuraColor());
        guiGraphics.drawString(mc.font, "Poder: " + stats.getSelectedPower().getDisplayName() + " [R/X]", x, y + 38, 0x55FFFF);
        guiGraphics.drawString(mc.font, "TP: " + stats.getTp() + " | PL: " + stats.getPowerLevel() + " [V]", x, y + 49, 0xFFD700);

        // 3. Minimapa ultra-leve no canto superior direito (1 única chamada GPU via DynamicTexture)
        renderMinimap(guiGraphics, mc, player, screenWidth);
    };

    private static void renderMinimap(GuiGraphics guiGraphics, Minecraft mc, Player player, int screenWidth) {
        Level level = mc.level;
        if (level == null) return;
        ensureTexture();

        int cellPx = 2;
        int mapSize = GRID_SIZE * cellPx; // 90x90
        int mapX = screenWidth - mapSize - 10;
        int mapY = 10;

        BlockPos pPos = player.blockPosition();
        int interval = FpsOptimizer.turboMode ? 20 : 8;
        boolean moved = Math.abs(pPos.getX() - lastMapX) >= 2 || Math.abs(pPos.getZ() - lastMapZ) >= 2;

        if (Math.abs(player.tickCount - lastUpdateTick) >= interval && (moved || lastMapX == Integer.MIN_VALUE)) {
            lastUpdateTick = player.tickCount;
            lastMapX = pPos.getX();
            lastMapZ = pPos.getZ();

            NativeImage img = minimapTexture.getPixels();
            if (img != null) {
                for (int dz = -MAP_RADIUS; dz <= MAP_RADIUS; dz++) {
                    for (int dx = -MAP_RADIUS; dx <= MAP_RADIUS; dx++) {
                        int wx = pPos.getX() + dx;
                        int wz = pPos.getZ() + dz;
                        int topY = level.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz) - 1;
                        BlockPos samplePos = new BlockPos(wx, topY, wz);
                        BlockState state = level.getBlockState(samplePos);
                        int col = state.getMapColor(level, samplePos).col;
                        if (col == 0) col = 0x1E2630;
                        int abgr = shadeColorToABGR(col, topY - pPos.getY());
                        img.setPixelRGBA(dx + MAP_RADIUS, dz + MAP_RADIUS, abgr);
                    }
                }
                minimapTexture.upload();
            }
        }

        // Borda estilizada DBZ
        guiGraphics.fill(mapX - 3, mapY - 3, mapX + mapSize + 3, mapY + mapSize + 3, 0xCC111118);
        guiGraphics.fill(mapX - 2, mapY - 2, mapX + mapSize + 2, mapY + mapSize + 2, 0xCCFFAA00);
        guiGraphics.fill(mapX - 1, mapY - 1, mapX + mapSize + 1, mapY + mapSize + 1, 0xFF101018);

        // Desenha todo o mapa em 1 única chamada de GPU!
        guiGraphics.blit(minimapLocation, mapX, mapY, mapSize, mapSize, 0, 0, GRID_SIZE, GRID_SIZE, GRID_SIZE, GRID_SIZE);

        // Atualiza marcadores de NPCs e Esferas do Dragão apenas a cada 10 ticks (zero lag!)
        if (Math.abs(player.tickCount - lastRadarTick) >= 10) {
            lastRadarTick = player.tickCount;
            radarDots.clear();
            AABB box = player.getBoundingBox().inflate(MAP_RADIUS);
            for (DBZNpcEntity npc : level.getEntitiesOfClass(DBZNpcEntity.class, box)) {
                int dx = (int) Math.round(npc.getX() - pPos.getX());
                int dz = (int) Math.round(npc.getZ() - pPos.getZ());
                if (Math.abs(dx) <= MAP_RADIUS && Math.abs(dz) <= MAP_RADIUS) {
                    radarDots.add(new int[]{dx, dz, npc.isHostile() ? 0xFFFF3333 : 0xFF44FF55});
                }
            }
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box)) {
                if (item.getItem().is(ModItems.DRAGON_BALL.get())) {
                    int dx = (int) Math.round(item.getX() - pPos.getX());
                    int dz = (int) Math.round(item.getZ() - pPos.getZ());
                    if (Math.abs(dx) <= MAP_RADIUS && Math.abs(dz) <= MAP_RADIUS) {
                        radarDots.add(new int[]{dx, dz, 0xFFFFAA00});
                    }
                }
            }
        }
        for (int[] dot : radarDots) {
            int mx = mapX + (dot[0] + MAP_RADIUS) * cellPx;
            int my = mapY + (dot[1] + MAP_RADIUS) * cellPx;
            guiGraphics.fill(mx - 1, my - 1, mx + 2, my + 2, dot[2]);
        }

        // Jogador no centro
        int cx = mapX + MAP_RADIUS * cellPx;
        int cy = mapY + MAP_RADIUS * cellPx;
        guiGraphics.fill(cx - 2, cy - 2, cx + 3, cy + 3, 0xFFFFFFFF);
        guiGraphics.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFF2222);

        String coords = pPos.getX() + ", " + pPos.getY() + ", " + pPos.getZ();
        int coordW = mc.font.width(coords);
        guiGraphics.drawString(mc.font, coords, mapX + (mapSize - coordW) / 2, mapY + mapSize + 6, 0xFFFFFF);

        Holder<Biome> biomeHolder = level.getBiome(pPos);
        String biomeName = biomeHolder.unwrapKey().map(ResourceKey::location).map(loc -> loc.getPath().replace("_", " ")).orElse("desconhecido");
        int bW = mc.font.width(biomeName);
        guiGraphics.drawString(mc.font, biomeName, mapX + (mapSize - bW) / 2, mapY + mapSize + 16, 0xFFDD55);
    }

    private static int shadeColorToABGR(int rgb, int dy) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        float factor = 1.0f + Math.max(-0.35f, Math.min(0.35f, dy * 0.025f));
        r = Math.max(0, Math.min(255, (int) (r * factor)));
        g = Math.max(0, Math.min(255, (int) (g * factor)));
        b = Math.max(0, Math.min(255, (int) (b * factor)));
        return (0xFF << 24) | (b << 16) | (g << 8) | r;
    }
}
