package com.luneruniverse.minecraft.mod.nbteditor.screens.widgets;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.*;
import com.luneruniverse.minecraft.mod.nbteditor.screens.OverlayScreen;
import com.luneruniverse.minecraft.mod.nbteditor.screens.OverlaySupportingScreen;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2fStack;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class ImageToLoreWidget extends GroupWidget implements InitializableOverlay<Screen> {
	
	public static List<Component> imageToLore(BufferedImage img, int width, int height) {
		img = MainUtil.scaleImage(img, width, height);
		List<Component> output = new ArrayList<>();
		for (int line = 0; line < height; line++) {
			EditableText lineText = TextInst.literal("").styled(style -> style.withItalic(false));
			for (int i = 0; i < width; i++) {
				final int color = img.getRGB(i, line) & 0xFFFFFF;
				lineText.append(TextInst.literal("█").styled(style -> style.withColor(color)));
			}
			output.add(lineText);
		}
		return output;
	}
	
	public static boolean openImportFiles(List<Path> paths, BiConsumer<File, List<Component>> loreConsumers, Runnable onDone) {
		Map<File, BufferedImage> imgs = new LinkedHashMap<>();
		for (Path path : paths) {
			File file = path.toFile();
			try {
				BufferedImage img = ImageIO.read(file);
				if (img != null)
					imgs.put(file, img);
			} catch (IOException e) {}
		}
		if (imgs.isEmpty())
			return false;
		
		OverlayScreen.setOverlayOrScreen(new ImageToLoreWidget(optional -> {
			OverlaySupportingScreen.setOverlayStatic(null);
			
			if (optional.isEmpty())
				return;
			ImageToLoreOptions options = optional.get();
			
			imgs.forEach((file, img) -> {
				int width = img.getWidth();
				int height = img.getHeight();
				if (options.width() != null && options.height() != null) {
					width = options.width();
					height = options.height();
				} else if (options.width() != null) {
					height = (int) ((double) options.width() / width * height);
					width = options.width();
				} else if (options.height() != null) {
					width = (int) ((double) options.height() / height * width);
					height = options.height();
				}
				
				loreConsumers.accept(file, imageToLore(img, width, height));
			});
			
			onDone.run();
		}), 500, true);
		
		return true;
	}
	
	public static record ImageToLoreOptions(Integer width, Integer height) {}
	
	private final Consumer<Optional<ImageToLoreOptions>> optionsConsumer;
	private final Font textRenderer;
	private int width;
	private int height;
	private NamedTextFieldWidget imgWidth;
	private NamedTextFieldWidget imgHeight;
	
	public ImageToLoreWidget(Consumer<Optional<ImageToLoreOptions>> optionsConsumer) {
		this.optionsConsumer = optionsConsumer;
		this.textRenderer = MainUtil.client.font;
	}
	
	@Override
	public void init(Screen parent, int width, int height) {
		clearWidgets();
		
		this.width = width;
		this.height = height;
		
		String prevImgWidth = (imgWidth == null ? null : imgWidth.getValue());
		String prevImgHeight = (imgHeight == null ? null : imgHeight.getValue());
		
		imgWidth = addWidget(new NamedTextFieldWidget(width / 2 - 102, height / 2 - 18, 100, 16)
				.name(TextInst.translatable("nbteditor.img_to_lore.width")));
		imgHeight = addWidget(new NamedTextFieldWidget(width / 2 + 2, height / 2 - 18, 100, 16)
				.name(TextInst.translatable("nbteditor.img_to_lore.height")));
		
		//imgWidth.setFilter(MainUtil.intPredicate(1, Integer.MAX_VALUE, true));
		//imgHeight.setFilter(MainUtil.intPredicate(1, Integer.MAX_VALUE, true));
		
		if (prevImgWidth != null)
			imgWidth.setValue(prevImgWidth);
		if (prevImgHeight != null)
			imgHeight.setValue(prevImgHeight);
		
		addWidget(MVMisc.newButton(width / 2 - 102, height / 2 + 2, 100, 20, ScreenTexts.DONE, _ -> optionsConsumer.accept(Optional.of(new ImageToLoreOptions(
                MainUtil.parseOptionalInt(imgWidth.getValue()), MainUtil.parseOptionalInt(imgHeight.getValue()))))));
		addWidget(MVMisc.newButton(width / 2 + 2, height / 2 + 2, 100, 20, ScreenTexts.CANCEL, _ -> optionsConsumer.accept(Optional.empty())));
	}
	
	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
	    extractRenderState(MVDrawableHelper.getMatrices(graphics), graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
	}
	public void extractRenderState(Matrix3x2fStack matrices, int mouseX, int mouseY, float delta) {
		MVDrawableHelper.renderBackground(MainUtil.client.gui.screen(), MVDrawableHelper.getDrawContext(matrices), mouseX, mouseY, delta);
		super.extractRenderState(matrices, mouseX, mouseY, delta);
		MVDrawableHelper.drawCenteredTextWithShadow(matrices, textRenderer, TextInst.translatable("nbteditor.img_to_lore"),
				width / 2, height / 2 - textRenderer.lineHeight - 22, -1);
		MainUtil.renderLogo(matrices);
	}
	
	@Override
	public boolean keyPressed(KeyEvent keyInput) {
		int keyCode = keyInput.key();
		if (keyCode == InputConstants.KEY_ESCAPE) {
			OverlaySupportingScreen.setOverlayStatic(null);
			return true;
		}
		if (keyCode == InputConstants.KEY_RETURN) {
			optionsConsumer.accept(Optional.of(new ImageToLoreOptions(
					MainUtil.parseOptionalInt(imgWidth.getValue()), MainUtil.parseOptionalInt(imgHeight.getValue()))));
			return true;
		}
		
		return super.keyPressed(keyInput);
	}
	
}
