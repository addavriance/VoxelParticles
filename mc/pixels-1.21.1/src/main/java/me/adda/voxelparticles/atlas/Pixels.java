package me.adda.voxelparticles.atlas;

import com.mojang.blaze3d.platform.NativeImage;

final class Pixels {
	private Pixels() {}

	static int alpha(NativeImage image, int x, int y) {
		return image.getPixelRGBA(x, y) >>> 24;
	}

	static int argb(NativeImage image, int x, int y) {
		int abgr = image.getPixelRGBA(x, y);
		return (abgr & 0xFF00FF00) | ((abgr & 0xFF) << 16) | ((abgr >>> 16) & 0xFF);
	}
}
