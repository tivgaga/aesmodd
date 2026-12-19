package com.aesmod.client;

import com.aesmod.energy.EnergyUtil;
import com.aesmod.menu.ElectricFurnaceMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ElectricFurnaceScreen extends AbstractContainerScreen<ElectricFurnaceMenu> {
    // координаты шкалы энергии относительно левого верхнего угла окна
    private static final int BAR_X = 14, BAR_Y = 17, BAR_W = 12, BAR_H = 52;
    // стрелка прогресса
    private static final int ARROW_X = 80, ARROW_Y = 41, ARROW_W = 24, ARROW_H = 6;

    public ElectricFurnaceScreen(ElectricFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        GuiUtil.panel(g, x, y, imageWidth, imageHeight);
        GuiUtil.playerInventory(g, x, y);

        GuiUtil.slot(g, x + 56, y + 35);
        GuiUtil.slot(g, x + 116, y + 35);

        GuiUtil.energyBarVertical(g, x + BAR_X, y + BAR_Y, BAR_W, BAR_H, menu.getEnergy(), menu.getCapacity());
        GuiUtil.barHorizontal(g, x + ARROW_X, y + ARROW_Y, ARROW_W, ARROW_H, menu.getProgress(), menu.getTotalTime(), 0xFF4CAF50);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (isHovering(BAR_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            g.renderTooltip(font, Component.translatable("gui.aesmod.energy",
                    EnergyUtil.format(menu.getEnergy()), EnergyUtil.format(menu.getCapacity())), mouseX, mouseY);
        }
        renderTooltip(g, mouseX, mouseY);
    }
}
