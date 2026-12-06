package me.adda.voxelparticles;

import me.adda.voxelparticles.config.VoxelConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class VoxelParticles {
	public static final String MOD_ID = "voxelparticles";
	public static final Logger LOG = LoggerFactory.getLogger("VoxelParticles");

	private static VoxelConfig config = new VoxelConfig();
	private static Path configPath;
	private static int shapeGeneration;
	private static String shapeKey = "";
	private static boolean configDirty;

	private VoxelParticles() {
	}

	public static void init(Path configDir) {
		configPath = configDir.resolve(MOD_ID + ".json");
		config = VoxelConfig.load(configPath);

		onConfigChanged();
		configDirty = false;

		LOG.info("Voxel Particles loaded");
	}

	public static VoxelConfig config() {
		return config;
	}

	public static int shapeGeneration() {
		return shapeGeneration;
	}

	public static void onConfigChanged() {
		configDirty = true;
		config.sanitize();

		String key = config.shapeKey();
		if (!key.equals(shapeKey)) {
			shapeKey = key;
			shapeGeneration++;
		}
	}

	public static void saveConfig() {
		if (configDirty && configPath != null && config.save(configPath)) {
			configDirty = false;
		}
	}

	public static boolean setExcludedSprites(List<String> rules) {
		if (configPath == null) return false;

		List<String> oldRules = config.excludedSprites;
		config.excludedSprites = new ArrayList<>(rules);
		config.sanitize();

		if (!config.save(configPath)) {
			config.excludedSprites = oldRules;
			config.sanitize();
			return false;
		}

		onConfigChanged();
		configDirty = false;
		return true;
	}

	public static void toggle() {
		config.enabled = !config.enabled;
		onConfigChanged();
		saveConfig();
	}
}
