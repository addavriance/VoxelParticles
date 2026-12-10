package me.adda.voxelparticles.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

final class ScreenNav {
	private ScreenNav() {
	}

	static void open(Screen screen) {
		// Let the normal render loop draw the next screen instead of forcing a frame mid-transition.
		Minecraft.getInstance().gui.setScreen(screen);
	}
}
