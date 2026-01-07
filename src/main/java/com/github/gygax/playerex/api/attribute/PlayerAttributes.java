package com.github.gygax.playerex.api.attribute;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

import org.apache.logging.log4j.util.TriConsumer;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableListMultimap;
import com.google.common.collect.Multimap;

import com.github.gygax.playerex.api.ExAPI;
import com.github.gygax.playerex.api.Limit;
import com.github.gygax.playerex.api.TriFunction;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Use this to refer to player attributes and to register new ones and to register adders.
 */
public class PlayerAttributes {
	private static final List<IPlayerAttribute> ATTRIBUTES = new ArrayList<IPlayerAttribute>();
	private static final Multimap<ResourceLocation, TriConsumer<Player, IPlayerAttributes, Double>> ADD_CONSUMERS = ArrayListMultimap.create();
	private static final Multimap<ResourceLocation, TriConsumer<Player, TriFunction<Player, IPlayerAttribute, AttributeModifier, IPlayerAttributes>, AttributeModifier>> MOD_CONSUMERS = ArrayListMultimap.create();

	// DeferredRegister for custom attributes
	public static final DeferredRegister<Attribute> ATTRIBUTE_REGISTRY = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, ExAPI.MODID);

	// Data/internal tracking attributes
	public static final IPlayerAttribute EXPERIENCE = registerDataAttribute("experience", UUID.fromString("b5ff159c-5968-46f7-8bce-b1536a57c1ff"), Limit.none());
	public static final IPlayerAttribute LEVEL = registerDataAttribute("level", UUID.fromString("c76e5f55-a45a-435b-974e-c41fb357e32f"), Limit.none());
	public static final IPlayerAttribute SKILLPOINTS = registerDataAttribute("skillpoints", UUID.fromString("694d1ce6-e270-48ed-a38f-a6e561a56b7b"), Limit.none());

	// Core D&D stats
	public static final IPlayerAttribute CONSTITUTION = registerCustomAttribute("constitution", UUID.fromString("7bf2cca9-ea8b-41d2-8aaf-3aa7b2808a0b"), Limit.hold(1D, 1D, 10D, 0.7D));
	public static final IPlayerAttribute STRENGTH = registerCustomAttribute("strength", UUID.fromString("ebae169d-7c82-4170-bb81-cd5bff7e3e8d"), Limit.hold(1D, 1D, 10D, 0.8D));
	public static final IPlayerAttribute DEXTERITY = registerCustomAttribute("dexterity", UUID.fromString("71999133-e76e-4b48-a722-8a3d774ec8f9"), Limit.hold(1D, 1D, 10D, 0.8D));
	public static final IPlayerAttribute INTELLIGENCE = registerCustomAttribute("intelligence", UUID.fromString("17d3dae1-c005-4560-866b-12ecf49007b9"), Limit.hold(1D, 1D, 10D, 0.7D));
	public static final IPlayerAttribute LUCKINESS = registerCustomAttribute("luckiness", UUID.fromString("f0cc3694-6da7-42aa-9b30-57f569489b9f"), Limit.hold(1D, 1D, 10D, 0.7D));

	// Vanilla attribute wrappers
	public static final IPlayerAttribute MAX_HEALTH = registerVanillaAttribute("max_health", UUID.fromString("f62377b7-d349-457a-9fc6-16ea143e0915"), Limit.hold(1D, 1D, 10D, 0.65D), () -> Attributes.MAX_HEALTH);
	public static final IPlayerAttribute ARMOR = registerVanillaAttribute("armor", UUID.fromString("4183dc71-af3f-43b2-92c8-e04aab003df8"), Limit.hold(1D, 1D, 10D, 0.6D), () -> Attributes.ARMOR);
	public static final IPlayerAttribute ARMOR_TOUGHNESS = registerVanillaAttribute("armor_toughness", UUID.fromString("7ecab8f3-c381-48a8-b838-01166ce2a9fe"), Limit.hold(0.5D, 0.5D, 6D, 0.45D), () -> Attributes.ARMOR_TOUGHNESS);
	public static final IPlayerAttribute KNOCKBACK_RESISTANCE = registerVanillaAttribute("knockback_resistance", UUID.fromString("840cfc88-09ec-470c-9cf1-632a5b006bda"), Limit.hold(0.01D, 0.01D, 0.25D, 0.5D), () -> Attributes.KNOCKBACK_RESISTANCE);
	public static final IPlayerAttribute MOVEMENT_SPEED = registerVanillaAttribute("movement_speed", UUID.fromString("70e02e84-e55b-4452-bed6-d7ec9141b95b"), Limit.hold(0.004D, 0.004D, 0.1D, 0.35D), () -> Attributes.MOVEMENT_SPEED);
	public static final IPlayerAttribute MELEE_DAMAGE = registerVanillaAttribute("melee_damage", UUID.fromString("608ce27e-c0ad-41c0-af72-0e14bdef431b"), Limit.hold(0.25D, 0.25D, 4D, 0.5D), () -> Attributes.ATTACK_DAMAGE);
	public static final IPlayerAttribute ATTACK_SPEED = registerVanillaAttribute("attack_speed", UUID.fromString("a27f0fc8-e975-4220-bd0a-4f045933fc13"), Limit.hold(0.25D, 0.25D, 2D, 0.6D), () -> Attributes.ATTACK_SPEED);
	public static final IPlayerAttribute LUCK = registerVanillaAttribute("luck", UUID.fromString("7b35348d-4266-4ec0-9980-30a51fcd4c67"), Limit.hold(1D, 1D, 10D, 0.5D), () -> Attributes.LUCK);

	// Forge attribute wrappers
	public static final IPlayerAttribute GRAVITY = registerForgeAttribute("gravity", UUID.fromString("1c1e3b0c-665f-462a-a38d-205e61003ec1"), Limit.hold(0.002D, 0.002D, 0.06D, 0.05D), ForgeMod.ENTITY_GRAVITY);
	public static final IPlayerAttribute REACH_DISTANCE = registerForgeAttribute("block_reach", UUID.fromString("c4eab154-b99d-496d-8fe9-2fd47daa7cb0"), Limit.hold(0.5D, 0.5D, 2D, 0.2D), ForgeMod.BLOCK_REACH);
	public static final IPlayerAttribute SWIM_SPEED = registerForgeAttribute("swim_speed", UUID.fromString("0f7b2e3f-fab9-4b97-9fb0-7d3ab53b0ef7"), Limit.hold(0.1D, 0.1D, 1D, 0.35D), ForgeMod.SWIM_SPEED);

	// Custom derived attributes
	public static final IPlayerAttribute HEALTH_REGEN = registerCustomAttribute("health_regen", UUID.fromString("b1a380bf-48d6-4057-9715-1da2d1b79577"), Limit.hold(0.0005D, 0.0005D, 0.005D, 0.5D), 0D, -Integer.MAX_VALUE, Integer.MAX_VALUE);
	public static final IPlayerAttribute HEALTH_REGEN_AMP = registerCustomAttribute("health_regen_amp", UUID.fromString("f702b7d7-b8b4-4fdf-955e-f7b0e9fe081d"), Limit.hold(0.01D, 0.01D, 0.25D, 0.4D));
	public static final IPlayerAttribute DAMAGE_REDUCTION = registerCustomAttribute("damage_reduction", UUID.fromString("c22f250c-4e40-4a3e-b231-c3f437be0103"), Limit.hold(0.01D, 0.01D, 0.25D, 0.3D), 0D, -Integer.MAX_VALUE, 1D);
	public static final IPlayerAttribute FIRE_RESISTANCE = registerCustomAttribute("fire_resistance", UUID.fromString("d90270ad-239b-41d8-9bbd-427babaa2daa"), Limit.hold(0.01D, 0.01D, 0.25D, 0.7D), 0D, -Integer.MAX_VALUE, 1D);
	public static final IPlayerAttribute LAVA_RESISTANCE = registerCustomAttribute("lava_resistance", UUID.fromString("06aa25a0-3e7e-4e96-8b1a-47ff35d89fe6"), Limit.hold(0.01D, 0.01D, 0.25D, 0.6D), 0D, -Integer.MAX_VALUE, 1D);
	public static final IPlayerAttribute EXPLOSION_RESISTANCE = registerCustomAttribute("explosion_resistance", UUID.fromString("839ea2e1-cc06-4513-896a-d5e6ed946e64"), Limit.hold(0.01D, 0.01D, 0.25D, 0.6D), 0D, -Integer.MAX_VALUE, 1D);
	public static final IPlayerAttribute FALLING_RESISTANCE = registerCustomAttribute("falling_resistance", UUID.fromString("712ddd97-57e1-4816-b5bb-bcb063c778c9"), Limit.hold(0.01D, 0.01D, 0.25D, 0.4D), 0D, -Integer.MAX_VALUE, 1D);
	public static final IPlayerAttribute POISON_RESISTANCE = registerCustomAttribute("poison_resistance", UUID.fromString("e5435bd0-075e-4609-a147-6c18050f652c"), Limit.hold(0.01D, 0.01D, 0.25D, 0.5D), 0D, -Integer.MAX_VALUE, 1D);
	public static final IPlayerAttribute WITHER_RESISTANCE = registerCustomAttribute("wither_resistance", UUID.fromString("6d95c602-edef-4b2e-9c00-1ccdda1ab979"), Limit.hold(0.01D, 0.01D, 0.25D, 0.4D), 0D, -Integer.MAX_VALUE, 1D);
	public static final IPlayerAttribute DROWNING_RESISTANCE = registerCustomAttribute("drowning_resistance", UUID.fromString("ec3adb01-5bea-4f98-aeb0-848e71441c71"), Limit.hold(0.01D, 0.01D, 0.25D, 0.4D), 0D, -Integer.MAX_VALUE, 1D);
	public static final IPlayerAttribute MELEE_CRIT_DAMAGE = registerCustomAttribute("melee_crit_damage", UUID.fromString("6ac065ba-47d0-4393-9053-4ebfa232ebbc"), Limit.hold(0.05D, 0.05D, 0.3D, 0.4D));
	public static final IPlayerAttribute MELEE_CRIT_CHANCE = registerCustomAttribute("melee_crit_chance", UUID.fromString("e0a8db40-8680-4b66-a81c-44dfa7520d8a"), Limit.hold(0.01D, 0.01D, 0.25D, 0.3D), 0D, 0D, 1D);
	public static final IPlayerAttribute EVASION = registerCustomAttribute("evasion", UUID.fromString("6618d0f3-9312-4399-8aa1-6829202685e9"), Limit.hold(0.01D, 0.01D, 0.5D, 0.3D), 0D, 0D, 1D);
	public static final IPlayerAttribute RANGED_DAMAGE = registerCustomAttribute("ranged_damage", UUID.fromString("a5e9b729-49c8-4f26-b37b-782e581edae3"), Limit.hold(0.25D, 0.25D, 4D, 0.5D));
	public static final IPlayerAttribute RANGED_CRIT_DAMAGE = registerCustomAttribute("ranged_crit_damage", UUID.fromString("2c05461a-48f5-4806-af14-4d3c1229eede"), Limit.hold(0.05D, 0.05D, 0.3D, 0.4D));
	public static final IPlayerAttribute RANGED_CRIT_CHANCE = registerCustomAttribute("ranged_crit_chance", UUID.fromString("e1cc6b06-5667-4df7-8298-350f2a6c6f4b"), Limit.hold(0.01D, 0.01D, 0.25D, 0.3D), 0D, 0D, 1D);
	public static final IPlayerAttribute LIFESTEAL = registerCustomAttribute("lifesteal", UUID.fromString("749e2d1a-687d-45ca-a0f2-1a3bd9460b12"), Limit.hold(0.01D, 0.01D, 0.25D, 0.25D));

	/**
	 * Register the DeferredRegister with the mod event bus.
	 */
	public static void register(IEventBus modEventBus) {
		ATTRIBUTE_REGISTRY.register(modEventBus);
	}

	/**
	 * Registers a data-only attribute (not synced to game, just for internal tracking).
	 */
	private static IPlayerAttribute registerDataAttribute(String name, UUID uuid, Limit limit) {
		ResourceLocation loc = new ResourceLocation(ExAPI.MODID, name);
		RegistryObject<Attribute> regObj = ATTRIBUTE_REGISTRY.register(name,
			() -> new RangedAttribute("attribute.name.playerex." + name, 0D, 0D, Integer.MAX_VALUE).setSyncable(true));

		IPlayerAttribute attr = new PlayerAttribute(loc, uuid, limit, IPlayerAttribute.Type.DATA, regObj);
		ATTRIBUTES.add(attr);
		return attr;
	}

	/**
	 * Registers a custom PlayerEx attribute with default bounds (0 to MAX_VALUE).
	 */
	private static IPlayerAttribute registerCustomAttribute(String name, UUID uuid, Limit limit) {
		return registerCustomAttribute(name, uuid, limit, 0D, 0D, Integer.MAX_VALUE);
	}

	/**
	 * Registers a custom PlayerEx attribute with specified bounds.
	 */
	private static IPlayerAttribute registerCustomAttribute(String name, UUID uuid, Limit limit, double defaultVal, double min, double max) {
		ResourceLocation loc = new ResourceLocation(ExAPI.MODID, name);
		RegistryObject<Attribute> regObj = ATTRIBUTE_REGISTRY.register(name,
			() -> new RangedAttribute("attribute.name.playerex." + name, defaultVal, min, max).setSyncable(true));

		IPlayerAttribute attr = new PlayerAttribute(loc, uuid, limit, IPlayerAttribute.Type.ALL, regObj);
		ATTRIBUTES.add(attr);
		return attr;
	}

	/**
	 * Wraps a vanilla Minecraft attribute.
	 */
	private static IPlayerAttribute registerVanillaAttribute(String name, UUID uuid, Limit limit, Supplier<Attribute> supplier) {
		ResourceLocation loc = new ResourceLocation(name);
		IPlayerAttribute attr = new PlayerAttribute(loc, uuid, limit, IPlayerAttribute.Type.GAME, supplier);
		ATTRIBUTES.add(attr);
		return attr;
	}

	/**
	 * Wraps a Forge mod attribute.
	 */
	private static IPlayerAttribute registerForgeAttribute(String name, UUID uuid, Limit limit, Supplier<Attribute> supplier) {
		ResourceLocation loc = new ResourceLocation("forge", name);
		IPlayerAttribute attr = new PlayerAttribute(loc, uuid, limit, IPlayerAttribute.Type.GAME, supplier);
		ATTRIBUTES.add(attr);
		return attr;
	}

	/**
	 * Registers an adder method that will be run during(after) {@link IPlayerAttributes#add(Player, IPlayerAttribute, double)}
	 */
	public static void registerAdder(final ResourceLocation par0, final TriConsumer<Player, IPlayerAttributes, Double> par1) {
		ADD_CONSUMERS.put(par0, par1);
	}

	/**
	 * Registers a modifier method that will be run during(after) {@link IPlayerAttributes#applyModifier(Player, IPlayerAttribute, AttributeModifier)}
	 */
	public static void registerModifier(final ResourceLocation par0, final TriConsumer<Player, TriFunction<Player, IPlayerAttribute, AttributeModifier, IPlayerAttributes>, AttributeModifier> par1) {
		MOD_CONSUMERS.put(par0, par1);
	}

	/**
	 * @param par0 RegistryName String : {@link ResourceLocation#toString()}
	 * @return Returns the IPlayerAttribute instance with the input registry name if it exists; if not, returns null.
	 */
	public static IPlayerAttribute fromRegistryName(String par0) {
		for(IPlayerAttribute var : ATTRIBUTES) {
			if(var.toString().equals(par0)) return var;
		}
		return null;
	}

	/**
	 * @return An immutable copy of the ATTRIBUTES list.
	 */
	public static Collection<IPlayerAttribute> attributes() {
		return ImmutableList.copyOf(ATTRIBUTES);
	}

	/**
	 * @return An immutable copy of the ADD_CONSUMERS Multimap.
	 */
	public static Multimap<ResourceLocation, TriConsumer<Player, IPlayerAttributes, Double>> adders() {
		return ImmutableListMultimap.copyOf(ADD_CONSUMERS);
	}

	/**
	 * @return An immutable copy of the MOD_CONSUMERS Multimap.
	 */
	public static Multimap<ResourceLocation, TriConsumer<Player, TriFunction<Player, IPlayerAttribute, AttributeModifier, IPlayerAttributes>, AttributeModifier>> modifiers() {
		return ImmutableListMultimap.copyOf(MOD_CONSUMERS);
	}
}
