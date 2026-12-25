package dev.customcrosshair;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.RotationAxis;

public final class Renderer {
    private Renderer() {}

    /** Kolor z uwzglednieniem teczy. */
    public static int color(Crosshair ch) {
        if (!ch.rainbow) return ch.argb();
        float hue = (System.currentTimeMillis() * ch.rainbowSpeed % 20000L) / 20000f;
        return (ch.a << 24) | (java.awt.Color.HSBtoRGB(hue, 1f, 1f) & 0xFFFFFF);
    }

    /**
     * Rysuje celownik w fizycznych pikselach ekranu, niezaleznie od skali GUI.
     * cx, cy to srodek w fizycznych pikselach.
     */
    public static void draw(DrawContext ctx, Crosshair ch, int cx, int cy, int color, int spread) {
        float inv = (float) (1.0 / MinecraftClient.getInstance().getWindow().getScaleFactor());
        boolean[][] grid = ch.spread(spread);
        int n = grid.length;
        int s = ch.size;
        int start = -(n * s) / 2;
        // Wzor "Ramka" ma parzysta szerokosc, wiec przesuwamy go o pol pola.
        if (ch.shape == 10) start -= s / 2;

        ctx.getMatrices().push();
        ctx.getMatrices().scale(inv, inv, 1f);
        ctx.getMatrices().translate(cx + ch.offsetX, cy + ch.offsetY, 0);
        if (ch.rotation != 0) {
            ctx.getMatrices().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(ch.rotation));
        }
        if (ch.outline) {
            int edge = (ch.a << 24) | (ch.outlineR << 16) | (ch.outlineG << 8) | ch.outlineB;
            int w = ch.outlineWidth;
            for (int y = 0; y < n; y++) {
                for (int x = 0; x < n; x++) {
                    if (!grid[y][x]) continue;
                    int x0 = start + x * s, y0 = start + y * s, x1 = x0 + s, y1 = y0 + s;
                    boolean l = on(grid, x - 1, y), r = on(grid, x + 1, y);
                    boolean u = on(grid, x, y - 1), d = on(grid, x, y + 1);
                    if (!l) ctx.fill(x0 - w, y0, x0, y1, edge);
                    if (!r) ctx.fill(x1, y0, x1 + w, y1, edge);
                    if (!u) ctx.fill(x0, y0 - w, x1, y0, edge);
                    if (!d) ctx.fill(x0, y1, x1, y1 + w, edge);
                    if (!l && !u && !on(grid, x - 1, y - 1)) ctx.fill(x0 - w, y0 - w, x0, y0, edge);
                    if (!r && !u && !on(grid, x + 1, y - 1)) ctx.fill(x1, y0 - w, x1 + w, y0, edge);
                    if (!l && !d && !on(grid, x - 1, y + 1)) ctx.fill(x0 - w, y1, x0, y1 + w, edge);
                    if (!r && !d && !on(grid, x + 1, y + 1)) ctx.fill(x1, y1, x1 + w, y1 + w, edge);
                }
            }
        }
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                if (grid[y][x]) {
                    ctx.fill(start + x * s, start + y * s, start + (x + 1) * s, start + (y + 1) * s, color);
                }
            }
        }
        ctx.getMatrices().pop();
    }

    private static boolean on(boolean[][] grid, int x, int y) {
        return x >= 0 && y >= 0 && y < grid.length && x < grid.length && grid[y][x];
    }
}
