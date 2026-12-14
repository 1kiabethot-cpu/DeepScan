package com.example.coloroutline.mixin;

import com.example.coloroutline.Config;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {
	@Inject(method = "clipToSpace", at = @At("HEAD"), cancellable = true)
	private void coloroutline$noClip(float desiredDistance, CallbackInfoReturnable<Float> cir) {
		if (Config.camClip) {
			cir.setReturnValue(Config.camDistance);
		}
	}
}
