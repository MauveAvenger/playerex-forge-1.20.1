package com.github.gygax.playerex.client.gui;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.Component;

/**
 * Similar to ImageButton, but with some modifications specific to the needs of this object.
 */
public class TexturedButton extends AbstractButton {
	private AbstractContainerScreen<?> parentScreen;
	private BiConsumer<AbstractContainerScreen<?>, Integer> pressFunction;
	private Consumer<AbstractButton> simplePressFunction;
	private int textureLat, textureLon, additionalData;

	/**
	 * Constructor with additional data.
	 */
	public TexturedButton(final AbstractContainerScreen<?> par0, final int par1, final int par2, int par3, int par4, final int par5, final int par6, final int par7, final BiConsumer<AbstractContainerScreen<?>, Integer> par8) {
		super(par0.getGuiLeft() + par1, par0.getGuiTop() + par2, par3, par4, Component.empty());

		this.parentScreen = par0;
		this.textureLat = par5;
		this.textureLon = par6;
		this.additionalData = par7;
		this.pressFunction = par8;
		this.simplePressFunction = null;
	}

	/**
	 * Simple constructor for basic buttons.
	 */
	public TexturedButton(final AbstractContainerScreen<?> par0, final int par1, final int par2, int par3, int par4, final int par5, final int par6, final Consumer<AbstractButton> onPress) {
		super(par0.getGuiLeft() + par1, par0.getGuiTop() + par2, par3, par4, Component.empty());

		this.parentScreen = par0;
		this.textureLat = par5;
		this.textureLon = par6;
		this.additionalData = 0;
		this.pressFunction = null;
		this.simplePressFunction = onPress;
	}

	public int getAdditionalData() {
		return this.additionalData;
	}

	@Override
	public void onPress() {
		if (this.pressFunction != null) {
			this.pressFunction.accept(this.parentScreen, this.additionalData);
		} else if (this.simplePressFunction != null) {
			this.simplePressFunction.accept(this);
		}
	}

	@Override
	public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		RenderSystem.disableDepthTest();

		int var1 = this.textureLon;

		if (this.active) {
			if (this.isHovered) {
				var1 += this.height;
			}
		} else {
			var1 += (2 * this.height);
		}

		guiGraphics.blit(PlayerAttributesScreen.GUI, this.getX(), this.getY(), this.textureLat, var1, this.width, this.height);

		RenderSystem.enableDepthTest();
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput narrationOutput) {
		this.defaultButtonNarrationText(narrationOutput);
	}
}
