package com.codar5.gameinfolib.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Matrix4f;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.BufferUtils;

public final class FloatingTextManager {

    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static final int LIFE_MS = 900;
    private static final int MAX_ENTRIES = 128;
    private static final double RISE_BLOCKS = 0.9;
    private static final double FADE_START = 0.55;
    private static final float SCALE = 1.8f;

    private static final float[] VIEW = new float[16];
    private static final float[] PROJECTION = new float[16];
    private static boolean hasMatrices;
    private static double cameraX;
    private static double cameraY;
    private static double cameraZ;

    private FloatingTextManager() {
    }

    public static void spawn(double x, double y, double z, Component text, int color) {
        if (text == null) return;
        if (ENTRIES.size() >= MAX_ENTRIES) {
            ENTRIES.remove(0);
        }
        ENTRIES.add(new Entry(x, y, z, text, color, System.currentTimeMillis()));
    }

    public static void clear() {
        ENTRIES.clear();
    }

    /** Captures the world view/projection matrices once per frame (WorldRenderEvents.AFTER_SETUP). */
    public static void capture(WorldRenderContext context) {
        if (context.matrixStack() == null || context.projectionMatrix() == null) return;
        float[] view = toArray(context.matrixStack().last().pose());
        float[] projection = toArray(context.projectionMatrix());
        System.arraycopy(view, 0, VIEW, 0, 16);
        System.arraycopy(projection, 0, PROJECTION, 0, 16);
        Vec3 camera = context.camera().getPosition();
        cameraX = camera.x;
        cameraY = camera.y;
        cameraZ = camera.z;
        hasMatrices = true;
    }

    private static float[] toArray(Matrix4f matrix) {
        FloatBuffer buffer = BufferUtils.createFloatBuffer(16);
        matrix.store(buffer);
        float[] values = new float[16];
        buffer.get(0, values);
        return values;
    }

    public static void render(PoseStack pose, Font font) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null || ENTRIES.isEmpty()) return;
        if (!hasMatrices) return;

        long now = System.currentTimeMillis();
        ENTRIES.removeIf(entry -> now - entry.start >= LIFE_MS);
        if (ENTRIES.isEmpty()) return;

        int guiWidth = client.getWindow().getGuiScaledWidth();
        int guiHeight = client.getWindow().getGuiScaledHeight();

        for (Entry entry : ENTRIES) {
            double elapsed = (double) (now - entry.start) / LIFE_MS;
            if (elapsed > 1.0) continue;

            double worldX = entry.x;
            double worldY = entry.y + RISE_BLOCKS * elapsed;
            double worldZ = entry.z;

            double relX = worldX - cameraX;
            double relY = worldY - cameraY;
            double relZ = worldZ - cameraZ;

            float viewX = VIEW[0] * (float) relX + VIEW[4] * (float) relY + VIEW[8] * (float) relZ + VIEW[12];
            float viewY = VIEW[1] * (float) relX + VIEW[5] * (float) relY + VIEW[9] * (float) relZ + VIEW[13];
            float viewZ = VIEW[2] * (float) relX + VIEW[6] * (float) relY + VIEW[10] * (float) relZ + VIEW[14];
            float viewW = VIEW[3] * (float) relX + VIEW[7] * (float) relY + VIEW[11] * (float) relZ + VIEW[15];

            float clipX = PROJECTION[0] * viewX + PROJECTION[4] * viewY + PROJECTION[8] * viewZ + PROJECTION[12] * viewW;
            float clipY = PROJECTION[1] * viewX + PROJECTION[5] * viewY + PROJECTION[9] * viewZ + PROJECTION[13] * viewW;
            float clipZ = PROJECTION[2] * viewX + PROJECTION[6] * viewY + PROJECTION[10] * viewZ + PROJECTION[14] * viewW;
            float clipW = PROJECTION[3] * viewX + PROJECTION[7] * viewY + PROJECTION[11] * viewZ + PROJECTION[15] * viewW;

            if (clipW <= 0.15f) continue;

            float ndcX = clipX / clipW;
            float ndcY = clipY / clipW;
            float ndcZ = clipZ / clipW;
            if (ndcZ < -1.0f || ndcZ > 1.0f) continue;

            double screenX = (ndcX + 1.0) * 0.5 * guiWidth;
            double screenY = (1.0 - ndcY) * 0.5 * guiHeight;
            if (screenX < -160 || screenX > guiWidth + 160 || screenY < -160 || screenY > guiHeight + 160) continue;

            int alpha = 255;
            if (elapsed > FADE_START) {
                double fade = 1.0 - (elapsed - FADE_START) / (1.0 - FADE_START);
                alpha = (int) Math.max(0, Math.min(255, Math.round(255 * fade)));
            }
            int color = (alpha << 24) | (entry.color & 0x00FFFFFF);
            int width = font.width(entry.text);
            pose.pushPose();
            pose.translate(screenX, screenY, 0.0);
            pose.scale(SCALE, SCALE, 1.0f);
            GuiCompat.text(pose, font, entry.text, -width / 2, -font.lineHeight / 2, color, true);
            pose.popPose();
        }
    }

    private static final class Entry {
        private final double x;
        private final double y;
        private final double z;
        private final Component text;
        private final int color;
        private final long start;

        private Entry(double x, double y, double z, Component text, int color, long start) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.text = text;
            this.color = color;
            this.start = start;
        }
    }
}
