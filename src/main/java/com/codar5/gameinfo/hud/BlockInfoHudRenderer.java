package com.codar5.gameinfo.hud;

import com.codar5.gameinfo.GameinfoClient;
import com.codar5.gameinfolib.impl.GuiCompat;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class BlockInfoHudRenderer {

    private float getBreakingProgress(Minecraft client) {
        if (client.gameMode == null || !client.gameMode.isDestroying()) {
            return -1.0f;
        }
        return Math.max(0.0f, Math.min(1.0f, client.gameMode.destroyProgress));
    }

    public void render(PoseStack pose) {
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
        GuiCompat.fill(pose, startX, startY, startX + totalWidth, startY + borderThickness, borderColor);
        GuiCompat.fill(pose, startX, startY + totalHeight - borderThickness, startX + totalWidth, startY + totalHeight, borderColor);
        GuiCompat.fill(pose, startX, startY, startX + borderThickness, startY + totalHeight, borderColor);
        GuiCompat.fill(pose, startX + totalWidth - borderThickness, startY, startX + totalWidth, startY + totalHeight, borderColor);

        if (isBreaking) {
            int progressWidth = (int) ((totalWidth - borderThickness * 2) * progress);
            GuiCompat.fill(pose, startX + borderThickness, startY + totalHeight - borderThickness,
                    startX + borderThickness + progressWidth, startY + totalHeight, 0xFFCC8800);
        }

        int bgX = startX + borderThickness;
        int bgY = startY + borderThickness;
        int bgWidth = totalWidth - borderThickness * 2;
        int bgHeight = totalHeight - borderThickness * 2;
        GuiCompat.fill(pose, bgX, bgY, bgX + bgWidth, bgY + bgHeight, 0xB0000000);

        int itemX = bgX + padding;
        int itemY = bgY + padding;
        int textX = itemX + itemSize + textPadding;
        int nameY = bgY + padding + 1;
        int posY = nameY + lineHeight;

        GuiCompat.item(new ItemStack(block), itemX, itemY);

        if (toolIcon.isEmpty() && progressText.isEmpty()) {
            GuiCompat.text(pose, client.font, nameText, textX, nameY, 0xFFE0E0E0, true);
        } else {
            Component nameOnly = Component.literal(blockName);
            GuiCompat.text(pose, client.font, nameOnly, textX, nameY, 0xFFE0E0E0, true);
            int currentX = textX + client.font.width(nameOnly);

            if (!toolIcon.isEmpty()) {
                Component iconText = Component.literal(toolIcon);
                GuiCompat.text(pose, client.font, iconText, currentX, nameY, toolIcon.equals(" ✓") ? 0xFF70C070 : 0xFFC07070, true);
                currentX += client.font.width(iconText);
            }

            if (!progressText.isEmpty() && progress > 0.0f) {
                GuiCompat.text(pose, client.font, Component.literal(progressText), currentX, nameY, 0xFFCC8800, true);
            }
        }

        GuiCompat.text(pose, client.font, posText, textX, posY, 0xFF70C0C0, true);
    }
}
