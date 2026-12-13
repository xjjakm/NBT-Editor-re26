package com.luneruniverse.minecraft.mod.nbteditor.multiversion.commands.mixin.client;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.commands.ClientCommandInternals;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.commands.ClientCommandManager;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.commands.FabricClientCommandSource;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.commands.mixin.CommandBoxAccessor;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonPacketListenerImpl.class)
abstract class ClientCommonPacketListenerMixin {
	@Shadow
	protected SuggestionBox commandSuggestions;
	
	@SuppressWarnings({"unchecked", "rawtypes"})
	@Inject(method = "handleCommands", at = @At("RETURN"))
	private void onOnCommandTree(ClientboundCommandsPacket packet, CallbackInfo info) {
		ClientCommandManager.lastCommandPacket = packet;
		// Add the commands to the vanilla dispatcher for completion.
		// It's done here because both the server and the client commands have
		// to be in the same dispatcher and completion results.
		CommandDispatcher<FabricClientCommandSource> dispatcher =
				(CommandDispatcher<FabricClientCommandSource>) (CommandDispatcher) ((CommandBoxAccessor) commandSuggestions).nbteditor$getDispatcher();
		FabricClientCommandSource source = (FabricClientCommandSource) Minecraft.getInstance().getConnection().getSuggestionsProvider();
		ClientCommandInternals.addCommands(dispatcher, source);
	}
}
