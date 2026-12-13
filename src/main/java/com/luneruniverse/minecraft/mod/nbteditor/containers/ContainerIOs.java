package com.luneruniverse.minecraft.mod.nbteditor.containers;

import com.luneruniverse.minecraft.mod.nbteditor.localnbt.*;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVMisc;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVRegistry;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.TextInst;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.networking.MVClientNetworking;
import com.luneruniverse.minecraft.mod.nbteditor.server.ServerMVMisc;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.ItemTagReferences;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntityTypes;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

public class ContainerIOs {
	
	private static final Map<Item, ContainerIO<ItemStack>> ITEM_IO = new HashMap<>();
	private static final Map<Block, ContainerIO<LocalBlock>> BLOCK_IO = new HashMap<>();
	private static final Map<EntityType<?>, ContainerIO<LocalEntity>> ENTITY_IO = new HashMap<>();
	
	public static void registerItemIO(Item item, ContainerIO<ItemStack> io) {
		ITEM_IO.put(item, io);
	}
	public static void registerBlockIO(Block block, ContainerIO<LocalBlock> io) {
		BLOCK_IO.put(block, io);
	}
	public static void registerEntityIO(EntityType<?> entity, ContainerIO<LocalEntity> io) {
		ENTITY_IO.put(entity, io);
	}
	
	public static void registerItemBlockIO(BlockItem blockItem, ItemBlockContainerIO io) {
		registerItemIO(blockItem, io.item());
		registerBlockIO(blockItem.getBlock(), io.block());
	}
	
	public static void registerItemEntityIO(Item item, EntityType<?> entity, ItemEntityContainerIO io) {
		registerItemIO(item, io.item());
		registerEntityIO(entity, io.entity());
	}
	public static void registerItemEntityIO(Item item, EntityType<?> entity, Function<EntityType<?>, ItemEntityContainerIO> io) {
		registerItemEntityIO(item, entity, io.apply(entity));
	}
	
