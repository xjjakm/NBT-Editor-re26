package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import com.luneruniverse.minecraft.mod.nbteditor.misc.MixinLink;
import com.luneruniverse.minecraft.mod.nbteditor.mixin.toggled.ScreenRenderablesAccessor;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.commands.ClientCommandRegistrationCallback;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.commands.FabricClientCommandSource;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.manager.NBTManagers;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.item.component.SuspiciousStewEffects.Entry;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueOutput;
import org.joml.Vector2ic;

import java.awt.*;
import java.io.*;
import java.lang.invoke.MethodType;
import java.lang.reflect.Proxy;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class MVMisc {

	private static final Supplier<Class<?>> SequencedSet = Reflection.getOptionalClass("java.util.SequencedSet");


	public static Optional<InputStream> getResource(Identifier id) throws IOException {
		try {
			return MainUtil.client.getResourceManager().getResource(id).map(resource -> {
				try {
					return resource.open();
				} catch (IOException e) {
					throw new UncheckedIOException(e);
				}
			});
		} catch (UncheckedIOException e) {
			if (e.getMessage() != null) {
				IOException checkedE = new IOException(e.getMessage(), e.getCause());
				checkedE.setStackTrace(e.getStackTrace());
				throw checkedE;
			}
			throw e.getCause();
		}
	}

	public static Object registryAccess;
	public static ArgumentType<net.minecraft.commands.arguments.item.ItemInput> getItemStackArg() {
		return ItemArgument.item();
	}
	public static ArgumentType<net.minecraft.commands.arguments.blocks.BlockInput> getBlockStateArg() {
		return BlockStateArgument.block();
	}
	public static ArgumentType<Component> getTextArg() {
		return ComponentArgument.textComponent();
	}

	public static void registerCommands(Consumer<CommandDispatcher<FabricClientCommandSource>> callback) {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
			registryAccess = access;
			callback.accept(dispatcher);
		});
	}

	public static Button newButton(int x, int y, int width, int height, Component message, Button.OnPress onPress, MVTooltip tooltip) {
		final int finalY = y;
		final int finalHeight = height;
		return Button.builder(message, onPress).bounds(x, finalY, width, finalHeight)
				.tooltip(tooltip == null ? null : tooltip.toNewTooltip()).build();
	}
	public static Button newButton(int x, int y, int width, int height, Component message, Button.OnPress onPress) {
		return newButton(x, y, width, height, message, onPress, null);
	}

	public static Button newTexturedButton(int x, int y, int width, int height, int hoveredVOffset, Identifier img, Button.OnPress onPress, MVTooltip tooltip) {
		Button output = new MVTexturedButtonWidget(
				x, y, width, height, 0, 0, hoveredVOffset, img, width, height + hoveredVOffset, onPress);
		if (tooltip != null) {
			output.setTooltip(tooltip.toNewTooltip());
		}
		return output;
	}
	public static boolean isCreativeInventoryTabSelected() {
		if (MainUtil.client.gui.screen() instanceof CreativeModeInventoryScreen screen) {
			return screen.isInventoryOpen();
		}
		return false;
	}

	public static void setKeyboardRepeatEvents(boolean repeatEvents) {
		// Repeat events are now always on
	}

	public static boolean isValidChar(char c) {
		return c != '§' && c >= ' ' && c != 127;
	}
	public static String stripInvalidChars(String str, boolean allowLinebreaks) {
		StringBuilder output = new StringBuilder();
		for(int i = 0; i <  str.length(); i++) {
			char c = str.charAt(i);
			if(c == '§') {
				i++;
				continue;
			}
			if (isValidChar(c)) {
				output.append(c);
			} else if (allowLinebreaks && c == '\n') {
				output.append(c);
			}
		}
		return output.toString();
	}

	public static String getContent(Component text) {
		StringBuilder output = new StringBuilder();
		text.getContents().visitUnbounded(str -> {
			output.append(str);
			return Optional.empty();
		});
		return output.toString();
	}

	public static Vector2ic getPosition(ClientTooltipPositioner positioner, Screen screen, int x, int y, int width, int height) {
		return positioner.positionTooltip(
				MainUtil.client.getWindow().getGuiScaledWidth(), MainUtil.client.getWindow().getGuiScaledHeight(), x, y, width, height);
	}


	public static void addEffectToStew(ItemStack item, MobEffect effect, int duration) {
		item.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, new SuspiciousStewEffects(List.of()).withEffectAdded(new Entry(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect), duration)));
	}

	public static void sendC2SPacket(Packet<?> packet) {
		ClientPacketListener connection = MainUtil.client.getConnection();
		if (connection == null)
			return;
		connection.send(packet);
	}

	public static CompoundTag nbtInternal(Supplier<CompoundTag> write) throws IOException {
		try {
			return write.get();
		} catch (UncheckedIOException e) {
			throw e.getCause();
		}
	}
	public static void nbtInternal(Runnable write) throws IOException {
		nbtInternal(() -> {
			write.run();
			return null;
		});
	}
	public static CompoundTag readNbt(InputStream stream) throws IOException {
		return nbtInternal(() -> {
			try {
				return NbtIo.read(new DataInputStream(stream), NbtAccounter.unlimitedHeap());
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		});
	}
	public static CompoundTag readCompressedNbt(InputStream stream) throws IOException {
		return nbtInternal(() -> {
			try {
				return NbtIo.readCompressed(stream, NbtAccounter.unlimitedHeap());
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		});
	}
	public static void writeNbt(CompoundTag nbt, OutputStream stream) throws IOException {
		nbtInternal(() -> {
			try {
				NbtIo.writeUnnamedTagWithFallback(nbt, new DataOutputStream(stream));
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		});
	}
	public static void writeCompressedNbt(CompoundTag nbt, OutputStream stream) throws IOException {
		nbtInternal(() -> {
			try {
				NbtIo.writeCompressed(nbt, stream);
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		});
	}
	public static CompoundTag readNbt(File file) throws IOException {
		try (FileInputStream stream = new FileInputStream(file)) {
			return readNbt(stream);
		}
	}
	public static void writeNbt(CompoundTag nbt, File file) throws IOException {
		try (FileOutputStream stream = new FileOutputStream(file)) {
			writeNbt(nbt, stream);
		}
	}
	public static void writeCompressedNbt(CompoundTag nbt, File file) throws IOException {
		try (FileOutputStream stream = new FileOutputStream(file)) {
			writeCompressedNbt(nbt, stream);
		}
	}


	public static void setCursor(EditBox textField, int cursor) {
		textField.moveCursorTo(cursor, false);
	}

	public static EntityType<?> getEntityType(ItemStack item) {
		return TypedEntityData.getType(item);
	}

	public static MobEffectInstance newMobEffectInstance(MobEffect effect, int duration) {
		return new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect), duration);
	}
	public static MobEffectInstance newMobEffectInstance(MobEffect effect, int duration, int amplifier, boolean ambient, boolean showParticles, boolean showIcon) {
		return new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect), duration, amplifier, ambient, showParticles, showIcon);
	}

	public static MobEffect getEffectType(MobEffectInstance effect) {
		return effect.getEffect().value();
	}

	public static BookViewScreen.BookAccess getBookContents(List<Component> pages) {
		if (NBTManagers.COMPONENTS_EXIST)
			return new BookViewScreen.BookAccess(pages);

		return (BookViewScreen.BookAccess) Proxy.newProxyInstance(MVMisc.class.getClassLoader(),
				new Class<?>[] {BookViewScreen.BookAccess.class}, (_, method, args) -> {
                    switch (method.getName()) {
                        case "method_17560" -> {
// getPageCount
                            return pages.size();
// getPageCount
                        }
                        case "method_17561" -> {
// getPageUnchecked
                            return pages.get((int) args[0]);
// getPageUnchecked
                        }
                        case "method_17563" -> {
                            int index = (int) args[0];
                            return (index >= 0 && index < pages.size() ? pages.get(index) : FormattedText.EMPTY);
                        }
                    }

                    throw new IllegalArgumentException("Unknown method: " + method);
				});
	}

	public static boolean isWrittenBookContents(BookViewScreen.BookAccess contents) {
		return MixinLink.WRITTEN_BOOK_CONTENTS.getIfPresent(contents) != null;
	}

	public static void showToast(Component title, Component description) {
		MainUtil.client.gui.toastManager().addToast(new SystemToast(SystemToast.SystemToastId.PACK_LOAD_FAILURE, title, description));
	}

	public static void setInitialFocus(Screen screen, GuiEventListener element, Consumer<GuiEventListener> superCall) {
		superCall.accept(element);
		screen.setFocused(element);
	}


	public static float getTickDelta() {
		return MainUtil.client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
	}

	public static void onRegistriesLoad(Runnable callback) {
		DynamicRegistryManagerHolder.onDefaultManagerLoad(callback);
	}

	public static <T> T withDefaultRegistryManager(Supplier<T> callback) {
		if (NBTManagers.COMPONENTS_EXIST)
			return DynamicRegistryManagerHolder.withDefaultManager(callback);
		return callback.get();
	}

	public static int getTooltipComponentHeight(ClientTooltipComponent line) {
		return line.getHeight(MainUtil.client.font);
	}

	@SuppressWarnings("DataFlowIssue")
	public static CommandSourceStack getCommandSource(Entity entity) {
		net.minecraft.server.level.ServerLevel serverLevel =
				net.minecraft.server.level.ServerLevel.class.cast(entity.level());
		return new CommandSourceStack(
				CommandSource.NULL, entity.position(),
				new net.minecraft.world.phys.Vec2(entity.getYRot(), entity.getXRot()),
				serverLevel, PermissionSet.ALL_PERMISSIONS, serverLevel.getServer(), entity);
	}

	public static ProfilerFiller getProfiler() {
		return Profiler.get();
	}

	public static PotionContents newPotionContents(Optional<Holder<Potion>> potion, Optional<Integer> customColor, List<MobEffectInstance> customEffects) {
		return new PotionContents(potion, customColor, customEffects, Optional.empty());
	}

	// From Minecraft#addBlockEntityNbt (1.21.3)
	// Edited to remove x, y, & z
	@SuppressWarnings("deprecation")
	public static void addBlockEntityNbtWithoutXYZ(ItemStack item, BlockEntity entity) {
		CompoundTag blockEntityTag = entity.saveCustomOnly((MainUtil.client.getConnection() == null ? VanillaRegistries.createWorldLookup() : MainUtil.client.getConnection().registryAccess()));
		blockEntityTag.remove("x");
		blockEntityTag.remove("y");
		blockEntityTag.remove("z");
		TagValueOutput v = new TagValueOutput(ProblemReporter.DISCARDING,NbtOps.INSTANCE,blockEntityTag);
		entity.removeComponentsFromTag(v);
		BlockItem.setBlockEntityData(item, entity.getType(), v);
		item.applyComponents(entity.collectComponents());
	}

	public static int scaleRgb(int argb, double scale) {
		Color color = new Color(argb, true);
		int r = (int) (color.getRed() * scale);
		int g = (int) (color.getGreen() * scale);
		int b = (int) (color.getBlue() * scale);
		return new Color(r, g, b, color.getAlpha()).getRGB();
	}

	// 26.2: ChatFormatting.getColor()/isColor()/getName() removed; bridge via TextColor
	public static int getChatFormattingColor(ChatFormatting formatting) {
		net.minecraft.network.chat.TextColor color = net.minecraft.network.chat.TextColor.fromLegacyFormat(formatting);
		return color == null ? 0 : color.getValue();
	}
	public static boolean isChatFormattingColor(ChatFormatting formatting) {
		return net.minecraft.network.chat.TextColor.fromLegacyFormat(formatting) != null;
	}
	/**
	 * Translation key for ChatFormatting display name.
	 * Colors use {@code nbteditor.chat_color.<name>}, format codes use {@code nbteditor.chat_formatting.<name>}.
	 */
	public static String getChatFormattingTranslationKey(ChatFormatting formatting) {
		String base = formatting.name().toLowerCase(java.util.Locale.ROOT);
		boolean isColor = net.minecraft.network.chat.TextColor.fromLegacyFormat(formatting) != null;
		return (isColor ? "nbteditor.chat_color." : "nbteditor.chat_formatting.") + base;
	}
	/**
	 * Returns the raw English fallback name (used where translation is missing).
	 */
	public static String getChatFormattingName(ChatFormatting formatting) {
		return formatting.name().toLowerCase(java.util.Locale.ROOT);
	}
	/**
	 * Returns a translatable component for the ChatFormatting display name
	 * (colors: 黑色/深蓝/... ; format: 粗体/斜体/...).
	 * Falls back to the raw English name when no translation is present.
	 */
	public static net.minecraft.network.chat.MutableComponent getChatFormattingNameComponent(ChatFormatting formatting) {
		return net.minecraft.network.chat.Component.translatableWithFallback(
				getChatFormattingTranslationKey(formatting),
				getChatFormattingName(formatting));
	}

	public static CreativeModeInventoryScreen newCreativeModeInventoryScreen(LocalPlayer player) {
		return new CreativeModeInventoryScreen(
				player, player.connection.enabledFeatures(), MainUtil.client.options.operatorItemsTab().get());
	}

	public static Component getName(ItemStack item) {
		return item.getItemName();
	}

	public static boolean isSignItem(Item item) {
		if (item instanceof BlockItem blockItem)
			return blockItem.getBlock() instanceof SignBlock;
		return false;
	}

	public static <T> Optional<T> result(DataResult<T> result) {
		return result.result();
	}

	public static String value(StringTag str) {
		return str.value();
	}

	public static Object newTooltipDisplay(boolean hideTooltip, LinkedHashSet<DataComponentType<?>> hiddenComponents) {
		return newTooltipDisplay(true, hideTooltip, hiddenComponents);
	}
	public static Object newTooltipDisplay(boolean splitLines, boolean hideTooltip,
			LinkedHashSet<DataComponentType<?>> hiddenComponents) {
		return new TooltipDisplay(splitLines, hideTooltip, hiddenComponents);
	}

	private static final Supplier<Reflection.MethodInvoker> TooltipDisplay_hiddenComponents =
			Reflection.getOptionalMethod(() -> TooltipDisplay.class, () -> "hiddenComponents", () -> MethodType.methodType(SequencedSet.get()));
	public static Set<DataComponentType<?>> hiddenComponents(Object TooltipDisplay) {
		return TooltipDisplay_hiddenComponents.get().invoke(TooltipDisplay);
	}

	public static void setVisible(net.minecraft.client.gui.components.AbstractWidget widget, boolean visible) {
		widget.setVisible(visible);
	}

	public static void addRenderableOnly(Screen screen, net.minecraft.client.gui.components.Renderable renderable) {
		((ScreenRenderablesAccessor) screen).nbteditor$getRenderables().add(renderable);
	}

	public static void setArmor(EquipmentSlot slot, ItemStack item) {
		LocalPlayer player = MainUtil.client.player;
		if (player == null)
			return;
		player.setItemSlot(slot, item);
	}

	public static Tag parseNbt(StringReader snbt) throws CommandSyntaxException {
		return TagParser.create(NbtOps.INSTANCE).parseAsArgument(snbt);
	}
	public static Tag parseNbt(String snbt) throws CommandSyntaxException {
		return parseNbt(new StringReader(snbt));
	}

	public static boolean isSimpleName(String name) {
		return !name.equalsIgnoreCase("true") && !name.equalsIgnoreCase("false") &&
				StringTagVisitor.UNQUOTED_KEY_MATCH.matcher(name).matches();
	}

	public static Object withEnchantments(Object component, Object2IntOpenHashMap<Holder<Enchantment>> enchantments) {
		return new ItemEnchantments(enchantments);
	}

	public static Object withAttributes(Object component, List<ItemAttributeModifiers.Entry> list) {
		return new ItemAttributeModifiers(list);
	}

	public static boolean hasCreativeInventory() {
		LocalPlayer player = MainUtil.client.player;
		if (player == null)
			return false;
		return player.hasInfiniteMaterials();
	}

	public static void setPreviousCursorStack(AbstractContainerMenu handler, ItemStack item) {
		handler.remoteCarried.force(item);
	}

	public static ContainerInput getActionType(ServerboundContainerClickPacket packet) {
		return packet.containerInput();
	}

	public static int getButton(ServerboundContainerClickPacket packet) {
		return (int) packet.buttonNum();
	}

	public static int getSlot(ServerboundContainerClickPacket packet) {
		return (int) packet.slotNum();
	}

	public static List<ItemStack> getContents(ClientboundContainerSetContentPacket packet) {
		return packet.items();
	}

	public static int getSyncId(ClientboundContainerSetContentPacket packet) {
		return packet.stateId();
	}

	public static EntityType<?> getBoatEntityType(BoatItem boat) {
		return TypedEntityData.getType(new ItemStack(boat));
	}

	public static Item getBoatItem(EntityType<?> entityType, CompoundTag nbt) {
		for (Item item : MVRegistry.ITEM) {
			if (item instanceof BoatItem boat && entityType == getBoatEntityType(boat))
				return item;
		}
		throw new IllegalStateException("Unknown boat entity type: " + EntityType.getKey(entityType));
	}

}
