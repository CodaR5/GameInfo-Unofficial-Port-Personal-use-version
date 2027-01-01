package com.codar5.gameinfo.hud;

import com.codar5.gameinfo.GameinfoClient;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import java.lang.reflect.Field;

public class BlockInfoHudRenderer implements LayeredDraw.Layer {

    private static final Field DESTROY_PROGRESS;

    static {
        Field field = null;
        try {
            field = net.minecraft.client.multiplayer.MultiPlayerGameMode.class.getDeclaredField("destroyProgress");
            field.setAccessible(true);
        } catch (NoSuchFieldException ignored) {
        }
        DESTROY_PROGRESS = field;
    }

    private float getBreakingProgress(Minecraft client) {
        if (client.gameMode == null || !client.gameMode.isDestroying() || DESTROY_PROGRESS == null) {
            return -1.0f;
        }
        try {
            return Math.max(0.0f, Math.min(1.0f, DESTROY_PROGRESS.getFloat(client.gameMode)));
        } catch (IllegalAccessException e) {
            return -1.0f;
        }
    }

    @Override
    public void render(GuiGraphics context, DeltaTracker deltaTracker) {
        if (!GameinfoClient.config.showBlockInfo) return;

        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;
        if (client.hitResult == null || client.hitResult.getType() != HitResult.Type.BLOCK) return;

        BlockHitResult hit = (BlockHitResult) client.hitResult;
        BlockPos pos = hit.getBlockPos();
        BlockState state = client.level.getBlockState(pos);
        Block block = state.getBlock();
        String blockName = block.getName().getString();
        String positionInfo = pos.getX() + ", " + pos.getY() + ", " + pos.getZ();

        String toolIcon = "";
        ItemStack heldItem = client.player.getMainHandItem();
        if (!heldItem.isEmpty()) {
            boolean canHarvest = !(block == Blocks.BEDROCK || block == Blocks.BARRIER)
                    && (!state.requiresCorrectToolForDrops() || heldItem.isCorrectToolForDrops(state));
            toolIcon = canHarvest ? " ✓" : " ✗";
        }

        float progress = getBreakingProgress(client);
        boolean isBreaking = progress >= 0.0f;
        String progressText = isBreaking ? String.format(" %.0f%%", progress * 100.0f) : "";

        int screenWidth = client.getWindow().getGuiScaledWidth();
        Component nameText = Component.literal(blockName + toolIcon + progressText);
        Component posText = Component.literal(positionInfo);
        int maxTextWidth = Math.max(client.font.width(nameText), client.font.width(posText));

        int itemSize = 16;
        int padding = 8;
        int textPadding = 6;
        int lineHeight = 11;
        int borderThickness = 1;

        int totalWidth = itemSize + textPadding + maxTextWidth + padding * 2 + borderThickness * 2;
        int totalHeight = itemSize + padding * 2 + borderThickness * 2;
        int startX = (screenWidth - totalWidth) / 2;
        int startY = 10;

        int borderColor = 0xFFAAAAAA;
        context.fill(startX, startY, startX + totalWidth, startY + borderThickness, borderColor);
        context.fill(startX, startY + totalHeight - borderThickness, startX + totalWidth, startY + totalHeight, borderColor);
        context.fill(startX, startY, startX + borderThickness, startY + totalHeight, borderColor);
        context.fill(startX + totalWidth - borderThickness, startY, startX + totalWidth, startY + totalHeight, borderColor);

        if (isBreaking) {
            int progressWidth = (int) ((totalWidth - borderThickness * 2) * progress);
            context.fill(startX + borderThickness, startY + totalHeight - borderThickness,
                    startX + borderThickness + progressWidth, startY + totalHeight, 0xFFCC8800);
        }

        int bgX = startX + borderThickness;
        int bgY = startY + borderThickness;
        int bgWidth = totalWidth - borderThickness * 2;
        int bgHeight = totalHeight - borderThickness * 2;
        context.fill(bgX, bgY, bgX + bgWidth, bgY + bgHeight, 0xB0000000);

        int itemX = bgX + padding;
        int itemY = bgY + padding;
        int textX = itemX + itemSize + textPadding;
        int nameY = bgY + padding + 1;
        int posY = nameY + lineHeight;

        context.renderItem(new ItemStack(block), itemX, itemY);

        if (toolIcon.isEmpty() && progressText.isEmpty()) {
            context.drawString(client.font, nameText, textX, nameY, 0xFFE0E0E0, true);
        } else {
            Component nameOnly = Component.literal(blockName);
            context.drawString(client.font, nameOnly, textX, nameY, 0xFFE0E0E0, true);
            int currentX = textX + client.font.width(nameOnly);

            if (!toolIcon.isEmpty()) {
                Component iconText = Component.literal(toolIcon);
                context.drawString(client.font, iconText, currentX, nameY, toolIcon.equals(" ✓") ? 0xFF70C070 : 0xFFC07070, true);
                currentX += client.font.width(iconText);
            }

            if (!progressText.isEmpty() && progress > 0.0f) {
                context.drawString(client.font, Component.literal(progressText), currentX, nameY, 0xFFCC8800, true);
            }
        }

        context.drawString(client.font, posText, textX, posY, 0xFF70C0C0, true);
    }
}
