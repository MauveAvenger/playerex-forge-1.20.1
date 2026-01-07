package com.github.gygax.playerex.init;

import com.github.gygax.playerex.api.ExAPI;
import com.github.gygax.playerex.api.attribute.IPlayerAttribute;
import com.github.gygax.playerex.api.attribute.IPlayerAttributes;
import com.github.gygax.playerex.api.attribute.PlayerAttributes;
import com.github.gygax.playerex.init.capability.AttributesCapability;
import com.github.gygax.playerex.init.capability.CapabilityProvider;
import com.github.gygax.playerex.util.CommonConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

@Mod.EventBusSubscriber(modid = ExAPI.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class EventHandler {

	/**
	 * Initialises the config to the game.
	 */
	private static void init(final Player player) {
		if (player == null) return;
		if (player.level().isClientSide) return;

		ExAPI.playerAttributes(player).ifPresent(attrs -> {
			CompoundTag tag = attrs.write();

			if (!tag.getBoolean("Initialised")) {
				attrs.add(player, PlayerAttributes.CONSTITUTION, CommonConfig.COMMON.constitution.get().doubleValue());
				attrs.add(player, PlayerAttributes.STRENGTH, CommonConfig.COMMON.strength.get().doubleValue());
				attrs.add(player, PlayerAttributes.DEXTERITY, CommonConfig.COMMON.dexterity.get().doubleValue());
				attrs.add(player, PlayerAttributes.INTELLIGENCE, CommonConfig.COMMON.intelligence.get().doubleValue());
				attrs.add(player, PlayerAttributes.LUCKINESS, CommonConfig.COMMON.luckiness.get().doubleValue());
				attrs.add(player, PlayerAttributes.MAX_HEALTH, (CommonConfig.COMMON.maxHealth.get() ? -20D : CommonConfig.COMMON.constitution.get().doubleValue() - 20D));
				tag.putBoolean("Initialised", true);
			}
		});
	}

	/**
	 * Resets player attributes to default values.
	 */
	public static void reset(final Player player, final boolean full) {
		if (player == null) return;
		if (player.level().isClientSide) return;

		ExAPI.playerAttributes(player).ifPresent(attrs -> {
			if (full) {
				for (IPlayerAttribute attr : PlayerAttributes.attributes()) {
					attrs.forceSet(player, attr, 0);
				}
			}

			attrs.add(player, PlayerAttributes.CONSTITUTION, CommonConfig.COMMON.constitution.get().doubleValue());
			attrs.add(player, PlayerAttributes.STRENGTH, CommonConfig.COMMON.strength.get().doubleValue());
			attrs.add(player, PlayerAttributes.DEXTERITY, CommonConfig.COMMON.dexterity.get().doubleValue());
			attrs.add(player, PlayerAttributes.INTELLIGENCE, CommonConfig.COMMON.intelligence.get().doubleValue());
			attrs.add(player, PlayerAttributes.LUCKINESS, CommonConfig.COMMON.luckiness.get().doubleValue());
			attrs.add(player, PlayerAttributes.MAX_HEALTH, (CommonConfig.COMMON.maxHealth.get() ? -20D : CommonConfig.COMMON.constitution.get().doubleValue() - 20D));
		});
	}

	/**
	 * Updates the values of the player's attributes.
	 */
	public static void update(Player player) {
		if (player == null) return;
		if (player.level().isClientSide) return;

		ExAPI.playerAttributes(player).ifPresent(attrs -> ((AttributesCapability) attrs).update(player));
	}

	/**
	 * Sends packets from the server to the client to sync.
	 */
	public static void sync(Player player) {
		if (player == null) return;
		if (player.level().isClientSide) return;

		ExAPI.playerAttributes(player).ifPresent(attrs -> ((AttributesCapability) attrs).send(player));
	}

	@SubscribeEvent
	public static void serverLoad(final ServerStartingEvent event) {
		ResetCommand.register(event.getServer().getCommands().getDispatcher());
		LevelCommand.register(event.getServer().getCommands().getDispatcher());
	}

	/**
	 * Event for attaching capabilities.
	 */
	@SubscribeEvent
	public static void onCapabilityAttachEntity(final net.minecraftforge.event.AttachCapabilitiesEvent<Entity> event) {
		if (event.getObject() instanceof Player) {
			event.addCapability(new ResourceLocation(ExAPI.MODID, "playerattributes"), new CapabilityProvider());
		}
	}

	// Cache for player attributes on death (capability may not be accessible during clone)
	private static LazyOptional<IPlayerAttributes> lastDiedPlayerAttributes = null;

	@SubscribeEvent
	public static void onPlayerDeath(LivingDeathEvent event) {
		if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
			lastDiedPlayerAttributes = ExAPI.playerAttributes(player);
		}
	}

	@SubscribeEvent
	public static void onPlayerEntityCloned(final net.minecraftforge.event.entity.player.PlayerEvent.Clone event) {
		Player newPlayer = event.getEntity();
		Player oldPlayer = event.getOriginal();

		LazyOptional<IPlayerAttributes> oldAttributes = ExAPI.playerAttributes(oldPlayer).isPresent()
			? ExAPI.playerAttributes(oldPlayer)
			: lastDiedPlayerAttributes;

		if (newPlayer.level().isClientSide) return;

		if (event.isWasDeath() && CommonConfig.COMMON.resetOnDeath.get()) {
			reset(newPlayer, false);
			update(newPlayer);
			sync(newPlayer);
			return;
		}

		try {
			ExAPI.playerAttributes(newPlayer).ifPresent(newAttrs -> {
				oldAttributes.ifPresent(oldAttrs -> {
					newAttrs.read(oldAttrs.write());
				});
			});
		} catch (Exception ignored) {}

		update(newPlayer);
		sync(newPlayer);

		if (event.isWasDeath()) {
			newPlayer.heal(newPlayer.getMaxHealth());
		}
	}

	@SubscribeEvent
	public static void onPlayerChangedDimension(final net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event) {
		update(event.getEntity());
		sync(event.getEntity());
	}

	@SubscribeEvent
	public static void onPlayerRespawn(final net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent event) {
		update(event.getEntity());
		sync(event.getEntity());
	}

	@SubscribeEvent
	public static void onPlayerLoggedIn(final net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
		Player player = event.getEntity();

		init(player);
		update(player);
		sync(player);

		if (player.level().isClientSide) return;

		ExAPI.playerAttributes(player).ifPresent(attrs -> {
			CompoundTag tag = attrs.write();

			if (tag.contains("CurrentHealth")) {
				player.setHealth(tag.getFloat("CurrentHealth"));
			}
		});
	}

	@SubscribeEvent
	public static void onPlayerLoggedOut(final net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
		Player player = event.getEntity();

		if (player.level().isClientSide) return;

		ExAPI.playerAttributes(player).ifPresent(attrs -> {
			CompoundTag tag = attrs.write();
			tag.putFloat("CurrentHealth", player.getHealth());
			attrs.read(tag);
		});
	}

	@SubscribeEvent
	public static void onPlayerEquippedItems(final net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent event) {
		if (!(event.getEntity() instanceof Player player)) return;

		ExAPI.playerAttributes(player).ifPresent(attrs ->
			((AttributesCapability) attrs).putEquipment(event.getSlot(), event.getFrom()));
	}

	@SubscribeEvent
	public static void onPlayerTick(final net.minecraftforge.event.TickEvent.PlayerTickEvent event) {
		Player player = event.player;

		if (player.level().isClientSide) return;

		ExAPI.playerAttributes(player).ifPresent(attrs -> {
			player.heal((float) attrs.get(player, PlayerAttributes.HEALTH_REGEN));

			AttributesCapability cap = (AttributesCapability) attrs;

			for (EquipmentSlot slot : EquipmentSlot.values()) {
				ItemStack current = player.getItemBySlot(slot);
				ItemStack cached = cap.getEquipment(slot);

				if (!ItemStack.matches(current, cached)) {
					cap.putEquipment(slot, current);
					sync(player);
				}
			}
		});
	}

	@SubscribeEvent
	public static void onExperienceProcessed(final net.minecraftforge.event.entity.player.PlayerXpEvent.XpChange event) {
		Player player = event.getEntity();

		if (player.level().isClientSide) return;

		int amount = event.getAmount();
		int toPlayerEx = Math.round((float) amount * CommonConfig.COMMON.experienceSplit.get().floatValue() / 100F);
		int toVanilla = CommonConfig.COMMON.xpGetsSplit.get()
			? Math.round((float) amount * (100F - CommonConfig.COMMON.experienceSplit.get().floatValue()) / 100F)
			: event.getAmount();

		ExAPI.playerAttributes(player).ifPresent(attrs -> {
			attrs.add(player, PlayerAttributes.EXPERIENCE, toPlayerEx);

			float expCoeff = (float) attrs.expCoeff(player);

			if (expCoeff > 0.95F) {
				attrs.add(player, PlayerAttributes.LEVEL, 1);
				attrs.forceSet(player, PlayerAttributes.EXPERIENCE, 0F);
			}
		});

		event.setAmount(toVanilla);
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onHeal(final net.minecraftforge.event.entity.living.LivingHealEvent event) {
		if (event.getEntity() instanceof Player player) {
			if (player.level().isClientSide) return;

			ExAPI.playerAttributes(player).ifPresent(attrs -> {
				event.setAmount(event.getAmount() * (1F + (float) attrs.get(player, PlayerAttributes.HEALTH_REGEN_AMP)));
			});
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onCrit(final net.minecraftforge.event.entity.player.CriticalHitEvent event) {
		Player player = event.getEntity();
		Random rand = new Random();

		if (player.level().isClientSide) return;

		ExAPI.playerAttributes(player).ifPresent(attrs -> {
			event.setDamageModifier(1F + (float) attrs.get(player, PlayerAttributes.MELEE_CRIT_DAMAGE));

			if (rand.nextInt(100) < (int) (100F * (float) attrs.get(player, PlayerAttributes.MELEE_CRIT_CHANCE))) {
				event.setResult(Result.ALLOW);
			} else {
				event.setResult(Result.DENY);
			}
		});
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onLivingHurt(final net.minecraftforge.event.entity.living.LivingHurtEvent event) {
		LivingEntity entity = event.getEntity();

		if (entity instanceof Player player) {
			Random rand = new Random();

			if (player.level().isClientSide) return;

			DamageSource source = event.getSource();

			ExAPI.playerAttributes(player).ifPresent(attrs -> {
				// Fire resistance
				if (source.is(DamageTypeTags.IS_FIRE)) {
					event.setAmount(event.getAmount() * (1F - (float) attrs.get(player, PlayerAttributes.FIRE_RESISTANCE)));
				}

				// Lava uses same fire resistance
				if (source.is(DamageTypeTags.IS_FIRE)) {
					event.setAmount(event.getAmount() * (1F - (float) attrs.get(player, PlayerAttributes.LAVA_RESISTANCE)));
				}

				// Explosion resistance
				if (source.is(DamageTypeTags.IS_EXPLOSION)) {
					event.setAmount(event.getAmount() * (1F - (float) attrs.get(player, PlayerAttributes.EXPLOSION_RESISTANCE)));
				}

				// Poison/magic resistance (magic tag doesn't exist, use bypass armor as proxy)
				// We'll check for specific damage types in 1.20.1

				// Wither resistance - check for wither damage type
				if (source.getMsgId().equals("wither")) {
					event.setAmount(event.getAmount() * (1F - (float) attrs.get(player, PlayerAttributes.WITHER_RESISTANCE)));
				}

				// Drowning resistance
				if (source.is(DamageTypeTags.IS_DROWNING)) {
					event.setAmount(event.getAmount() * (1F - (float) attrs.get(player, PlayerAttributes.DROWNING_RESISTANCE)));
				}

				// Fall damage resistance
				if (source.is(DamageTypeTags.IS_FALL)) {
					event.setAmount(event.getAmount() * (1F - (float) attrs.get(player, PlayerAttributes.FALLING_RESISTANCE)));
				}

				// General damage reduction for bypass-armor attacks
				if (source.is(DamageTypeTags.BYPASSES_ARMOR)) {
					event.setAmount(event.getAmount() * (1F - (float) attrs.get(player, PlayerAttributes.DAMAGE_REDUCTION)));
				}

				// Evasion against projectiles
				if (source.is(DamageTypeTags.IS_PROJECTILE)) {
					if (rand.nextInt(100) < (int) (100D * (float) attrs.get(player, PlayerAttributes.EVASION))) {
						event.setCanceled(true);
					}
				}
			});
		}

		// Lifesteal for attacking player
		if (event.getSource().getEntity() instanceof Player attacker) {
			ExAPI.playerAttributes(attacker).ifPresent(attrs -> {
				attacker.heal(event.getAmount() * (float) attrs.get(attacker, PlayerAttributes.LIFESTEAL));
			});
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onProjectileImpact(final net.minecraftforge.event.entity.ProjectileImpactEvent event) {
		if (event.getProjectile().getOwner() instanceof Player player && event.getProjectile() instanceof AbstractArrow arrow) {
			Random rand = new Random();

			ExAPI.playerAttributes(player).ifPresent(attrs -> {
				boolean isCrit = rand.nextInt(100) > (int) (100F * attrs.get(player, PlayerAttributes.RANGED_CRIT_CHANCE));
				double damage = arrow.getBaseDamage() + attrs.get(player, PlayerAttributes.RANGED_DAMAGE);

				arrow.setCritArrow(isCrit);
				arrow.setBaseDamage(isCrit ? (damage * (1D + attrs.get(player, PlayerAttributes.RANGED_CRIT_DAMAGE))) : damage);
			});
		}
	}
}
