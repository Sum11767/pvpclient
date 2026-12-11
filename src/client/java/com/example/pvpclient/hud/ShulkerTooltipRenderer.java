package com.example.pvpclient.hud;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public class ShulkerTooltipRenderer {
    private static final NonNullList<ItemStack> SLOT_BUFFER = NonNullList.withSize(27, ItemStack.EMPTY);

    public static void renderPreview(GuiGraphics graphics, Font font, ItemStack stack, int mouseX, int mouseY) {
        if (!ModConfig.INSTANCE.shulkerPreview || stack.isEmpty() || !stack.is(ItemTags.SHULKER_BOXES)) {
            return;
        }

        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents == null) return;

        for (int i = 0; i < 27; i++) {
            SLOT_BUFFER.set(i, ItemStack.EMPTY);
        }
        contents.copyInto(SLOT_BUFFER);

        boolean hasAny = false;
        for (int i = 0; i < 27; i++) {
            if (!SLOT_BUFFER.get(i).isEmpty()) {
                hasAny = true;
                break;
            }
        }
        if (!hasAny) return;

        int boxW = 9 * 18 + 8;
        int boxH = 3 * 18 + 8;
        int screenW = graphics.guiWidth();
        int screenH = graphics.guiHeight();

        int x = mouseX + 10;
        int y = mouseY + 18;
        if (x + boxW > screenW - 4) x = Math.max(4, mouseX - boxW - 10);
        if (y + boxH > screenH - 4) y = Math.max(4, mouseY - boxH - 12);

        graphics.fill(x - 1, y - 1, x + boxW + 1, y + boxH + 1, 0xFF7B4BB7);
        graphics.fill(x, y, x + boxW, y + boxH, 0xEE14101C);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int idx = row * 9 + col;
                int sx = x + 4 + col * 18;
                int sy = y + 4 + row * 18;
                graphics.fill(sx, sy, sx + 16, sy + 16, 0x552E243D);

                ItemStack item = SLOT_BUFFER.get(idx);
                if (!item.isEmpty()) {
                    graphics.renderItem(item, sx, sy);
                    graphics.renderItemDecorations(font, item, sx, sy);
                }
            }
        }
    }
}
