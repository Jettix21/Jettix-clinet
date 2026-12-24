package dev.highlighter.mixin;

import dev.highlighter.Extras;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class TurnMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void look(double yaw, double pitch, CallbackInfo ci) {
        if (Extras.looking && (Object) this == Minecraft.getInstance().player) {
            Extras.lookYaw += (float) yaw * 0.15f;
            Extras.lookPitch = Mth.clamp(Extras.lookPitch + (float) pitch * 0.15f, -90f, 90f);
            ci.cancel();
        }
    }
}
