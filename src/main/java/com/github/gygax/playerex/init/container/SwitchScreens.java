package com.github.gygax.playerex.init.container;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Network packet responsible for switching between the player's default inventory and the player elements inventory.
 */
public class SwitchScreens {
	private boolean playerInventory;

	public SwitchScreens() {}

	/**
	 * Constructor.
	 * @param par0 Set true to switch to the player's default inventory, false to switch to the player's elements inventory.
	 */
	public SwitchScreens(final boolean par0) {
		this.playerInventory = par0;
	}

	/**
	 * Receives a packet and writes the contents to the input buffer.
	 */
	public static void encode(SwitchScreens par0, FriendlyByteBuf par1) {
		par1.writeBoolean(par0.playerInventory);
	}

	/**
	 * Receives an input buffer and retrieves the contents to write to a new packet instance.
	 */
	public static SwitchScreens decode(FriendlyByteBuf par0) {
		return new SwitchScreens(par0.readBoolean());
	}

	/**
	 * Handles the packet's functionality.
	 */
	public static void handle(SwitchScreens par0, Supplier<NetworkEvent.Context> par1) {
		par1.get().enqueueWork(() -> {
			ServerPlayer sender = par1.get().getSender();
			if (sender == null) return;

			if (par0.playerInventory) {
				sender.containerMenu.removed(sender);
				sender.containerMenu = sender.inventoryMenu;
			} else {
				sender.doCloseContainer();
				sender.openMenu(new PlayerAttributesContainerProvider());
			}
		});

		par1.get().setPacketHandled(true);
	}
}
