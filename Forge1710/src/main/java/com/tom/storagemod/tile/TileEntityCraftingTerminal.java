package com.tom.storagemod.tile;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public class TileEntityCraftingTerminal extends TileEntityStorageTerminal implements IInventory {
	private ItemStack[] craftingGrid = new ItemStack[9];

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		NBTTagList list = new NBTTagList();
		for (int i = 0; i < craftingGrid.length; i++) {
			if (craftingGrid[i] != null) {
				NBTTagCompound tag = new NBTTagCompound();
				tag.setByte("Slot", (byte) i);
				craftingGrid[i].writeToNBT(tag);
				list.appendTag(tag);
			}
		}
		compound.setTag("CraftingGrid", list);
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		NBTTagList list = compound.getTagList("CraftingGrid", 10);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound tag = list.getCompoundTagAt(i);
			int slot = tag.getByte("Slot") & 255;
			if (slot < craftingGrid.length) {
				craftingGrid[slot] = ItemStack.loadItemStackFromNBT(tag);
			}
		}
	}

	public ItemStack[] getCraftingGrid() {
		return craftingGrid;
	}

	// IInventory implementation for the crafting grid
	@Override
	public int getSizeInventory() {
		return 9;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		if (slot < 0 || slot >= 9) return null;
		return craftingGrid[slot];
	}

	@Override
	public ItemStack decrStackSize(int slot, int amount) {
		if (slot < 0 || slot >= 9 || craftingGrid[slot] == null) return null;
		ItemStack result;
		if (craftingGrid[slot].stackSize <= amount) {
			result = craftingGrid[slot];
			craftingGrid[slot] = null;
		} else {
			result = craftingGrid[slot].splitStack(amount);
			if (craftingGrid[slot].stackSize == 0) {
				craftingGrid[slot] = null;
			}
		}
		markDirty();
		return result;
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		if (slot < 0 || slot >= 9 || craftingGrid[slot] == null) return null;
		ItemStack stack = craftingGrid[slot];
		craftingGrid[slot] = null;
		return stack;
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		if (slot < 0 || slot >= 9) return;
		craftingGrid[slot] = stack;
		markDirty();
	}

	@Override
	public String getInventoryName() {
		return "crafting_terminal";
	}

	@Override
	public boolean hasCustomInventoryName() {
		return false;
	}

	@Override
	public int getInventoryStackLimit() {
		return 64;
	}

	@Override
	public boolean isUseableByPlayer(EntityPlayer player) {
		return canInteractWith(player);
	}

	@Override
	public void openInventory() {}

	@Override
	public void closeInventory() {}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		return true;
	}
}
