package dev.highlighter.mixin;

import dev.highlighter.Extras;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(Camera.class)
public class CameraMixin {
    @ModifyVariable(method = "setRotation", at = @At("HEAD"), ordinal = 0, argsOnly = true, require = 0)
    private float yaw(float value) { return Extras.looking ? value + Extras.lookYaw : value; }

    @ModifyVariable(method = "setRotation", at = @At("HEAD"), ordinal = 1, argsOnly = true, require = 0)
    private float pitch(float value) { return Extras.looking ? value + Extras.lookPitch : value; }
}
