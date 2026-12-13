package com.luneruniverse.minecraft.mod.nbteditor.screens.containers;

import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

final class ClientContainerCompat26_4 {
	
	private ClientContainerCompat26_4() {}
	
	static Slot getHoveredSlot(AbstractContainerScreen<?> screen) {
		// SlotWidget#isMouseOver 要求最近的输入类型是鼠标，但空格/回车等按键会在
		// Screen#keyPressed 之前就把输入类型切成键盘，导致按键时取不到悬停槽位。
		// 所以这里直接比较槽位控件的范围。
		double mouseX = MainUtil.client.mouseHandler.getScaledXPos(MainUtil.client.getWindow());
		double mouseY = MainUtil.client.mouseHandler.getScaledYPos(MainUtil.client.getWindow());
		for (GuiEventListener child : screen.children()) {
			if (child instanceof SlotGroup group) {
				for (SlotWidget widget : group.children()) {
					if (widget.isActive() && widget.slot().isActive() &&
							mouseX >= widget.getX() && mouseX < widget.getRight() &&
							mouseY >= widget.getY() && mouseY < widget.getBottom())
						return widget.slot();
				}
			}
		}
		return null;
	}
	
}
