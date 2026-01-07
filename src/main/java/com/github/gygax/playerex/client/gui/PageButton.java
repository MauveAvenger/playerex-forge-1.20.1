package com.github.gygax.playerex.client.gui;

import java.util.function.BiConsumer;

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
public class PageButton extends AbstractButton {
	private PlayerAttributesScreen parentScreen;
	private BiConsumer<AbstractContainerScreen<?>, Integer> pressFunction;
	private int textureLat, textureLon, additionalData;

	/**
	 * Constructor.
	 */
	public PageButton(final AbstractContainerScreen<?> par0, final int par1, final int par2, int par3, int par4, final int par5, final int par6, final int par7, final BiConsumer<AbstractContainerScreen<?>, Integer> par8) {
		super(par0.getGuiLeft() + par1, par0.getGuiTop() + par2, par3, par4, Component.empty());

		this.parentScreen = (PlayerAttributesScreen) par0;
		this.textureLat = par5;
		this.textureLon = par6;
		this.additionalData = par7;
		this.pressFunction = par8;
		this.active = (par7 != 0);
	}

	public boolean isHovered(int par0, int par1) {
		return (par0 >= this.getX() && par1 >= this.getY() && par0 < this.getX() + this.width && par1 < this.getY() + this.height);
	}

	public int additionalData() {
		return this.additionalData;
	}

	@Override
	public void onPress() {
		this.pressFunction.accept(this.parentScreen, this.additionalData);
		this.active = false;
	}

	@Override
	public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		RenderSystem.disableDepthTest();

		guiGraphics.blit(PlayerAttributesScreen.TAB, this.getX(), this.getY(), this.textureLat, this.active ? this.textureLon : (this.textureLon + 32), this.width, this.height);

		RenderSystem.enableDepthTest();

		guiGraphics.renderItem(this.parentScreen.getPage(this.additionalData).displayStack(), this.getX() + 6, this.getY() + (this.additionalData < 6 ? 8 : 6));
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput narrationOutput) {
		this.defaultButtonNarrationText(narrationOutput);
	}
}
