package com.github.gygax.playerex.client.gui;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import com.github.gygax.playerex.api.ExAPI;
import com.github.gygax.playerex.api.attribute.PlayerAttributes;
import com.github.gygax.playerex.api.client.ClientReg;
import com.github.gygax.playerex.api.client.Page;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.ChatFormatting;


public class ResistancePage extends Page {
	
	/** Registry Name for this page. */
	public static final ResourceLocation REGISTRY_NAME = new ResourceLocation(ExAPI.MODID, "player_resistances");
	private final List<DynamicTextComponent> dynamicTextComponents = new ArrayList<DynamicTextComponent>();
	private final DecimalFormat text = new DecimalFormat("##.##");
	
	private final DynamicTextComponent knockback = new DynamicTextComponent(67, 50, (par0, par1) -> {
		MutableComponent var0 = Component.translatable(ExAPI.MODID + ".attribute.knockback_resistance", text.format(10D * par1.get(par0, PlayerAttributes.KNOCKBACK_RESISTANCE)));
		
		return var0.getString();
	}, (par0, par1) -> {
		List<Component> var0 = new ArrayList<Component>();
		
		var0.add(Component.literal(ChatFormatting.GRAY + I18n.get(ExAPI.MODID + ".attribute.knockback_resistance.alt") + text.format(100D * par1.get(par0, PlayerAttributes.KNOCKBACK_RESISTANCE)) + "%"));
		
		ClientReg.getTooltips(PlayerAttributes.KNOCKBACK_RESISTANCE.registryName()).forEach(var -> var0.add(Component.literal(var.apply(par0, par1))));
		
		return var0;
	});
	private final DynamicTextComponent damage = new DynamicTextComponent(67, 62, (par0, par1) -> {
		MutableComponent var0 = Component.translatable(ExAPI.MODID + ".attribute.damage_reduction", text.format(10D * par1.get(par0, PlayerAttributes.DAMAGE_REDUCTION)));
		
		return var0.getString();
	}, (par0, par1) -> {
		List<Component> var0 = new ArrayList<Component>();
		
		var0.add(Component.literal(ChatFormatting.GRAY + I18n.get(ExAPI.MODID + ".attribute.damage_reduction.alt") + text.format(100D * par1.get(par0, PlayerAttributes.DAMAGE_REDUCTION)) + "%"));
		
		ClientReg.getTooltips(PlayerAttributes.DAMAGE_REDUCTION.registryName()).forEach(var -> var0.add(Component.literal(var.apply(par0, par1))));
		
		return var0;
	});
	private final DynamicTextComponent fire = new DynamicTextComponent(67, 86, (par0, par1) -> {
		MutableComponent var0 = Component.translatable(ExAPI.MODID + ".attribute.fire_resistance", text.format(10D * par1.get(par0, PlayerAttributes.FIRE_RESISTANCE)));
		
		return var0.getString();
	}, (par0, par1) -> {
		List<Component> var0 = new ArrayList<Component>();
		
		var0.add(Component.literal(ChatFormatting.GRAY + I18n.get(ExAPI.MODID + ".attribute.fire_resistance.alt") + text.format(100D * par1.get(par0, PlayerAttributes.FIRE_RESISTANCE)) + "%"));
		
		ClientReg.getTooltips(PlayerAttributes.FIRE_RESISTANCE.registryName()).forEach(var -> var0.add(Component.literal(var.apply(par0, par1))));
		
		return var0;
	});
	private final DynamicTextComponent lava = new DynamicTextComponent(67, 98, (par0, par1) -> {
		MutableComponent var0 = Component.translatable(ExAPI.MODID + ".attribute.lava_resistance", text.format(10D * par1.get(par0, PlayerAttributes.LAVA_RESISTANCE)));
		
		return var0.getString();
	}, (par0, par1) -> {
		List<Component> var0 = new ArrayList<Component>();
		
		var0.add(Component.literal(ChatFormatting.GRAY + I18n.get(ExAPI.MODID + ".attribute.lava_resistance.alt") + text.format(100D * par1.get(par0, PlayerAttributes.LAVA_RESISTANCE)) + "%"));
		
		ClientReg.getTooltips(PlayerAttributes.LAVA_RESISTANCE.registryName()).forEach(var -> var0.add(Component.literal(var.apply(par0, par1))));
		
		return var0;
	});
	private final DynamicTextComponent explosion = new DynamicTextComponent(67, 110, (par0, par1) -> {
		MutableComponent var0 = Component.translatable(ExAPI.MODID + ".attribute.explosion_resistance", text.format(10D * par1.get(par0, PlayerAttributes.EXPLOSION_RESISTANCE)));
		
		return var0.getString();
	}, (par0, par1) -> {
		List<Component> var0 = new ArrayList<Component>();
		
		var0.add(Component.literal(ChatFormatting.GRAY + I18n.get(ExAPI.MODID + ".attribute.explosion_resistance.alt") + text.format(100D * par1.get(par0, PlayerAttributes.EXPLOSION_RESISTANCE)) + "%"));
		
		ClientReg.getTooltips(PlayerAttributes.EXPLOSION_RESISTANCE.registryName()).forEach(var -> var0.add(Component.literal(var.apply(par0, par1))));
		
		return var0;
	});
	private final DynamicTextComponent poison = new DynamicTextComponent(67, 134, (par0, par1) -> {
		MutableComponent var0 = Component.translatable(ExAPI.MODID + ".attribute.poison_resistance", text.format(10D * par1.get(par0, PlayerAttributes.POISON_RESISTANCE)));
		
		return var0.getString();
	}, (par0, par1) -> {
		List<Component> var0 = new ArrayList<Component>();
		
		var0.add(Component.literal(ChatFormatting.GRAY + I18n.get(ExAPI.MODID + ".attribute.poison_resistance.alt") + text.format(100D * par1.get(par0, PlayerAttributes.POISON_RESISTANCE)) + "%"));
		
		ClientReg.getTooltips(PlayerAttributes.POISON_RESISTANCE.registryName()).forEach(var -> var0.add(Component.literal(var.apply(par0, par1))));
		
		return var0;
	});
	private final DynamicTextComponent wither = new DynamicTextComponent(67, 146, (par0, par1) -> {
		MutableComponent var0 = Component.translatable(ExAPI.MODID + ".attribute.wither_resistance", text.format(10D * par1.get(par0, PlayerAttributes.WITHER_RESISTANCE)));
		
		return var0.getString();
	}, (par0, par1) -> {
		List<Component> var0 = new ArrayList<Component>();
		
		var0.add(Component.literal(ChatFormatting.GRAY + I18n.get(ExAPI.MODID + ".attribute.wither_resistance.alt") + text.format(100D * par1.get(par0, PlayerAttributes.WITHER_RESISTANCE)) + "%"));
		
		ClientReg.getTooltips(PlayerAttributes.WITHER_RESISTANCE.registryName()).forEach(var -> var0.add(Component.literal(var.apply(par0, par1))));
		
		return var0;
	});
	private final DynamicTextComponent falling = new DynamicTextComponent(67, 170, (par0, par1) -> {
		MutableComponent var0 = Component.translatable(ExAPI.MODID + ".attribute.falling_resistance", text.format(10D * par1.get(par0, PlayerAttributes.FALLING_RESISTANCE)));
		
		return var0.getString();
	}, (par0, par1) -> {
		List<Component> var0 = new ArrayList<Component>();
		
		var0.add(Component.literal(ChatFormatting.GRAY + I18n.get(ExAPI.MODID + ".attribute.falling_resistance.alt") + text.format(100D * par1.get(par0, PlayerAttributes.FALLING_RESISTANCE)) + "%"));
		
		ClientReg.getTooltips(PlayerAttributes.FALLING_RESISTANCE.registryName()).forEach(var -> var0.add(Component.literal(var.apply(par0, par1))));
		
		return var0;
	});
	private final DynamicTextComponent drowning = new DynamicTextComponent(67, 182, (par0, par1) -> {
		MutableComponent var0 = Component.translatable(ExAPI.MODID + ".attribute.drowning_resistance", text.format(10D * par1.get(par0, PlayerAttributes.DROWNING_RESISTANCE)));
		
		return var0.getString();
	}, (par0, par1) -> {
		List<Component> var0 = new ArrayList<Component>();
		
		var0.add(Component.literal(ChatFormatting.GRAY + I18n.get(ExAPI.MODID + ".attribute.drowning_resistance.alt") + text.format(100D * par1.get(par0, PlayerAttributes.DROWNING_RESISTANCE)) + "%"));
		
		ClientReg.getTooltips(PlayerAttributes.DROWNING_RESISTANCE.registryName()).forEach(var -> var0.add(Component.literal(var.apply(par0, par1))));
		
		return var0;
	});
	public ResistancePage() {
		super(Component.translatable(ExAPI.MODID + ".page.player_resistances"));
		
		this.dynamicTextComponents.add(this.knockback);
		this.dynamicTextComponents.add(this.damage);
		this.dynamicTextComponents.add(this.fire);
		this.dynamicTextComponents.add(this.lava);
		this.dynamicTextComponents.add(this.explosion);
		this.dynamicTextComponents.add(this.falling);
		this.dynamicTextComponents.add(this.poison);
		this.dynamicTextComponents.add(this.wither);
		this.dynamicTextComponents.add(this.drowning);
	}
	
	@Override
	public ItemStack displayStack() {
		return new ItemStack(Items.SHIELD);
	}
	
	@Override
	public void render(GuiGraphics guiGraphics, int par1, int par2, float par3) {
		super.render(guiGraphics, par1, par2, par3);

		this.dynamicTextComponents.forEach(var -> var.drawAlt(guiGraphics, this.font, this.minecraft.player, this.width, this.height, par1, par2));
	}

	@Override
	public void drawGuiContainerForegroundLayer(GuiGraphics guiGraphics, int par1, int par2) {
		guiGraphics.drawString(this.font, this.title.getString(), 9, 9, 4210752, false);
		this.dynamicTextComponents.forEach(var -> var.draw(guiGraphics, this.font, this.minecraft.player));
	}
}
