package com.aesmod.client;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Рисуем окна кодом, без картинок - так не нужны текстуры интерфейса.
 * Потом можно заменить на нормальные PNG-фоны.
 */
public final class GuiUtil {
    private GuiUtil() {}

    /** Серая панель окна в стиле ванилы. */
    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFFC6C6C6);
        g.renderOutline(x, y, w, h, 0xFF000000);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, 0xFFFFFFFF);        // светлый верх
        g.fill(x + 1, y + 1, x + 2, y + h - 1, 0xFFFFFFFF);        // светлый левый край
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, 0xFF555555); // тёмный низ
        g.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, 0xFF555555); // тёмный правый край
    }

    /** Рамка слота 18x18 вокруг предмета, у которого верхний левый угол в (x, y). */
    public static void slot(GuiGraphics g, int x, int y) {
        int x0 = x - 1, y0 = y - 1, x1 = x + 17, y1 = y + 17;
        g.fill(x0, y0, x1, y1, 0xFF8B8B8B);
        g.fill(x0, y0, x1 - 1, y0 + 1, 0xFF373737);
        g.fill(x0, y0, x0 + 1, y1 - 1, 0xFF373737);
        g.fill(x0 + 1, y1 - 1, x1, y1, 0xFFFFFFFF);
        g.fill(x1 - 1, y0 + 1, x1, y1, 0xFFFFFFFF);
    }

    /** Слоты инвентаря игрока (3 ряда + хотбар), как в ванильных окнах. */
    public static void playerInventory(GuiGraphics g, int guiX, int guiY) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                slot(g, guiX + 8 + col * 18, guiY + 84 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            slot(g, guiX + 8 + col * 18, guiY + 142);
        }
    }

    /** Вертикальная шкала энергии (заполняется снизу вверх). */
    public static void energyBarVertical(GuiGraphics g, int x, int y, int w, int h, int energy, int capacity) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF373737);
        g.fill(x, y, x + w, y + h, 0xFF1A1A1A);
        if (capacity > 0 && energy > 0) {
            int filled = Math.max(1, (int) ((long) h * energy / capacity));
            g.fill(x, y + h - filled, x + w, y + h, 0xFFE03A2A);
            g.fill(x, y + h - filled, x + w, y + h - filled + 1, 0xFFFF8A70);
        }
    }

    /** Горизонтальная шкала (слева направо). */
    public static void barHorizontal(GuiGraphics g, int x, int y, int w, int h, int value, int max, int color) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF373737);
        g.fill(x, y, x + w, y + h, 0xFF1A1A1A);
        if (max > 0 && value > 0) {
            int filled = Math.max(1, (int) ((long) w * value / max));
            g.fill(x, y, x + filled, y + h, color);
        }
    }
}
