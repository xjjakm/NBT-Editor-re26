package com.luneruniverse.minecraft.mod.nbteditor.multiversion.shaders;

import java.util.Map;

public class MVVertexFormat {
	
	public static MVVertexFormat of(Map<String, MVVertexFormatElement> elements) {
		return new MVVertexFormat(MVVertexFormat_of.of(elements));
	}
	
	private final Object value;
	
	private MVVertexFormat(Object value) {
		this.value = value;
	}
	
	public Object getInternalValue() {
		return value;
	}
	
}