	private static final ItemBlockContainerIO CHEST_IO = ItemBlockContainerIO.forSlotKeyItems(27);
	private static final ItemBlockContainerIO FURNACE_IO = ItemBlockContainerIO.forSlotKeyItems(3);
	private static final ItemBlockContainerIO BREWING_STAND_IO = ItemBlockContainerIO.forSlotKeyItems(5)
			.withTextures(ContainerIO.POTION_TEXTURE, ContainerIO.POTION_TEXTURE, ContainerIO.POTION_TEXTURE,
					null, ContainerIO.BREWING_FUEL_TEXTURE);
	private static final ItemBlockContainerIO CAMPFIRE_IO = ItemBlockContainerIO.forSlotKeyItems(4);
	private static final ItemBlockContainerIO DISPENSER_IO = ItemBlockContainerIO.forSlotKeyItems(9);
	private static final ItemBlockContainerIO HOPPER_IO = ItemBlockContainerIO.forSlotKeyItems(5);
	private static final ItemBlockContainerIO JUKEBOX_IO = ItemBlockContainerIO.forKeys(BlockEntityTypes.JUKEBOX, "RecordItem");
	private static final ItemBlockContainerIO LECTERN_IO = BlockStateUpdatingContainerIO.forItemBlock(
			ItemBlockContainerIO.forKeys(BlockEntityTypes.LECTERN, "Book"), "has_book");
	private static final Function<EntityType<?>, ItemEntityContainerIO> ITEM_FRAME_IO =
			entityId -> ItemEntityContainerIO.forKeys(entityId, "Item");
	private static final ContainerIO<ItemStack> BUNDLE_IO = new BundleContentsComponentContainerIO(27);
	private static final ItemBlockContainerIO CHISELED_BOOKSHELF_IO = BlockStateUpdatingContainerIO.forItemBlock(
			ItemBlockContainerIO.forSlotKeyItems(6), "slot_0_occupied", "slot_1_occupied", "slot_2_occupied",
			"slot_3_occupied", "slot_4_occupied", "slot_5_occupied");
	private static final ItemBlockContainerIO SUSPICIOUS_SAND_IO = ItemBlockContainerIO.forKeys(BlockEntityTypes.BRUSHABLE_BLOCK, "item");
	private static final ItemBlockContainerIO DECORATED_POT_IO = new ItemBlockContainerIO(
			new ContainerComponentContainerIO(1), ContainerIO.forLocalNBT(new KeysContainerIO(false, "item")));
	private static final ItemBlockContainerIO CRAFTER_IO = ItemBlockContainerIO.forSlotKeyItems(9);
	private static final ContainerIO<ItemStack> SPAWN_EGG_IO = new DelegateContainerIO<>(
			(item, entity) -> get(entity),
			item -> new LocalEntity(MVMisc.getEntityType(item), ItemTagReferences.ENTITY_DATA.get(item).getUnsafe()),
			(item, entity) -> ItemTagReferences.ENTITY_DATA.set(item, TypedEntityData.of(BuiltInRegistries.ENTITY_TYPE.getValue(entity.getId()),MainUtil.fillId(entity.getNBT(), entity.getId().toString()))));
	private static final Function<EntityType<?>, ItemEntityContainerIO> EQUIPMENT_IO =
			entityId -> ItemEntityContainerIO.forEntityTagIO(new EquipmentContainerIO(false).forNbtCompoundEquipment(),
					entityId);
	private static final ContainerIO<LocalEntity> HORSE_IO = ContainerIO.forLocalNBT(
			new EquipmentContainerIO(false).forNbtCompoundEquipment());
	private static final ContainerIO<LocalEntity> BASIC_HORSE_IO = ContainerIO.forLocalNBT(
			new EquipmentContainerIO(false).forNbtCompoundEquipment());
	private static final ContainerIO<LocalEntity> DONKEY_IO = ContainerIO.forLocalNBT(
			new ConcatContainerIO<>(
					new EquipmentContainerIO(false).forNbtCompoundEquipment(), new DonkeyChestContainerIO(false)));
	private static final ContainerIO<LocalEntity> LLAMA_IO = ContainerIO.forLocalNBT(
			new ConcatContainerIO<>(
					new EquipmentContainerIO(true).forNbtCompoundEquipment(), new DonkeyChestContainerIO(true)));
	private static final ContainerIO<LocalEntity> VILLAGER_IO = new ConcatContainerIO<>(
			EQUIPMENT_IO.apply(EntityTypes.VILLAGER).entity(),
			ContainerIO.forLocalNBT(new OrderNbtListContainerIO(8).forNbtCompound("Inventory")));
	private static final ItemEntityContainerIO CHEST_MINECART_IO = ItemEntityContainerIO.forEntityTagIO(
			new SlotKeyNbtListContainerIO(27).forNbtCompoundItems(), EntityTypes.CHEST_MINECART);
	private static final ItemEntityContainerIO HOPPER_MINECART_IO = ItemEntityContainerIO.forEntityTagIO(
			new SlotKeyNbtListContainerIO(5).forNbtCompoundItems(), EntityTypes.FURNACE_MINECART);
	private static final Function<EntityType<?>, ItemEntityContainerIO> CHEST_BOAT_IO =
			entityType -> ItemEntityContainerIO.forEntityTagIO(
					new SlotKeyNbtListContainerIO(27).forNbtCompoundItems(), entityType);
	private static final ContainerIO<LocalEntity> ALLAY_IO = new ConcatContainerIO<>(
			EQUIPMENT_IO.apply(EntityTypes.ALLAY).entity(),
			ContainerIO.forLocalNBT(new OrderNbtListContainerIO(1).forNbtCompound("Inventory")));
	
	public static void loadClass() {}
	
	static {
		registerItemBlockIO((BlockItem) Items.CHEST, CHEST_IO);
		registerItemBlockIO((BlockItem) Items.TRAPPED_CHEST, CHEST_IO);
		registerItemBlockIO((BlockItem) Items.BARREL, CHEST_IO);
		for (Item item : MVRegistry.ITEM) {
			if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock)
				registerItemBlockIO(blockItem, CHEST_IO);
		}
		
		registerItemBlockIO((BlockItem) Items.FURNACE, FURNACE_IO);
		registerItemBlockIO((BlockItem) Items.BLAST_FURNACE, FURNACE_IO);
		registerItemBlockIO((BlockItem) Items.SMOKER, FURNACE_IO);
		
