package com.therandomlabs.randompatches.client;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.VersionFeatures;
import com.therandomlabs.randompatches.config.RPConfig;
import com.therandomlabs.randompatches.util.Compat;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
//#if mc >= 12001
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
import com.mojang.blaze3d.vertex.PoseStack;
//#endif

/** Every option of {@link RPConfig} that this version supports: buttons for switches, text fields for the rest. */
public final class ConfigScreen extends Screen {
	private static final int ROW = 24, TOP = 34, WIDGET_WIDTH = 120;

	private static final class Row {
		final Field section, option; // option is null for a heading

		Row(Field section, Field option) {
			this.section = section;
			this.option = option;
		}
	}

	private static final class Label {
		final String text;
		final int x, y, color;

		Label(String text, int x, int y, int color) {
			this.text = text;
			this.x = x;
			this.y = y;
			this.color = color;
		}
	}

	private final Screen parent;
	private final RPConfig config = RandomPatches.config();
	private final List<Row> rows = new ArrayList<>();
	private final List<Label> labels = new ArrayList<>();
	private int page;

	public ConfigScreen(Screen parent) {
		super(Compat.literal("RandomPatches"));
		this.parent = parent;
		for (Field section : RPConfig.class.getFields()) {
			boolean first = true;
			for (Field option : section.getType().getFields()) {
				if (VersionFeatures.UNSUPPORTED.contains(option.getName())) continue;
				if (first) rows.add(new Row(section, null));
				first = false;
				rows.add(new Row(section, option));
			}
		}
	}

	@Override
	protected void init() {
		labels.clear();
		int perPage = Math.max(1, (height - TOP - 34) / ROW);
		int pages = (rows.size() + perPage - 1) / perPage;
		page = Math.max(0, Math.min(page, pages - 1));
		int left = Math.max(10, width / 2 - 200), right = width - left;

		String title = "RandomPatches  " + (page + 1) + " / " + pages;
		labels.add(new Label(title, (width - font.width(title)) / 2, 12, 0xFFFFFFFF));
		for (int i = 0; i < perPage && page * perPage + i < rows.size(); i++) {
			Row row = rows.get(page * perPage + i);
			int y = TOP + i * ROW;
			if (row.option == null) {
				String heading = I18n.get("config.randompatches." + row.section.getName());
				labels.add(new Label(heading, (width - font.width(heading)) / 2, y + 6, 0xFFFFD75E));
				continue;
			}
			String name = I18n.get("config.randompatches." + row.section.getName() + "." + row.option.getName());
			if (row.option.isAnnotationPresent(RPConfig.Restart.class)) name += " *";
			labels.add(new Label(font.plainSubstrByWidth(name, right - WIDGET_WIDTH - left - 6), left, y + 6, 0xFFE0E0E0));
			addWidget(row, right - WIDGET_WIDTH, y);
		}

		int bottom = height - 26;
		String note = I18n.get("config.randompatches.restart_note");
		if (width / 2 - 104 > left + font.width(note)) labels.add(new Label(note, left, bottom + 6, 0xFFA0A0A0));
		addButton("<", width / 2 - 100, bottom, 40, () -> turnPage(-1));
		addButton(I18n.get("gui.done"), width / 2 - 55, bottom, 110, this::onClose);
		addButton(">", width / 2 + 60, bottom, 40, () -> turnPage(1));
	}

	private void turnPage(int by) {
		page += by;
		//#if mc >= 11904
		rebuildWidgets();
		//#else
		init(Minecraft.getInstance(), width, height);
		//#endif
	}

	private void addWidget(Row row, int x, int y) {
		Field option = row.option;
		Class<?> type = option.getType();
		if (type == boolean.class || type.isEnum()) {
			Button[] button = new Button[1];
			button[0] = addButton(valueText(row), x, y, WIDGET_WIDTH, () -> {
				if (type.isEnum()) {
					Object[] values = type.getEnumConstants();
					set(row, values[(((Enum<?>) get(row)).ordinal() + 1) % values.length]);
				} else {
					set(row, !(boolean) get(row));
				}
				button[0].setMessage(Compat.literal(valueText(row)));
			});
			return;
		}
		EditBox box = new EditBox(font, x + 1, y + 1, WIDGET_WIDTH - 2, 18, Compat.literal(option.getName()));
		box.setMaxLength(1000);
		box.setValue(valueText(row));
		box.setResponder(text -> {
			boolean valid = parse(row, text);
			box.setTextColor(valid ? 0xFFE0E0E0 : 0xFFFF5555);
		});
		addRenderableWidget(box);
	}

	private String valueText(Row row) {
		Object value = get(row);
		if (value instanceof Boolean) return I18n.get((boolean) value ? "options.on" : "options.off");
		if (value instanceof Enum) return I18n.get("config.randompatches.mode." + ((Enum<?>) value).name().toLowerCase(java.util.Locale.ROOT));
		if (value instanceof List) return ((List<?>) value).stream().map(String::valueOf).collect(Collectors.joining(", "));
		if (value instanceof Double || value instanceof Float) return new java.math.BigDecimal(value.toString()).stripTrailingZeros().toPlainString();
		return String.valueOf(value);
	}

	/** Returns whether the text is a valid value; only then it is stored. */
	private boolean parse(Row row, String text) {
		Class<?> type = row.option.getType();
		if (type == String.class) {
			set(row, text);
			return true;
		}
		if (type == List.class) {
			set(row, Arrays.stream(text.split(",")).map(String::trim).filter(part -> !part.isEmpty()).collect(Collectors.toList()));
			return true;
		}
		try {
			double number = Double.parseDouble(text);
			RPConfig.Range range = row.option.getAnnotation(RPConfig.Range.class);
			if (Double.isNaN(number) || Double.isInfinite(number) || range != null && (number < range.min() || number > range.max())) return false;
			if (type == int.class) set(row, Integer.parseInt(text.trim()));
			else if (type == float.class) set(row, (float) number);
			else set(row, number);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	private Object get(Row row) {
		try {
			return row.option.get(row.section.get(config));
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
	}

	private void set(Row row, Object value) {
		try {
			row.option.set(row.section.get(config), value);
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
	}

	private Button addButton(String text, int x, int y, int width, Runnable action) {
		//#if mc >= 12001
		return addRenderableWidget(Button.builder(Compat.literal(text), button -> action.run()).bounds(x, y, width, 20).build());
		//#else
		return addRenderableWidget(new Button(x, y, width, 20, Compat.literal(text), button -> action.run()));
		//#endif
	}

	@Override
	public void removed() {
		config.validate();
		config.save();
		VersionFeatures.onConfigChanged();
	}

	@Override
	public void onClose() {
		//#if mc >= 260200
		Minecraft.getInstance().gui.setScreen(parent);
		//#else
		Minecraft.getInstance().setScreen(parent);
		//#endif
	}

	//#if mc >= 260401
	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		for (Label label : labels) graphics.text(font, label.text, label.x, label.y, label.color, true);
	}
	//#elif mc >= 260000
	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		for (Label label : labels) graphics.text(font, label.text, label.x, label.y, label.color, true);
	}
	//#elif mc >= 12001
	@Override
	public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		//#if mc < 12100
		renderBackground(graphics);
		//#endif
		super.render(graphics, mouseX, mouseY, partialTick);
		for (Label label : labels) graphics.drawString(font, label.text, label.x, label.y, label.color, true);
	}
	//#else
	@Override
	public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
		renderBackground(pose);
		super.render(pose, mouseX, mouseY, partialTick);
		for (Label label : labels) font.drawShadow(pose, label.text, label.x, label.y, label.color);
	}
	//#endif
}
