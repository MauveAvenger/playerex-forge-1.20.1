package com.github.gygax.playerex.init.container;

import com.github.gygax.playerex.init.Registry;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/**
 * Container for holding player attributes.
 */
public class PlayerAttributesContainer extends AbstractContainerMenu {
	public PlayerAttributesContainer(final int par0, final Inventory par1) {
		super(Registry.ATTRIBUTES_CONTAINER.get(), par0);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean stillValid(final Player par0) {
		return true;
	}
}