		registerItemBlockIO((BlockItem) Items.BREWING_STAND, BREWING_STAND_IO);
		registerItemBlockIO((BlockItem) Items.CAMPFIRE, CAMPFIRE_IO);
		registerItemBlockIO((BlockItem) Items.SOUL_CAMPFIRE, CAMPFIRE_IO);
		registerItemBlockIO((BlockItem) Items.DISPENSER, DISPENSER_IO);
		registerItemBlockIO((BlockItem) Items.DROPPER, DISPENSER_IO);
		registerItemBlockIO((BlockItem) Items.HOPPER, HOPPER_IO);
		registerItemBlockIO((BlockItem) Items.JUKEBOX, JUKEBOX_IO);
		registerItemBlockIO((BlockItem) Items.LECTERN, LECTERN_IO);
		registerItemEntityIO(Items.ITEM_FRAME, EntityTypes.ITEM_FRAME, ITEM_FRAME_IO);
		registerItemEntityIO(Items.GLOW_ITEM_FRAME, EntityTypes.GLOW_ITEM_FRAME, ITEM_FRAME_IO);
		for (Item item : MVRegistry.ITEM) {
			if (item instanceof BundleItem bundle)
				registerItemIO(bundle, BUNDLE_IO);
		}
		registerItemBlockIO((BlockItem) Items.CHISELED_BOOKSHELF, CHISELED_BOOKSHELF_IO);
		registerItemBlockIO((BlockItem) Items.SUSPICIOUS_SAND, SUSPICIOUS_SAND_IO);
		registerItemBlockIO((BlockItem) Items.SUSPICIOUS_GRAVEL, SUSPICIOUS_SAND_IO);
		registerItemBlockIO((BlockItem) Items.DECORATED_POT, DECORATED_POT_IO);
		registerItemBlockIO((BlockItem) Items.CRAFTER, CRAFTER_IO);
		
		registerItemEntityIO(Items.ARMOR_STAND, EntityTypes.ARMOR_STAND, EQUIPMENT_IO);
		for (Item item : MVRegistry.ITEM) {
			if (item instanceof SpawnEggItem spawnEgg)
				registerItemIO(spawnEgg, SPAWN_EGG_IO);
		}
		
