package com.tom.storagemod.tile;

import java.util.List;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityOpenCrate extends TileEntity implements IInventory {
	private ItemStack[] inventory = new ItemStack[1];

	@Override
	public void updateEntity() {
		if (worldObj.isRemote) return;
		// Drop items placed in the crate into the world
		if (inventory[0] != null) {
			ForgeDirection facing = getFacing();
			double dx = xCoord + 0.5 + facing.offsetX;
			double dy = yCoord + 0.5 + facing.offsetY;
			double dz = zCoord + 0.5 + facing.offsetZ;

			EntityItem item = new EntityItem(worldObj, dx, dy, dz, inventory[0].copy());
			item.motionX = facing.offsetX * 0.1;
			item.motionY = facing.offsetY * 0.1;
			item.motionZ = facing.offsetZ * 0.1;
			worldObj.spawnEntityInWorld(item);
			inventory[0] = null;
			markDirty();
		}

		// Pick up items from the world in front of the crate
		if (worldObj.getTotalWorldTime() % 5 == 0) {
			pickUpItems();
		}
	}

	private void pickUpItems() {
		ForgeDirection facing = getFacing();
		double dx = xCoord + 0.5 + facing.offsetX;
		double dy = yCoord + 0.5 + facing.offsetY;
		double dz = zCoord + 0.5 + facing.offsetZ;

		AxisAlignedBB bb = AxisAlignedBB.getBoundingBox(dx - 0.5, dy - 0.5, dz - 0.5, dx + 0.5, dy + 0.5, dz + 0.5);
		List<EntityItem> items = worldObj.getEntitiesWithinAABB(EntityItem.class, bb);
		for (EntityItem entity : items) {
			if (!entity.isDead) {
				// We don't store items - they are meant to be consumed by other systems
				break;
			}
		}
	}

	private ForgeDirection getFacing() {
		int meta = getBlockMetadata();
		return ForgeDirection.getOrientation(meta);
	}

	@Override
	public boolean canUpdate() {
		return true;
	}

	// IInventory implementation
	@Override
	public int getSizeInventory() { return 1; }

	@Override
	public ItemStack getStackInSlot(int slot) {
		return slot == 0 ? inventory[0] : null;
	}

	@Override
	public ItemStack decrStackSize(int slot, int amount) {
		if (slot != 0 || inventory[0] == null) return null;
		ItemStack result;
		if (inventory[0].stackSize <= amount) {
			result = inventory[0];
			inventory[0] = null;
		} else {
			result = inventory[0].splitStack(amount);
		}
		markDirty();
		return result;
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		ItemStack stack = inventory[0];
		inventory[0] = null;
		return stack;
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		if (slot == 0) {
			inventory[0] = stack;
			markDirty();
		}
	}

	@Override
	public String getInventoryName() { return "open_crate"; }

	@Override
	public boolean hasCustomInventoryName() { return false; }

	@Override
	public int getInventoryStackLimit() { return 64; }

	@Override
	public boolean isUseableByPlayer(EntityPlayer player) { return true; }

	@Override
	public void openInventory() {}

	@Override
	public void closeInventory() {}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) { return true; }
}
