package com.playeresp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PlayerEspClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("Player ESP");

	@Override
	public void onInitializeClient() {
		KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("playeresp", "main"));
		KeyBinding toggle = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.playeresp.toggle", GLFW.GLFW_KEY_H, category));
		KeyBinding settings = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.playeresp.settings", GLFW.GLFW_KEY_O, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null) return;

			while (toggle.wasPressed()) {
				EspConfig config = EspConfig.get();
				config.enabled = !config.enabled;
				EspConfig.save();
				client.player.sendMessage(Text.literal("Player ESP: " + (config.enabled ? "§aON" : "§cOFF")), true);
			}
			while (settings.wasPressed()) {
				client.setScreen(new EspScreen());
			}
		});

		WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> Esp.drawBoxes());
	}
}
