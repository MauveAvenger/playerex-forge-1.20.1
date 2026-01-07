package com.github.gygax.playerex.init;

import com.github.gygax.playerex.api.ExAPI;
import com.github.gygax.playerex.api.Util;
import com.github.gygax.playerex.api.attribute.IPlayerAttributes;
import com.github.gygax.playerex.api.attribute.PlayerAttributes;
import com.github.gygax.playerex.init.capability.AddPlayerAttributes;
import com.github.gygax.playerex.init.capability.SyncPlayerAttributes;
import com.github.gygax.playerex.init.container.PlayerAttributesContainer;
import com.github.gygax.playerex.init.container.SwitchScreens;
import com.github.gygax.playerex.util.CommonConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = ExAPI.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Registry {

	/** Network instance. */
	public static final SimpleChannel NETWORK = NetworkRegistry.newSimpleChannel(
		new ResourceLocation(ExAPI.MODID, "main"),
		() -> "1",
		"1"::equals,
		"1"::equals
	);

	/** DeferredRegister for menu types. */
	public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ExAPI.MODID);

	/** Static identifier for the player attributes container type. */
	public static final RegistryObject<MenuType<PlayerAttributesContainer>> ATTRIBUTES_CONTAINER = MENUS.register("attributes",
		() -> new MenuType<>(PlayerAttributesContainer::new, FeatureFlags.VANILLA_SET));

	/**
	 * Register all DeferredRegisters with the mod event bus.
	 */
	public static void register(IEventBus modEventBus) {
		PlayerAttributes.register(modEventBus);
		MENUS.register(modEventBus);
	}

	@SubscribeEvent
	public static void capSetup(final RegisterCapabilitiesEvent event) {
		event.register(IPlayerAttributes.class);
	}

	/**
	 * Mod initialisation event.
	 */
	@SubscribeEvent
	public static void commonSetup(final net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent par0) {
		NETWORK.registerMessage(0, SwitchScreens.class, SwitchScreens::encode, SwitchScreens::decode, SwitchScreens::handle);
		NETWORK.registerMessage(1, SyncPlayerAttributes.class, SyncPlayerAttributes::encode, SyncPlayerAttributes::decode, SyncPlayerAttributes::handle);
		NETWORK.registerMessage(2, AddPlayerAttributes.class, AddPlayerAttributes::encode, AddPlayerAttributes::decode, AddPlayerAttributes::handle);

		par0.enqueueWork(() -> {
			// Level up gives skill points
			PlayerAttributes.registerAdder(PlayerAttributes.LEVEL.registryName(), (player, attrs, amount) -> {
				attrs.add(player, PlayerAttributes.SKILLPOINTS, amount);
			});

			// Constitution affects health and knockback resistance
			PlayerAttributes.registerAdder(PlayerAttributes.CONSTITUTION.registryName(), (player, attrs, amount) -> {
				if(CommonConfig.COMMON.maxHealth.get()) {
					attrs.add(player, PlayerAttributes.MAX_HEALTH, amount);
				}
				if(CommonConfig.COMMON.knockbackRes.get()) {
					Util.add(attrs, player, PlayerAttributes.KNOCKBACK_RESISTANCE, amount * 0.01D, 1.0D);
				}
			});

			// Strength affects regen, melee damage, and armor
			PlayerAttributes.registerAdder(PlayerAttributes.STRENGTH.registryName(), (player, attrs, amount) -> {
				if(CommonConfig.COMMON.healthRegen.get()) {
					attrs.add(player, PlayerAttributes.HEALTH_REGEN, amount * 0.0005D);
				}
				if(CommonConfig.COMMON.meleeDamage.get()) {
					attrs.add(player, PlayerAttributes.MELEE_DAMAGE, amount * 0.25D);
				}
				if(CommonConfig.COMMON.armor.get()) {
					Util.add(attrs, player, PlayerAttributes.ARMOR, amount * 0.25D, 100D);
				}
			});

			// Dexterity affects ranged damage, attack speed, movement, and crit
			PlayerAttributes.registerAdder(PlayerAttributes.DEXTERITY.registryName(), (player, attrs, amount) -> {
				if(CommonConfig.COMMON.rangedDamage.get()) {
					attrs.add(player, PlayerAttributes.RANGED_DAMAGE, amount * 0.25D);
				}
				if(CommonConfig.COMMON.attackSpeed.get()) {
					Util.add(attrs, player, PlayerAttributes.ATTACK_SPEED, amount * 0.1D, 8.0D);
				}
				if(CommonConfig.COMMON.movementSpeed.get()) {
					Util.add(attrs, player, PlayerAttributes.MOVEMENT_SPEED, amount * 0.004D, 1.0D);
				}
				if(CommonConfig.COMMON.meleeCritDamage.get()) {
					Util.add(attrs, player, PlayerAttributes.MELEE_CRIT_DAMAGE, amount * 0.05D, 10.0D);
				}
			});

			// Intelligence affects regen amp, ranged crit, and lifesteal
			PlayerAttributes.registerAdder(PlayerAttributes.INTELLIGENCE.registryName(), (player, attrs, amount) -> {
				if(CommonConfig.COMMON.healthRegenAmp.get()) {
					Util.add(attrs, player, PlayerAttributes.HEALTH_REGEN_AMP, amount * 0.01D, 10.0D);
				}
				if(CommonConfig.COMMON.rangedCritDamage.get()) {
					Util.add(attrs, player, PlayerAttributes.RANGED_CRIT_DAMAGE, amount * 0.05D, 10.0D);
				}
				if(CommonConfig.COMMON.lifesteal.get()) {
					Util.add(attrs, player, PlayerAttributes.LIFESTEAL, amount * 0.02D, 10.0D);
				}
			});

			// Luckiness affects luck, crit chances, and evasion
			PlayerAttributes.registerAdder(PlayerAttributes.LUCKINESS.registryName(), (player, attrs, amount) -> {
				if(CommonConfig.COMMON.luck.get()) {
					attrs.add(player, PlayerAttributes.LUCK, amount);
				}
				if(CommonConfig.COMMON.meleeCritChance.get()) {
					Util.add(attrs, player, PlayerAttributes.MELEE_CRIT_CHANCE, amount * 0.02D, 1.0D);
				}
				if(CommonConfig.COMMON.rangedCritChance.get()) {
					Util.add(attrs, player, PlayerAttributes.RANGED_CRIT_CHANCE, amount * 0.02D, 1.0D);
				}
				if(CommonConfig.COMMON.evasion.get()) {
					Util.add(attrs, player, PlayerAttributes.EVASION, amount * 0.02D, 1.0D);
				}
			});

			// Clamp health when max health changes
			PlayerAttributes.registerAdder(PlayerAttributes.MAX_HEALTH.registryName(), (player, attrs, amount) -> {
				if(player.getHealth() > player.getMaxHealth()) {
					player.setHealth(player.getMaxHealth());
				}
			});

			// Modifiers for equipment-based attribute changes
			PlayerAttributes.registerModifier(PlayerAttributes.CONSTITUTION.registryName(), (player, applier, modifier) -> {
				if(CommonConfig.COMMON.maxHealth.get()) {
					applier.apply(player, PlayerAttributes.MAX_HEALTH, modifier);
				}
				if(CommonConfig.COMMON.knockbackRes.get()) {
					Util.apply(applier, player, PlayerAttributes.KNOCKBACK_RESISTANCE, modifier, 0.01D, 1.0D);
				}
			});

			PlayerAttributes.registerModifier(PlayerAttributes.STRENGTH.registryName(), (player, applier, modifier) -> {
				if(CommonConfig.COMMON.healthRegen.get()) {
					Util.apply(applier, player, PlayerAttributes.HEALTH_REGEN, modifier, 0.0005D);
				}
				if(CommonConfig.COMMON.meleeDamage.get()) {
					Util.apply(applier, player, PlayerAttributes.MELEE_DAMAGE, modifier, 0.25D);
				}
				if(CommonConfig.COMMON.armor.get()) {
					Util.apply(applier, player, PlayerAttributes.ARMOR, modifier, 0.25D, 100D);
				}
			});

			PlayerAttributes.registerModifier(PlayerAttributes.DEXTERITY.registryName(), (player, applier, modifier) -> {
				if(CommonConfig.COMMON.rangedDamage.get()) {
					Util.apply(applier, player, PlayerAttributes.RANGED_DAMAGE, modifier, 0.25D);
				}
				if(CommonConfig.COMMON.attackSpeed.get()) {
					Util.apply(applier, player, PlayerAttributes.ATTACK_SPEED, modifier, 0.1D, 8.0D);
				}
				if(CommonConfig.COMMON.movementSpeed.get()) {
					Util.apply(applier, player, PlayerAttributes.MOVEMENT_SPEED, modifier, 0.004D, 1.0D);
				}
				if(CommonConfig.COMMON.meleeCritDamage.get()) {
					Util.apply(applier, player, PlayerAttributes.MELEE_CRIT_DAMAGE, modifier, 0.05D, 10.0D);
				}
			});

			PlayerAttributes.registerModifier(PlayerAttributes.INTELLIGENCE.registryName(), (player, applier, modifier) -> {
				if(CommonConfig.COMMON.healthRegenAmp.get()) {
					Util.apply(applier, player, PlayerAttributes.HEALTH_REGEN_AMP, modifier, 0.01D, 10.0D);
				}
				if(CommonConfig.COMMON.rangedCritDamage.get()) {
					Util.apply(applier, player, PlayerAttributes.RANGED_CRIT_DAMAGE, modifier, 0.05D, 10.0D);
				}
				if(CommonConfig.COMMON.lifesteal.get()) {
					Util.apply(applier, player, PlayerAttributes.LIFESTEAL, modifier, 0.02D, 10.0D);
				}
			});

			PlayerAttributes.registerModifier(PlayerAttributes.LUCKINESS.registryName(), (player, applier, modifier) -> {
				if(CommonConfig.COMMON.luck.get()) {
					applier.apply(player, PlayerAttributes.LUCK, modifier);
				}
				if(CommonConfig.COMMON.meleeCritChance.get()) {
					Util.apply(applier, player, PlayerAttributes.MELEE_CRIT_CHANCE, modifier, 0.02D, 1.0D);
				}
				if(CommonConfig.COMMON.rangedCritChance.get()) {
					Util.apply(applier, player, PlayerAttributes.RANGED_CRIT_CHANCE, modifier, 0.02D, 1.0D);
				}
				if(CommonConfig.COMMON.evasion.get()) {
					Util.apply(applier, player, PlayerAttributes.EVASION, modifier, 0.02D, 1.0D);
				}
			});

			PlayerAttributes.registerModifier(PlayerAttributes.MAX_HEALTH.registryName(), (player, applier, modifier) -> {
				if(player.getHealth() > player.getMaxHealth()) {
					player.setHealth(player.getMaxHealth());
				}
			});
		});
	}
}
