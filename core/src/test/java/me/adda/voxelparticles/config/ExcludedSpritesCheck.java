package me.adda.voxelparticles.config;

import me.adda.voxelparticles.VoxelParticles;
import me.adda.voxelparticles.atlas.AtlasCaches;
import me.adda.voxelparticles.atlas.AtlasView;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class ExcludedSpritesCheck {
	public static void main(String[] args) throws Exception {
		Path dir = Files.createTempDirectory("voxelparticles-check-");
		Path file = dir.resolve("voxelparticles.json");

		try {
			VoxelParticles.init(dir);
			check(VoxelParticles.config().isExcluded("minecraft:sweep_0"), "Default wildcard");

			AtlasCaches<String> cache = new AtlasCaches<>();
			check(hasMesh(cache), "Smoke starts voxelized");

			check(VoxelParticles.setExcludedSprites(List.of(" SMOKE ", "modded:glow_*", "minecraft:smoke")),
				"Save rules");
			check(!hasMesh(cache), "Previously cached mesh becomes flat immediately");

			VoxelConfig loaded = VoxelConfig.load(file);
			check(loaded.excludedSprites.equals(List.of("minecraft:smoke", "modded:glow_*")), "Exact JSON round trip");
			check(loaded.isExcluded("modded:glow_1") && !loaded.isExcluded("modded:glow"), "Wildcard matches correctly");

			check(VoxelParticles.setExcludedSprites(List.of()), "Clear rules");
			Thread.sleep(20); // Let the shared mesh-build budget window expire.
			check(hasMesh(cache), "Removing an exclusion restores voxelization");
			check(VoxelConfig.load(file).excludedSprites.isEmpty(), "Empty list survives restart");

			VoxelConfig noRules = VoxelConfig.load(file);
			check(noRules.isExcluded("minecraft:item/barrier"), "Barrier marker stays flat with no user rules");
			check(noRules.isExcluded("minecraft:item/structure_void"), "Structure Void marker stays flat");

			for (int level = 0; level < 16; level++) {
				check(noRules.isExcluded(String.format(java.util.Locale.ROOT, "minecraft:item/light_%02d", level)),
					"Light marker stays flat at level " + level);
			}

			check(!noRules.isExcluded("minecraft:item/light_16"), "Do not exclude unrelated icons");
			check(!noRules.isExcluded("minecraft:block/light_blue_wool"), "Normal block debris is unaffected");
			check(!noRules.isExcluded("somemod:item/barrier"), "Do not exclude namesakes from other mods");

			String damaged = "{\"excludedSprites\":";
			Files.writeString(file, damaged);
			VoxelParticles.init(dir);
			VoxelParticles.saveConfig();
			check(Files.readString(file).equals(damaged), "Reading a damaged config must not overwrite it");

			check(VoxelParticles.setExcludedSprites(List.of()), "Recover with an empty list");

			Files.delete(file);
			Files.createDirectory(file);
			check(!VoxelParticles.setExcludedSprites(List.of("minecraft:smoke")), "Failed write reported");
			check(VoxelParticles.config().excludedSprites.isEmpty(), "Failed write does not apply the draft");
		} finally {
			Files.deleteIfExists(file);
			Files.delete(dir);
		}

		System.out.println("Excluded sprites checks passed");
	}

	private static boolean hasMesh(AtlasCaches<String> cache) {
		return cache.get("particles", ignored -> new TestAtlas())
			.meshFor(0, 1, 0, 1, VoxelConfig.Category.PARTICLE, VoxelParticles.config()) != null;
	}

	private static void check(boolean ok, String message) {
		if (!ok) throw new AssertionError(message);
	}

	private record TestAtlas() implements AtlasView, AtlasView.SpriteView {
		public int width() {
			return 1;
		}

		public int height() {
			return 1;
		}

		public float resolutionScale() {
			return 1;
		}

		public SpriteView spriteAt(int x, int y) {
			return this;
		}

		public String id() {
			return "minecraft:smoke";
		}

		public int x() {
			return 0;
		}

		public int y() {
			return 0;
		}

		public int alpha(int x, int y) {
			return 255;
		}
	}
}
