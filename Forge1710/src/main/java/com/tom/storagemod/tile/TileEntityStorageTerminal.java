package com.tom.storagemod.tile;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import net.minecraftforge.common.util.ForgeDirection;

import com.tom.storagemod.inventory.MergedInventory;
import com.tom.storagemod.inventory.StoredItemStack;

public class TileEntityStorageTerminal extends TileEntity {
	private Map<StoredItemStack, StoredItemStack> items = new HashMap<StoredItemStack, StoredItemStack>();
	private int sort;
	private int searchType;
	private String lastSearch = "";
	private boolean updateItems;
	private int changeCount;

	@Override
	public void updateEntity() {
		if (worldObj.isRemote) return;
		if (updateItems) {
			refreshItems();
			updateItems = false;
		}
	}

	@Override
	public boolean canUpdate() {
		return true;
	}

	private void refreshItems() {
		MergedInventory inv = getConnectedInventory();
		if (inv == null) {
			items.clear();
			return;
		}

		Map<StoredItemStack, StoredItemStack> newItems = new HashMap<StoredItemStack, StoredItemStack>();
		for (int i = 0; i < inv.getSizeInventory(); i++) {
			ItemStack stack = inv.getStackInSlot(i);
			if (stack != null) {
				StoredItemStack key = new StoredItemStack(stack);
				StoredItemStack existing = newItems.get(key);
				if (existing != null) {
					existing.merge(key);
				} else {
					newItems.put(key, new StoredItemStack(key));
				}
			}
		}
		items = newItems;
		changeCount++;
	}

	public MergedInventory getConnectedInventory() {
		// Look for inventory connector on the back side of the terminal
		ForgeDirection facing = getConnectorDirection();
		int nx = xCoord + facing.offsetX;
		int ny = yCoord + facing.offsetY;
		int nz = zCoord + facing.offsetZ;

		TileEntity te = worldObj.getTileEntity(nx, ny, nz);
		if (te instanceof TileEntityInventoryConnector) {
			return ((TileEntityInventoryConnector) te).getMergedInventory();
		}
		return null;
	}

	protected ForgeDirection getConnectorDirection() {
		int meta = getBlockMetadata();
		switch (meta) {
		case 2: return ForgeDirection.SOUTH;
		case 3: return ForgeDirection.NORTH;
		case 4: return ForgeDirection.EAST;
		case 5: return ForgeDirection.WEST;
		default: return ForgeDirection.NORTH;
		}
	}

	public Map<StoredItemStack, StoredItemStack> getStacks() {
		updateItems = true;
		return items;
	}

	public StoredItemStack pullStack(StoredItemStack stack, int max) {
		if (stack == null) return null;
		MergedInventory inv = getConnectedInventory();
		if (inv == null) return null;
		ItemStack pulled = inv.pullStack(stack.getStack(), max);
		if (pulled == null) return null;
		return new StoredItemStack(pulled);
	}

	public StoredItemStack pushStack(StoredItemStack stack) {
		if (stack == null) return null;
		MergedInventory inv = getConnectedInventory();
		if (inv == null) return stack;
		ItemStack remainder = inv.pushStack(stack.getActualStack());
		if (remainder == null) return null;
		return new StoredItemStack(remainder);
	}

	public ItemStack pushStack(ItemStack itemstack) {
		StoredItemStack is = pushStack(new StoredItemStack(itemstack));
		return is == null ? null : is.getActualStack();
	}

	public void pushOrDrop(ItemStack st) {
		if (st == null) return;
		StoredItemStack st0 = pushStack(new StoredItemStack(st));
		if (st0 != null) {
			dropItem(st0.getActualStack());
		}
	}

	public void dropItem(ItemStack stack) {
		EntityItem entityitem = new EntityItem(worldObj, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, stack);
		worldObj.spawnEntityInWorld(entityitem);
	}

	public boolean canInteractWith(EntityPlayer player) {
		if (worldObj.getTileEntity(xCoord, yCoord, zCoord) != this) return false;
		return player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64.0D;
	}

	public int getSorting() { return sort; }
	public int getSearchType() { return searchType; }

	public void setSorting(int newC) {
		sort = newC;
		markDirty();
	}

	public void setSearchType(int searchType) {
		this.searchType = searchType;
		markDirty();
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		compound.setInteger("sorting", sort);
		compound.setInteger("searchType", searchType);
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		sort = compound.getInteger("sorting");
		searchType = compound.getInteger("searchType");
	}

	public String getLastSearch() { return lastSearch; }
	public void setLastSearch(String string) { lastSearch = string; }
	public int getChangeCount() { return changeCount; }
}
