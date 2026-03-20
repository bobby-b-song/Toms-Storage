package com.tom.storagemod.tile;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import net.minecraftforge.common.util.ForgeDirection;

import com.tom.storagemod.Config;

public class TileEntityInventoryHopper extends TileEntity {
	private int cooldown = 0;

	@Override
	public void updateEntity() {
		if (worldObj.isRemote) return;

		if (cooldown > 0) {
			cooldown--;
			return;
		}
		cooldown = Config.basicHopperCooldown;

		ForgeDirection facing = getFacing();
		int inputX = xCoord - facing.offsetX;
		int inputY = yCoord - facing.offsetY;
		int inputZ = zCoord - facing.offsetZ;
		int outputX = xCoord + facing.offsetX;
		int outputY = yCoord + facing.offsetY;
		int outputZ = zCoord + facing.offsetZ;

		TileEntity inputTE = worldObj.getTileEntity(inputX, inputY, inputZ);
		TileEntity outputTE = worldObj.getTileEntity(outputX, outputY, outputZ);

		if (inputTE instanceof IInventory && outputTE instanceof IInventory) {
			IInventory input = (IInventory) inputTE;
			IInventory output = (IInventory) outputTE;
			transferItem(input, output, facing);
		}
	}

	private void transferItem(IInventory from, IInventory to, ForgeDirection dir) {
		for (int i = 0; i < from.getSizeInventory(); i++) {
			ItemStack stack = from.getStackInSlot(i);
			if (stack != null) {
				ItemStack toInsert = stack.copy();
				toInsert.stackSize = 1;

				// Try to insert into output
				for (int j = 0; j < to.getSizeInventory(); j++) {
					if (!to.isItemValidForSlot(j, toInsert)) continue;
					ItemStack existing = to.getStackInSlot(j);
					if (existing == null) {
						to.setInventorySlotContents(j, toInsert);
						from.decrStackSize(i, 1);
						from.markDirty();
						to.markDirty();
						return;
					} else if (canMerge(existing, toInsert) && existing.stackSize < Math.min(to.getInventoryStackLimit(), existing.getMaxStackSize())) {
						existing.stackSize++;
						to.setInventorySlotContents(j, existing);
						from.decrStackSize(i, 1);
						from.markDirty();
						to.markDirty();
						return;
					}
				}
			}
		}
	}

	private boolean canMerge(ItemStack a, ItemStack b) {
		return a.getItem() == b.getItem()
				&& a.getItemDamage() == b.getItemDamage()
				&& ItemStack.areItemStackTagsEqual(a, b);
	}

	private ForgeDirection getFacing() {
		int meta = getBlockMetadata();
		return ForgeDirection.getOrientation(meta);
	}

	@Override
	public boolean canUpdate() {
		return true;
	}
}
