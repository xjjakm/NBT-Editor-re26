package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.ItemTagReferences;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.specific.data.Enchants;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

public class MVEnchantments {
	
	public static final boolean DATA_PACK_ENCHANTMENTS = true;
	
	@SuppressWarnings("unchecked")
	private static Enchantment getEnchantment(String field) {
		Object output = Reflection.getField(Enchantments.class, field,
				DATA_PACK_ENCHANTMENTS ? "Lnet/minecraft/resources/ResourceKey;" : "Lnet/minecraft/class_1887;").get(null);
		if (DATA_PACK_ENCHANTMENTS)
			return MVRegistry.getEnchantmentRegistry().get(((ResourceKey<Enchantment>) output).identifier());
		return (Enchantment) output;
	}
	
	public static final Enchantment LOYALTY = getEnchantment("LOYALTY");
	public static final Enchantment FIRE_ASPECT = getEnchantment("FIRE_ASPECT");
	
	public static boolean isCursed(Enchantment enchant) {
		return MVRegistry.getEnchantmentRegistry().getInternalValue().wrapAsHolder(enchant).is(EnchantmentTags.CURSE);
	}
	
	public static void addEnchantment(ItemStack item, Enchantment enchant, int level) {
		Enchants enchants = ItemTagReferences.ENCHANTMENTS.get(item);
		// Find a serializable Holder.Reference instead of relying on wrapAsHolder
		// which may return Holder.Direct and cause "can't be serialized to a value"
		Registry<Enchantment> registry = MVRegistry.getEnchantmentRegistry().getInternalValue();
		Holder<Enchantment> holder = registry.getResourceKey(enchant)
				.flatMap(registry::get)
				.map(h -> (Holder<Enchantment>) h)
				.orElseGet(() -> registry.wrapAsHolder(enchant));
		enchants.addEnchant(holder, level);
		ItemTagReferences.ENCHANTMENTS.set(item, enchants);
	}
	
	public static Component getEnchantmentName(Enchantment enchant) {
		ChatFormatting color = (isCursed(enchant) ? ChatFormatting.RED : ChatFormatting.GRAY);
		MutableComponent output = enchant.description().copy();
		ComponentUtils.mergeStyles(output, Style.EMPTY.withColor(color));
		return output;
	}
	
}
