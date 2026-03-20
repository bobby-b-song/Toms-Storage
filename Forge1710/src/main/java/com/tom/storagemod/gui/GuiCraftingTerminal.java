package com.tom.storagemod.gui;

import org.lwjgl.opengl.GL11;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import com.tom.storagemod.StorageMod;

public class GuiCraftingTerminal extends GuiStorageTerminal {
	private static final ResourceLocation TEXTURE = new ResourceLocation(StorageMod.modid, "textures/gui/crafting_terminal.png");

	public GuiCraftingTerminal(ContainerCraftingTerminal container) {
		super(container);
		this.ySize = 256;
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		mc.getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		super.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		fontRendererObj.drawString(StatCollector.translateToLocal("menu.toms_storage.crafting_terminal"), 8, -10, 0x404040);
	}
}
