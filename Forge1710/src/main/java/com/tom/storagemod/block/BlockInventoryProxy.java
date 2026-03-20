package com.tom.storagemod.block;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.tom.storagemod.StorageMod;
import com.tom.storagemod.tile.TileEntityInventoryProxy;

public class BlockInventoryProxy extends BlockContainer {

	public BlockInventoryProxy() {
		super(Material.wood);
		setHardness(3.0F);
		setStepSound(soundTypeWood);
		setCreativeTab(StorageMod.STORAGE_TAB);
		setBlockTextureName(StorageMod.modid + ":inventory_proxy");
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileEntityInventoryProxy();
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int facing = BlockInventoryHopper.determineOrientation(world, x, y, z, placer);
		world.setBlockMetadataWithNotify(x, y, z, facing, 2);
	}
}
