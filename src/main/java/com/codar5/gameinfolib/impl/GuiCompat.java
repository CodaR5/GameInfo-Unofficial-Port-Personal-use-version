package com.codar5.gameinfolib.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Small bridge between the 26.x GuiGraphicsExtractor-style calls used by the
 * original sources and the 1.19.2 PoseStack based GUI API.
 */
public final class GuiCompat {

    private GuiCompat() {
    }

    public static void fill(PoseStack pose, int x1, int y1, int x2, int y2, int color) {
        GuiComponent.fill(pose, x1, y1, x2, y2, color);
    }

    public static void enableScissor(int x1, int y1, int x2, int y2) {
        GuiComponent.enableScissor(x1, y1, x2, y2);
    }

    public static void disableScissor() {
        GuiComponent.disableScissor();
    }

    public static void text(PoseStack pose, Font font, Component text, int x, int y, int color, boolean shadow) {
        if (shadow) {
            font.drawShadow(pose, text, (float) x, (float) y, color);
        } else {
            font.draw(pose, text, (float) x, (float) y, color);
        }
    }

    public static void centeredText(PoseStack pose, Font font, Component text, int centerX, int y, int color) {
        GuiComponent.drawCenteredString(pose, font, text, centerX, y, color);
    }

    public static void item(ItemStack stack, int x, int y) {
        Minecraft.getInstance().getItemRenderer().renderGuiItem(stack, x, y);
    }
}
