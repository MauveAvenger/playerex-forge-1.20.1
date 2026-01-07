package com.github.gygax.playerex.client.gui;

import com.github.gygax.playerex.api.ExAPI;
import com.github.gygax.playerex.client.ClientRegistry;
import com.github.gygax.playerex.init.Registry;
import com.github.gygax.playerex.init.container.SwitchScreens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client-side event handler for PlayerEx.
 * Note: HUD overlay rendering needs to be reimplemented for 1.20.1 using RegisterGuiOverlaysEvent.
 */
@Mod.EventBusSubscriber(modid = ExAPI.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEventHandler {

	@SubscribeEvent
	public static void onGuiInitPost(final ScreenEvent.Init.Post event) {
		if (event.getScreen() instanceof InventoryScreen screen) {
			// Add button to switch to PlayerEx attributes screen
			event.addListener(new TexturedButton(
				screen,
				screen.getGuiLeft() + 125,
				screen.getGuiTop() + 22,
				12, 12, 0, 0,
				(button) -> {
					Registry.NETWORK.sendToServer(new SwitchScreens(false));
				}
			));
		}
	}

	@SubscribeEvent
	public static void onKeyInput(final net.minecraftforge.client.event.InputEvent.Key event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;

		// Handle HUD toggle key
		if (ClientRegistry.HUD.consumeClick()) {
			// TODO: Toggle HUD visibility
		}
	}
}
