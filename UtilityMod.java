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
        KeyMapping look = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.highlighter.look", InputConstants.Type.KEYBOARD, InputConstants.KEY_LALT, category));
        if (!Config.INSTANCE.skinName.isEmpty()) Extras.loadSkin(Config.INSTANCE.skinName);
        var previous = new net.minecraft.client.CameraType[1];
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            boolean want = Config.INSTANCE.freelook && look.isDown() && mc.gui.screen() == null && mc.player != null;
            if (want != Extras.looking) {
                if (want) {
                    previous[0] = mc.options.getCameraType();
                    mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
                } else {
                    mc.options.setCameraType(previous[0]);
                }
                Extras.looking = want;
                Extras.lookYaw = Extras.lookPitch = 0;
            }
            if (mc.gui.screen() != null && mc.gui.screen().getClass() == net.minecraft.client.gui.screens.TitleScreen.class
                    && !Extras.vanillaMenu) mc.gui.setScreen(new JetTitle());
            while (menuKey.consumeClick()) {
                if (mc.gui.screen() == null) mc.gui.setScreen(new MenuScreen());
            }
        });
    }
}
