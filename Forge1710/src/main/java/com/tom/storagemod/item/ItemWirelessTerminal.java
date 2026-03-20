package com.tom.storagemod.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.tom.storagemod.Config;
import com.tom.storagemod.GuiHandler;
import com.tom.storagemod.StorageMod;
import com.tom.storagemod.tile.TileEntityStorageTerminal;

public class ItemWirelessTerminal extends Item {

	public ItemWirelessTerminal() {
		setMaxStackSize(1);
		setCreativeTab(StorageMod.STORAGE_TAB);
		setTextureName(StorageMod.modid + ":wireless_terminal");
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (world.isRemote) return stack;

		if (!stack.hasTagCompound()) return stack;
		NBTTagCompound tag = stack.getTagCompound();
		if (!tag.hasKey("boundX")) return stack;

		int bx = tag.getInteger("boundX");
		int by = tag.getInteger("boundY");
		int bz = tag.getInteger("boundZ");

		double dist = player.getDistanceSq(bx + 0.5, by + 0.5, bz + 0.5);
		if (dist > Config.wirelessRange * Config.wirelessRange) return stack;

		TileEntity te = world.getTileEntity(bx, by, bz);
		if (te instanceof TileEntityStorageTerminal) {
			player.openGui(StorageMod.INSTANCE, GuiHandler.GUI_STORAGE_TERMINAL, world, bx, by, bz);
		}

		return stack;
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) return true;

		if (player.isSneaking()) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof TileEntityStorageTerminal) {
				if (!stack.hasTagCompound()) {
					stack.setTagCompound(new NBTTagCompound());
				}
				stack.getTagCompound().setInteger("boundX", x);
				stack.getTagCompound().setInteger("boundY", y);
				stack.getTagCompound().setInteger("boundZ", z);
				return true;
			}
		}

		return false;
	}

	public int getRange(EntityPlayer player, ItemStack stack) {
		return Config.wirelessRange;
	}
}
