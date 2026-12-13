package com.luneruniverse.minecraft.mod.nbteditor.screens.containers;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public interface ClientScreenHandlerSlot {
	
	Set<Thread> UNLOCKED_THREADS = Collections.synchronizedSet(new HashSet<>());
	
	static void unlockDuring(Runnable callback) {
		UNLOCKED_THREADS.add(Thread.currentThread());
		try {
			callback.run();
		} finally {
			UNLOCKED_THREADS.remove(Thread.currentThread());
		}
	}
	
	static boolean isUnlocked() {
		return UNLOCKED_THREADS.contains(Thread.currentThread());
	}
	
	static void setScreen(Slot slot, ClientHandledScreen screen) {
		((ClientScreenHandlerSlot) slot).nbteditor$setScreen(screen);
	}
	
	static void setTexture(Slot slot, Identifier texture) {
		((ClientScreenHandlerSlot) slot).nbteditor$setTexture(texture);
	}
	
	static boolean isBlocked(Slot slot) {
		if (isUnlocked())
			return false;
		ClientHandledScreen screen = ((ClientScreenHandlerSlot) slot).nbteditor$getScreen();
		return screen != null && screen.getLockedSlotsInfo().isBlocked(slot, false);
	}
	
	static Slot getHoveredSlot(AbstractContainerScreen<?> screen) {
		return ClientContainerCompat26_4.getHoveredSlot(screen);
	}
	
	ClientHandledScreen nbteditor$getScreen();
	void nbteditor$setScreen(ClientHandledScreen screen);
	Identifier nbteditor$getTexture();
	void nbteditor$setTexture(Identifier texture);
	
}
