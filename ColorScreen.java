package dev.highlighter;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class ColorScreen extends PanelScreen {
    public ColorScreen() { super("Highlighter color"); }

    @Override
    protected void init() {
        super.init();
        Config c = Config.INSTANCE;
        int x = left + 12, w = W - 24;
        addRenderableWidget(FlatWidget.slider(x, top + 32, w, "Hue", () -> c.hue, v -> c.hue = v));
        addRenderableWidget(FlatWidget.slider(x, top + 56, w, "Saturation", () -> c.saturation, v -> c.saturation = v));
        addRenderableWidget(FlatWidget.slider(x, top + 80, w, "Brightness", () -> c.brightness, v -> c.brightness = v));
        addRenderableWidget(FlatWidget.toggle(x, top + 104, w, "Aurora shimmer",
                () -> c.aurora, () -> c.aurora = !c.aurora));
        addRenderableWidget(FlatWidget.button(x, top + 152, 95, "Reset", () -> {
            c.aurora = true; c.hue = 0.52f; c.saturation = 0.75f; c.brightness = 1f;
        }));
        addRenderableWidget(FlatWidget.button(x + 101, top + 152, 95, "Back",
                () -> minecraft.gui.setScreen(new MenuScreen())));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.fill(left + 12, top + 130, left + W - 12, top + 144, 0xFF000000 | Config.INSTANCE.color());
    }
}
