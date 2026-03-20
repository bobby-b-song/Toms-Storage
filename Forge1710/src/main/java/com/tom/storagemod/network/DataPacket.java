package com.tom.storagemod.network;

import net.minecraft.nbt.NBTTagCompound;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

import io.netty.buffer.ByteBuf;

public class DataPacket implements IMessage {
	public NBTTagCompound tag;

	public DataPacket() {
		tag = new NBTTagCompound();
	}

	public DataPacket(NBTTagCompound tag) {
		this.tag = tag;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		tag = ByteBufUtils.readTag(buf);
	}

	@Override
	public void toBytes(ByteBuf buf) {
		ByteBufUtils.writeTag(buf, tag);
	}

	public static class Handler implements IMessageHandler<DataPacket, IMessage> {
		@Override
		public IMessage onMessage(DataPacket message, MessageContext ctx) {
			if (ctx.side.isServer()) {
				handleServer(message, ctx);
			}
			return null;
		}

		private void handleServer(DataPacket message, MessageContext ctx) {
			NBTTagCompound tag = message.tag;
			if (tag.hasKey("action")) {
				String action = tag.getString("action");
				// Handle sorting, search, and other client->server actions
				// These are handled by the container's receiveClientAction method
			}
		}
	}
}
