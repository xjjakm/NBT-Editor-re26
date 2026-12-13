package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import com.mojang.renderpearl.backend.opengl.GlStateManager;

import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.function.Supplier;

public class MVGlStateManager {
	
	private static final boolean OPEN_GL = true;
	
	private static final Supplier<Class<?>> platform_GlStateManager =
			Reflection.getOptionalClass("com.mojang.blaze3d.platform.GlStateManager");
	
	private static final Supplier<Reflection.MethodInvoker> GlStateManager__disableCull =
			Reflection.getOptionalMethod(platform_GlStateManager, () -> "_disableCull", () -> MethodType.methodType(void.class));
	public static void _disableCull() {
		if (OPEN_GL)
			return; // Only used by the legacy <=1.19.4 render path
		GlStateManager__disableCull.get().invoke(null);
	}
	
	private static final Supplier<Reflection.MethodInvoker> GlStateManager__enableCull =
			Reflection.getOptionalMethod(platform_GlStateManager, () -> "_enableCull", () -> MethodType.methodType(void.class));
	public static void _enableCull() {
		if (OPEN_GL)
			return; // Only used by the legacy <=1.19.4 render path
		GlStateManager__enableCull.get().invoke(null);
	}
	
	private static final Supplier<Reflection.MethodInvoker> GlStateManager__disableDepthTest =
			Reflection.getOptionalMethod(platform_GlStateManager, () -> "_disableDepthTest", () -> MethodType.methodType(void.class));
	public static void _disableDepthTest() {
		if (OPEN_GL)
			return; // Only used by the legacy <=1.19.4 render path
		GlStateManager__disableDepthTest.get().invoke(null);
	}
	
	private static final Supplier<Reflection.MethodInvoker> GlStateManager__enableDepthTest =
			Reflection.getOptionalMethod(platform_GlStateManager, () -> "_enableDepthTest", () -> MethodType.methodType(void.class));
	public static void _enableDepthTest() {
		if (OPEN_GL)
			return; // Only used by the legacy <=1.19.4 render path
		GlStateManager__enableDepthTest.get().invoke(null);
	}
	
	private static final Supplier<Reflection.MethodInvoker> GlStateManager__colorMask =
			Reflection.getOptionalMethod(platform_GlStateManager, () -> "_colorMask", () -> MethodType.methodType(void.class, boolean.class, boolean.class, boolean.class, boolean.class));
	public static void _colorMask(boolean red, boolean green, boolean blue, boolean alpha) {
		if (OPEN_GL)
			return; // Only used by the legacy <=1.19.4 render path
		GlStateManager__colorMask.get().invoke(null, red, green, blue, alpha);
	}
	
	private static final Supplier<Class<?>> GlStateManager$ScissorTestState = Reflection.getOptionalClass("com.mojang.blaze3d.platform.GlStateManager$class_5518");
	private static final Supplier<Class<?>> GlStateManager$CapabilityTracker = Reflection.getOptionalClass("com.mojang.blaze3d.platform.GlStateManager$class_1018");
	private static final Supplier<Reflection.FieldReference> GlStateManager_SCISSOR =
			Reflection.getOptionalField(platform_GlStateManager, () -> "SCISSOR", () -> "Lcom/mojang/blaze3d/platform/GlStateManager$class_5518;");
	private static final Supplier<Reflection.FieldReference> GlStateManager$ScissorTestState_capState =
			Reflection.getOptionalField(GlStateManager$ScissorTestState, () -> "field_26840", () -> "Lcom/mojang/blaze3d/platform/GlStateManager$class_1018;");
	private static final Supplier<Reflection.FieldReference> GlStateManager$CapabilityTracker_state =
			Reflection.getOptionalField(GlStateManager$CapabilityTracker, () -> "field_5051", () -> "Z");
	public static boolean isScissorEnabled() {
		if (OPEN_GL) {
			try {
				Field scissorField = GlStateManager.class.getDeclaredField("SCISSOR");
				scissorField.setAccessible(true);
				Object scissorState = scissorField.get(null);
				Field modeField = scissorState.getClass().getDeclaredField("mode");
				modeField.setAccessible(true);
				Object booleanState = modeField.get(scissorState);
				Field enabledField = booleanState.getClass().getDeclaredField("enabled");
				enabledField.setAccessible(true);
				return enabledField.getBoolean(booleanState);
			} catch (Exception e) {
				return true;
			}
		}
		else
			return GlStateManager$CapabilityTracker_state.get().get(GlStateManager$ScissorTestState_capState.get().get(GlStateManager_SCISSOR.get().get(null)));
	}
	
}
