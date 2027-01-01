package com.codar5.gameinfo.keybind;

import com.codar5.gameinfo.GameinfoClient;
import com.codar5.gameinfo.gui.GameInfoConfigScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class KeybindHandler {
    private static final int GLFW_KEY_U = GLFW.GLFW_KEY_U;
    private static final int GLFW_KEY_G = GLFW.GLFW_KEY_G;
    private static final String CATEGORY = "key.category.gameinfo.keybindings";

    private static KeyMapping openGuiKeyBinding;
    public static KeyMapping ponderKeyBinding;

    public static void register() {
        openGuiKeyBinding = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.gameinfo.open_gui", GLFW_KEY_U, CATEGORY)
        );

        ponderKeyBinding = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.gameinfo.ponder", GLFW_KEY_G, CATEGORY)
        );

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openGuiKeyBinding.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new GameInfoConfigScreen(null));
                }
            }
        });
    }
}
