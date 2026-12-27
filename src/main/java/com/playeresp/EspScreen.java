package com.playeresp;

import com.playeresp.EspConfig.State;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.IntConsumer;
import java.util.function.Supplier;

/** Settings screen. The world stays visible behind it, so changes show up live. */
public final class EspScreen extends Screen {
	private static final int WIDGET_WIDTH = 150;
	private static final int WIDGET_HEIGHT = 20;
	private static final int GAP = 10;
	private static final int ROW = 24;
	private static final int TOP = 32;

	private State editing = State.INVISIBLE;

	public EspScreen() {
		super(Text.literal("Player ESP"));
	}

	@Override
	protected void init() {
		EspConfig config = EspConfig.get();

		button(0, 0, () -> "ESP: " + onOff(config.enabled), () -> config.enabled = !config.enabled);
		button(1, 0, () -> "Style: " + config.style.label, () -> config.style = config.style.next());

		showButton(0, 1, State.NORMAL);
		showButton(1, 1, State.CROUCHING);
		showButton(0, 2, State.INVISIBLE);
		slider(1, 2, "Range", " blocks", EspConfig.MIN_RANGE, EspConfig.MAX_RANGE, config.range, v -> config.range = v);

		slider(0, 3, "Box thickness", "", EspConfig.MIN_THICKNESS, EspConfig.MAX_THICKNESS, config.boxThickness,
				v -> config.boxThickness = v);
		addDrawableChild(ButtonWidget.builder(Text.literal("Colour for: " + editing.label), b -> {
			editing = editing.next();
			clearAndInit(); // the colour sliders need the new state's values
		}).dimensions(x(1), y(3), WIDGET_WIDTH, WIDGET_HEIGHT).build());

		colorSlider(0, 4, "Red", 16);
		colorSlider(1, 4, "Green", 8);
		colorSlider(0, 5, "Blue", 0);

		addDrawableChild(ButtonWidget.builder(Text.literal("Reset to defaults"), b -> {
			EspConfig.reset();
			clearAndInit();
		}).dimensions(x(0), y(6), WIDGET_WIDTH, WIDGET_HEIGHT).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
				.dimensions(x(1), y(6), WIDGET_WIDTH, WIDGET_HEIGHT).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
		super.render(context, mouseX, mouseY, deltaTicks);
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 14, 0xFFFFFFFF);

		// Colour preview, to the right of the blue slider.
		int left = x(1);
		int top = y(5);
		context.fill(left, top, left + WIDGET_WIDTH, top + WIDGET_HEIGHT, 0xFF000000);
		context.fill(left + 1, top + 1, left + WIDGET_WIDTH - 1, top + WIDGET_HEIGHT - 1,
				0xFF000000 | EspConfig.get().color(editing));
	}

	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
		context.fill(0, 0, width, height, 0x50000000); // light tint, no blur
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public void close() {
		EspConfig.save();
		super.close();
	}

	private int x(int column) {
		return width / 2 - WIDGET_WIDTH - GAP / 2 + column * (WIDGET_WIDTH + GAP);
	}

	private int y(int row) {
		return TOP + row * ROW;
	}

	private static String onOff(boolean on) {
		return on ? "§aON" : "§cOFF";
	}

	private void button(int column, int row, Supplier<String> label, Runnable action) {
		addDrawableChild(ButtonWidget.builder(Text.literal(label.get()), b -> {
			action.run();
			b.setMessage(Text.literal(label.get()));
		}).dimensions(x(column), y(row), WIDGET_WIDTH, WIDGET_HEIGHT).build());
	}

	private void showButton(int column, int row, State state) {
		EspConfig config = EspConfig.get();
		button(column, row, () -> state.label + " players: " + onOff(config.shows(state)), () -> config.toggleShown(state));
	}

	private void colorSlider(int column, int row, String name, int shift) {
		EspConfig config = EspConfig.get();
		State state = editing;
		slider(column, row, name, "", 0, 255, (config.color(state) >> shift) & 0xFF,
				v -> config.setColor(state, (config.color(state) & ~(0xFF << shift)) | (v << shift)));
	}

	private void slider(int column, int row, String name, String unit, int min, int max, int current, IntConsumer setter) {
		addDrawableChild(new IntSlider(x(column), y(row), name, unit, min, max, current, setter));
	}

	private static final class IntSlider extends SliderWidget {
		private final String name;
		private final String unit;
		private final int min;
		private final int max;
		private final IntConsumer setter;

		IntSlider(int x, int y, String name, String unit, int min, int max, int current, IntConsumer setter) {
			super(x, y, WIDGET_WIDTH, WIDGET_HEIGHT, Text.empty(), (current - min) / (double) (max - min));
			this.name = name;
			this.unit = unit;
			this.min = min;
			this.max = max;
			this.setter = setter;
			updateMessage();
		}

		private int current() {
			return min + (int) Math.round(value * (max - min));
		}

		@Override
		protected void updateMessage() {
			setMessage(Text.literal(name + ": " + current() + unit));
		}

		@Override
		protected void applyValue() {
			setter.accept(current());
		}
	}
}
