package com.github.gygax.playerex.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.mojang.blaze3d.systems.RenderSystem;

import com.github.gygax.playerex.api.ExAPI;
import com.github.gygax.playerex.api.client.ClientReg;
import com.github.gygax.playerex.api.client.Page;
import com.github.gygax.playerex.client.ClientConfig;
import com.github.gygax.playerex.init.Registry;
import com.github.gygax.playerex.init.container.PlayerAttributesContainer;
import com.github.gygax.playerex.init.container.SwitchScreens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;

public class PlayerAttributesScreen extends AbstractContainerScreen<PlayerAttributesContainer> {

	/** Main GUI resources. */
	public static final ResourceLocation GUI = new ResourceLocation(ExAPI.MODID, "textures/gui/gui.png");

	/** Tab resources. */
	public static final ResourceLocation TAB = new ResourceLocation(ExAPI.MODID, "textures/gui/tab.png");

	private static final int[][] TAB_LOCATIONS = new int[][] {{0, -28}, {32, -28}, {61, -28}, {90, -28}, {119, -28}, {148, -28}, {3, 162}, {32, 162}, {61, 162}, {90, 162}, {119, 162}, {148, 162}};

	private List<Page> pages = new ArrayList<Page>();
	private Page activePage;

	public PlayerAttributesScreen(final PlayerAttributesContainer par0, final Inventory par1, final Component par2) {
		super(par0, par1, par2);

		this.pages.add(0, ClientReg.getPage(DefaultPage.REGISTRY_NAME));
		this.activePage = this.pages.get(0);

		Stream<Page> var0 = ClientReg.pageRegistry().stream().filter(var -> var != DefaultPage.REGISTRY_NAME).map(ClientReg::getPage);
		List<Page> var1 = var0.collect(Collectors.toList());

		var1.forEach(var -> {
			if (this.pages.size() < 12) {
				this.pages.add(var);
			}
		});
		var0.close();
	}

	public Page getPage(int par0) {
		return this.pages.get(par0);
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		this.renderBackground(guiGraphics);

		super.render(guiGraphics, mouseX, mouseY, partialTick);

		this.activePage.render(guiGraphics, mouseX, mouseY, partialTick);
		this.renderables.forEach(renderable -> {
			if (renderable instanceof PageButton button) {
				if (button.isHovered(mouseX, mouseY)) {
					guiGraphics.renderTooltip(this.font, getPage(button.additionalData()).getTitle(), mouseX, mouseY);
				}
			}
		});
	}

	@Override
	protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
		this.activePage.drawGuiContainerForegroundLayer(guiGraphics, mouseX, mouseY);
	}

	@Override
	protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
		int var0 = this.leftPos;
		int var1 = (this.height - this.imageHeight) / 2;

		guiGraphics.blit(GUI, var0, var1, 0, 0, this.imageWidth, this.imageHeight);
		this.activePage.drawGuiContainerBackgroundLayer(guiGraphics, partialTick, mouseX, mouseY);
	}

	@Override
	public void renderBackground(GuiGraphics guiGraphics) {
		super.renderBackground(guiGraphics);
	}

	@Override
	protected void init() {
		super.init();

		this.addRenderableWidget(new TexturedButton(this, ClientConfig.CLIENT.guiButtonX.get(), ClientConfig.CLIENT.guiButtonY.get(), 14, 13, 190, 0, -1, (var0, var1) -> {
			Registry.NETWORK.sendToServer(new SwitchScreens(true));
			InventoryScreen var2 = new InventoryScreen(Minecraft.getInstance().player);
			Minecraft.getInstance().setScreen(var2);
		}));

		if (this.pages.size() > 1) {
			for (int var = 0; var < this.pages.size(); var++) {
				this.addRenderableWidget(new PageButton(this, TAB_LOCATIONS[var][0], TAB_LOCATIONS[var][1], 28, 32, (var % 6) * 28, (var < 6 ? 0 : 64), var, (var0, var1) -> {
					this.activePage = getPage(var1);
					this.activePage.init(this.minecraft, this, this.width, this.height);
					this.renderables.forEach(var2 -> {
						if (var2 instanceof PageButton) {
							((PageButton) var2).active = true;
						}
					});

					for (Page var2 : this.pages) {
						if (var2 != this.activePage) {
							for (AbstractWidget var3 : var2.getButtonList()) {
								var3.visible = false;
							}
						}
					}

					for (AbstractWidget var2 : this.activePage.getButtonList()) {
						var2.visible = true;
					}
				}));
			}
		}

		this.activePage.init(this.minecraft, this, this.width, this.height);

		for (AbstractWidget var : this.activePage.getButtonList()) {
			this.addRenderableWidget(var);
		}
	}
}
