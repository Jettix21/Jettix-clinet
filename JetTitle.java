package dev.highlighter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

public class JetTitle extends PanelScreen {
    public JetTitle() { super("Welcome"); }

    @Override
    protected void init() {
        super.init();
        int x = left + 60;
        addRenderableWidget(FlatWidget.button(x, top + 70, 180, "Singleplayer", () -> minecraft.gui.setScreen(new SelectWorldScreen(this))));
        addRenderableWidget(FlatWidget.button(x, top + 96, 180, "Multiplayer", () -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this))));
        addRenderableWidget(FlatWidget.button(x, top + 122, 180, "Options / vanilla menu", () -> {
            Extras.vanillaMenu = true;
            minecraft.gui.setScreen(new TitleScreen());
        }));
        addRenderableWidget(FlatWidget.button(x, top + 148, 180, "Quit game", () -> minecraft.stop()));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        g.fillGradient(0, 0, width, height, 0xFF20202C, 0xFF000000);
        super.extractRenderState(g, mx, my, delta);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
