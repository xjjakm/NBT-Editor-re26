package com.luneruniverse.minecraft.mod.nbteditor.integrations;

import com.luneruniverse.minecraft.mod.nbteditor.localnbt.LocalBlock;
import com.luneruniverse.minecraft.mod.nbteditor.localnbt.LocalEntity;
import com.luneruniverse.minecraft.mod.nbteditor.localnbt.LocalItem;
import com.luneruniverse.minecraft.mod.nbteditor.localnbt.LocalNBT;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVMisc;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.manager.NBTManagers;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.mt1006.nbtac.autocomplete.SuggestionManager;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class NBTAutocompleteIntegration extends Integration {
	
	public static final Optional<NBTAutocompleteIntegration> INSTANCE = Integration.getOptional(NBTAutocompleteIntegration::new);
	
	private static StringRange shiftRange(StringRange range, int shift) {
		return new StringRange(range.getStart() + shift, range.getEnd() + shift);
	}
	private static Suggestion shiftSuggestion(Suggestion suggestion, int shift) {
		Suggestion shiftedSuggestion = new Suggestion(shiftRange(suggestion.getRange(), shift), suggestion.getText(), suggestion.getTooltip());
		// 2.0.1: subtextMap 改名为 dataMap（值类型变为 CustomSuggestion.Data，put/remove 仍兼容）
		SuggestionManager.dataMap.put(shiftedSuggestion, SuggestionManager.dataMap.remove(suggestion));
		return shiftedSuggestion;
	}
	
	private NBTAutocompleteIntegration() {}
	
	@Override
	public String getModId() {
		// 旧版本 mod id 为 "nbt_ac"，2.0.1+ 改为 "nbtac"（无下划线）
		return "nbt_ac";
	}
	
	// 新版 mod id 检测结果缓存（isLoaded override 用）
	private Boolean newIdLoaded;
	
	@Override
	public boolean isLoaded() {
		// 先匹配旧 mod id "nbt_ac"
		if (super.isLoaded()) return true;
		// 再匹配 2.0.1+ 的新 mod id "nbtac"
		if (newIdLoaded == null) {
			newIdLoaded = FabricLoader.getInstance().getAllMods().stream()
					.anyMatch(mod -> mod.getMetadata().getId().equals("nbtac"));
		}
		return newIdLoaded;
	}
	
	private CompletableFuture<Suggestions> getSuggestions(String type, Identifier id, Tag nbt, List<String> path, String key, String value, int cursor, Collection<String> otherTags) {
		if (value != null && otherTags != null)
			throw new IllegalArgumentException("Both value and otherTags can't be non-null at the same time!");
		if (key == null && value == null)
			throw new IllegalArgumentException("Both key and value can't be null at the same time!");
		
		boolean components = NBTManagers.COMPONENTS_EXIST && type.equals("item");
		
		boolean nextTagAllowed;
		if (value == null) {
			key = key.substring(0, cursor);
			nextTagAllowed = false;
		} else {
			nextTagAllowed = (cursor < value.length());
			value = value.substring(0, cursor);
		}
		
		if (key != null && (key.contains("{") || key.contains("[")))
			return new SuggestionsBuilder("", 0).buildFuture();
		
		StringBuilder pathBuilder = new StringBuilder();
		boolean firstKey = true;
		if (nbt != null) {
			for (String piece : path) {
				if (nbt instanceof CompoundTag compound) {
					if (firstKey && components) {
						pathBuilder.append('[');
						pathBuilder.append(piece);
						pathBuilder.append('=');
					} else {
						pathBuilder.append('{');
						pathBuilder.append(escapeKey(piece));
						pathBuilder.append(':');
					}
					nbt = compound.get(piece);
				} else if (nbt instanceof ListTag list) {
					pathBuilder.append('[');
					nbt = list.get(Integer.parseInt(piece));
				} else
					return new SuggestionsBuilder("", 0).buildFuture();
				firstKey = false;
			}
		}
		int fieldStart = pathBuilder.length();
		if (key != null) {
			if (nbt instanceof CompoundTag) {
				if (firstKey && components)
					pathBuilder.append('[');
				else
					pathBuilder.append('{');
			} else if (nbt instanceof ListTag)
				pathBuilder.append('[');
			else
				return new SuggestionsBuilder("", 0).buildFuture();
			fieldStart = pathBuilder.length();
			
			if (nbt instanceof CompoundTag) {
				if (firstKey && components)
					pathBuilder.append(key);
				else {
					String escapedKey = escapeKey(key);
					pathBuilder.append(key.equals(escapedKey) ? key : escapedKey.substring(0, escapedKey.length() - 1));
				}
			}
			
			if (value != null) {
				if (nbt instanceof CompoundTag) {
					if (firstKey && components)
						pathBuilder.append('=');
					else
						pathBuilder.append(':');
					fieldStart = pathBuilder.length();
				}
				pathBuilder.append(value);
			}
		} else {
			if (firstKey && components) {
				pathBuilder.append("[container=[{item:{id:\"" + id + "\",components:");
				fieldStart = pathBuilder.length();
			}
			pathBuilder.append(value);
		}
		String pathStr = pathBuilder.toString();
		
		String suggestionId = type + "/" + id;
		final int fieldStartFinal = fieldStart;
		final String valueFinal = value;
		final boolean firstKeyFinal = firstKey;
		return loadFromName(suggestionId, pathStr, components).thenApply(suggestions -> {
			List<Suggestion> shiftedSuggestions = suggestions.getList().stream()
					.filter(suggestion ->
							!(suggestion.getText().isEmpty()) &&
							!(valueFinal == null && suggestion.getText().contains(":")) &&
							!(valueFinal == null && firstKeyFinal && components && suggestion.getText().contains("{")) &&
							!(!nextTagAllowed && (suggestion.getText().contains(",") || suggestion.getText().contains("}"))) &&
							!(otherTags != null && otherTags.contains(suggestion.getText())))
					.map(suggestion -> {
						suggestion = shiftSuggestion(suggestion, -fieldStartFinal);
						if (firstKeyFinal && components) {
							if (suggestion.getText().endsWith("=")) {
								String newText = suggestion.getText().substring(0, suggestion.getText().length() - 1);
								if (otherTags.contains(newText) || otherTags.contains(MainUtil.addNamespace(newText)))
									return null;
								suggestion = new Suggestion(suggestion.getRange(), newText, suggestion.getTooltip());
							}
						}
						return suggestion;
					})
					.filter(Objects::nonNull)
					.collect(Collectors.toList());
			return new Suggestions(shiftRange(suggestions.getRange(), -fieldStartFinal), shiftedSuggestions);
		});
	}
	private String escapeKey(String key) {
		if (key.isEmpty() || MVMisc.isSimpleName(key))
			return key;
		return StringTag.quoteAndEscape(key);
	}
	private CompletableFuture<Suggestions> loadFromName(String name, String tag, boolean components) {
		if (components) {
			name = name.substring("item/".length());
			int shift = name.length();
			SuggestionsBuilder builder = new SuggestionsBuilder(name + tag, 0);
			ItemParser parser = new ItemParser((MainUtil.client.getConnection() == null ? VanillaRegistries.createWorldLookup() : MainUtil.client.getConnection().registryAccess()));
			CompletableFuture<Suggestions> suggestionsFuture;
			net.minecraft.commands.suggestions.SuggestionContext source =
					MainUtil.client.getConnection().getSuggestionsProvider();
			com.mojang.brigadier.context.CommandContext<net.minecraft.commands.suggestions.SuggestionContext> context =
					new com.mojang.brigadier.context.CommandContext<>(source, name + tag,
							java.util.Map.of(), null, null, java.util.List.of(), null, null, null, false);
			try {
				suggestionsFuture = parser.fillSuggestions(context, builder);
			} catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
				suggestionsFuture = builder.buildFuture();
			}
			return suggestionsFuture.thenApply(suggestions -> new Suggestions(shiftRange(suggestions.getRange(), -shift), suggestions.getList().stream()
                    .map(suggestion -> shiftSuggestion(suggestion, -shift)).collect(Collectors.toList())));
		}
		// 2.0.1: loadFromName(name, input, builder, dispatchImmediately) → get(input, name, builder, suggestPath)
		// 参数顺序交换：旧的 (name, tag) 现在是 (tag, name)
		return SuggestionManager.get(tag, name, new SuggestionsBuilder(tag, 0), false);
	}
	
	public CompletableFuture<Suggestions> getSuggestions(LocalNBT nbt, List<String> path, String key, String value, int cursor, Collection<String> otherTags) {
		if (nbt instanceof LocalItem)
			return getSuggestions("item", nbt.getId(), nbt.getNBT(), path, key, value, cursor, otherTags);
		if (nbt instanceof LocalBlock)
			return getSuggestions("block", nbt.getId(), nbt.getNBT(), path, key, value, cursor, otherTags);
		if (nbt instanceof LocalEntity)
			return getSuggestions("entity", nbt.getId(), nbt.getNBT(), path, key, value, cursor, otherTags);
		return new SuggestionsBuilder("", 0).buildFuture();
	}
	public CompletableFuture<Suggestions> getSuggestions(LocalNBT nbt, List<String> path, String key, String value, int cursor) {
		return getSuggestions(nbt, path, key, value, cursor, null);
	}
	
}
