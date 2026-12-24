package dev.highlighter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public abstract class PanelScreen extends Screen {
    protected static final int W = 300, H = 210;
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("highlighter", "textures/logo.png");
    protected int left, top;

    protected PanelScreen(String title) { super(Component.literal(title)); }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int alpha = (int) (110 + 130 * Config.INSTANCE.glass) << 24;
        g.fillGradient(left, top, left + W, top + H, alpha | 0x2A3148, alpha | 0x0D0F18);
        g.fillGradient(left, top, left + W, top + 30, 0x38FFFFFF, 0x08FFFFFF);
        g.outline(left, top, W, H, 0x55FFFFFF);
        g.fill(left, top + 30, left + W, top + 31, Config.INSTANCE.accent());
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, left + 8, top + 5, 0, 0, 20, 20, 20, 20);
        g.text(font, "JET CLIENT", left + 34, top + 11, 0xFFFFFFFF, true);
        g.text(font, title, left + W - 10 - font.width(title), top + 11, 0xFFAAB0C8, false);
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
