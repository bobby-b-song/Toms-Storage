package com.tom.storagemod.block;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.tom.storagemod.StorageMod;
import com.tom.storagemod.tile.TileEntityInventoryHopper;

public class BlockInventoryHopper extends BlockContainer {

	public BlockInventoryHopper() {
		super(Material.wood);
		setHardness(3.0F);
		setStepSound(soundTypeWood);
		setCreativeTab(StorageMod.STORAGE_TAB);
		setBlockTextureName(StorageMod.modid + ":basic_inventory_hopper");
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileEntityInventoryHopper();
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		// meta stores the facing direction (0-5 for the 6 directions)
		int facing = determineOrientation(world, x, y, z, placer);
		world.setBlockMetadataWithNotify(x, y, z, facing, 2);
	}

	public static int determineOrientation(World world, int x, int y, int z, EntityLivingBase placer) {
		if (MathHelper.abs((float) placer.posX - (float) x) < 2.0F && MathHelper.abs((float) placer.posZ - (float) z) < 2.0F) {
			double d0 = placer.posY + 1.82D - (double) placer.yOffset;
			if (d0 - (double) y > 2.0D) return 1; // up
			if ((double) y - d0 > 0.0D) return 0; // down
		}
		int l = MathHelper.floor_double((double) (placer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
		return l == 0 ? 2 : (l == 1 ? 5 : (l == 2 ? 3 : 4));
	}
}
