package com.luneruniverse.minecraft.mod.nbteditor.mixin.toggled;

import com.luneruniverse.minecraft.mod.nbteditor.commands.get.GetLostItemCommand;
import com.luneruniverse.minecraft.mod.nbteditor.misc.MixinLink;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public class CreativeModeInventoryScreenClickMixin26_4 {
	@Inject(method = "slotClicked(Lnet/minecraft/client/gui/components/inventory/SlotWidget;IILnet/minecraft/world/inventory/ContainerInput;)V", at = @At("HEAD"), cancellable = true)
	private void nbteditor$onMouseClick(SlotWidget slotWidget, int slotId, int button, ContainerInput actionType, CallbackInfo info) {
		Slot slot = slotWidget == null ? null : slotWidget.slot();
		MixinLink.onMouseClick((CreativeModeInventoryScreen) (Object) this, slot, slotId, button, actionType, info);
	}
	
	@Inject(method = "slotClicked(Lnet/minecraft/client/gui/components/inventory/SlotWidget;IILnet/minecraft/world/inventory/ContainerInput;)V", at = @At("RETURN"))
	private void nbteditor$onMouseClickReturn(SlotWidget slotWidget, int slotId, int button, ContainerInput actionType, CallbackInfo info) {
		ItemStack cursor = ((CreativeModeInventoryScreen) (Object) this).getMenu().getCarried();
		if (!cursor.isEmpty())
			GetLostItemCommand.addToHistory(cursor);
	}
}
