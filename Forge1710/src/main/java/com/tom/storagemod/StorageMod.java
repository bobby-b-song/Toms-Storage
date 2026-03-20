package com.tom.storagemod;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.Mod.Instance;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.registry.GameRegistry;

import com.tom.storagemod.block.BlockInventoryConnector;
import com.tom.storagemod.block.BlockStorageTerminal;
import com.tom.storagemod.block.BlockCraftingTerminal;
import com.tom.storagemod.block.BlockInventoryCable;
import com.tom.storagemod.block.BlockTrim;
import com.tom.storagemod.block.BlockOpenCrate;
import com.tom.storagemod.block.BlockInventoryHopper;
import com.tom.storagemod.block.BlockInventoryProxy;
import com.tom.storagemod.item.ItemPaintKit;
import com.tom.storagemod.item.ItemWirelessTerminal;
import com.tom.storagemod.network.NetworkHandler;
import com.tom.storagemod.proxy.CommonProxy;
import com.tom.storagemod.tile.TileEntityInventoryConnector;
import com.tom.storagemod.tile.TileEntityStorageTerminal;
import com.tom.storagemod.tile.TileEntityCraftingTerminal;
import com.tom.storagemod.tile.TileEntityOpenCrate;
import com.tom.storagemod.tile.TileEntityInventoryHopper;
import com.tom.storagemod.tile.TileEntityInventoryProxy;

@Mod(modid = StorageMod.modid, name = "Tom's Simple Storage Mod", version = "1.0.0")
public class StorageMod {
	public static final String modid = "toms_storage";
	public static final Logger LOGGER = LogManager.getLogger("TomsStorage");

	@Instance(StorageMod.modid)
	public static StorageMod INSTANCE;

	@SidedProxy(clientSide = "com.tom.storagemod.proxy.ClientProxy", serverSide = "com.tom.storagemod.proxy.CommonProxy")
	public static CommonProxy proxy;

	public static final CreativeTabs STORAGE_TAB = new CreativeTabs("toms_storage") {
		@Override
		public Item getTabIconItem() {
			return Item.getItemFromBlock(connectorBlock);
		}
	};

	// Blocks
	public static BlockInventoryConnector connectorBlock;
	public static BlockStorageTerminal terminalBlock;
	public static BlockCraftingTerminal craftingTerminalBlock;
	public static BlockTrim trimBlock;
	public static BlockInventoryCable cableBlock;
	public static BlockOpenCrate openCrateBlock;
	public static BlockInventoryHopper hopperBlock;
	public static BlockInventoryProxy proxyBlock;

	// Items
	public static ItemPaintKit paintKitItem;
	public static ItemWirelessTerminal wirelessTerminalItem;

	@EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		Config.load(event);

		// Register blocks
		connectorBlock = registerBlock(new BlockInventoryConnector(), "inventory_connector");
		terminalBlock = registerBlock(new BlockStorageTerminal(), "storage_terminal");
		craftingTerminalBlock = registerBlock(new BlockCraftingTerminal(), "crafting_terminal");
		trimBlock = registerBlock(new BlockTrim(), "trim");
		cableBlock = registerBlock(new BlockInventoryCable(), "inventory_cable");
		openCrateBlock = registerBlock(new BlockOpenCrate(), "open_crate");
		hopperBlock = registerBlock(new BlockInventoryHopper(), "basic_inventory_hopper");
		proxyBlock = registerBlock(new BlockInventoryProxy(), "inventory_proxy");

		// Register items
		paintKitItem = registerItem(new ItemPaintKit(), "paint_kit");
		wirelessTerminalItem = registerItem(new ItemWirelessTerminal(), "wireless_terminal");

		// Register tile entities
		GameRegistry.registerTileEntity(TileEntityInventoryConnector.class, modid + ":inventory_connector");
		GameRegistry.registerTileEntity(TileEntityStorageTerminal.class, modid + ":storage_terminal");
		GameRegistry.registerTileEntity(TileEntityCraftingTerminal.class, modid + ":crafting_terminal");
		GameRegistry.registerTileEntity(TileEntityOpenCrate.class, modid + ":open_crate");
		GameRegistry.registerTileEntity(TileEntityInventoryHopper.class, modid + ":basic_inventory_hopper");
		GameRegistry.registerTileEntity(TileEntityInventoryProxy.class, modid + ":inventory_proxy");

		// Register network
		NetworkHandler.init();

		proxy.preInit();
	}

	@EventHandler
	public void init(FMLInitializationEvent event) {
		NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());
		proxy.init();
	}

	@SuppressWarnings("unchecked")
	private static <T extends Block> T registerBlock(T block, String name) {
		block.setBlockName(modid + "." + name);
		GameRegistry.registerBlock(block, ItemBlock.class, name);
		return block;
	}

	@SuppressWarnings("unchecked")
	private static <T extends Item> T registerItem(T item, String name) {
		item.setUnlocalizedName(modid + "." + name);
		GameRegistry.registerItem(item, name);
		return item;
	}
}
