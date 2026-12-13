package com.luneruniverse.minecraft.mod.nbteditor.mixin;

import com.luneruniverse.minecraft.mod.nbteditor.screens.containers.ClientHandledScreen;
import com.luneruniverse.minecraft.mod.nbteditor.screens.containers.ClientScreenHandlerSlot;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class SlotMixin implements ClientScreenHandlerSlot {
	
	@Unique
	private ClientHandledScreen nbteditor$screen;
	@Unique
	private Identifier nbteditor$texture;
	
	@Override
	@Unique
	public ClientHandledScreen nbteditor$getScreen() {
		return nbteditor$screen;
	}
	
	@Override
	@Unique
	public void nbteditor$setScreen(ClientHandledScreen screen) {
		nbteditor$screen = screen;
	}
	
	@Override
	@Unique
	public Identifier nbteditor$getTexture() {
		return nbteditor$texture;
	}
	
	@Override
	@Unique
	public void nbteditor$setTexture(Identifier texture) {
		nbteditor$texture = texture;
	}
	
	@Inject(method = "mayPlace(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
	private void nbteditor$mayPlace(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (ClientScreenHandlerSlot.isBlocked((Slot) (Object) this))
			cir.setReturnValue(false);
	}
	
	@Inject(method = "mayPickup(Lnet/minecraft/world/entity/player/Player;)Z", at = @At("HEAD"), cancellable = true)
	private void nbteditor$mayPickup(Player player, CallbackInfoReturnable<Boolean> cir) {
		if (ClientScreenHandlerSlot.isBlocked((Slot) (Object) this))
			cir.setReturnValue(false);
	}
	
	@Inject(method = "getMaxStackSize()I", at = @At("HEAD"), cancellable = true)
	private void nbteditor$getMaxStackSize(CallbackInfoReturnable<Integer> cir) {
		if (ClientScreenHandlerSlot.isBlocked((Slot) (Object) this))
			cir.setReturnValue(((Slot) (Object) this).getItem().getCount());
	}
	
	@Inject(method = "getNoItemIcon()Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
	private void nbteditor$getNoItemIcon(CallbackInfoReturnable<Identifier> cir) {
		if (nbteditor$screen != null)
			cir.setReturnValue(nbteditor$texture);
	}
	
}
