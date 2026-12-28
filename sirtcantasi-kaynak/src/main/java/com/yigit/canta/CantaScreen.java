package com.yigit.canta;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

public class CantaScreen extends HandledScreen<CantaScreenHandler> {
    private ButtonWidget craftButton;

    public CantaScreen(CantaScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 258;
        this.backgroundHeight = handler.rows * 18 + 114;
        this.titleX = 35;
        this.playerInventoryTitleX = 35;
        this.playerInventoryTitleY = 18 + handler.rows * 18 + 3;
    }

    @Override
    protected void init() {
        super.init();
        craftButton = addDrawableChild(ButtonWidget.builder(Text.literal("C"), b -> click(2))
                .dimensions(x + 233, y + 76, 18, 18)
                .tooltip(Tooltip.of(Text.translatable("gui.sirtcantasi.uretim")))
                .build());
        if (handler.placed) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Zz"), b -> click(3))
                    .dimensions(x + 233, y + 98, 18, 18)
                    .tooltip(Tooltip.of(Text.translatable("gui.sirtcantasi.uyku")))
                    .build());
        }
    }

    private void click(int id) {
        client.interactionManager.clickButton(handler.syncId, id);
    }

    private int tankHeight() {
        return handler.rows * 18;
    }

    private boolean overTank(int tank, double mouseX, double mouseY) {
        int left = x + (tank == 0 ? 8 : 204);
        return mouseX >= left && mouseX < left + 20 && mouseY >= y + 18 && mouseY < y + 18 + tankHeight();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (int tank = 0; tank < 2; tank++) {
            if (overTank(tank, mouseX, mouseY)) {
                click(tank);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        context.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFF2B1B10);
        context.fill(x + 2, y + 2, x + backgroundWidth - 2, y + backgroundHeight - 2, 0xFFC6C6C6);
        for (Slot slot : handler.slots) {
            int sx = x + slot.x;
            int sy = y + slot.y;
            context.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF373737);
            context.fill(sx, sy, sx + 17, sy + 17, 0xFFFFFFFF);
            context.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
        }
        for (int tank = 0; tank < 2; tank++) {
            int left = x + (tank == 0 ? 8 : 204);
            int top = y + 18;
            int height = tankHeight();
            context.fill(left - 1, top - 1, left + 21, top + height + 1, 0xFF373737);
            context.fill(left, top, left + 20, top + height, 0xFF8B8B8B);
            int filled = height * handler.amount(tank) / Math.max(1, handler.capacity);
            int color = handler.fluid(tank) == CantaData.LAVA ? 0xFFE8661A : 0xFF3F76E4;
            context.fill(left, top + height - filled, left + 20, top + height, color);
            for (int mark = 1; mark < handler.capacity / CantaData.BUCKET; mark++) {
                int my = top + height - height * mark * CantaData.BUCKET / handler.capacity;
                context.fill(left, my, left + 6, my + 1, 0xFF373737);
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        craftButton.visible = handler.hasCraftingUpgrade();
        super.render(context, mouseX, mouseY, delta);
        drawMouseoverTooltip(context, mouseX, mouseY);
        for (int tank = 0; tank < 2; tank++) {
            if (overTank(tank, mouseX, mouseY)) {
                String key = handler.fluid(tank) == CantaData.LAVA ? "lav"
                        : handler.fluid(tank) == CantaData.WATER ? "su" : "bos";
                context.drawTooltip(textRenderer, Text.translatable("gui.sirtcantasi." + key,
                        handler.amount(tank), handler.capacity), mouseX, mouseY);
            }
        }
    }
}
