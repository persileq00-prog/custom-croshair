package dev.customcrosshair;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.IntConsumer;

/** Wspolne elementy ekranow moda. */
public abstract class BaseScreen extends Screen {
    protected BaseScreen(String title) {
        super(Text.literal(title));
    }

    protected Config config() {
        return CrosshairMod.config;
    }

    /** Przycisk, po kliknieciu ktorego ekran sie odswieza. */
    protected void button(int x, int y, int w, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            action.run();
            if (client.currentScreen == this) clearAndInit();
        }).dimensions(x, y, w, 20).build());
    }

    protected void slider(int x, int y, int w, String label, int min, int max, int current, IntConsumer setter) {
        addDrawableChild(new IntSlider(x, y, w, label, min, max, current, setter));
    }

    protected static String onOff(boolean v) {
        return v ? "TAK" : "NIE";
    }

    protected void preview(DrawContext ctx, int x, int y, int box) {
        ctx.fill(x, y, x + box, y + box, 0xFF202020);
        double scale = client.getWindow().getScaleFactor();
        Crosshair ch = config().current();
        ctx.enableScissor(x, y, x + box, y + box);
        Renderer.draw(ctx, ch, (int) ((x + box / 2.0) * scale), (int) ((y + box / 2.0) * scale),
                Renderer.color(ch), 0);
        ctx.disableScissor();
    }

    @Override
    public void removed() {
        config().save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static class IntSlider extends SliderWidget {
        private final String label;
        private final int min, max;
        private final IntConsumer setter;

        IntSlider(int x, int y, int w, String label, int min, int max, int current, IntConsumer setter) {
            super(x, y, w, 20, Text.empty(), (double) (current - min) / (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.setter = setter;
            updateMessage();
        }

        private int intValue() {
            return min + (int) Math.round(value * (max - min));
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(label + ": " + intValue()));
        }

        @Override
        protected void applyValue() {
            setter.accept(intValue());
        }
    }
}
