package com.aesmod.client;

import com.aesmod.energy.EnergyUtil;
import com.aesmod.item.BatteryItem;
import com.aesmod.menu.BatteryStationMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class BatteryStationScreen extends AbstractContainerScreen<BatteryStationMenu> {
    private static final int BAR_X = 26, BAR_Y = 62, BAR_W = 124, BAR_H = 8;

    public BatteryStationScreen(BatteryStationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        GuiUtil.panel(g, x, y, imageWidth, imageHeight);
        GuiUtil.playerInventory(g, x, y);
        GuiUtil.slot(g, x + 80, y + 35);

        ItemStack battery = menu.getBattery();
        if (battery.getItem() instanceof BatteryItem item) {
            int energy = BatteryItem.getEnergy(battery);
            GuiUtil.barHorizontal(g, x + BAR_X, y + BAR_Y, BAR_W, BAR_H, energy, item.getCapacity(), 0xFF00B4D8);

            Component text = Component.translatable("gui.aesmod.energy",
                    EnergyUtil.format(energy), EnergyUtil.format(item.getCapacity()));
            g.drawString(font, text, x + (imageWidth - font.width(text)) / 2, y + 22, 0x404040, false);
        } else {
            GuiUtil.barHorizontal(g, x + BAR_X, y + BAR_Y, BAR_W, BAR_H, 0, 1, 0);
            Component text = Component.translatable("gui.aesmod.no_battery");
            g.drawString(font, text, x + (imageWidth - font.width(text)) / 2, y + 22, 0x404040, false);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
