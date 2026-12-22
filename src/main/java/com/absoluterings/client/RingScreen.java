package com.absoluterings.client;

import com.absoluterings.menu.RingMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class RingScreen extends AbstractContainerScreen<RingMenu> {
    private static final int SKIN = 0xFF8A6A58, SKIN_EDGE = 0xFF3A2A28;

    public RingScreen(RingMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = RingMenu.WIDTH;
        imageHeight = RingMenu.HEIGHT;
        inventoryLabelX = 31;
        inventoryLabelY = 129;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        panel(g, x, y, imageWidth, imageHeight, 0xF0141020, 0xFF7A62B8);

        // Telapak kiri dan kanan.
        panel(g, x + 12, y + 80, 74, 40, SKIN, SKIN_EDGE);
        panel(g, x + 136, y + 80, 74, 40, SKIN, SKIN_EDGE);
        for (int i = 0; i < 10; i++) {
            int sx = x + RingMenu.POS[i][0], sy = y + RingMenu.POS[i][1];
            if (i % 5 == 0) {
                panel(g, sx - 3, sy - 4, 22, 26, SKIN, SKIN_EDGE); // ibu jari
            } else {
                panel(g, sx - 1, sy - 4, 18, 86 - RingMenu.POS[i][1] + 6, SKIN, SKIN_EDGE);
            }
        }
        for (int i = 0; i < menu.slots.size(); i++) {
            var slot = menu.slots.get(i);
            panel(g, x + slot.x - 1, y + slot.y - 1, 18, 18, 0xFF2A2438,
                    i >= 10 && i < 14 ? 0xFFD9B44A : 0xFF6B5E8C);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, (imageWidth - font.width(title)) / 2, 8, 0xE8DFFF, false);
        g.drawString(font, Component.translatable("gui.absoluterings.left"), 16, 108, 0xFFFFFF, false);
        g.drawString(font, Component.translatable("gui.absoluterings.right"), 170, 108, 0xFFFFFF, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xBDB4D8, false);
    }

    private static void panel(GuiGraphics g, int x, int y, int w, int h, int fill, int edge) {
        g.fill(x, y, x + w, y + h, edge);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }
}
