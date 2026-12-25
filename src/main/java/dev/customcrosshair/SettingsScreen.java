package dev.customcrosshair;

import net.minecraft.client.gui.DrawContext;

public class SettingsScreen extends BaseScreen {
    private static final String[] TABS = {"Ksztalt", "Kolor", "Obrys", "Efekty"};
    private static final int W = 200;

    private int tab = 0;
    private int left, top;

    public SettingsScreen() {
        super("Ustawienia celownika");
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = 40;
        for (int i = 0; i < TABS.length; i++) {
            int t = i;
            String label = i == tab ? "[" + TABS[i] + "]" : TABS[i];
            button(left + i * 50, 18, 49, label, () -> tab = t);
        }

        Crosshair c = config().current();
        switch (tab) {
            case 0 -> {
                button(left, row(0), W, "Ksztalt: " + Crosshair.SHAPES[c.shape], () -> {
                    c.shape = (c.shape + 1) % Crosshair.SHAPES.length;
                    c.generate();
                });
                shapeSlider(1, "Dlugosc", 1, 15, c.length, v -> c.length = v);
                shapeSlider(2, "Przerwa", 0, 12, c.gap, v -> c.gap = v);
                shapeSlider(3, "Grubosc", 1, 6, c.thickness, v -> c.thickness = v);
                shapeSlider(4, "Kropka", 0, 9, c.dot, v -> c.dot = v);
                shapeSlider(5, "Promien", 1, 15, c.radius, v -> c.radius = v);
                slider(left, row(6), W, "Obrot", 0, 90, c.rotation, v -> c.rotation = v);
            }
            case 1 -> {
                slider(left, row(0), W, "Czerwony", 0, 255, c.r, v -> c.r = v);
                slider(left, row(1), W, "Zielony", 0, 255, c.g, v -> c.g = v);
                slider(left, row(2), W, "Niebieski", 0, 255, c.b, v -> c.b = v);
                slider(left, row(3), W, "Krycie", 20, 255, c.a, v -> c.a = v);
                slider(left, row(4), W, "Rozmiar", 1, 8, c.size, v -> c.size = v);
                slider(left, row(5), W, "Przesuniecie X", -50, 50, c.offsetX, v -> c.offsetX = v);
                slider(left, row(6), W, "Przesuniecie Y", -50, 50, c.offsetY, v -> c.offsetY = v);
            }
            case 2 -> {
                button(left, row(0), W, "Obrys: " + onOff(c.outline), () -> c.outline = !c.outline);
                slider(left, row(1), W, "Grubosc obrysu", 1, 4, c.outlineWidth, v -> c.outlineWidth = v);
                slider(left, row(2), W, "Czerwony", 0, 255, c.outlineR, v -> c.outlineR = v);
                slider(left, row(3), W, "Zielony", 0, 255, c.outlineG, v -> c.outlineG = v);
                slider(left, row(4), W, "Niebieski", 0, 255, c.outlineB, v -> c.outlineB = v);
            }
            default -> {
                button(left, row(0), W, "Kolor na celu: " + onOff(c.targetColor),
                        () -> c.targetColor = !c.targetColor);
                slider(left, row(1), W, "Cel czerwony", 0, 255, c.targetR, v -> c.targetR = v);
                slider(left, row(2), W, "Cel zielony", 0, 255, c.targetG, v -> c.targetG = v);
                slider(left, row(3), W, "Cel niebieski", 0, 255, c.targetB, v -> c.targetB = v);
                button(left, row(4), 99, "Tecza: " + onOff(c.rainbow), () -> c.rainbow = !c.rainbow);
                slider(left + 101, row(4), 99, "Tempo", 1, 10, c.rainbowSpeed, v -> c.rainbowSpeed = v);
                button(left, row(5), 99, "Rozrzut: " + onOff(c.dynamic), () -> c.dynamic = !c.dynamic);
                slider(left + 101, row(5), 99, "Sila", 1, 8, c.dynamicStrength, v -> c.dynamicStrength = v);
            }
        }
        button(left, row(7) + 2, W, "Wroc", this::close);
    }

    private int row(int i) {
        return top + i * 21;
    }

    private void shapeSlider(int row, String label, int min, int max, int value,
                             java.util.function.IntConsumer setter) {
        slider(left, row(row), W, label, min, max, value, v -> {
            Crosshair c = config().current();
            setter.accept(v);
            c.generate();
        });
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 6, 0xFFFFFFFF);
        int px = left + W + 8;
        if (px + 56 <= width) preview(ctx, px, top, 56);
    }

    @Override
    public void close() {
        client.setScreen(new EditorScreen());
    }
}
