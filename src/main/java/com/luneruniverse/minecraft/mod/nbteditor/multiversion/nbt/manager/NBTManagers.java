package com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.manager;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.manager.components.ComponentBlockEntityNBTManager;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.manager.components.ComponentEntityNBTManager;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.manager.components.ComponentItemNBTManager;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.manager.nbt.NBTBlockEntityNBTManager;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.manager.nbt.NBTEntityNBTManager;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.manager.nbt.NBTItemNBTManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class NBTManagers {
	public static final boolean COMPONENTS_EXIST;
	public static final DeserializableNBTManager<ItemStack> ITEM;
	public static final NBTManager<BlockEntity> BLOCK_ENTITY;
	public static final NBTManager<Entity> ENTITY;
	
	static {
		COMPONENTS_EXIST = true;
		if (COMPONENTS_EXIST) {
			ITEM = new ComponentItemNBTManager();
			BLOCK_ENTITY = new ComponentBlockEntityNBTManager();
			ENTITY = new ComponentEntityNBTManager();
		} else {
			ITEM = new NBTItemNBTManager();
			BLOCK_ENTITY = new NBTBlockEntityNBTManager();
			ENTITY = new NBTEntityNBTManager();
		}
	}
}
