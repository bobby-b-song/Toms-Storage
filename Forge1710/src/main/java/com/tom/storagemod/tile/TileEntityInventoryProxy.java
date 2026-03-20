package com.tom.storagemod.tile;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import net.minecraftforge.common.util.ForgeDirection;

/**
 * Acts as a proxy to the inventory behind it. Allows providing a filtered
 * or redirected view of an inventory on the network.
 */
public class TileEntityInventoryProxy extends TileEntity implements IInventory {

	private IInventory getProxiedInventory() {
		ForgeDirection facing = getFacing();
		int tx = xCoord + facing.offsetX;
		int ty = yCoord + facing.offsetY;
		int tz = zCoord + facing.offsetZ;
		TileEntity te = worldObj.getTileEntity(tx, ty, tz);
		if (te instanceof IInventory && !(te instanceof TileEntityInventoryProxy)) {
			return (IInventory) te;
		}
		return null;
	}

	private ForgeDirection getFacing() {
		int meta = getBlockMetadata();
		return ForgeDirection.getOrientation(meta);
	}

	@Override
	public int getSizeInventory() {
		IInventory inv = getProxiedInventory();
		return inv != null ? inv.getSizeInventory() : 0;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		IInventory inv = getProxiedInventory();
		return inv != null ? inv.getStackInSlot(slot) : null;
	}

	@Override
	public ItemStack decrStackSize(int slot, int amount) {
		IInventory inv = getProxiedInventory();
		return inv != null ? inv.decrStackSize(slot, amount) : null;
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		IInventory inv = getProxiedInventory();
		return inv != null ? inv.getStackInSlotOnClosing(slot) : null;
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		IInventory inv = getProxiedInventory();
		if (inv != null) inv.setInventorySlotContents(slot, stack);
	}

	@Override
	public String getInventoryName() {
		return "inventory_proxy";
	}

	@Override
	public boolean hasCustomInventoryName() {
		return false;
	}

	@Override
	public int getInventoryStackLimit() {
		IInventory inv = getProxiedInventory();
		return inv != null ? inv.getInventoryStackLimit() : 64;
	}

	@Override
	public void markDirty() {
		super.markDirty();
		IInventory inv = getProxiedInventory();
		if (inv != null) inv.markDirty();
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
		IInventory inv = getProxiedInventory();
		return inv != null && inv.isItemValidForSlot(slot, stack);
	}
}
