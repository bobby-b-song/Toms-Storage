package com.tom.storagemod.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.tom.storagemod.StorageMod;

public class BlockInventoryCable extends Block {

	public BlockInventoryCable() {
		super(Material.wood);
		setHardness(2.0F);
		setStepSound(soundTypeWood);
		setCreativeTab(StorageMod.STORAGE_TAB);
		setBlockTextureName(StorageMod.modid + ":inventory_cable");
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	public boolean isCable() {
		return true;
	}

	public static boolean isCableBlock(Block block) {
		return block instanceof BlockInventoryCable || (block instanceof BlockInventoryConnector);
	}
}
