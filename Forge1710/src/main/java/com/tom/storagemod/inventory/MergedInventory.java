package com.tom.storagemod.inventory;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

/**
 * Merges multiple IInventory instances into a single virtual inventory.
 */
public class MergedInventory implements IInventory {
	private List<IInventory> inventories = new ArrayList<IInventory>();
	private int[] slotMap; // maps virtual slot -> inventory index
	private int[] localSlotMap; // maps virtual slot -> local slot in that inventory
	private int totalSlots;

	public MergedInventory() {
	}

	public void clear() {
		inventories.clear();
		slotMap = null;
		localSlotMap = null;
		totalSlots = 0;
	}

	public void build(List<IInventory> invs) {
		inventories.clear();
		inventories.addAll(invs);
		rebuildSlotMaps();
	}

	public void addInventory(IInventory inv) {
		inventories.add(inv);
		rebuildSlotMaps();
	}

	private void rebuildSlotMaps() {
		totalSlots = 0;
		for (IInventory inv : inventories) {
			totalSlots += inv.getSizeInventory();
		}
		slotMap = new int[totalSlots];
		localSlotMap = new int[totalSlots];
		int idx = 0;
		for (int i = 0; i < inventories.size(); i++) {
			IInventory inv = inventories.get(i);
			for (int j = 0; j < inv.getSizeInventory(); j++) {
				slotMap[idx] = i;
				localSlotMap[idx] = j;
				idx++;
			}
		}
	}

	private IInventory getInventoryForSlot(int slot) {
		if (slot < 0 || slot >= totalSlots) return null;
		return inventories.get(slotMap[slot]);
	}

	private int getLocalSlot(int slot) {
		if (slot < 0 || slot >= totalSlots) return 0;
		return localSlotMap[slot];
	}

	@Override
	public int getSizeInventory() {
		return totalSlots;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		IInventory inv = getInventoryForSlot(slot);
		if (inv == null) return null;
		return inv.getStackInSlot(getLocalSlot(slot));
	}

	@Override
	public ItemStack decrStackSize(int slot, int amount) {
		IInventory inv = getInventoryForSlot(slot);
		if (inv == null) return null;
		return inv.decrStackSize(getLocalSlot(slot), amount);
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		IInventory inv = getInventoryForSlot(slot);
		if (inv == null) return null;
		return inv.getStackInSlotOnClosing(getLocalSlot(slot));
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		IInventory inv = getInventoryForSlot(slot);
		if (inv == null) return;
		inv.setInventorySlotContents(getLocalSlot(slot), stack);
	}

	@Override
	public String getInventoryName() {
		return "merged_inventory";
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
	public void markDirty() {
		for (IInventory inv : inventories) {
			inv.markDirty();
		}
	}

	@Override
	public boolean isUseableByPlayer(EntityPlayer player) {
		return true;
	}

	@Override
	public void openInventory() {}

	@Override
	public void closeInventory() {}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		IInventory inv = getInventoryForSlot(slot);
		if (inv == null) return false;
		return inv.isItemValidForSlot(getLocalSlot(slot), stack);
	}

	/**
	 * Push an ItemStack into the merged inventory. Returns the remainder that couldn't fit.
	 */
	public ItemStack pushStack(ItemStack stack) {
		if (stack == null) return null;
		stack = stack.copy();

		// First pass: try to merge with existing stacks
		for (int i = 0; i < totalSlots && stack.stackSize > 0; i++) {
			ItemStack existing = getStackInSlot(i);
			if (existing != null && canMerge(existing, stack)) {
				int space = Math.min(getInventoryStackLimit(), existing.getMaxStackSize()) - existing.stackSize;
				if (space > 0) {
					int transfer = Math.min(space, stack.stackSize);
					existing.stackSize += transfer;
					stack.stackSize -= transfer;
					setInventorySlotContents(i, existing);
				}
			}
		}

		// Second pass: try to put in empty slots
		for (int i = 0; i < totalSlots && stack.stackSize > 0; i++) {
			ItemStack existing = getStackInSlot(i);
			if (existing == null && isItemValidForSlot(i, stack)) {
				int transfer = Math.min(stack.stackSize, Math.min(getInventoryStackLimit(), stack.getMaxStackSize()));
				ItemStack newStack = stack.copy();
				newStack.stackSize = transfer;
				setInventorySlotContents(i, newStack);
				stack.stackSize -= transfer;
			}
		}

		return stack.stackSize <= 0 ? null : stack;
	}

	/**
	 * Pull a matching stack from the merged inventory.
	 */
	public ItemStack pullStack(ItemStack match, int maxCount) {
		if (match == null) return null;
		ItemStack result = null;
		int remaining = maxCount;

		for (int i = 0; i < totalSlots && remaining > 0; i++) {
			ItemStack existing = getStackInSlot(i);
			if (existing != null && canMerge(existing, match)) {
				int take = Math.min(remaining, existing.stackSize);
				if (result == null) {
					result = existing.copy();
					result.stackSize = take;
				} else {
					result.stackSize += take;
				}
				decrStackSize(i, take);
				remaining -= take;
			}
		}

		return result;
	}

	private boolean canMerge(ItemStack a, ItemStack b) {
		return a.getItem() == b.getItem()
				&& a.getItemDamage() == b.getItemDamage()
				&& ItemStack.areItemStackTagsEqual(a, b);
	}

	public int getInventoryCount() {
		return inventories.size();
	}

	public int getFreeSlotCount() {
		int count = 0;
		for (int i = 0; i < totalSlots; i++) {
			if (getStackInSlot(i) == null) count++;
		}
		return count;
	}
}
