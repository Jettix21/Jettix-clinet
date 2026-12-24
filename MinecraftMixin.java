package dev.highlighter.mixin;

import dev.highlighter.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void glow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Config.INSTANCE.enabled && entity instanceof Player && entity != ((Minecraft) (Object) this).player) {
            cir.setReturnValue(true);
        }
    }
}
