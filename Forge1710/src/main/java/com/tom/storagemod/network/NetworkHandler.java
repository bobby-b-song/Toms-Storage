package com.tom.storagemod.network;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

import com.tom.storagemod.StorageMod;

public class NetworkHandler {
	public static SimpleNetworkWrapper INSTANCE;

	public static void init() {
		INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(StorageMod.modid);
		INSTANCE.registerMessage(DataPacket.Handler.class, DataPacket.class, 0, Side.SERVER);
		INSTANCE.registerMessage(DataPacket.Handler.class, DataPacket.class, 1, Side.CLIENT);
	}
}
