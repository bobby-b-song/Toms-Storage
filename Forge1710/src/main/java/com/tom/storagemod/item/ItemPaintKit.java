package com.tom.storagemod.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import com.tom.storagemod.StorageMod;
import com.tom.storagemod.block.BlockTrim;

public class ItemPaintKit extends Item {

	public ItemPaintKit() {
		setMaxStackSize(1);
		setMaxDamage(100);
		setCreativeTab(StorageMod.STORAGE_TAB);
		setTextureName(StorageMod.modid + ":paint_kit");
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) return true;

		Block block = world.getBlock(x, y, z);

		if (player.isSneaking()) {
			// Store the block to paint with
			if (!stack.hasTagCompound()) {
				stack.setTagCompound(new NBTTagCompound());
			}
			stack.getTagCompound().setString("paintBlock", Block.blockRegistry.getNameForObject(block));
			stack.getTagCompound().setInteger("paintMeta", world.getBlockMetadata(x, y, z));
			return true;
		}

		// Paint the target block (only paintable blocks like trim)
		if (block instanceof BlockTrim) {
			stack.damageItem(1, player);
			return true;
		}

		return false;
	}
}
