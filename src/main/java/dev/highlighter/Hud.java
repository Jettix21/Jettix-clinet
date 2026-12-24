package dev.highlighter;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class Hud {
    public static void register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("highlighter", "hud"), (g, delta) -> {
            Config c = Config.INSTANCE;
            var font = Minecraft.getInstance().font;
            if (c.showText) {
                int x = (int) (c.textX * Math.max(0, g.guiWidth() - font.width(c.text)));
                int y = (int) (c.textY * (g.guiHeight() - 10));
                g.text(font, c.text, x, y, c.accent(), true);
            }
            if (c.live) {
                int x = g.guiWidth() - 44;
                g.fill(x, 6, x + 38, 20, 0xB0101018);
                g.fill(x + 5, 11, x + 9, 15, 0xFFFF4455);
                g.text(font, "LIVE", x + 13, 9, 0xFFFFFFFF, false);
            }
        });
    }
}
