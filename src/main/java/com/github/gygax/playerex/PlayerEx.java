package com.github.gygax.playerex;

import com.github.gygax.playerex.api.ExAPI;
import com.github.gygax.playerex.client.ClientConfig;
import com.github.gygax.playerex.init.Registry;
import com.github.gygax.playerex.util.CommonConfig;
import com.github.gygax.playerex.util.IProxy;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ExAPI.MODID)
public class PlayerEx {

	/** Proxy instance to get side specific methods. */
	public static final IProxy PROXY = DistExecutor.safeRunForDist(
		() -> com.github.gygax.playerex.client.ClientProxy::new,
		() -> com.github.gygax.playerex.util.ServerProxy::new
	);

	public PlayerEx() {
		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

		// Register configs
		ModLoadingContext.get().registerConfig(Type.COMMON, CommonConfig.COMMON_SPEC);
		ModLoadingContext.get().registerConfig(Type.CLIENT, ClientConfig.CLIENT_SPEC);

		// Register all DeferredRegisters
		Registry.register(modEventBus);
	}
}
