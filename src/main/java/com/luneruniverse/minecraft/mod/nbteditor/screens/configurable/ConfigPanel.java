package com.luneruniverse.minecraft.mod.nbteditor.screens.configurable;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVDrawableHelper;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVTooltip;
import com.luneruniverse.minecraft.mod.nbteditor.screens.Tickable;
import com.luneruniverse.minecraft.mod.nbteditor.screens.widgets.Panel;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import org.joml.Matrix3x2fStack;

import java.util.ArrayList;
import java.util.List;

public class ConfigPanel extends Panel<ConfigPath> implements Tickable {
	
	private ConfigPath toRender;
	private final List<PositionedPanelElement<ConfigPath>> elements;
	
	public ConfigPanel(int x, int y, int width, int height, ConfigPath toRender) {
		super(x, y, width, height, 1, true);
		this.toRender = toRender;
		this.elements = new ArrayList<>();
		this.elements.add(new PositionedPanelElement<>(toRender, 0, 0));
	}
	
	public void setConfig(ConfigPath newConfig) {
		this.toRender = newConfig;
		this.elements.clear();
		this.elements.add(new PositionedPanelElement<>(newConfig, 0, 0));
	}
	
	public void setScroll(int scroll) {
		this.scroll = scroll;
	}
	public int getScroll() {
		return scroll;
	}
	
	@Override
	protected Iterable<PositionedPanelElement<ConfigPath>> getPanelElements() {
		return elements;
	}
	
	@Override
	protected int getHighestY() {
		return toRender.getRenderHeight();
	}
	
	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
	    extractRenderState(MVDrawableHelper.getMatrices(graphics), graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
	}
	public void extractRenderState(Matrix3x2fStack matrices, int mouseX, int mouseY, float delta) {
		boolean prevOneTooltip = MVTooltip.isOneTooltip();
		if (!prevOneTooltip)
			MVTooltip.setOneTooltip(true, true);
		try {
			super.extractRenderState(matrices, mouseX, mouseY, delta);
		} finally {
			if (!prevOneTooltip)
				MVTooltip.renderOneTooltip(matrices, mouseX, mouseY);
		}
	}
	
	@Override
	public void tick() {
		toRender.tick();
	}
	
	
	
	@Override
	public NarrationPriority narrationPriority(net.minecraft.client.gui.narration.NarrationTrigger trigger) {
		return NarrationPriority.NONE;
	}
	public NarrationPriority narrationPriority() {
		return NarrationPriority.NONE;
	}
	
	@Override
	public void updateNarration(NarrationElementOutput builder) {
		
	}
	
}
