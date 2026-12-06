package me.adda.voxelparticles.gui;

import me.adda.voxelparticles.VoxelParticles;
import me.adda.voxelparticles.atlas.McAtlasView;
import me.adda.voxelparticles.config.VoxelConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

final class ExcludedSpritesScreen extends ExcludedSpritesScreenBase {
	private static final String KEY = "voxelparticles.config.excluded.";

	private static final int ROW_TOP = 71;
	private static final int ROW_HEIGHT = 22;
	private static final int ICON = 16;
	private static final int ACTION = 86;

	private final Screen parent;
	private final LinkedHashSet<String> rules;

	private final Map<String, TextureAtlasSprite> sprites = new TreeMap<>();
	private final List<Button> actions = new ArrayList<>();
	private final VoxelConfig matcher = new VoxelConfig();
	private final Map<TextureAtlasSprite, int[]> previews = new java.util.IdentityHashMap<>();

	private EditBox filter;
	private Button allTab, excludedTab, add, previous, next;
	private List<String> rows = List.of();
	private boolean excludedOnly = true;
	private int offset, left, panelWidth;
	private Component error;
	private String search = "";

	ExcludedSpritesScreen(Screen parent) {
		super(label("title"));
		this.parent = parent;
		this.rules = new LinkedHashSet<>(VoxelParticles.config().excludedSprites);
	}

	@Override
	protected void init() {
		panelWidth = Math.min(440, width - 18);
		left = (width - panelWidth) / 2;

		sprites.clear();
		previews.clear();
		wildcardPreviews.clear();

		for (TextureAtlasSprite sprite : McAtlasView.particleSprites()) {
			sprites.put(sprite.contents().name().toString(), sprite);
		}

		int half = (panelWidth - 4) / 2;
		excludedTab = button(label("listed"), left, 20, half, () -> changeTab(true));
		allTab = button(label("browse"), left + half + 4, 20, panelWidth - half - 4, () -> changeTab(false));

		filter = new EditBox(font, left, 44, panelWidth - ACTION - 4, 20, label("search"));
		filter.setMaxLength(256);
		filter.setHint(label("search"));
		filter.setValue(search);
		addRenderableWidget(filter);

		filter.setResponder(input -> {
			search = input;
			offset = 0;
			refresh();
		});
		add = button(label("add_rule"), left + panelWidth - ACTION, 44, ACTION, this::addRule);
		add.setTooltip(Tooltip.create(label("rule_hint")));

		actions.clear();
		int pageSize = Math.max(1, (height - ROW_TOP - 53) / ROW_HEIGHT);
		for (int i = 0; i < pageSize; i++) {
			final int index = i;
			actions.add(button(CommonComponents.EMPTY, left + panelWidth - ACTION, ROW_TOP + i * ROW_HEIGHT,
				ACTION, () -> toggleRow(index)));
		}

		previous = button(Component.literal("<"), left, height - 48, 30, () -> changePage(-1));
		next = button(Component.literal(">"), left + panelWidth - 30, height - 48, 30, () -> changePage(1));
		button(CommonComponents.GUI_DONE, width / 2 - 75, height - 25, 150, this::save);

		refresh();
	}

	private Button button(Component text, int x, int y, int width, Runnable click) {
		return addRenderableWidget(
			Button.builder(text, b -> click.run())
				.bounds(x, y, width, 20)
				.build()
		);
	}

	private void changeTab(boolean only) {
		excludedOnly = only;
		offset = 0;
		filter.setValue("");
		refresh();
	}

	private void changePage(int delta) {
		offset += actions.size() * delta;
		refresh();
	}

	private void addRule() {
		String rule = VoxelConfig.normalizeRule(search);

		if (!rule.isEmpty()) {
			rules.add(rule);
			changeTab(true);
		}
	}

	private void toggleRow(int row) {
		String id = rows.get(offset + row);
		if (!rules.remove(id)) rules.add(id);
		refresh();
	}

