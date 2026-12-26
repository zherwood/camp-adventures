package com.xenos.toolbelt.client;

import com.xenos.toolbelt.atlas.AtlasCategory;
import com.xenos.toolbelt.net.AtlasPayload;
import com.xenos.toolbelt.net.ClientAtlas;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/**
 * The atlas: a small parchment map at the top of the screen. Deliberately abstract: no terrain, no mobs,
 * just the places you have found, as little ink symbols, with north at the top and an arrow for where
 * you are facing. It is drawn with plain rectangles, so it needs no texture files.
 */
public final class AtlasHud {
    private static final int SIZE = 80;
    private static final int TOP = 4;
    /** Blocks from the player to the edge of the map. */
    private static final double RANGE = 256.0;

    private static final int EDGE = 0xFF4B3319;
    private static final int RIM = 0xFF8B6B3D;
    private static final int PAPER = 0xFFD8C190;
    private static final int STAIN = 0x18805030;
    private static final int GRID = 0x30705028;
    private static final int INK = 0xFF2E2210;
    private static final int YOU = 0xFFB22222;

    /** 5x5 symbols, one per category. */
    private static final String[][] GLYPHS = {
            {"..#..", ".###.", "#####", "#####", "##.##"},   // village: a house
            {"#.#.#", "#####", ".###.", ".###.", ".###."},   // outpost: a tower
            {"#####", "#.#.#", "#####", "#.#.#", "#####"},   // mansion: a big house
            {".....", ".#.#.", "#.#.#", ".....", "#####"},   // sea: waves
            {"..#..", "..#..", ".###.", ".###.", "#####"},   // temple: a pyramid
            {"#.#.#", "#####", ".###.", ".###.", "#####"},   // fort: a castle
            {"..#..", ".###.", "#####", ".###.", "..#.."},   // deep: a diamond
            {"..#..", "..#..", "#####", "..#..", "..#.."},   // other: a cross
    };
    private static final int[] COLOURS = {
            0xFF2F5D1E, 0xFF8B2E2E, 0xFF7A1F5C, 0xFF1F4F8B, 0xFF8B6A1F, 0xFF3A3A3A, 0xFF1F6B6B, INK};

    private AtlasHud() {}

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || !ClientAtlas.enabled() || mc.getDebugOverlay().showDebugScreen()) return;
        // The marks belong to the dimension the server last said; hide until it catches up after a dimension change.
        if (ClientAtlas.dimension() == null || !ClientAtlas.dimension().equals(player.level().dimension().location())) return;

        int x = (g.guiWidth() - SIZE) / 2;
        int y = TOP;
        paper(g, x, y);

        int cx = x + SIZE / 2;
        int cy = y + SIZE / 2;
        double scale = (SIZE / 2.0 - 5) / RANGE;

        AtlasPayload.Mark nearest = null;
        double nearestDist = Double.MAX_VALUE;
        for (AtlasPayload.Mark m : ClientAtlas.marks()) {
            double dx = m.x() + 0.5 - player.getX();
            double dz = m.z() + 0.5 - player.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist < nearestDist) {
                nearestDist = dist;
                nearest = m;
            }
            int px = cx + (int) Math.round(dx * scale);
            int py = cy + (int) Math.round(dz * scale);
            if (Math.abs(px - cx) <= SIZE / 2 - 5 && Math.abs(py - cy) <= SIZE / 2 - 5) glyph(g, px, py, m.category());
        }

        // You, and the way you are facing (north is up, so east is right and south is down).
        double yaw = Math.toRadians(player.getYRot());
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        for (int i = 1; i <= 5; i++) {
            g.fill(cx + (int) Math.round(fx * i), cy + (int) Math.round(fz * i), cx + (int) Math.round(fx * i) + 1, cy + (int) Math.round(fz * i) + 1, YOU);
        }
        g.fill(cx - 1, cy - 1, cx + 1, cy + 1, YOU);

        g.drawString(mc.font, "N", cx - 2, y + 3, INK, false);

        if (nearest != null) {
            Component label = Component.translatable("atlas.xenostoolbelt.nearest",
                    Component.translatable(AtlasCategory.byIndex(nearest.category()).langKey()), (int) nearestDist);
            g.drawCenteredString(mc.font, label, cx, y + SIZE + 3, 0xFFFFFFFF);
        }
    }

    /** The parchment: dark edge with cut corners, a lighter rim, paper, faint stains and a quarter grid. */
    private static void paper(GuiGraphics g, int x, int y) {
        g.fill(x + 1, y, x + SIZE - 1, y + SIZE, EDGE);
        g.fill(x, y + 1, x + SIZE, y + SIZE - 1, EDGE);
        g.fill(x + 2, y + 1, x + SIZE - 2, y + SIZE - 1, RIM);
        g.fill(x + 1, y + 2, x + SIZE - 1, y + SIZE - 2, RIM);
        g.fill(x + 3, y + 3, x + SIZE - 3, y + SIZE - 3, PAPER);
        // A few fixed stains so it reads as old paper rather than a flat colour.
        g.fill(x + 8, y + 12, x + 26, y + 24, STAIN);
        g.fill(x + SIZE - 30, y + SIZE - 26, x + SIZE - 10, y + SIZE - 12, STAIN);
        g.fill(x + SIZE - 22, y + 10, x + SIZE - 12, y + 18, STAIN);
        for (int i = 1; i < 4; i++) {
            int o = i * SIZE / 4;
            g.fill(x + 3, y + o, x + SIZE - 3, y + o + 1, GRID);
            g.fill(x + o, y + 3, x + o + 1, y + SIZE - 3, GRID);
        }
    }

    private static void glyph(GuiGraphics g, int cx, int cy, int category) {
        String[] rows = GLYPHS[Math.max(0, Math.min(category, GLYPHS.length - 1))];
        int colour = COLOURS[Math.max(0, Math.min(category, COLOURS.length - 1))];
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                if (rows[r].charAt(c) == '#') g.fill(cx - 2 + c, cy - 2 + r, cx - 1 + c, cy - 1 + r, colour);
            }
        }
    }
}
