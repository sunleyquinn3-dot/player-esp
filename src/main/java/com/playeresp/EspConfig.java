package com.playeresp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Settings, stored in config/playeresp.json. */
public final class EspConfig {
	public enum Style {
		GLOW("Glow"), BOX("Box"), BOTH("Glow + Box");

		public final String label;

		Style(String label) {
			this.label = label;
		}

		public Style next() {
			return values()[(ordinal() + 1) % values().length];
		}
	}

	/** What a player is doing. Each state has its own switch and colour. */
	public enum State {
		NORMAL("Standing"), CROUCHING("Crouching"), INVISIBLE("Invisible");

		public final String label;

		State(String label) {
			this.label = label;
		}

		public State next() {
			return values()[(ordinal() + 1) % values().length];
		}
	}

	public static final int MIN_RANGE = 8;
	public static final int MAX_RANGE = 256;
	public static final int MIN_THICKNESS = 1;
	public static final int MAX_THICKNESS = 10;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("playeresp.json");
	private static EspConfig instance = load();

	public boolean enabled = true;
	public Style style = Style.GLOW;
	public int range = 64;
	public int boxThickness = 3;
	public boolean showNormal = true;
	public boolean showCrouching = true;
	public boolean showInvisible = true;
	public int normalColor = 0x00FF66;
	public int crouchingColor = 0xFFC800;
	public int invisibleColor = 0xFF2850;

	public static EspConfig get() {
		return instance;
	}

	public static void reset() {
		instance = new EspConfig();
		save();
	}

	public boolean shows(State state) {
		return switch (state) {
			case NORMAL -> showNormal;
			case CROUCHING -> showCrouching;
			case INVISIBLE -> showInvisible;
		};
	}

	public void toggleShown(State state) {
		switch (state) {
			case NORMAL -> showNormal = !showNormal;
			case CROUCHING -> showCrouching = !showCrouching;
			case INVISIBLE -> showInvisible = !showInvisible;
		}
	}

	/** Colour as 0xRRGGBB. */
	public int color(State state) {
		return switch (state) {
			case NORMAL -> normalColor;
			case CROUCHING -> crouchingColor;
			case INVISIBLE -> invisibleColor;
		};
	}

	public void setColor(State state, int rgb) {
		switch (state) {
			case NORMAL -> normalColor = rgb;
			case CROUCHING -> crouchingColor = rgb;
			case INVISIBLE -> invisibleColor = rgb;
		}
	}

	private static EspConfig load() {
		if (Files.exists(FILE)) {
			try {
				EspConfig config = GSON.fromJson(Files.readString(FILE), EspConfig.class);
				if (config != null) {
					if (config.style == null) config.style = Style.GLOW;
					config.range = Math.clamp(config.range, MIN_RANGE, MAX_RANGE);
					config.boxThickness = Math.clamp(config.boxThickness, MIN_THICKNESS, MAX_THICKNESS);
					return config;
				}
			} catch (IOException | JsonParseException e) {
				PlayerEspClient.LOGGER.warn("Could not read {}, using defaults", FILE, e);
			}
		}
		return new EspConfig();
	}

	public static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			Files.writeString(FILE, GSON.toJson(instance));
		} catch (IOException e) {
			PlayerEspClient.LOGGER.warn("Could not save {}", FILE, e);
		}
	}
}
