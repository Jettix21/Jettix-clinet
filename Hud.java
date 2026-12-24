package dev.highlighter;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

public class Hud {
    public static void register() {
        HudElementRegistry.replaceElement(VanillaHudElements.SCOREBOARD, original -> (g, delta) -> {
            Config c = Config.INSTANCE;
            if (c.hideBoard) return;
            float s = 0.5f + c.boardScale, w = g.guiWidth(), h = g.guiHeight() / 2f;
            g.pose().pushMatrix();
            g.pose().translate(w, h + (c.boardY - 0.5f) * h);
            g.pose().scale(s, s);
            g.pose().translate(-w, -h);
            original.extractRenderState(g, delta);
            g.pose().popMatrix();
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("highlighter", "hud"), (g, delta) -> {
            Config c = Config.INSTANCE;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            int y = 6;
            if (c.fps) y = line(g, "FPS " + mc.getFps(), y);
            if (c.food) y = line(g, String.format("Saturation %.1f", mc.player.getFoodData().getSaturationLevel()), y);
            Extras.updateSubs();
            if (!Extras.subs.isEmpty()) y = line(g, Extras.subs, y);
            if (c.armor) {
                for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                    var stack = mc.player.getItemBySlot(slot);
                    if (stack.isEmpty()) continue;
                    g.item(stack, 6, y);
                    if (stack.isDamageableItem()) g.text(mc.font, "" + (stack.getMaxDamage() - stack.getDamageValue()), 26, y + 4, 0xFFFFFFFF, true);
                    y += 18;
                }
            }
            if (c.keys) {
                var o = mc.options;
                int x = 6, k = g.guiHeight() - 90;
                key(g, "W", o.keyUp, x + 21, k, 20);
                key(g, "A", o.keyLeft, x, k + 21, 20);
                key(g, "S", o.keyDown, x + 21, k + 21, 20);
                key(g, "D", o.keyRight, x + 42, k + 21, 20);
                key(g, "SPACE", o.keyJump, x, k + 42, 62);
                key(g, "LMB", o.keyAttack, x, k + 63, 31);
                key(g, "RMB", o.keyUse, x + 32, k + 63, 30);
            }
            if (c.showText) {
                g.text(mc.font, c.text, (int) (c.textX * Math.max(0, g.guiWidth() - mc.font.width(c.text))),
                        (int) (c.textY * (g.guiHeight() - 10)), c.accent(), true);
            }
            if (c.live) g.text(mc.font, "\u25CF LIVE", g.guiWidth() - 40, 6, 0xFFFF4455, true);
        });
    }

    private static int line(GuiGraphicsExtractor g, String s, int y) {
        var font = Minecraft.getInstance().font;
        g.fill(4, y - 2, 10 + font.width(s), y + 10, 0x80000000);
        g.text(font, s, 7, y, 0xFFFFFFFF, false);
        return y + 14;
    }

    private static void key(GuiGraphicsExtractor g, String s, KeyMapping k, int x, int y, int w) {
        g.fill(x, y, x + w, y + 20, k.isDown() ? 0xB0FFFFFF : 0x60000000);
        g.centeredText(Minecraft.getInstance().font, s, x + w / 2, y + 6, k.isDown() ? 0xFF000000 : 0xFFFFFFFF);
    }
}
