package com.codar5.gameinfo.keybind;

import com.codar5.gameinfo.GameinfoClient;
import com.codar5.gameinfo.gui.GameInfoConfigScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class KeybindHandler {
    private static final int KEY_U = GLFW.GLFW_KEY_U;
    private static final int KEY_G = GLFW.GLFW_KEY_G;

    private static final String CATEGORY = "key.category.gameinfo.keybindings";

    private static KeyMapping openGuiKeyBinding;
    public static KeyMapping ponderKeyBinding;

    public static void register(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
        openGuiKeyBinding = new KeyMapping("key.gameinfo.open_gui", InputConstants.Type.KEYSYM, KEY_U, CATEGORY);
        ponderKeyBinding = new KeyMapping("key.gameinfo.ponder", InputConstants.Type.KEYSYM, KEY_G, CATEGORY);

        event.register(openGuiKeyBinding);
        event.register(ponderKeyBinding);
    }

    public static void onClientTick(net.minecraft.client.Minecraft mc) {
        if (openGuiKeyBinding == null) return;
        while (openGuiKeyBinding.consumeClick()) {
            if (mc.screen == null) {
                mc.setScreen(new GameInfoConfigScreen(null));
            }
        }
    }
}
