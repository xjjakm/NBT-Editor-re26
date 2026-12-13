package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

import java.util.List;

public class MVDrawableHelper {
	
	private static final Cache<Matrix3x2fStack, GuiGraphicsExtractor> drawContexts = CacheBuilder.newBuilder().weakKeys().weakValues().build();
	public static Matrix3x2fStack getMatrices(GuiGraphicsExtractor context) {
		Matrix3x2fStack matrices = context.pose();
		drawContexts.put(matrices, context);
		return matrices;
	}
	public static GuiGraphicsExtractor getDrawContext(Matrix3x2fStack matrices) {
		return drawContexts.getIfPresent(matrices);
	}

	public static void render(Renderable caller, Matrix3x2fStack matrices, int mouseX, int mouseY, float delta) {
		GuiGraphicsExtractor graphics = getDrawContext(matrices);
		withMouse(graphics, mouseX, mouseY, () -> caller.extractRenderState(graphics));
	}
	public static void render(Renderable caller, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		render(caller, MVDrawableHelper.getMatrices(graphics), mouseX, mouseY, delta);
	}

	public static void withMouse(GuiGraphicsExtractor graphics, int mouseX, int mouseY, Runnable render) {
		com.luneruniverse.minecraft.mod.nbteditor.mixin.toggled.GuiGraphicsExtractorAccessor accessor =
				(com.luneruniverse.minecraft.mod.nbteditor.mixin.toggled.GuiGraphicsExtractorAccessor) graphics;
		int prevX = accessor.nbteditor$getMouseX();
		int prevY = accessor.nbteditor$getMouseY();
		try {
			accessor.nbteditor$setMouseX(mouseX);
			accessor.nbteditor$setMouseY(mouseY);
			render.run();
		} finally {
			accessor.nbteditor$setMouseX(prevX);
			accessor.nbteditor$setMouseY(prevY);
		}
	}

	public static void renderBackground(Screen screen, GuiGraphicsExtractor graphics,
			int mouseX, int mouseY, float delta) {
		screen.extractBackground(graphics);
	}
	public static void renderTransparentBackground(Screen screen, GuiGraphicsExtractor graphics) {
		screen.extractTransparentBackground(graphics);
	}

	public static void fill(Matrix3x2fStack matrices, int x1, int y1, int x2, int y2, int color) {
		MVDrawableHelper.getDrawContext(matrices).fill(x1, y1, x2, y2, color);
	}
	
	public static void drawText(Matrix3x2fStack matrices, Font textRenderer, Component text, int x, int y, int color, boolean shadow) {
		if (shadow)
			drawTextWithShadow(matrices, textRenderer, text, x, y, color);
		else
			drawTextWithoutShadow(matrices, textRenderer, text, x, y, color);
	}
	
	public static void drawTextWithoutShadow(Matrix3x2fStack matrices, Font textRenderer, Component text, int x, int y, int color) {
		getDrawContext(matrices).text(textRenderer, text, x, y, color, false);
	}
	
	public static void drawTextWithShadow(Matrix3x2fStack matrices, Font textRenderer, Component text, int x, int y, int color) {
		getDrawContext(matrices).text(textRenderer, text, x, y, color);
	}
	
	public static void drawCenteredTextWithShadow(Matrix3x2fStack matrices, Font textRenderer, Component text, int x, int y, int color) {
		MVDrawableHelper.getDrawContext(matrices).centeredText(textRenderer, text, x, y, color);
	}
	
	public static void drawTexture(Matrix3x2fStack matrices, Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
		getDrawContext(matrices).blit(GuiPipeline.TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight);
	}
	public static void drawTexture(Matrix3x2fStack matrices, Identifier texture, int x, int y, float u, float v, int width, int height) {
		drawTexture(matrices, texture, x, y, u, v, width, height, 256, 256);
	}
	
	public static void renderTooltip(Matrix3x2fStack matrices, List<FormattedCharSequence> lines, int x, int y) {
		getDrawContext(matrices).setTooltipForNextFrame(MainUtil.client.font, lines, x, y);
	}

	public static void renderItem(Matrix3x2fStack matrices, float zOffset, boolean setScreenZOffset, ItemStack item, int x, int y) {
		Font textRenderer = MainUtil.client.font;
		GuiGraphicsExtractor context = getDrawContext(matrices);
		context.item(item, x, y);
		context.itemDecorations(textRenderer, item, x, y);
	}
	
	public static void renderBackground(Screen screen, Matrix3x2fStack matrices) {
		int[] mousePos = MainUtil.getMousePos();
		if (MainUtil.client.level == null)
			renderBackground(screen, getDrawContext(matrices), mousePos[0], mousePos[1], MVMisc.getTickDelta());
		else
			renderTransparentBackground(screen, getDrawContext(matrices));
	}
	
	public static void drawSlotHighlight(Matrix3x2fStack matrices, int x, int y, int color) {
		getDrawContext(matrices).fillGradient(x, y, x + 16, y + 16, color, color);
	}
	
	public static void applyModelViewMatrix() {
	}
	
	public static void enableScissor(Matrix3x2fStack matrices, int x, int y, int width, int height) {
		getDrawContext(matrices).enableScissor(x, y, x + width, y + height);
	}
	public static void disableScissor(Matrix3x2fStack matrices) {
		getDrawContext(matrices).disableScissor();
	}
	
}
