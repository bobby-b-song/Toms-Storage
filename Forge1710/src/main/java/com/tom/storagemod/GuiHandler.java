package com.tom.storagemod;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import cpw.mods.fml.common.network.IGuiHandler;

import com.tom.storagemod.gui.ContainerStorageTerminal;
import com.tom.storagemod.gui.ContainerCraftingTerminal;
import com.tom.storagemod.gui.GuiStorageTerminal;
import com.tom.storagemod.gui.GuiCraftingTerminal;
import com.tom.storagemod.tile.TileEntityStorageTerminal;
import com.tom.storagemod.tile.TileEntityCraftingTerminal;

public class GuiHandler implements IGuiHandler {
	public static final int GUI_STORAGE_TERMINAL = 0;
	public static final int GUI_CRAFTING_TERMINAL = 1;

	@Override
	public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		switch (id) {
		case GUI_STORAGE_TERMINAL:
			if (te instanceof TileEntityStorageTerminal) {
				return new ContainerStorageTerminal(player.inventory, (TileEntityStorageTerminal) te);
			}
			break;
		case GUI_CRAFTING_TERMINAL:
			if (te instanceof TileEntityCraftingTerminal) {
				return new ContainerCraftingTerminal(player.inventory, (TileEntityCraftingTerminal) te);
			}
			break;
		}
		return null;
	}

	@Override
	public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		switch (id) {
		case GUI_STORAGE_TERMINAL:
			if (te instanceof TileEntityStorageTerminal) {
				return new GuiStorageTerminal(new ContainerStorageTerminal(player.inventory, (TileEntityStorageTerminal) te));
			}
			break;
		case GUI_CRAFTING_TERMINAL:
			if (te instanceof TileEntityCraftingTerminal) {
				return new GuiCraftingTerminal(new ContainerCraftingTerminal(player.inventory, (TileEntityCraftingTerminal) te));
			}
			break;
		}
		return null;
	}
}
