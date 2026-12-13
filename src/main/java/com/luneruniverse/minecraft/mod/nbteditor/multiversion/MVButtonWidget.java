package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2fStack;

public class MVButtonWidget extends AbstractButton {
	
	@FunctionalInterface
	public interface PressAction {
		public void onPress(MVButtonWidget button);
	}
	
	private final PressAction onPress;
	private final MVTooltip tooltip;
	
	public MVButtonWidget(int x, int y, int width, int height, Component text, PressAction onPress, MVTooltip tooltip) {
		super(x, y, width, height, text);
		this.onPress = onPress;
		this.tooltip = tooltip;
	}
	public MVButtonWidget(int x, int y, int width, int height, Component text, PressAction onPress) {
		this(x, y, width, height, text, onPress, null);
	}
	
	@Override
	public void onPress(InputWithModifiers a) {
		onPress.onPress(this);
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput builder) {
		defaultButtonNarrationText(builder);
	}
	
	@Override
	protected void extractTooltipForNextRenderPass(GuiGraphicsExtractor graphics) {
		// Vanilla positions widget tooltips from the widget's (possibly panel-local) rectangle,
		// which is wrong inside translated/scrolled panels. Render at the actual mouse position instead.
		if (tooltip != null && !tooltip.isEmpty() && isHovered())
			tooltip.render(MVDrawableHelper.getMatrices(graphics), graphics.mouseX(), graphics.mouseY());
	}
	
	public void extractRenderState(Matrix3x2fStack matrices, int mouseX, int mouseY, float delta) {
		MVDrawableHelper.render(this, matrices, mouseX, mouseY, delta);
	}
	public void method_25394(Matrix3x2fStack matrices, int mouseX, int mouseY, float delta) {
		extractRenderState(matrices, mouseX, mouseY, delta);
	}


	public void renderButton(Matrix3x2fStack matrices, int mouseX, int mouseY, float delta) {
		this.extractDefaultSprite(MVDrawableHelper.getDrawContext(matrices));
		this.extractDefaultLabel(MVDrawableHelper.getDrawContext(matrices).textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
	}
	@Override
	public void extractContents(GuiGraphicsExtractor context) {
		renderButton(MVDrawableHelper.getMatrices(context), context.mouseX(), context.mouseY(), context.partialTicks());
	}

	
}
