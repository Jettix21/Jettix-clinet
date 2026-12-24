package dev.highlighter;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public class MenuScreen extends PanelScreen {
    private static final String[] TABS = {"Mods", "Cape", "Stream", "Text", "GUI Style", "Subscribe"};
    private static final String LINK = "https://www.youtube.com/results?search_query=Jettix";
    private static int tab = 0;

    public MenuScreen() { super("v2.0"); }

    @Override
    protected void init() {
        super.init();
        Config c = Config.INSTANCE;
        for (int i = 0; i < TABS.length; i++) {
            int n = i;
            addRenderableWidget(FlatWidget.toggleTab(left + 8, top + 39 + i * 27, 74, TABS[i],
                    () -> tab == n, () -> { tab = n; rebuildWidgets(); }));
        }
        int x = left + 92, y = top + 39, w = W - 102;
        switch (tab) {
            case 0 -> {
                addRenderableWidget(FlatWidget.toggle(x, y, w, "Highlighter",
                        () -> c.enabled, () -> c.enabled = !c.enabled));
                addRenderableWidget(FlatWidget.button(x, y + 27, w, "Highlighter color...",
                        () -> minecraft.gui.setScreen(new ColorScreen())));
            }
            case 1 -> {
                String[] ids = {"none", "ice", "violet", "night"};
                String[] names = {"No cape", "Ice cape", "Violet cape", "Night cape"};
                for (int i = 0; i < ids.length; i++) {
                    String id = ids[i];
                    addRenderableWidget(FlatWidget.toggle(x, y + i * 27, w, names[i],
                            () -> c.cape.equals(id), () -> c.cape = id));
                }
            }
            case 2 -> addRenderableWidget(FlatWidget.toggle(x, y, w, "Show LIVE badge",
                    () -> c.live, () -> c.live = !c.live));
            case 3 -> {
                EditBox box = new EditBox(font, x, y, w, 20, Component.literal("Screen text"));
                box.setMaxLength(80);
                box.setValue(c.text);
                box.setResponder(s -> c.text = s);
                addRenderableWidget(box);
                addRenderableWidget(FlatWidget.toggle(x, y + 27, w, "Show text",
                        () -> c.showText, () -> c.showText = !c.showText));
                addRenderableWidget(FlatWidget.slider(x, y + 54, w, "Left / right", () -> c.textX, v -> c.textX = v));
                addRenderableWidget(FlatWidget.slider(x, y + 81, w, "Up / down", () -> c.textY, v -> c.textY = v));
            }
            case 4 -> {
                String[] names = {"Ice", "Violet", "Rose", "Mint"};
                for (int i = 0; i < names.length; i++) {
                    int n = i;
                    addRenderableWidget(FlatWidget.toggle(x, y + i * 27, w, names[i],
                            () -> c.theme == n, () -> c.theme = n));
                }
                addRenderableWidget(FlatWidget.slider(x, y + 108, w, "Glass thickness", () -> c.glass, v -> c.glass = v));
            }
            default -> addRenderableWidget(FlatWidget.button(x, y, w, "Subscribe to Jettix (copy link)",
                    () -> minecraft.keyboardHandler.setClipboard(LINK)));
        }
    }
}
