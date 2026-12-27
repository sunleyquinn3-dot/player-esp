package com.playeresp.mixin;

import net.minecraft.client.render.WorldRenderer;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(WorldRenderer.class)
public interface WorldRendererInvoker {
	@Invoker("startDrawingGizmos")
	GizmoDrawing.CollectorScope playeresp$startDrawingGizmos();
}
