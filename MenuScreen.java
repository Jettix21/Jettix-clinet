package dev.highlighter;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public class MenuScreen extends PanelScreen {
    private static final String[] TABS = {"Mods", "Skins", "Capes", "HUD", "Keys", "Board", "Text", "Social", "Style"};
    private static final String LINK = "https://www.youtube.com/results?search_query=Jettix";
    private static int tab = 0;

    public MenuScreen() { super("v3.0"); }

    @Override
    protected void init() {
        super.init();
        Config c = Config.INSTANCE;
        for (int i = 0; i < TABS.length; i++) {
            int n = i;
            addRenderableWidget(FlatWidget.toggleTab(left + 8, top + 37 + i * 21, 74, TABS[i],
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
                EditBox name = new EditBox(font, x, y + 0, w, 20, Component.literal("Minecraft username"));
                name.setMaxLength(80);
                name.setHint(Component.literal("Minecraft username"));
                name.setValue(c.skinName);
                name.setResponder(t -> c.skinName = t);
                addRenderableWidget(name);
                addRenderableWidget(FlatWidget.button(x, y + 27, w, "Steal skin", () -> Extras.loadSkin(c.skinName)));
                addRenderableWidget(FlatWidget.button(x, y + 54, w, "Back to my skin", () -> { Extras.skin = null; Extras.skinStatus = ""; }));
            }
            case 2 -> {
                String[] ids = {"none", "ice", "violet", "night"};
                String[] names = {"No cape", "Ice cape", "Violet cape", "Night cape"};
                for (int i = 0; i < ids.length; i++) {
                    String id = ids[i];
                    addRenderableWidget(FlatWidget.toggle(x, y + i * 27, w, names[i],
                            () -> c.cape.equals(id), () -> c.cape = id));
                }
            }
            case 3 -> {
                addRenderableWidget(FlatWidget.toggle(x, y + 0, w, "FPS", () -> c.fps, () -> c.fps = !c.fps));
                addRenderableWidget(FlatWidget.toggle(x, y + 27, w, "Armor status", () -> c.armor, () -> c.armor = !c.armor));
                addRenderableWidget(FlatWidget.toggle(x, y + 54, w, "Food saturation", () -> c.food, () -> c.food = !c.food));
                addRenderableWidget(FlatWidget.toggle(x, y + 81, w, "360 look (hold Left Alt)", () -> c.freelook, () -> c.freelook = !c.freelook));
            }
            case 4 -> {
                addRenderableWidget(FlatWidget.toggle(x, y + 0, w, "Keyboard overlay", () -> c.keys, () -> c.keys = !c.keys));
            }
            case 5 -> {
                addRenderableWidget(FlatWidget.toggle(x, y + 0, w, "Hide scoreboard", () -> c.hideBoard, () -> c.hideBoard = !c.hideBoard));
                addRenderableWidget(FlatWidget.slider(x, y + 27, w, "Size", () -> c.boardScale, v -> c.boardScale = v));
                addRenderableWidget(FlatWidget.slider(x, y + 54, w, "Up / down", () -> c.boardY, v -> c.boardY = v));
            }
            case 6 -> {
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
            case 7 -> {
                EditBox handle = new EditBox(font, x, y + 0, w, 20, Component.literal("@yourchannel"));
                handle.setMaxLength(80);
                handle.setHint(Component.literal("@yourchannel"));
                handle.setValue(c.channel);
                handle.setResponder(t -> c.channel = t);
                addRenderableWidget(handle);
                EditBox music = new EditBox(font, x, y + 54, w, 20, Component.literal("Spotify link"));
                music.setMaxLength(200);
                music.setHint(Component.literal("Paste Spotify playlist link"));
                music.setValue(c.spotify);
                music.setResponder(t -> c.spotify = t);
                addRenderableWidget(music);
                addRenderableWidget(FlatWidget.button(x, y + 81, w, "Open my Spotify", () -> Extras.openSpotify(c.spotify.trim())));
                addRenderableWidget(FlatWidget.toggle(x, y + 27, w, "LIVE badge", () -> c.live, () -> c.live = !c.live));
            }
            case 8 -> {
                String[] names = {"Ice", "Violet", "Rose", "Mint"};
                for (int i = 0; i < names.length; i++) {
                    int n = i;
                    addRenderableWidget(FlatWidget.toggle(x, y + i * 27, w, names[i],
                            () -> c.theme == n, () -> c.theme = n));
                }
                addRenderableWidget(FlatWidget.slider(x, y + 108, w, "Glass thickness", () -> c.glass, v -> c.glass = v));
                addRenderableWidget(FlatWidget.button(x, y + 135, w, "Subscribe to Jettix (copy link)",
                        () -> minecraft.keyboardHandler.setClipboard(LINK)));
            }
            default -> {}
        }
    }

    @Override
    public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        if (tab == 1) g.text(font, Extras.skinStatus, left + 92, top + 124, 0xFFAAB0C8, false);
    }
}