		registerEntityIO(EntityTypes.HORSE, HORSE_IO);
		registerEntityIO(EntityTypes.SKELETON_HORSE, BASIC_HORSE_IO);
		registerEntityIO(EntityTypes.ZOMBIE_HORSE, BASIC_HORSE_IO);
		registerEntityIO(EntityTypes.CAMEL, BASIC_HORSE_IO);
		registerEntityIO(EntityTypes.DONKEY, DONKEY_IO);
		registerEntityIO(EntityTypes.MULE, DONKEY_IO);
		registerEntityIO(EntityTypes.LLAMA, LLAMA_IO);
		registerEntityIO(EntityTypes.TRADER_LLAMA, LLAMA_IO);
		registerEntityIO(EntityTypes.VILLAGER, VILLAGER_IO);
		registerItemEntityIO(Items.CHEST_MINECART, EntityTypes.CHEST_MINECART, CHEST_MINECART_IO);
		registerItemEntityIO(Items.HOPPER_MINECART, EntityTypes.HOPPER_MINECART, HOPPER_MINECART_IO);
		registerEntityIO(EntityTypes.ALLAY, ALLAY_IO);
		MVClientNetworking.PlayNetworkStateEvents.Join.EVENT.register(() -> {
			Map<EntityType<?>, BoatItem> boatItems = new HashMap<>();
			for (Item item : MVRegistry.ITEM) {
				if (item instanceof BoatItem boat)
					boatItems.put(MVMisc.getBoatEntityType(boat), boat);
			}
			for (EntityType<?> entityType : MVRegistry.ENTITY_TYPE) {
				if (ENTITY_IO.containsKey(entityType))
					continue;
				Entity entity = ServerMVMisc.createEntity(entityType, MainUtil.client.level);
				if (entity instanceof Mob)
					registerEntityIO(entityType, EQUIPMENT_IO.apply(entityType).entity());
				if (entity instanceof ChestBoat) {
					registerEntityIO(entityType, CHEST_BOAT_IO.apply(entityType).entity());
					BoatItem item = boatItems.get(entityType);
					if (item != null)
						registerItemIO(item, CHEST_BOAT_IO.apply(entityType).item());
				}
			}
		});
	}
	
	public static boolean isSupported(ItemStack item) {
		ContainerIO<ItemStack> io = ITEM_IO.get(item.getItem());
		return io != null && io.isSupported(item);
	}
	public static boolean isSupported(LocalItem localItem) {
		ContainerIO<ItemStack> io = ITEM_IO.get(localItem.getItemType());
		return io != null && io.isSupported(localItem.getReadableItem());
	}
	public static boolean isSupported(LocalBlock localBlock) {
		ContainerIO<LocalBlock> io = BLOCK_IO.get(localBlock.getBlock());
		return io != null && io.isSupported(localBlock);
	}
	public static boolean isSupported(LocalEntity localEntity) {
		ContainerIO<LocalEntity> io = ENTITY_IO.get(localEntity.getEntityType());
		return io != null && io.isSupported(localEntity);
	}
	public static boolean isSupported(LocalNBT localNBT) {
		if (localNBT instanceof LocalItem localItem)
			return isSupported(localItem);
		if (localNBT instanceof LocalBlock localBlock)
			return isSupported(localBlock);
		if (localNBT instanceof LocalEntity localEntity)
			return isSupported(localEntity);
		return false;
	}
	
	public static ContainerIO<ItemStack> get(ItemStack container) {
		return ITEM_IO.get(container.getItem());
	}
	public static ContainerIO<LocalItem> get(LocalItem container) {
		ContainerIO<ItemStack> io = ITEM_IO.get(container.getItemType());
		return new DelegateContainerIO<>((localItem, item) -> io, LocalItem::getReadableItem, (localItem, item) -> {}) {
			@Override
			public int write(LocalItem container, ItemStack[] contents) {
				return io.write(container.getEditableItem(), contents);
			}
		};
	}
	public static ContainerIO<LocalBlock> get(LocalBlock container) {
		return BLOCK_IO.get(container.getBlock());
	}
	public static ContainerIO<LocalEntity> get(LocalEntity container) {
		return ENTITY_IO.get(container.getEntityType());
	}
	@SuppressWarnings("unchecked")
	public static <L extends LocalNBT, R> R exec(L container, BiFunction<ContainerIO<? super L>, L, R> method) {
		if (container instanceof LocalItem localItem)
			return method.apply((ContainerIO<? super L>) get(localItem), container);
		if (container instanceof LocalBlock localBlock)
			return method.apply((ContainerIO<? super L>) get(localBlock), container);
		if (container instanceof LocalEntity localEntity)
			return method.apply((ContainerIO<? super L>) get(localEntity), container);
		throw new IllegalArgumentException("Not a container!");
	}
	public static <L extends LocalNBT, R> R exec(L container, Function<ContainerIO<? super L>, R> method) {
		return exec(container, (io, container2) -> method.apply(io));
	}
	
	public static int getMaxSlots(LocalNBT container) {
		return exec(container, ContainerIO::getMaxSlots);
	}
	
	public static Identifier[] getTextures(LocalNBT container) {
		return exec(container, ContainerIO::getTextures);
	}
	
	public static ItemStack[] read(LocalNBT container) {
		return exec(container, ContainerIO::read);
	}
	
	public static int write(LocalNBT container, ItemStack[] contents) {
		return exec(container, io -> io.write(container, contents));
	}
	
	public static int getNumWritten(LocalNBT container, ItemStack[] contents) {
		return exec(container, io -> io.getNumWritten(container, contents));
	}
	
	public static int getWrittenSlotIndex(LocalNBT container, ItemStack[] contents, int slot) {
		return exec(container, io -> io.getWrittenSlotIndex(container, contents, slot));
	}
	
	private static void writeRecursively(LocalNBT container, Supplier<ItemStack> subContainers, List<ItemStack> contents, String path) {
		int maxSlots = getMaxSlots(container);
		
		if (contents.size() <= maxSlots) {
			write(container, contents.toArray(ItemStack[]::new));
			return;
		}
		
		ItemStack[] sections = new ItemStack[maxSlots];
		Arrays.fill(sections, ItemStack.EMPTY);

		int sectionSize = maxSlots;
		while (contents.size() / sectionSize > maxSlots)
			sectionSize *= maxSlots;
		for (int i = 0; i < maxSlots; i++) {
			if (i * sectionSize >= contents.size())
				break;
			
			ItemStack section = subContainers.get();
			String subPath = (path == null ? i + "" : path + "." + i);
			section.set(DataComponents.CUSTOM_NAME,
					TextInst.of(TextInst.translatable("nbteditor.hdb.section").getString() + ": " + subPath));
			writeRecursively(new LocalItemStack(section), subContainers,
					contents.subList(i * sectionSize, Math.min(contents.size(), (i + 1) * sectionSize)), subPath);
			sections[i] = section;
		}
		
		write(container, sections);
	}
	public static void writeRecursively(LocalNBT container, Supplier<ItemStack> subContainers, List<ItemStack> contents) {
		writeRecursively(container, subContainers, contents, null);
	}
	public static void writeRecursively(ItemStack container, List<ItemStack> contents) {
		writeRecursively(new LocalItemStack(container), () -> new ItemStack(Items.SHULKER_BOX), contents);
	}
	
}
