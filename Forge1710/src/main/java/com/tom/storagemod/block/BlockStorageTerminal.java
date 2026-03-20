package com.tom.storagemod.block;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.tom.storagemod.GuiHandler;
import com.tom.storagemod.StorageMod;
import com.tom.storagemod.tile.TileEntityStorageTerminal;

public class BlockStorageTerminal extends BlockContainer {

	public BlockStorageTerminal() {
		super(Material.wood);
		setHardness(3.0F);
		setStepSound(soundTypeWood);
		setCreativeTab(StorageMod.STORAGE_TAB);
		setBlockTextureName(StorageMod.modid + ":storage_terminal");
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileEntityStorageTerminal();
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (!world.isRemote) {
			player.openGui(StorageMod.INSTANCE, GuiHandler.GUI_STORAGE_TERMINAL, world, x, y, z);
		}
		return true;
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int l = MathHelper.floor_double((double) (placer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
		// meta 0-3 = facing direction, 0=south, 1=west, 2=north, 3=east
		switch (l) {
		case 0: world.setBlockMetadataWithNotify(x, y, z, 2, 2); break; // south
		case 1: world.setBlockMetadataWithNotify(x, y, z, 5, 2); break; // west
		case 2: world.setBlockMetadataWithNotify(x, y, z, 3, 2); break; // north
		case 3: world.setBlockMetadataWithNotify(x, y, z, 4, 2); break; // east
		}
	}
}
