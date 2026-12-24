package dev.highlighter.mixin;

import dev.highlighter.Config;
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
        if (id.equals("none") || (Object) this != Minecraft.getInstance().player) return;
        var cape = new ClientAsset.ResourceTexture(Identifier.fromNamespaceAndPath("highlighter", "capes/" + id));
        PlayerSkin s = cir.getReturnValue();
        cir.setReturnValue(new PlayerSkin(s.body(), cape, cape, s.model(), s.secure()));
    }
}
