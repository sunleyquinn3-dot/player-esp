package com.playeresp.mixin;

import com.playeresp.Esp;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
	/** Marks the player as glowing, which also keeps performance mods from culling them behind walls. */
	@Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
	private void playeresp$outlinePlayers(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (Esp.glowColor(entity) != 0) cir.setReturnValue(true);
	}
}
