package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.world.item.ItemStackTemplate;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import java.util.function.Function;

public class MVTextEvents {
	
	public static class ClickAction<T> {
		private static final Function<String, Optional<URI>> parseUri = valueStr -> {
			try {
				return Optional.of(new URI(valueStr));
			} catch (URISyntaxException e) {
				return Optional.empty();
			}
		};
		private static final Function<String, Optional<String>> parseStr = Optional::of;
		private static final Function<String, Optional<String>> parseCmd = valueStr -> valueStr.chars().allMatch(c -> MVMisc.isValidChar((char) c)) ? Optional.of(valueStr) : Optional.empty();
		private static final Function<String, Optional<Integer>> parsePage = valueStr -> {
			try {
				int page = Integer.parseInt(valueStr);
				if (page >= 1)
					return Optional.of(page);
			} catch (NumberFormatException e) {}
			return Optional.empty();
		};
		private static final Function<String, Optional<Holder<Dialog>>> parseDialog = s->{

			Gson gson = new Gson();
			var s2 = gson.fromJson(s,JsonObject.class);
            var s3 =  Dialog.CODEC.fieldOf("dialog").codec().decode(JsonOps.INSTANCE, s2).result();
            return s3.map(Pair::getFirst);
        };
		public static final ClickAction<URI> OPEN_URL = new ClickAction<>("open_url", ClickEvent.Action.OPEN_URL, parseUri, ClickEvent.OpenUrl::uri, ClickEvent.OpenUrl::new);
		public static final ClickAction<String> OPEN_FILE = new ClickAction<>("open_file", ClickEvent.Action.OPEN_FILE, parseStr, ClickEvent.OpenFile::path, ClickEvent.OpenFile::new);
		public static final ClickAction<String> RUN_COMMAND = new ClickAction<>("run_command", ClickEvent.Action.RUN_COMMAND, parseCmd, ClickEvent.RunCommand::command, ClickEvent.RunCommand::new);
		public static final ClickAction<String> SUGGEST_COMMAND = new ClickAction<>("suggest_command", ClickEvent.Action.SUGGEST_COMMAND, parseCmd, ClickEvent.SuggestCommand::command, ClickEvent.SuggestCommand::new);
		public static final ClickAction<Integer> CHANGE_PAGE = new ClickAction<>("change_page", ClickEvent.Action.CHANGE_PAGE, parsePage, ClickEvent.ChangePage::page, ClickEvent.ChangePage::new);
		public static final ClickAction<String> COPY_TO_CLIPBOARD = new ClickAction<>("copy_to_clipboard", ClickEvent.Action.COPY_TO_CLIPBOARD, parseStr, ClickEvent.CopyToClipboard::value, ClickEvent.CopyToClipboard::new);
		public static final ClickAction<Holder<Dialog>> SHOW_DIALOG = new ClickAction<>("show_dialog", ClickEvent.Action.SHOW_DIALOG, parseDialog, ClickEvent.ShowDialog::dialog, ClickEvent.ShowDialog::new);
		public static final ClickAction<String> CUSTOM = new ClickAction<>("copy_to_clipboard", ClickEvent.Action.CUSTOM, parseStr, ClickEvent.CopyToClipboard::value, ClickEvent.CopyToClipboard::new);

		public static final ClickAction<?>[] VALUES = new ClickAction<?>[] {OPEN_URL, OPEN_FILE, RUN_COMMAND, SUGGEST_COMMAND, CHANGE_PAGE, COPY_TO_CLIPBOARD};

		public static ClickAction<?> fromName(String name) {
			for (ClickAction<?> action : VALUES) {
				if (action.getName().equals(name))
					return action;
			}
			throw new IllegalArgumentException("Invalid ClickAction name: " + name);
		}
		
		public static ClickAction<?> getAction(ClickEvent event) {
			return switch (event.action()) {
				case OPEN_URL -> OPEN_URL;
				case OPEN_FILE -> OPEN_FILE;
				case RUN_COMMAND -> RUN_COMMAND;
				case SUGGEST_COMMAND -> SUGGEST_COMMAND;
                case CHANGE_PAGE -> CHANGE_PAGE;
				case COPY_TO_CLIPBOARD -> COPY_TO_CLIPBOARD;
				case SHOW_DIALOG -> SHOW_DIALOG;
				case CUSTOM -> CUSTOM;
            };
		}
		
		private final String name;
		private final ClickEvent.Action action;
		private final Function<String, Optional<T>> parser;
		private final Function<ClickEvent, T> getter;
		private final Function<T, ClickEvent> constructor;
		
