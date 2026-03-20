package com.tom.storagemod;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class Config {
	public static Configuration config;

	public static boolean onlyTrims = false;
	public static int invConnectorScanRange = 16;
	public static int invConnectorCableRange = 2048;
	public static int wirelessRange = 16;
	public static int basicHopperCooldown = 10;

	public static void load(FMLPreInitializationEvent event) {
		config = new Configuration(new File(event.getModConfigurationDirectory(), StorageMod.modid + ".cfg"));
		config.load();

		onlyTrims = config.getBoolean("onlyTrimsConnect", "general", false,
				"Only Allow Trims to Connect Inventories");
		invConnectorScanRange = config.getInt("inventoryConnectorRange", "general", 16, 4, 256,
				"Inventory Connector Range");
		invConnectorCableRange = config.getInt("invCableConnectorMaxScanSize", "general", 2048, 16, Integer.MAX_VALUE,
				"Inventory Cable Connector Maximum number of cables");
		wirelessRange = config.getInt("wirelessReach", "general", 16, 4, 64,
				"Wireless terminal reach");
		basicHopperCooldown = config.getInt("basicHopperCooldown", "general", 10, 1, 200,
				"Base tick cooldown for Basic Inventory Hopper item transfer");

		if (config.hasChanged()) {
			config.save();
		}
	}
}
