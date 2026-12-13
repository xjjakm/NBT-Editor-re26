package com.luneruniverse.minecraft.mod.nbteditor.multiversion.commands.mixin;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.ParseContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.lang.ScopedValue.CallableOp;

@Mixin(CommandBox.class)
public interface CommandBoxAccessor {
	@Accessor("dispatcher")
	CommandDispatcher<?> nbteditor$getDispatcher();
	
	@Invoker("runWithParseContext")
	static <T> T nbteditor$runWithParseContext(CallableOp<T, RuntimeException> action, ParseContext context) {
		throw new AssertionError();
	}
}
