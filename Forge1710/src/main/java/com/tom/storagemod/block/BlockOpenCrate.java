package com.tom.storagemod.block;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.tom.storagemod.StorageMod;
import com.tom.storagemod.tile.TileEntityOpenCrate;

public class BlockOpenCrate extends BlockContainer {

	public BlockOpenCrate() {
		super(Material.wood);
		setHardness(3.0F);
		setStepSound(soundTypeWood);
		setCreativeTab(StorageMod.STORAGE_TAB);
		setBlockTextureName(StorageMod.modid + ":open_crate");
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileEntityOpenCrate();
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int l = MathHelper.floor_double((double) (placer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
		switch (l) {
		case 0: world.setBlockMetadataWithNotify(x, y, z, 2, 2); break;
		case 1: world.setBlockMetadataWithNotify(x, y, z, 5, 2); break;
		case 2: world.setBlockMetadataWithNotify(x, y, z, 3, 2); break;
		case 3: world.setBlockMetadataWithNotify(x, y, z, 4, 2); break;
		}
	}
}
