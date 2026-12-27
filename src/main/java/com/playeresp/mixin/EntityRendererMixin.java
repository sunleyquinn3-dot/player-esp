package com.playeresp.mixin;

import com.playeresp.Esp;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
	/** Swaps the team colour for ours. The game draws this outline through walls and on invisible players. */
	@Inject(method = "updateRenderState", at = @At("TAIL"))
	private void playeresp$setOutlineColor(Entity entity, EntityRenderState state, float tickProgress, CallbackInfo ci) {
		int color = Esp.glowColor(entity);
		if (color != 0) state.outlineColor = color;
	}
}
