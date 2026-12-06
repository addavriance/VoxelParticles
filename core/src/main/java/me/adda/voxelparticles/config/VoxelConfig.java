package me.adda.voxelparticles.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import me.adda.voxelparticles.VoxelParticles;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class VoxelConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public enum Motion {
		BILLBOARD,
		SWAY,
		SPIN,
		TUMBLE
	}

	public enum Category {
		BLOCK,
		ITEM,
		PARTICLE
	}

	public static final class Settings {
		public boolean enabled = true;
		public Motion motion = Motion.SWAY;

		public float depth;

		public float shading = 1.0F;

		public float motionSpeed = 1.0F;

		public boolean tumbleDebris = true;

		public Settings() {
			this(1F);
		}

		public Settings(float depth) {
			this.depth = depth;
		}

		void sanitize() {
			if (motion == null) motion = Motion.SWAY;

			depth = clamp(depth, 0.1F, 4F);
			shading = clamp(shading, 0F, 1F);
			motionSpeed = clamp(motionSpeed, 0F, 5F);
		}
	}

	public boolean enabled = true;

	public int maxResolution = 16;

	public float lodDistance = 64.0F;

	public Settings blocks = new Settings(3F);
	public Settings items = new Settings();
	public Settings particles = new Settings();

	public List<String> excludedSprites = new ArrayList<>(List.of(
		"minecraft:sweep_*",
		"minecraft:sonic_boom_*",
		"minecraft:flash",
		"minecraft:explosion_*",
		"minecraft:shriek",
		"minecraft:vibration",
		"minecraft:missingno"
	));

	private static final Pattern SPRITE_RULE = Pattern.compile("[a-z0-9_.*-]+:[a-z0-9_./*-]+");

	public static String normalizeRule(String rule) {
		if (rule == null) return "";

		String id = rule.trim().toLowerCase(Locale.ROOT);
		if (id.isEmpty() || id.equals("*")) return id;
		if (!id.contains(":")) id = "minecraft:" + id;

		return SPRITE_RULE.matcher(id).matches() ? id : "";
	}

	private transient List<Pattern> compiled;

	public boolean isExcluded(String spriteId) {
		String id = spriteId.toLowerCase(Locale.ROOT);
		if (isTechnicalMarkerSprite(id)) return true;

		if (compiled == null) {
			List<Pattern> list = new ArrayList<>();

			for (String glob : excludedSprites) {
				String regex = Pattern.quote(glob.toLowerCase(Locale.ROOT)).replace("*", "\\E.*\\Q");
				list.add(Pattern.compile(regex));
			}

			compiled = list;
		}

		for (Pattern p : compiled) {
			if (p.matcher(id).matches()) {
				return true;
			}
		}

		return false;
	}

	private static boolean isTechnicalMarkerSprite(String id) {
		if (id.equals("minecraft:item/barrier") || id.equals("minecraft:item/structure_void")) return true;

		String light = "minecraft:item/light_";
		if (!id.startsWith(light) || id.length() != light.length() + 2) return false;

		char tens = id.charAt(light.length()),
			ones = id.charAt(light.length() + 1);

		return (tens == '0' && ones >= '0' && ones <= '9')
			|| (tens == '1' && ones >= '0' && ones <= '5');
	}

	public Settings settings(Category category) {
		return switch (category) {
			case BLOCK -> blocks;
			case ITEM -> items;
			case PARTICLE -> particles;
		};
	}

	public String shapeKey() {
		return blocks.depth + "|" + items.depth + "|" + particles.depth + "|" + maxResolution + "|" + excludedSprites;
	}

	public void sanitize() {
		if (blocks == null) blocks = new Settings(3F);
		if (items == null) items = new Settings();
		if (particles == null) particles = new Settings();

		blocks.sanitize();
		items.sanitize();
		particles.sanitize();

		maxResolution = Math.max(4, Math.min(64, maxResolution));
		lodDistance = Float.isFinite(lodDistance) ? Math.max(0F, lodDistance) : 64F;

		LinkedHashSet<String> rules = new LinkedHashSet<>();
		if (excludedSprites != null) {
			for (String rule : excludedSprites) {
				String normalized = normalizeRule(rule);
				if (!normalized.isEmpty()) rules.add(normalized);
			}
		}

		excludedSprites = new ArrayList<>(rules);
		compiled = null;
	}

	private static float clamp(float v, float min, float max) {
		return Float.isNaN(v) ? min : Math.max(min, Math.min(max, v));
	}

	public static VoxelConfig load(Path file) {
		VoxelConfig config = null;

		if (Files.exists(file)) {
			try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
				config = GSON.fromJson(reader, VoxelConfig.class);
			} catch (IOException | JsonParseException e) {
				VoxelParticles.LOG.warn("Failed to read {}, using defaults", file, e);
			}
		}

		if (config == null) {
			config = new VoxelConfig();
		}

		config.sanitize();
		if (Files.notExists(file)) config.save(file);

		return config;
	}

	public boolean save(Path file) {
		Path tmp = null;

		try {
			Path directory = file.toAbsolutePath().getParent();
			Files.createDirectories(directory);
			tmp = Files.createTempFile(directory, "voxelparticles-", ".json.tmp");

			try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
				GSON.toJson(this, writer);
			}

			try {
				Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
			}

			return true;
		} catch (IOException | JsonParseException e) {
			VoxelParticles.LOG.warn("Failed to save {}", file, e);
			return false;
		} finally {
			if (tmp != null) {
				try {
					Files.deleteIfExists(tmp);
				} catch (IOException e) {
					VoxelParticles.LOG.warn("Failed to clean up {}", tmp, e);
				}
			}
		}
	}
}
