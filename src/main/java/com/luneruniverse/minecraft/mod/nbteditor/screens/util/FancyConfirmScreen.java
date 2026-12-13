package com.luneruniverse.minecraft.mod.nbteditor.screens.util;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IgnoreCloseScreenPacket;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVDrawableHelper;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2fStack;

public class FancyConfirmScreen extends ConfirmScreen implements IgnoreCloseScreenPacket {
	
	private Screen parent;
	
	public FancyConfirmScreen(BooleanConsumer callback, Component title, Component message, Component yesTranslated, Component noTranslated) {
		super(callback, title, message, yesTranslated, noTranslated);
		parent = MainUtil.client.gui.screen();
	}
	public FancyConfirmScreen(BooleanConsumer callback, Component title, Component message) {
		super(callback, title, message);
		parent = MainUtil.client.gui.screen();
	}
	
	public FancyConfirmScreen setParent(Screen parent) {
		this.parent = parent;
		return this;
	}
	
	@Override
	protected void init() {
		if (parent != null)
			parent.init(width, height);
		super.init();
	}
	
	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		extractRenderState(MVDrawableHelper.getMatrices(graphics), graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
	}
	
	public void extractRenderState(Matrix3x2fStack matrices, int mouseX, int mouseY, float delta) {
		GuiGraphicsExtractor graphics = MVDrawableHelper.getDrawContext(matrices);
		if (parent != null)
			MVDrawableHelper.render(parent, graphics, -314, -314, delta);
		
		matrices.pushMatrix();
		matrices.translate(0.0f, 0.0f);
		super.extractRenderState(graphics);
		MainUtil.renderLogo(matrices);
		matrices.popMatrix();
	}
	
	@Override
	public void extractBackground(GuiGraphicsExtractor context) {
		if (MainUtil.client.level == null)
			super.extractBackground(context);
		else
			extractTransparentBackground(context);
	}
	
}
