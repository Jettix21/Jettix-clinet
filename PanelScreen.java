package dev.highlighter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public abstract class PanelScreen extends Screen {
    protected static final int W = 220, H = 180;
    protected int left, top;

    protected PanelScreen(String title) { super(Component.literal(title)); }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(left, top, left + W, top + H, 0xF0161821);
        g.fill(left, top, left + W, top + 2, 0xFF000000 | Config.INSTANCE.color());
        g.text(font, title, left + 12, top + 12, 0xFFFFFFFF, false);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (UtilityMod.menuKey.matches(event)) { onClose(); return true; }
        return super.keyPressed(event);
    }

    @Override
    public void removed() { Config.INSTANCE.save(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
