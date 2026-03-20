package com.tom.storagemod.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

import com.tom.storagemod.StorageMod;

public class BlockTrim extends Block {

	public BlockTrim() {
		super(Material.wood);
		setHardness(3.0F);
		setStepSound(soundTypeWood);
		setCreativeTab(StorageMod.STORAGE_TAB);
		setBlockTextureName(StorageMod.modid + ":trim");
	}

	public boolean isTrim() {
		return true;
	}
}
