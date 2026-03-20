package com.tom.storagemod.gui;

import java.util.Arrays;
import java.util.List;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import com.tom.storagemod.StorageMod;
import com.tom.storagemod.inventory.StoredItemStack;
import com.tom.storagemod.network.DataPacket;
import com.tom.storagemod.network.NetworkHandler;

public class GuiStorageTerminal extends GuiContainer {
	private static final ResourceLocation TEXTURE = new ResourceLocation(StorageMod.modid, "textures/gui/storage_terminal.png");

	protected ContainerStorageTerminal container;
	private GuiTextField searchField;
	private int scrollOffset = 0;
	private static final int COLUMNS = 9;
	private static final int ROWS = 5;
	private boolean wasClicking;

	public GuiStorageTerminal(ContainerStorageTerminal container) {
		super(container);
		this.container = container;
		this.xSize = 176;
		this.ySize = 222;
	}

	@Override
	public void initGui() {
		super.initGui();
		Keyboard.enableRepeatEvents(true);
		searchField = new GuiTextField(fontRendererObj, guiLeft + 82, guiTop + 6, 80, 10);
		searchField.setMaxStringLength(100);
		searchField.setEnableBackgroundDrawing(false);
		searchField.setTextColor(0xFFFFFF);
		searchField.setFocused(true);

		String lastSearch = container.getTerminal().getLastSearch();
		if (lastSearch != null && !lastSearch.isEmpty()) {
			searchField.setText(lastSearch);
		}
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		Keyboard.enableRepeatEvents(false);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		mc.getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		// Draw search field
		searchField.drawTextBox();

		// Draw item grid
		drawItemGrid(mouseX, mouseY);

		// Draw scrollbar
		drawScrollbar();
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		fontRendererObj.drawString(StatCollector.translateToLocal("menu.toms_storage.storage_terminal"), 8, -10, 0x404040);

		// Draw item tooltip
		int gridX = guiLeft + 8;
		int gridY = guiTop + 18;
		for (int row = 0; row < ROWS; row++) {
			for (int col = 0; col < COLUMNS; col++) {
				int slotX = gridX + col * 18;
				int slotY = gridY + row * 18;
				if (mouseX >= slotX && mouseX < slotX + 18 && mouseY >= slotY && mouseY < slotY + 18) {
					int index = (scrollOffset + row) * COLUMNS + col;
					List<StoredItemStack> items = container.getItemList();
					if (index >= 0 && index < items.size()) {
						StoredItemStack stack = items.get(index);
						ItemStack display = stack.getStack().copy();
						List<String> tooltip = display.getTooltip(mc.thePlayer, false);
						tooltip.add("\u00a77Count: " + stack.getCount());
						drawHoveringText(tooltip, mouseX - guiLeft, mouseY - guiTop, fontRendererObj);
					}
				}
			}
		}
	}

