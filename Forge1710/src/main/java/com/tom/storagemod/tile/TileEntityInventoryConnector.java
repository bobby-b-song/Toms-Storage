package com.tom.storagemod.tile;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Stack;

import net.minecraft.block.Block;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;

import com.tom.storagemod.Config;
import com.tom.storagemod.StorageMod;
import com.tom.storagemod.block.BlockInventoryCable;
import com.tom.storagemod.block.BlockTrim;
import com.tom.storagemod.inventory.MergedInventory;

public class TileEntityInventoryConnector extends TileEntity {
	private MergedInventory mergedInventory = new MergedInventory();
	private int tickCount = 0;

	@Override
	public void updateEntity() {
		if (worldObj.isRemote) return;
		tickCount++;
		if (tickCount % 20 == Math.abs(hashCode()) % 20) {
			detectTouchingInventories();
		}
	}

	@Override
	public boolean canUpdate() {
		return true;
	}

	private void detectTouchingInventories() {
		List<IInventory> inventories = new ArrayList<IInventory>();
		Set<Long> checkedPositions = new HashSet<Long>();
		Stack<long[]> toCheck = new Stack<long[]>();

		long startKey = posKey(xCoord, yCoord, zCoord);
		toCheck.push(new long[]{xCoord, yCoord, zCoord});
		checkedPositions.add(startKey);

		int maxRange = Config.invConnectorScanRange;
		int maxRangeSq = maxRange * maxRange;
		boolean onlyTrims = Config.onlyTrims;

		int[][] offsets = {{-1,0,0},{1,0,0},{0,-1,0},{0,1,0},{0,0,-1},{0,0,1}};

		while (!toCheck.isEmpty()) {
			long[] cp = toCheck.pop();
			int cx = (int) cp[0], cy = (int) cp[1], cz = (int) cp[2];

			for (int[] off : offsets) {
				int nx = cx + off[0];
				int ny = cy + off[1];
				int nz = cz + off[2];
				long key = posKey(nx, ny, nz);

				if (checkedPositions.contains(key)) continue;
				int dx = nx - xCoord, dy = ny - yCoord, dz = nz - zCoord;
				if (dx * dx + dy * dy + dz * dz >= maxRangeSq) continue;

				checkedPositions.add(key);

				if (!worldObj.blockExists(nx, ny, nz)) continue;

				Block block = worldObj.getBlock(nx, ny, nz);

				if (block instanceof BlockTrim) {
					toCheck.push(new long[]{nx, ny, nz});
				} else if (block instanceof BlockInventoryCable) {
					toCheck.push(new long[]{nx, ny, nz});
				} else {
					TileEntity te = worldObj.getTileEntity(nx, ny, nz);
					if (te instanceof TileEntityInventoryConnector) continue;
					if (te instanceof IInventory) {
						// Handle double chests
						if (te instanceof TileEntityChest) {
							TileEntityChest chest = (TileEntityChest) te;
							IInventory merged = getDoubleChest(chest);
							if (merged != null) {
								// Only add the double chest once (from the primary side)
								if (isChestPrimary(chest)) {
									inventories.add(merged);
								}
							} else {
								inventories.add((IInventory) te);
							}
						} else {
							inventories.add((IInventory) te);
						}
						if (!onlyTrims) {
							toCheck.push(new long[]{nx, ny, nz});
						}
					}
				}
			}
		}

		mergedInventory.build(inventories);
	}

	private boolean isChestPrimary(TileEntityChest chest) {
		// Check if this chest is the "primary" one in a double chest
		// (e.g., the one at the smaller coordinate)
		if (chest.adjacentChestXNeg != null || chest.adjacentChestZNeg != null) {
			return false; // this chest has a neighbor with smaller coordinates
		}
		return true;
	}

	private IInventory getDoubleChest(TileEntityChest chest) {
		if (chest.adjacentChestXPos != null) {
			return new net.minecraft.inventory.InventoryLargeChest("container.chestDouble", chest, chest.adjacentChestXPos);
		}
		if (chest.adjacentChestXNeg != null) {
			return new net.minecraft.inventory.InventoryLargeChest("container.chestDouble", chest.adjacentChestXNeg, chest);
		}
		if (chest.adjacentChestZPos != null) {
			return new net.minecraft.inventory.InventoryLargeChest("container.chestDouble", chest, chest.adjacentChestZPos);
		}
		if (chest.adjacentChestZNeg != null) {
			return new net.minecraft.inventory.InventoryLargeChest("container.chestDouble", chest.adjacentChestZNeg, chest);
		}
		return null;
	}

	private static long posKey(int x, int y, int z) {
		return ((long) x & 0x3FFFFFFL) << 38 | ((long) y & 0xFFFL) << 26 | ((long) z & 0x3FFFFFFL);
	}

	public MergedInventory getMergedInventory() {
		return mergedInventory;
	}

	/**
	 * Returns [blocks, allSlots, freeSlots]
	 */
	public int[] getUsage() {
		return new int[]{
			mergedInventory.getInventoryCount(),
			mergedInventory.getSizeInventory(),
			mergedInventory.getFreeSlotCount()
		};
	}
}