	private void refresh() {
		if (actions.isEmpty() || add == null || previous == null) return;

		excludedTab.active = !excludedOnly;
		allTab.active = excludedOnly;

		String query = search.trim().toLowerCase(Locale.ROOT);
		matcher.excludedSprites = new ArrayList<>(rules);
		matcher.sanitize();

		rows = (excludedOnly ? rules : sprites.keySet()).stream().filter(id -> id.contains(query)).toList();

		int page = actions.size();
		offset = Math.max(0, Math.min(offset, Math.max(0, (rows.size() - 1) / page * page)));
		previous.active = offset > 0;
		next.active = offset + page < rows.size();

		String rule = VoxelConfig.normalizeRule(search);
		add.active = !rule.isEmpty() && !rules.contains(rule);

		for (int i = 0; i < page; i++) {
			Button button = actions.get(i);
			button.visible = offset + i < rows.size();
			if (!button.visible) continue;

			String id = rows.get(offset + i);
			boolean exact = rules.contains(id);
			boolean inherited = !exact && matcher.isExcluded(id);

			button.active = !inherited;
			button.setMessage(label(excludedOnly || exact ? "remove" : inherited ? "matched" : "exclude"));
			button.setTooltip(Tooltip.create(inherited
				? Component.translatable(KEY + "matched_by", id)
				: Component.literal(id)));
		}
	}

	private void save() {
		if (rules.equals(new LinkedHashSet<>(VoxelParticles.config().excludedSprites))
				|| VoxelParticles.setExcludedSprites(new ArrayList<>(rules))) {
			onClose();
		} else {
			error = label("save_failed");
		}
	}

	@Override
	public void onClose() {
		ScreenNav.open(parent);
	}

	@Override
	protected void drawContents(Drawing draw) {
		draw.center(title, width / 2, 7, 0xFFFFFFFF);

		for (int i = 0; i < actions.size() && offset + i < rows.size(); i++) {
			String id = rows.get(offset + i);
			int y = ROW_TOP + ROW_HEIGHT * i + 2;
			draw.fill(left, y, left + ICON, y + ICON, 0x80404040);

			TextureAtlasSprite sprite = sprites.get(id);
			if (sprite == null && id.contains("*")) {
				sprite = wildcardPreviews.computeIfAbsent(id, this::representative).orElse(null);
			}

			if (sprite == null) {
				draw.center(Component.literal("·"), left + ICON / 2, y + 4, 0xFFAAAAAA);
			} else {
				int[] pixels = previews.computeIfAbsent(sprite, ExcludedSpritesScreen::readPreview);

				for (int p = 0; p < pixels.length; p++) {
					if ((pixels[p] >>> 24) == 0) continue;
					int x = left + p % ICON, py = y + p / ICON;
					draw.fill(x, py, x + 1, py + 1, pixels[p]);
				}
			}

			draw.text(Component.literal(font.plainSubstrByWidth(id, panelWidth - ACTION - ICON - 10)),
				left + ICON + 4, y + 4, 0xFFFFFFFF);
		}

		Component footer = rows.isEmpty() ? label("empty") : Component.translatable(KEY + "page",
			offset + 1, Math.min(offset + actions.size(), rows.size()), rows.size());
		draw.center(error == null ? footer : error, width / 2, height - 42,
			error == null ? 0xFFDDDDDD : 0xFFFF7777);
	}

	private final Map<String, Optional<TextureAtlasSprite>> wildcardPreviews = new java.util.HashMap<>();

	private Optional<TextureAtlasSprite> representative(String rule) {
		VoxelConfig pattern = new VoxelConfig();
		pattern.excludedSprites = List.of(rule);

		return sprites.entrySet().stream()
			.filter(e -> pattern.isExcluded(e.getKey()))
			.map(Map.Entry::getValue)
			.findFirst();
	}

	private static int[] readPreview(TextureAtlasSprite sprite) {
		int w = sprite.contents().width(), h = sprite.contents().height();
		int size = Math.max(w, h);
		int dw = Math.max(1, w * ICON / size), dh = Math.max(1, h * ICON / size);
		int[] pixels = new int[ICON * ICON];

		for (int y = 0; y < dh; y++) {
			for (int x = 0; x < dw; x++) {
				pixels[(y + (ICON - dh) / 2) * ICON + x + (ICON - dw) / 2] =
					McAtlasView.previewPixel(sprite, x * w / dw, y * h / dh);
			}
		}

		return pixels;
	}

	private static Component label(String suffix) {
		return Component.translatable(KEY + suffix);
	}
}
