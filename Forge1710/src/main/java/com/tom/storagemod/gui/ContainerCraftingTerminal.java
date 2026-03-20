package com.tom.storagemod.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;

import com.tom.storagemod.tile.TileEntityCraftingTerminal;

public class ContainerCraftingTerminal extends ContainerStorageTerminal {
	private TileEntityCraftingTerminal craftingTerminal;
	private InventoryCrafting craftMatrix;
	private SlotCraftingTerminal craftResult;
	private int craftingSlotsStart;

	public ContainerCraftingTerminal(InventoryPlayer playerInv, TileEntityCraftingTerminal terminal) {
		super(playerInv, terminal);
		this.craftingTerminal = terminal;
	}

	@Override
	protected void addTerminalSlots() {
		craftMatrix = new InventoryCraftingTerminal(this, craftingTerminal);

		// Crafting grid (3x3)
		craftingSlotsStart = this.inventorySlots.size();
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 3; col++) {
				addSlotToContainer(new Slot(craftMatrix, col + row * 3, 8 + col * 18, 18 + row * 18));
			}
		}

		// Crafting result
		craftResult = new SlotCraftingTerminal(craftingTerminal, craftMatrix, 0, 80, 36);
		addSlotToContainer(craftResult);
		onCraftMatrixChanged(craftMatrix);
	}

	@Override
	public void onCraftMatrixChanged(IInventory inv) {
		ItemStack result = CraftingManager.getInstance().findMatchingRecipe(craftMatrix, craftingTerminal.getWorldObj());
		craftResult.setResult(result);
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		// Handle crafting result slot
		if (index == craftingSlotsStart + 9) {
			Slot slot = (Slot) this.inventorySlots.get(index);
			if (slot != null && slot.getHasStack()) {
				ItemStack stack = slot.getStack();
				ItemStack remainder = craftingTerminal.pushStack(stack.copy());
				if (remainder != null && remainder.stackSize > 0) {
					if (!player.inventory.addItemStackToInventory(remainder)) {
						player.dropPlayerItemWithRandomChoice(remainder, false);
					}
				}
				slot.onPickupFromSlot(player, stack);
				return null;
			}
		}
		return super.transferStackInSlot(player, index);
	}

	/**
	 * Custom InventoryCrafting backed by the tile entity's crafting grid.
	 */
	private static class InventoryCraftingTerminal extends InventoryCrafting {
		private TileEntityCraftingTerminal terminal;

		public InventoryCraftingTerminal(Container container, TileEntityCraftingTerminal terminal) {
			super(container, 3, 3);
			this.terminal = terminal;
		}

		@Override
		public int getSizeInventory() {
			return 9;
		}

		@Override
		public ItemStack getStackInSlot(int slot) {
			return terminal.getStackInSlot(slot);
		}

		@Override
		public ItemStack decrStackSize(int slot, int amount) {
			ItemStack result = terminal.decrStackSize(slot, amount);
			return result;
		}

		@Override
		public void setInventorySlotContents(int slot, ItemStack stack) {
			terminal.setInventorySlotContents(slot, stack);
		}
	}

	/**
	 * Crafting result slot that pulls ingredients from the network.
	 */
	private static class SlotCraftingTerminal extends Slot {
		private TileEntityCraftingTerminal terminal;
		private InventoryCrafting craftMatrix;
		private ItemStack result;

		public SlotCraftingTerminal(TileEntityCraftingTerminal terminal, InventoryCrafting matrix, int index, int x, int y) {
			super(matrix, index, x, y);
			this.terminal = terminal;
			this.craftMatrix = matrix;
		}

		public void setResult(ItemStack result) {
			this.result = result;
		}

		@Override
		public ItemStack getStack() {
			return result;
		}

		@Override
		public boolean getHasStack() {
			return result != null;
		}

		@Override
		public void onPickupFromSlot(EntityPlayer player, ItemStack stack) {
			// Consume crafting ingredients
			for (int i = 0; i < 9; i++) {
				ItemStack ingredient = craftMatrix.getStackInSlot(i);
				if (ingredient != null) {
					craftMatrix.decrStackSize(i, 1);
				}
			}
		}

		@Override
		public boolean isItemValid(ItemStack stack) {
			return false;
		}

		@Override
		public ItemStack decrStackSize(int amount) {
			if (result != null) {
				ItemStack copy = result.copy();
				// Consume ingredients
				onPickupFromSlot(null, copy);
				// Recalculate result
				result = CraftingManager.getInstance().findMatchingRecipe(craftMatrix, terminal.getWorldObj());
				return copy;
			}
			return null;
		}
	}
}
