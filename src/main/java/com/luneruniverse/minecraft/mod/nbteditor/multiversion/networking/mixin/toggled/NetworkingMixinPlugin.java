package com.luneruniverse.minecraft.mod.nbteditor.multiversion.networking.mixin.toggled;

import com.luneruniverse.minecraft.mod.nbteditor.misc.BasicMixinPlugin;

import java.util.List;

public class NetworkingMixinPlugin extends BasicMixinPlugin {
	
	@Override
	public void addMixins(List<String> output) {
		output.add("toggled.CustomPayload1Mixin");
		output.add("toggled.ConnectionMixin_1_20_5");
	}
	
}
