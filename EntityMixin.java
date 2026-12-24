package dev.highlighter.mixin;

import dev.highlighter.Config;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void color(CallbackInfoReturnable<Integer> cir) {
        if (Config.INSTANCE.enabled && (Object) this instanceof Player) {
            cir.setReturnValue(Config.INSTANCE.color());
        }
    }

    // Stops distant players being culled while the module is on.
    @Inject(method = "shouldRenderAtSqrDistance", at = @At("HEAD"), cancellable = true)
    private void range(double distance, CallbackInfoReturnable<Boolean> cir) {
        if (Config.INSTANCE.enabled && (Object) this instanceof Player) {
            cir.setReturnValue(true);
        }
    }
}
