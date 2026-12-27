package com.playeresp;

import com.playeresp.mixin.WorldRendererInvoker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

/** Decides who gets outlined and in which colour, and draws the box style. */
public final class Esp {
	private Esp() {
	}

	/** Opaque ARGB outline colour for this entity, or 0 if it should not be outlined. */
	private static int colorFor(Entity entity) {
		EspConfig config = EspConfig.get();
		if (!config.enabled || !(entity instanceof PlayerEntity)) return 0;

		PlayerEntity self = MinecraftClient.getInstance().player;
		if (self == null || entity == self || entity.isSpectator()) return 0;
		if (entity.squaredDistanceTo(self) > (double) config.range * config.range) return 0;

		EspConfig.State state;
		if (entity.isInvisible()) {
			state = EspConfig.State.INVISIBLE;
		} else if (entity.isSneaking() || entity.isInSneakingPose()) {
			state = EspConfig.State.CROUCHING;
		} else {
			state = EspConfig.State.NORMAL;
		}
		return config.shows(state) ? 0xFF000000 | config.color(state) : 0;
	}

	/** Same as {@link #colorFor}, but 0 when the glow style is not selected. */
	public static int glowColor(Entity entity) {
		return EspConfig.get().style == EspConfig.Style.BOX ? 0 : colorFor(entity);
	}

	public static void drawBoxes() {
		EspConfig config = EspConfig.get();
		MinecraftClient client = MinecraftClient.getInstance();
		if (!config.enabled || config.style == EspConfig.Style.GLOW || client.world == null) return;

		float tickProgress = client.getRenderTickCounter().getTickProgress(true);
		try (GizmoDrawing.CollectorScope scope = ((WorldRendererInvoker) client.worldRenderer).playeresp$startDrawingGizmos()) {
			for (PlayerEntity player : client.world.getPlayers()) {
				int color = colorFor(player);
				if (color == 0) continue;

				// Move the hitbox to where the player is drawn this frame, so the box doesn't jitter.
				Vec3d pos = player.getLerpedPos(tickProgress);
				Box box = player.getBoundingBox()
						.offset(pos.x - player.getX(), pos.y - player.getY(), pos.z - player.getZ())
						.expand(0.05);
				GizmoDrawing.box(box, DrawStyle.stroked(color, config.boxThickness)).ignoreOcclusion();
			}
		}
	}
}
