package dev.customcrosshair;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public class LibraryScreen extends BaseScreen {
    private static final int COLS = 7, W = 42, H = 36;

    private final List<Crosshair> thumbs = Library.ALL.stream().map(e -> {
        Crosshair c = new Crosshair();
        e.apply(c);
        return c;
    }).toList();
    private int left, top;

    public LibraryScreen() {
        super("Biblioteka celownikow");
    }

    @Override
    protected void init() {
        left = (width - COLS * W) / 2;
        top = 20;
        for (int i = 0; i < Library.ALL.size(); i++) {
            Library.Entry entry = Library.ALL.get(i);
            addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
                entry.apply(config().current());
                close();
            }).dimensions(left + (i % COLS) * W, top + (i / COLS) * H, W - 2, H - 2)
                    .tooltip(Tooltip.of(Text.literal(entry.name()))).build());
        }
        int rows = (Library.ALL.size() + COLS - 1) / COLS;
        button(width / 2 - 50, top + rows * H + 4, 100, "Wroc", this::close);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 8, 0xFFFFFFFF);
        for (int i = 0; i < thumbs.size(); i++) {
            Crosshair c = thumbs.get(i);
            int cx = left + (i % COLS) * W + (W - 2) / 2;
            int cy = top + (i / COLS) * H + (H - 2) / 2;
            ctx.getMatrices().push();
            ctx.getMatrices().translate(cx, cy, 0);
            if (c.rotation != 0) {
                ctx.getMatrices().multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z
                        .rotationDegrees(c.rotation));
            }
            for (int y = 0; y < Crosshair.N; y++) {
                for (int x = 0; x < Crosshair.N; x++) {
                    if (c.get(x, y)) {
                        int dx = x - Crosshair.C, dy = y - Crosshair.C;
                        ctx.fill(dx, dy, dx + 1, dy + 1, 0xFFFFFFFF);
                    }
                }
            }
            ctx.getMatrices().pop();
        }
    }

    @Override
    public void close() {
        client.setScreen(new EditorScreen());
    }
}
