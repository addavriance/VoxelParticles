package me.adda.voxelparticles.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class ExcludedSpritesScreenBase extends Screen {
	protected ExcludedSpritesScreenBase(Component title) {
		super(title);
	}

	protected interface Drawing {
		void fill(int x, int y, int right, int bottom, int color);

		void text(Component text, int x, int y, int color);

		void center(Component text, int x, int y, int color);
	}

	protected abstract void drawContents(Drawing draw);

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		drawContents(new Drawing() {
			public void fill(int x, int y, int right, int bottom, int color) {
				graphics.fill(x, y, right, bottom, color);
			}

			public void text(Component text, int x, int y, int color) {
				graphics.text(font, text, x, y, color);
			}

			public void center(Component text, int x, int y, int color) {
				graphics.centeredText(font, text, x, y, color);
			}
		});
	}
}
