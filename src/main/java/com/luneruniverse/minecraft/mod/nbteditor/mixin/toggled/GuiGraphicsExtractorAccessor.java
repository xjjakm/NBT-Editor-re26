package com.luneruniverse.minecraft.mod.nbteditor.mixin.toggled;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiGraphicsExtractor.class)
public interface GuiGraphicsExtractorAccessor {
	@Accessor("mouseX")
	int nbteditor$getMouseX();
	@Mutable
	@Accessor("mouseX")
	void nbteditor$setMouseX(int mouseX);
	@Accessor("mouseY")
	int nbteditor$getMouseY();
	@Mutable
	@Accessor("mouseY")
	void nbteditor$setMouseY(int mouseY);
}
