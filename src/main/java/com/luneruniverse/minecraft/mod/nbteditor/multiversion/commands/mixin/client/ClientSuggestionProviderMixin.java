/*
 * Copyright (c) 2016, 2017, 2018, 2019 FabricMC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.luneruniverse.minecraft.mod.nbteditor.multiversion.commands.mixin.client;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.commands.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientSuggestionContext;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ClientSuggestionContext.class)
abstract class ClientSuggestionProviderMixin implements FabricClientCommandSource {
	@Override
	public void sendFeedback(Component message) {
		Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(message);
	}
	
	@Override
	public void sendError(Component message) {
		Minecraft.getInstance().gui.hud.getChat()
				.addClientSystemMessage(Component.empty().append(message).withStyle(ChatFormatting.RED));
	}
	
	@Override
	public Minecraft getClient() {
		return Minecraft.getInstance();
	}
	
	@Override
	public LocalPlayer getPlayer() {
		return Minecraft.getInstance().player;
	}
	
	@Override
	public Entity getEntity() {
		return getPlayer();
	}
	
	@Override
	public Vec3 getPosition() {
		LocalPlayer player = getPlayer();
		return player == null ? Vec3.ZERO : player.position();
	}
	
	@Override
	public Vec2 getRotation() {
		LocalPlayer player = getPlayer();
		return player == null ? Vec2.ZERO : new Vec2(player.getXRot(), player.getYRot());
	}
	
	@Override
	public ClientLevel getWorld() {
		return Minecraft.getInstance().level;
	}
	
	@Override
	public Object getMeta(String key) {
		return null;
	}
}
