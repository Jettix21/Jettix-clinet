package dev.highlighter;

import java.util.function.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** One flat style for buttons, toggles and sliders. */
public class FlatWidget extends AbstractWidget {
    private Runnable click;
    private BooleanSupplier state, selected;
    private Supplier<Float> value;
    private Consumer<Float> setter;

    private FlatWidget(int x, int y, int w, String label) {
        super(x, y, w, 20, Component.literal(label));
    }

    public static FlatWidget button(int x, int y, int w, String label, Runnable click) {
        FlatWidget f = new FlatWidget(x, y, w, label);
        f.click = click;
        return f;
    }

    public static FlatWidget toggle(int x, int y, int w, String label, BooleanSupplier state, Runnable click) {
        FlatWidget f = button(x, y, w, label, click);
        f.state = state;
        return f;
    }

    public static FlatWidget toggleTab(int x, int y, int w, String label, BooleanSupplier on, Runnable click) {
        FlatWidget f = button(x, y, w, label, click);
        f.selected = on;
        return f;
    }

    public static FlatWidget slider(int x, int y, int w, String label, Supplier<Float> value, Consumer<Float> setter) {
        FlatWidget f = new FlatWidget(x, y, w, label);
        f.value = value;
        f.setter = setter;
        return f;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int x = getX(), y = getY(), accent = Config.INSTANCE.accent();
        g.fill(x, y, x + width, y + height, isHovered() ? 0x40FFFFFF : 0x22FFFFFF);
        if (value != null) {
            g.fill(x, y + height - 3, x + (int) (width * value.get()), y + height, accent);
        }
        g.fill(x, y, x + width, y + 1, 0x30FFFFFF);
        g.text(Minecraft.getInstance().font, getMessage(), x + 8, y + 6, 0xFFE8EAF2, false);
        if (selected != null && selected.getAsBoolean()) g.fill(x, y, x + 2, y + height, accent);
        if (state != null) {
            boolean on = state.getAsBoolean();
            int sx = x + width - 30;
            g.fill(sx, y + 5, sx + 22, y + 15, on ? accent : 0xFF4A4E5E);
            int knob = on ? sx + 13 : sx + 1;
            g.fill(knob, y + 6, knob + 8, y + 14, 0xFFFFFFFF);
        }
    }

    private void slide(double mouseX) {
        setter.accept(Mth.clamp((float) ((mouseX - getX()) / width), 0f, 1f));
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (setter != null) slide(event.x());
        else click.run();
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        if (setter != null) slide(event.x());
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        defaultButtonNarrationText(out);
    }
}
