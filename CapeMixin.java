package dev.highlighter.mixin;

import dev.highlighter.Config;
import dev.highlighter.Extras;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class CapeMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void cape(CallbackInfoReturnable<PlayerSkin> cir) {
        String id = Config.INSTANCE.cape;
        if ((Object) this != Minecraft.getInstance().player || (id.equals("none") && Extras.skin == null)) return;
        PlayerSkin s = cir.getReturnValue();
        var cape = id.equals("none") ? s.cape()
                : new ClientAsset.ResourceTexture(Identifier.fromNamespaceAndPath("highlighter", "capes/" + id));
        var elytra = id.equals("none") ? s.elytra() : cape;
        var body = Extras.skin != null ? Extras.skin : s.body();
        var model = Extras.skin == null ? s.model() : Extras.slim ? PlayerModelType.SLIM : PlayerModelType.WIDE;
        cir.setReturnValue(new PlayerSkin(body, cape, elytra, model, s.secure()));
    }
}
