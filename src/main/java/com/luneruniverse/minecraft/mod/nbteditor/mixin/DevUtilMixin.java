package com.luneruniverse.minecraft.mod.nbteditor.mixin;

import com.luneruniverse.minecraft.mod.nbteditor.misc.MixinLink;
import net.minecraft.util.DevUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DevUtil.class)
public class DevUtilMixin {
	@Inject(method = "logAndPauseIfInIde(Ljava/lang/String;Ljava/lang/Throwable;)V", at = @At("HEAD"), require = 0)
	private static void logErrorOrPause(String message, Throwable throwable, CallbackInfo info) {
		if (MixinLink.hiddenExceptionHandlers.contains(Thread.currentThread()))
			throw new MixinLink.HiddenException(message, throwable);
	}
	@Inject(method = "logAndPauseIfInIde(Ljava/lang/String;)V", at = @At("HEAD"))
	private static void logErrorOrPause(String message, CallbackInfo info) {
		if (MixinLink.hiddenExceptionHandlers.contains(Thread.currentThread()))
			throw new MixinLink.HiddenException(message, new RuntimeException(message));
	}
}
