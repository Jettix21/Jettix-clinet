package dev.highlighter;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class UtilityMod implements ClientModInitializer {
    public static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        Hud.register();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("highlighter", "main"));
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.highlighter.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_RALT, category));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.consumeClick()) {
                if (mc.gui.screen() == null) mc.gui.setScreen(new MenuScreen());
            }
        });
    }
}
