package dev.customcrosshair;

import net.minecraft.client.gui.DrawContext;

public class EditorScreen extends BaseScreen {
    private static final int CELL = 5;
    private static final int GRID = Crosshair.N * CELL;

    private int left, top;

    public EditorScreen() {
        super("Edytor celownika (LPM rysuj, PPM usuwaj)");
    }

    @Override
    protected void init() {
        left = (width - (GRID + 10 + 130)) / 2;
        top = Math.max(16, (height - 180) / 2);
        Crosshair ch = config().current();
        int x = left + GRID + 10;

        button(x, top, 130, "Biblioteka", () -> client.setScreen(new LibraryScreen()));
        button(x, top + 21, 130, "Ustawienia", () -> client.setScreen(new SettingsScreen()));
        button(x, top + 42, 130, "Lustro: " + onOff(config().mirror), () -> config().mirror = !config().mirror);
        button(x, top + 63, 130, "Wyczysc", ch::clear);
        button(x, top + 84, 130, "Kopiuj kod", () -> client.keyboard.setClipboard(ch.toCode()));
        button(x, top + 105, 130, "Wklej kod", () -> ch.fromCode(client.keyboard.getClipboard()));
        button(x, top + 126, 130, "Celownik: " + onOff(config().enabled),
                () -> config().enabled = !config().enabled);
        button(x, top + 147, 130, "Gotowe", this::close);

        for (int i = 0; i < Config.SLOTS; i++) {
            int slot = i;
            String label = i == config().selected ? "[" + (i + 1) + "]" : String.valueOf(i + 1);
            button(left + i * 31, top + GRID + 4, 29, label, () -> config().selected = slot);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, top - 12, 0xFFFFFFFF);

        Crosshair ch = config().current();
        for (int y = 0; y < Crosshair.N; y++) {
            for (int x = 0; x < Crosshair.N; x++) {
                int color = ch.get(x, y) ? (0xFF000000 | ch.argb())
                        : (x == Crosshair.C || y == Crosshair.C) ? 0xFF505050 : 0xFF303030;
                ctx.fill(left + x * CELL, top + y * CELL,
                        left + x * CELL + CELL - 1, top + y * CELL + CELL - 1, color);
            }
        }

        int px = left + GRID + 144;
        if (px + 48 <= width) preview(ctx, px, top, 48);
    }

    private boolean paint(double mouseX, double mouseY, int button) {
        if (button != 0 && button != 1) return false;
        if (mouseX < left || mouseY < top || mouseX >= left + GRID || mouseY >= top + GRID) return false;
        int x = (int) (mouseX - left) / CELL, y = (int) (mouseY - top) / CELL;
        Crosshair ch = config().current();
        boolean on = button == 0;
        ch.set(x, y, on);
        if (config().mirror) {
            int mx = Crosshair.N - 1 - x, my = Crosshair.N - 1 - y;
            ch.set(mx, y, on);
            ch.set(x, my, on);
            ch.set(mx, my, on);
        }
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return paint(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        return paint(mouseX, mouseY, button) || super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }
}
