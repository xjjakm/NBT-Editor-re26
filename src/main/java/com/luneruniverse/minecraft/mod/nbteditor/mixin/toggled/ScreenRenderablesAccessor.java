package com.luneruniverse.minecraft.mod.nbteditor.mixin.toggled;

import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(Screen.class)
public interface ScreenRenderablesAccessor {
	@Accessor("renderables")
	List<Renderable> nbteditor$getRenderables();
}
