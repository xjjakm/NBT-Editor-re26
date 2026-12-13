package com.luneruniverse.minecraft.mod.nbteditor.mixin.toggled;

import com.luneruniverse.minecraft.mod.nbteditor.commands.get.GetLostItemCommand;
import com.luneruniverse.minecraft.mod.nbteditor.misc.MixinLink;
import com.luneruniverse.minecraft.mod.nbteditor.screens.containers.ClientHandledScreen;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenClickMixin26_4 {
	@Inject(method = "slotClicked(Lnet/minecraft/client/gui/components/inventory/SlotWidget;IILnet/minecraft/world/inventory/ContainerInput;)V", at = @At("HEAD"), cancellable = true)
	private void nbteditor$onMouseClick(SlotWidget slotWidget, int slotId, int button, ContainerInput actionType, CallbackInfo info) {
		AbstractContainerScreen<?> source = (AbstractContainerScreen<?>) (Object) this;
		Slot slot = slotWidget == null ? null : slotWidget.slot();
		if (source instanceof ClientHandledScreen screen) {
			screen.nbteditor$handleSlotClick(slot, slotId, button, actionType);
			info.cancel();
			return;
		}
		MixinLink.onMouseClick(source, slot, slotId, button, actionType, info);
	}
	
	@Inject(method = "slotClicked(Lnet/minecraft/client/gui/components/inventory/SlotWidget;IILnet/minecraft/world/inventory/ContainerInput;)V", at = @At("RETURN"))
	private void nbteditor$onMouseClickReturn(SlotWidget slotWidget, int slotId, int button, ContainerInput actionType, CallbackInfo info) {
		AbstractContainerScreen<?> source = (AbstractContainerScreen<?>) (Object) this;
		if (source instanceof ClientHandledScreen)
			return;
		ItemStack cursor = source.getMenu().getCarried();
		if (!cursor.isEmpty())
			GetLostItemCommand.addToHistory(cursor);
	}
}
