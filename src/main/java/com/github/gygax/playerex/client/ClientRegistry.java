package com.github.gygax.playerex.client;

import org.lwjgl.glfw.GLFW;

import com.github.gygax.playerex.api.ExAPI;
import com.github.gygax.playerex.api.client.ClientReg;
import com.github.gygax.playerex.client.gui.DefaultPage;
import com.github.gygax.playerex.client.gui.PlayerAttributesScreen;
import com.github.gygax.playerex.client.gui.ResistancePage;
import com.github.gygax.playerex.init.Registry;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ExAPI.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientRegistry {
	public static final KeyMapping HUD = new KeyMapping(
		"key." + ExAPI.MODID + ".hud",
		KeyConflictContext.IN_GAME,
		InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_LEFT_ALT),
		"PlayerEx"
	);

	@SubscribeEvent
	public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
		event.register(HUD);
	}

	@SubscribeEvent
	public static void clientSetup(final FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			MenuScreens.register(Registry.ATTRIBUTES_CONTAINER.get(), PlayerAttributesScreen::new);
			ClientReg.registerPage(DefaultPage.REGISTRY_NAME, new DefaultPage());
			ClientReg.registerPage(ResistancePage.REGISTRY_NAME, new ResistancePage());
		});
	}

	public static void updateHudState() {
		// TODO: Implement HUD overlay toggle for 1.20.1
		// The OverlayRegistry system was replaced with RegisterGuiOverlaysEvent
	}
}
