package com.tom.storagemod.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.tom.storagemod.inventory.StoredItemStack;
import com.tom.storagemod.network.DataPacket;
import com.tom.storagemod.network.NetworkHandler;
import com.tom.storagemod.tile.TileEntityStorageTerminal;

public class ContainerStorageTerminal extends Container {
	protected TileEntityStorageTerminal terminal;
	private InventoryPlayer playerInv;
	private int playerSlotsStart;
	private List<StoredItemStack> itemList = new ArrayList<StoredItemStack>();
	private int lastChangeCount = -1;
	private int sortType;
	private String searchTerm = "";

	public ContainerStorageTerminal(InventoryPlayer playerInv, TileEntityStorageTerminal terminal) {
		this.terminal = terminal;
		this.playerInv = playerInv;

		addTerminalSlots();
		addPlayerSlots(playerInv);
	}

	protected void addTerminalSlots() {
		// No direct slots for storage terminal - items are accessed virtually
	}

	protected void addPlayerSlots(InventoryPlayer playerInv) {
		playerSlotsStart = this.inventorySlots.size();
		// Player inventory (3 rows of 9)
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 140 + row * 18));
			}
		}
		// Player hotbar
		for (int col = 0; col < 9; col++) {
			addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 198));
		}
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return terminal.canInteractWith(player);
	}

	@Override
	public void detectAndSendChanges() {
		super.detectAndSendChanges();

		if (terminal.getChangeCount() != lastChangeCount) {
			lastChangeCount = terminal.getChangeCount();
			buildItemList();
			sendItemListToClient();
		}
	}

	private void buildItemList() {
		Map<StoredItemStack, StoredItemStack> stacks = terminal.getStacks();
		itemList.clear();
		for (StoredItemStack s : stacks.values()) {
			if (searchTerm.isEmpty() || matchesSearch(s)) {
				itemList.add(new StoredItemStack(s));
			}
		}
		sortItemList();
	}

	private boolean matchesSearch(StoredItemStack stack) {
		String name = stack.getStack().getDisplayName().toLowerCase();
		return name.contains(searchTerm.toLowerCase());
	}

	private void sortItemList() {
		int type = sortType & 0xFF;
		boolean reversed = (sortType & 0x100) != 0;
		Comparator<StoredItemStack> comp;
		switch (type) {
		case 1: // Name
			comp = new Comparator<StoredItemStack>() {
				@Override
				public int compare(StoredItemStack a, StoredItemStack b) {
					return a.getStack().getDisplayName().compareToIgnoreCase(b.getStack().getDisplayName());
				}
			};
			break;
		case 0: // Amount
		default:
			comp = new Comparator<StoredItemStack>() {
				@Override
				public int compare(StoredItemStack a, StoredItemStack b) {
					return Long.compare(b.getCount(), a.getCount());
				}
			};
			break;
		}
		if (reversed) {
			comp = Collections.reverseOrder(comp);
		}
		Collections.sort(itemList, comp);
	}

	private void sendItemListToClient() {
		NBTTagCompound tag = new NBTTagCompound();
		NBTTagList list = new NBTTagList();
		for (StoredItemStack s : itemList) {
			list.appendTag(s.writeToNBT(new NBTTagCompound()));
		}
		tag.setTag("items", list);
		tag.setInteger("sort", terminal.getSorting());

		for (Object crafter : crafters) {
			if (crafter instanceof EntityPlayer) {
				NetworkHandler.INSTANCE.sendTo(new DataPacket(tag), (net.minecraft.entity.player.EntityPlayerMP) crafter);
			}
		}
	}

	public List<StoredItemStack> getItemList() {
		return itemList;
	}

	public void receiveClientAction(NBTTagCompound tag) {
		String action = tag.getString("action");
		if ("pull".equals(action)) {
			StoredItemStack stack = StoredItemStack.readFromNBT(tag.getCompoundTag("stack"));
			int max = tag.getInteger("max");
			if (stack != null) {
				StoredItemStack pulled = terminal.pullStack(stack, max);
				if (pulled != null) {
					ItemStack playerStack = pulled.getActualStack();
					// Try to add to player inventory
					if (!playerInv.addItemStackToInventory(playerStack)) {
						terminal.pushStack(new StoredItemStack(playerStack));
					}
				}
			}
		} else if ("push".equals(action)) {
			int slot = tag.getInteger("slot");
			if (slot >= 0 && slot < playerInv.getSizeInventory()) {
				ItemStack stack = playerInv.getStackInSlot(slot);
				if (stack != null) {
					ItemStack remainder = terminal.pushStack(stack);
					playerInv.setInventorySlotContents(slot, remainder);
				}
			}
		} else if ("sort".equals(action)) {
			terminal.setSorting(tag.getInteger("value"));
		} else if ("search".equals(action)) {
			searchTerm = tag.getString("value");
			terminal.setLastSearch(searchTerm);
			lastChangeCount = -1; // force refresh
		}
	}

	public void receiveItemList(NBTTagCompound tag) {
		itemList.clear();
		NBTTagList list = tag.getTagList("items", 10);
		for (int i = 0; i < list.tagCount(); i++) {
			StoredItemStack s = StoredItemStack.readFromNBT(list.getCompoundTagAt(i));
			if (s != null) {
				itemList.add(s);
			}
		}
		sortType = tag.getInteger("sort");
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		Slot slot = (Slot) this.inventorySlots.get(index);
		if (slot != null && slot.getHasStack()) {
			ItemStack stack = slot.getStack();
			if (index >= playerSlotsStart) {
				// Player slot -> push to network
				ItemStack remainder = terminal.pushStack(stack.copy());
				slot.putStack(remainder);
				slot.onSlotChanged();
				return null;
			}
		}
		return null;
	}

	public TileEntityStorageTerminal getTerminal() {
		return terminal;
	}
}
