package com.codar5.gameinfolib.impl;

import com.codar5.gameinfolib.api.PonderTexts;
import com.codar5.gameinfolib.api.PonderTopic;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

public class PonderScreen extends Screen {

    private static final long ANIM_DURATION = 350L;

    private final Screen parent;
    private final PonderTopic topic;
    private final PonderTexts texts;
    private final long startTime;

    private int currentPage;
    private ItemStack cachedIcon;
    private Button actionButton;

    public PonderScreen(Screen parent, PonderTopic topic, PonderTexts texts) {
        super(texts.title());
        this.parent = parent;
        this.topic = topic;
        this.texts = texts;
        this.startTime = System.currentTimeMillis();
    }

    @Override
    protected void init() {
        super.init();

        this.cachedIcon = createIconStack();

        this.actionButton = new Button(this.width / 3 + 40, this.height - 40, 120, 20, this.texts.next(), button -> {
            if (this.currentPage < this.topic.pageCount() - 1) {
                this.currentPage++;
                updateButtonText();
            } else {
                this.onClose();
            }
        });

        this.addRenderableWidget(this.actionButton);
        updateButtonText();
    }

    private ItemStack createIconStack() {
        try {
            return new ItemStack(this.topic.icon());
        } catch (RuntimeException e) {
            return null;
        }
    }

    private void updateButtonText() {
        if (this.actionButton != null) {
            if (this.currentPage >= this.topic.pageCount() - 1) {
                this.actionButton.setMessage(this.texts.close());
            } else {
                this.actionButton.setMessage(this.texts.next());
            }
        }
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        long elapsed = System.currentTimeMillis() - this.startTime;
        float rawProgress = (float) elapsed / ANIM_DURATION;
        rawProgress = Math.max(0.0f, Math.min(1.0f, rawProgress));

        float ease = 1.0f - (float) Math.pow(1.0f - rawProgress, 3);
        float translateY = (1.0f - ease) * 150.0f;

        int maskAlpha = (int) (180 * ease);
        GuiCompat.fill(pose, 0, 0, this.width, this.height, (maskAlpha << 24) | 0x101010);

        int splitPoint = this.width / 3;
        int centerY = this.height / 2;
        int stageX = splitPoint / 2;
        int stageY = centerY - 20;

        pose.pushPose();
        pose.translate(0.0, translateY, 0.0);

        GuiCompat.fill(pose, splitPoint, 0, splitPoint + 2, this.height, 0x60FFFFFF);
        GuiCompat.fill(pose, stageX - 40, stageY - 40, stageX + 40, stageY + 40, 0x80000000);
        GuiCompat.fill(pose, stageX - 40, stageY + 40, stageX + 40, stageY + 42, 0xFFFFD700);

        if (this.cachedIcon != null) {
            float iconScale = 2.5f + (1.5f * ease);
            RenderSystem.getModelViewStack().pushPose();
            RenderSystem.getModelViewStack().translate((double) stageX, (double) stageY, 0.0);
            RenderSystem.getModelViewStack().scale(iconScale, iconScale, 1.0f);
            RenderSystem.applyModelViewMatrix();
            GuiCompat.item(this.cachedIcon, -8, -8);
            RenderSystem.getModelViewStack().popPose();
            RenderSystem.applyModelViewMatrix();
        }

        int titleColor = ((int) (255 * ease) << 24) | 0xFFD700;
        GuiCompat.centeredText(pose, this.font, this.topic.title(), stageX, stageY + 55, titleColor);

        int textX = splitPoint + 40;
        int textY = 60;

        int descAlpha = (int) (255 * ease);
        GuiCompat.text(pose, this.font, this.texts.description(), textX, textY, (descAlpha << 24) | 0xAAAAAA, true);
        textY += 25;

        for (int i = 0; i <= this.currentPage; i++) {
            if (i < this.topic.pageCount()) {
                float lineProgress = (rawProgress - i * 0.05f) / 0.8f;
                lineProgress = Math.max(0.0f, Math.min(1.0f, lineProgress));
                float lineEase = 1.0f - (float) Math.pow(1.0f - lineProgress, 3);

                int lineColor = ((int) (255 * lineEase) << 24) | 0xFFFFFF;
                if (lineEase > 0) {
                    GuiCompat.text(pose, this.font, this.topic.description().get(i), textX, (int) (textY + (1.0f - lineEase) * 20.0f), lineColor, true);
                }
                textY += 16;
            }
        }

        pose.popPose();

        super.render(pose, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
