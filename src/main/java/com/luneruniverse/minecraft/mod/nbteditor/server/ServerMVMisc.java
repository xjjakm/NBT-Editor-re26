package com.luneruniverse.minecraft.mod.nbteditor.server;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.Reflection;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;

import java.lang.invoke.MethodType;
import java.util.Collection;
import java.util.function.Supplier;

public class ServerMVMisc {
	
	public static void sendS2CPacket(ServerPlayer player, Packet<?> packet) {
		player.connection.send(packet);
	}
	
	public static boolean isInstanceOfVehicleInventory(MenuProvider factory) {
		return factory instanceof ContainerEntity;
	}
	
	private static final Supplier<Reflection.MethodInvoker> PacketDecoder_decode =
			Reflection.getOptionalMethod(() -> Reflection.getClass("net.minecraft.class_9141"), () -> "decode", () -> MethodType.methodType(Object.class, Object.class));
	@SuppressWarnings("unchecked")
	public static <T> T packetCodecDecode(Object codec, Object buf) {
		return (T) PacketDecoder_decode.get().invoke(codec, buf);
	}
	private static final Supplier<Reflection.MethodInvoker> PacketEncoder_encode =
			Reflection.getOptionalMethod(() -> Reflection.getClass("net.minecraft.class_9142"), () -> "encode", () -> MethodType.methodType(void.class, Object.class, Object.class));
	public static void packetCodecEncode(Object codec, Object buf, Object value) {
		PacketEncoder_encode.get().invoke(codec, buf, value);
	}
	
	public static Entity createEntity(EntityType<?> entityType, Level world) {
		return entityType.create(world, EntitySpawnReason.COMMAND);
	}
	
	public static boolean hasPermissionLevel(Player player, int level) {
		if (player instanceof ServerPlayer) {
			return player.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.byId(level)));
		}
		
		// Client player (LocalPlayer): in 26.2 the client's PermissionSet is only synced by the integrated
		// server when publishing to LAN or toggling allow-commands, so it usually stays NO_PERMISSIONS.
		// Query the integrated server directly; on multiplayer the client cannot know the permission level.
		if (NBTEditorServer.IS_DEDICATED)
			return false;
		IntegratedServer server = MainUtil.client.getSingleplayerServer();
		if (server == null)
			return false;
		return server.getProfilePermissions(player.nameAndId())
				.hasPermission(new Permission.HasCommandLevel(PermissionLevel.byId(level)));
	}
	
	public static <T extends Comparable<T>> Collection<T> getValues(Property<T> property) {
		return property.getPossibleValues();
	}
	
}
