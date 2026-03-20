package com.tom.storagemod.inventory;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class StoredItemStack {
	private ItemStack stack;
	private long count;

	public StoredItemStack(ItemStack stack) {
		this.stack = stack.copy();
		this.stack.stackSize = 1;
		this.count = stack.stackSize;
	}

	public StoredItemStack(ItemStack stack, long count) {
		this.stack = stack.copy();
		this.stack.stackSize = 1;
		this.count = count;
	}

	public StoredItemStack(StoredItemStack other) {
		this.stack = other.stack.copy();
		this.count = other.count;
	}

	public ItemStack getStack() {
		return stack;
	}

	public long getCount() {
		return count;
	}

	public ItemStack getActualStack() {
		ItemStack s = stack.copy();
		s.stackSize = (int) Math.min(count, stack.getMaxStackSize());
		return s;
	}

	public StoredItemStack merge(StoredItemStack other) {
		this.count += other.count;
		return this;
	}

	public boolean equals(StoredItemStack other) {
		return ItemStack.areItemStacksEqual(stack, other.stack) && ItemStack.areItemStackTagsEqual(stack, other.stack);
	}

	@Override
	public int hashCode() {
		int hash = stack.getItem().hashCode();
		hash = hash * 31 + stack.getItemDamage();
		if (stack.hasTagCompound()) {
			hash = hash * 31 + stack.getTagCompound().hashCode();
		}
		return hash;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (obj instanceof StoredItemStack) return equals((StoredItemStack) obj);
		return false;
	}

	public NBTTagCompound writeToNBT(NBTTagCompound tag) {
		stack.writeToNBT(tag);
		tag.setLong("Count", count);
		return tag;
	}

	public static StoredItemStack readFromNBT(NBTTagCompound tag) {
		ItemStack stack = ItemStack.loadItemStackFromNBT(tag);
		if (stack == null) return null;
		long count = tag.getLong("Count");
		return new StoredItemStack(stack, count);
	}
}
