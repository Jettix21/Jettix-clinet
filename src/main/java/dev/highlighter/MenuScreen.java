package dev.highlighter;

import net.minecraft.client.gui.GuiGraphics;

public class MenuScreen extends PanelScreen {
    public MenuScreen() { super("Utilities"); }

    @Override
    protected void init() {
        super.init();
        Config c = Config.INSTANCE;
        addRenderableWidget(FlatWidget.toggle(left + 12, top + 32, 140, "Highlighter",
                () -> c.enabled, () -> c.enabled = !c.enabled));
        addRenderableWidget(FlatWidget.button(left + 156, top + 32, 52, "Color",
                () -> minecraft.setScreen(new ColorScreen())));
        // Add future modules here, one row (24 px) each.
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        if (minecraft.level != null) {
            int others = Math.max(0, minecraft.level.players().size() - 1);
            g.drawString(font, "Player entities loaded: " + others, left + 12, top + H - 18, 0xFF9AA0B4, false);
        }
    }
}
