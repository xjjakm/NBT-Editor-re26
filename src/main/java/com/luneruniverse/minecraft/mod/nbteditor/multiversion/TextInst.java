package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import com.google.gson.JsonParseException;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import com.luneruniverse.minecraft.mod.nbteditor.util.TextUtil;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import org.jetbrains.annotations.Nullable;

public class TextInst {
	
	public static Component of(String msg) {
		return Component.nullToEmpty(msg);
	}
	public static EditableText literal(String msg) {
		return new EditableText(Component.literal(msg));
	}
	public static EditableText translatable(String key, Object... args) {
		return new EditableText(Component.translatableEscape(key, args));
	}
	
	public static EditableText copy(Component text) {
		return new EditableText(text.copy());
	}
	public static EditableText copyContentOnly(Component text) {
		return new EditableText(text.plainCopy());
	}
	
	public static EditableText bracketed(Component text) {
		return translatable("chat.square_brackets", text);
	}
	
	
	/**
	 * <strong>CONSIDER USING {@link TextUtil#fromStringSafely(String, boolean)}</strong>
	 */
	public static @Nullable Component fromString(String str, boolean eitherFormat) throws IllegalArgumentException {
		IllegalArgumentException wrapper;
		try {
			return fromSNbt(str);
		} catch (CommandSyntaxException | NbtFormatException e) {
			wrapper = new IllegalArgumentException("Failed to parse text");
			wrapper.addSuppressed(e);
			if (!eitherFormat)
				throw wrapper;
		}
		
		try {
			return fromJson(str);
		} catch (JsonParseException e) {
			wrapper.addSuppressed(e);
			throw wrapper;
		}
	}
	public static String toString(Component text) throws IllegalArgumentException {
		try {
			return toSNbt(text);
		} catch (NbtFormatException | JsonParseException e) {
			throw new IllegalArgumentException("Failed to stringify text", e);
		}
	}
	
	public static @Nullable Component fromMinecraft(Tag mc) throws IllegalArgumentException {
		try {
			return fromNbt(mc);
		} catch (NbtFormatException | JsonParseException e) {
			throw new IllegalArgumentException("Failed to parse text", e);
		}
	}
	public static Tag toMinecraft(Component text) throws IllegalArgumentException {
		try {
			return toNbt(text);
		} catch (NbtFormatException | JsonParseException e) {
			throw new IllegalArgumentException("Failed to stringify text", e);
		}
	}
	
	/**
	 * <strong>CONSIDER USING {@link TextUtil#fromSNbtSafely(String)}</strong>
	 */
	public static Component fromSNbt(String snbt) throws CommandSyntaxException, NbtFormatException {
		return fromNbt(MVMisc.parseNbt(snbt));
	}
	public static String toSNbt(Component text) throws NbtFormatException {
		return toNbt(text).toString();
	}
	
	/**
	 * <strong>CONSIDER USING {@link TextUtil#fromJsonSafely(String)}</strong>
	 */
	public static String textToJson(Component text) {
		Tag t = ComponentSerialization.CODEC.encodeStart((MainUtil.client.getConnection() == null ? VanillaRegistries.createWorldLookup() : MainUtil.client.getConnection().registryAccess()).createSerializationContext(NbtOps.INSTANCE),text).result().orElse(new CompoundTag());
		return t.toString();
	}
	public static Component asText(String textString) {
		if(textString.startsWith("'")) textString = textString.substring(1,textString.length()-1);
		String compoundString = "{a:" + textString + "}";
		try {
			CompoundTag nbt = TagParser.parseCompoundFully(compoundString);
			Tag textNbt = nbt.get("a");
			return ComponentSerialization.CODEC.decode((MainUtil.client.getConnection() == null ? VanillaRegistries.createWorldLookup() : MainUtil.client.getConnection().registryAccess()).createSerializationContext(NbtOps.INSTANCE),textNbt).getOrThrow().getFirst();
		} catch (Exception e) {}
		return null;
	}

	public static @Nullable Component fromJson(String json) throws JsonParseException {
		return asText(json);
	}

	public static String toJson(Component text) throws JsonParseException {
		return textToJson(text);
	}
	
	public static Component fromNbt(Tag nbt) throws NbtFormatException {
		return Attempt.ofResult(ComponentSerialization.CODEC.parse(NbtOps.INSTANCE, nbt)).getSuccessOrThrow(NbtFormatException::new);
	}
	public static Tag toNbt(Component text) throws NbtFormatException {
		return Attempt.ofResult(ComponentSerialization.CODEC.encodeStart(NbtOps.INSTANCE, text)).getSuccessOrThrow(NbtFormatException::new);
	}
	
}