	private void drawItemGrid(int mouseX, int mouseY) {
		List<StoredItemStack> items = container.getItemList();
		int gridX = guiLeft + 8;
		int gridY = guiTop + 18;

		RenderHelper.enableGUIStandardItemLighting();
		GL11.glEnable(GL11.GL_DEPTH_TEST);

		for (int row = 0; row < ROWS; row++) {
			for (int col = 0; col < COLUMNS; col++) {
				int index = (scrollOffset + row) * COLUMNS + col;
				int slotX = gridX + col * 18;
				int slotY = gridY + row * 18;

				// Draw slot background
				GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

				if (index < items.size()) {
					StoredItemStack stored = items.get(index);
					ItemStack display = stored.getStack().copy();
					itemRender.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), display, slotX + 1, slotY + 1);

					// Draw count
					String countStr = formatCount(stored.getCount());
					GL11.glDisable(GL11.GL_LIGHTING);
					GL11.glDisable(GL11.GL_DEPTH_TEST);
					fontRendererObj.drawStringWithShadow(countStr, slotX + 18 - fontRendererObj.getStringWidth(countStr), slotY + 10, 0xFFFFFF);
					GL11.glEnable(GL11.GL_LIGHTING);
					GL11.glEnable(GL11.GL_DEPTH_TEST);
				}

				// Highlight hovered slot
				if (mouseX >= slotX && mouseX < slotX + 18 && mouseY >= slotY && mouseY < slotY + 18) {
					GL11.glDisable(GL11.GL_LIGHTING);
					GL11.glDisable(GL11.GL_DEPTH_TEST);
					GL11.glColorMask(true, true, true, false);
					drawGradientRect(slotX, slotY, slotX + 18, slotY + 18, 0x80FFFFFF, 0x80FFFFFF);
					GL11.glColorMask(true, true, true, true);
					GL11.glEnable(GL11.GL_LIGHTING);
					GL11.glEnable(GL11.GL_DEPTH_TEST);
				}
			}
		}

		RenderHelper.disableStandardItemLighting();
	}

	private void drawScrollbar() {
		// Simple scrollbar rendering
		int totalRows = (container.getItemList().size() + COLUMNS - 1) / COLUMNS;
		if (totalRows > ROWS) {
			int scrollbarX = guiLeft + 174;
			int scrollbarY = guiTop + 18;
			int scrollbarHeight = ROWS * 18;
			int thumbHeight = Math.max(10, scrollbarHeight * ROWS / totalRows);
			int maxScroll = totalRows - ROWS;
			int thumbY = scrollbarY + (scrollbarHeight - thumbHeight) * scrollOffset / Math.max(1, maxScroll);

			drawRect(scrollbarX - 6, scrollbarY, scrollbarX, scrollbarY + scrollbarHeight, 0xFF555555);
			drawRect(scrollbarX - 6, thumbY, scrollbarX, thumbY + thumbHeight, 0xFFAAAAAA);
		}
	}

	private String formatCount(long count) {
		if (count >= 1000000) return String.format("%.1fM", count / 1000000.0);
		if (count >= 10000) return String.format("%.0fK", count / 1000.0);
		if (count >= 1000) return String.format("%.1fK", count / 1000.0);
		return String.valueOf(count);
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if (searchField.isFocused()) {
			if (keyCode == Keyboard.KEY_ESCAPE) {
				searchField.setFocused(false);
				return;
			}
			searchField.textboxKeyTyped(typedChar, keyCode);
			sendSearch();
			return;
		}
		super.keyTyped(typedChar, keyCode);
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		searchField.mouseClicked(mouseX, mouseY, mouseButton);

		// Check if clicking on an item in the grid
		int gridX = guiLeft + 8;
		int gridY = guiTop + 18;
		for (int row = 0; row < ROWS; row++) {
			for (int col = 0; col < COLUMNS; col++) {
				int slotX = gridX + col * 18;
				int slotY = gridY + row * 18;
				if (mouseX >= slotX && mouseX < slotX + 18 && mouseY >= slotY && mouseY < slotY + 18) {
					int index = (scrollOffset + row) * COLUMNS + col;
					List<StoredItemStack> items = container.getItemList();
					if (index >= 0 && index < items.size()) {
						StoredItemStack clicked = items.get(index);
						sendPullRequest(clicked, mouseButton == 0 ? clicked.getStack().getMaxStackSize() : 1);
						return;
					}
				}
			}
		}

		super.mouseClicked(mouseX, mouseY, mouseButton);
	}

	@Override
	public void handleMouseInput() {
		super.handleMouseInput();
		int scroll = Mouse.getEventDWheel();
		if (scroll != 0) {
			int totalRows = (container.getItemList().size() + COLUMNS - 1) / COLUMNS;
			int maxScroll = Math.max(0, totalRows - ROWS);
			scrollOffset -= Integer.signum(scroll);
			scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));
		}
	}

	private void sendSearch() {
		NBTTagCompound tag = new NBTTagCompound();
		tag.setString("action", "search");
		tag.setString("value", searchField.getText());
		NetworkHandler.INSTANCE.sendToServer(new DataPacket(tag));
	}

	private void sendPullRequest(StoredItemStack stack, int max) {
		NBTTagCompound tag = new NBTTagCompound();
		tag.setString("action", "pull");
		tag.setTag("stack", stack.writeToNBT(new NBTTagCompound()));
		tag.setInteger("max", max);
		NetworkHandler.INSTANCE.sendToServer(new DataPacket(tag));
	}

	public void receiveServerData(NBTTagCompound tag) {
		container.receiveItemList(tag);
	}
}
