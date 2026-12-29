package dev.sonara.arcanecombat.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class RuneBeltScreen extends AbstractContainerScreen<RuneBeltMenu> {
    private static final int PANEL = 0xF20B1220;
    private static final int PANEL_LIGHT = 0xFF17263A;
    private static final int GOLD = 0xFFD6A85C;
    private static final int GOLD_DARK = 0xFF76502D;
    private static final int SLOT = 0xC9142030;

    public RuneBeltScreen(RuneBeltMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 132;
        this.titleLabelX = 9;
        this.titleLabelY = 6;
        this.inventoryLabelX = 9;
        this.inventoryLabelY = 39;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        // Layered arcane-metal frame instead of the vanilla generic chest texture.
        graphics.fill(x - 2, y - 2, x + imageWidth + 2, y + imageHeight + 2, 0xB9000000);
        graphics.fillGradient(x, y, x + imageWidth, y + imageHeight, PANEL_LIGHT, PANEL);
        graphics.fill(x + 2, y + 2, x + imageWidth - 2, y + 3, GOLD);
        graphics.fill(x + 2, y + imageHeight - 3, x + imageWidth - 2, y + imageHeight - 2, GOLD_DARK);
        graphics.fill(x + 2, y + 2, x + 3, y + imageHeight - 2, GOLD_DARK);
        graphics.fill(x + imageWidth - 3, y + 2, x + imageWidth - 2, y + imageHeight - 2, GOLD_DARK);

        // Rune sockets.
        graphics.fill(x + 7, y + 15, x + imageWidth - 7, y + 39, 0xAA080F1A);
        for (int i = 0; i < 3; i++) {
            int sx = x + 61 + i * 18;
            graphics.fill(sx - 2, y + 16, sx + 18, y + 36, GOLD_DARK);
            graphics.fillGradient(sx - 1, y + 17, sx + 17, y + 35, SLOT, 0xFF080D16);
            graphics.fill(sx, y + 17, sx + 16, y + 18, 0x66F4D59A);
        }

        // Separate inventory compartment and its header rule.
        graphics.fill(x + 6, y + 43, x + imageWidth - 6, y + 45, GOLD_DARK);
        graphics.fill(x + 7, y + 46, x + imageWidth - 7, y + imageHeight - 7, 0x55202E42);

        // Small corner marks make the frame read as a crafted interface.
        graphics.fill(x + 5, y + 6, x + 12, y + 7, GOLD);
        graphics.fill(x + imageWidth - 12, y + 6, x + imageWidth - 5, y + 7, GOLD);
        graphics.drawCenteredString(font, Component.literal("✦"), x + imageWidth / 2, y + 5, 0xFFFFD98A);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFFFD98A, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFFC7D3E3, false);
    }
}
