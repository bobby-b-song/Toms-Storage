package com.tom.storagemod.block;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

import com.tom.storagemod.StorageMod;
import com.tom.storagemod.tile.TileEntityInventoryConnector;

public class BlockInventoryConnector extends BlockContainer {

	public BlockInventoryConnector() {
		super(Material.wood);
		setHardness(3.0F);
		setStepSound(soundTypeWood);
		setCreativeTab(StorageMod.STORAGE_TAB);
		setBlockTextureName(StorageMod.modid + ":inventory_connector");
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileEntityInventoryConnector();
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (!world.isRemote) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof TileEntityInventoryConnector) {
				TileEntityInventoryConnector connector = (TileEntityInventoryConnector) te;
				int[] usage = connector.getUsage();
				player.addChatMessage(new ChatComponentTranslation("chat.toms_storage.inventory_connector.free_slots",
						usage[2], usage[1], usage[0]));
			}
		}
		return true;
	}
}