		@SuppressWarnings("unchecked")
		private <E extends ClickEvent> ClickAction(String name, ClickEvent.Action action, Function<String, Optional<T>> parser, Function<E, T> getter, Function<T, ClickEvent> constructor) {
			this.name = name;
			this.action = action;
			this.parser = parser;
			this.getter = (Function<ClickEvent, T>) getter;
			this.constructor = constructor;
		}
		
		public String getName() {
			return name;
		}
		
		public Optional<T> parseValue(String valueStr) {
			return parser.apply(valueStr);
		}
		
		public String getStringifiedValue(ClickEvent event) {
			return getter.apply(event).toString();
		}
		public Optional<T> getValue(ClickEvent event) {
			return parseValue(getStringifiedValue(event));
		}
		
		public ClickEvent newEvent(T value) {
			return constructor.apply(value);
		}
		public Optional<ClickEvent> newEventParse(String valueStr) {
			return parseValue(valueStr).map(this::newEvent);
		}
	}
	
	public static class HoverAction<T> {
		public static final HoverAction<Component> SHOW_TEXT = new HoverAction<>("show_text", net.minecraft.network.chat.HoverEvent.Action.SHOW_TEXT, HoverEvent.ShowText::value, HoverEvent.ShowText::new);
		public static final HoverAction<ItemStackTemplate> SHOW_ITEM = new HoverAction<>("show_item", net.minecraft.network.chat.HoverEvent.Action.SHOW_ITEM, HoverEvent.ShowItem::item, HoverEvent.ShowItem::new);
		public static final HoverAction<HoverEvent.EntityTooltipInfo> SHOW_ENTITY = new HoverAction<>("show_entity", net.minecraft.network.chat.HoverEvent.Action.SHOW_ENTITY, HoverEvent.ShowEntity::entity, HoverEvent.ShowEntity::new);
		public static final HoverAction<?>[] VALUES = new HoverAction<?>[] {SHOW_TEXT, SHOW_ITEM, SHOW_ENTITY};
		
		public static HoverAction<?> fromName(String name) {
			for (HoverAction<?> action : VALUES) {
				if (action.getName().equals(name))
					return action;
			}
			throw new IllegalArgumentException("Invalid HoverAction name: " + name);
		}
		
		public static HoverAction<?> getAction(HoverEvent event) {
			return switch (event.action()) {
				case SHOW_TEXT -> SHOW_TEXT;
				case SHOW_ITEM -> SHOW_ITEM;
				case SHOW_ENTITY -> SHOW_ENTITY;
			};
		}
		
		private final String name;
		private final net.minecraft.network.chat.HoverEvent.Action action;
		private final Function<HoverEvent, T> getter;
		private final Function<T, HoverEvent> constructor;
		
		@SuppressWarnings("unchecked")
		private <E extends HoverEvent> HoverAction(String name, net.minecraft.network.chat.HoverEvent.Action action, Function<E, T> getter, Function<T, HoverEvent> constructor) {
			this.name = name;
			this.action = action;
			this.getter = (Function<HoverEvent, T>) getter;
			this.constructor = constructor;
		}
		
		public String getName() {
			return name;
		}
		
		public Optional<T> parseValue(String valueStr) {
			return newEventParse(valueStr).map(this::getValue);
		}
		
		@SuppressWarnings("unchecked")
		public T getValue(HoverEvent event) {
			return getter.apply(event);
		}
		public String getStringifiedValue(HoverEvent event) {
			CompoundTag nbt = (CompoundTag) MVMisc.result(HoverEvent.CODEC.encodeStart(NbtOps.INSTANCE, event)).orElseThrow();
			if (this == SHOW_TEXT)
				return nbt.get("value").toString();
			nbt.remove("action");
			return nbt.toString();
		}
		
		public HoverEvent newEvent(T value) {
			return constructor.apply(value);
		}
		public Optional<HoverEvent> newEventParse(String valueStr) {
			Tag valueNbt;
			try {
				valueNbt = TagParser.create(NbtOps.INSTANCE).parseFully(valueStr);
			} catch (CommandSyntaxException e) {
				return Optional.empty();
			}
			
			CompoundTag nbt = new CompoundTag();
			nbt.putString("action", name);
			if (this == SHOW_TEXT)
				nbt.put("value", valueNbt);
			else if (valueNbt instanceof CompoundTag valueNbtCompound)
				nbt.merge(valueNbtCompound);
			else
				return Optional.empty();
			
			return MVMisc.result(HoverEvent.CODEC.parse(NbtOps.INSTANCE, nbt));
		}
	}
	
}
