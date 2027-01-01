package com.codar5.gameinfo.command;

import com.codar5.gameinfo.network.WorldSeedStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

public class SeedChatListener {

    public static void register() {
        // Interception is performed by ChatScreenMixin on 1.19.2 (ClientSendMessageEvents is unavailable).
    }

    /**
     * @return true when the message should be sent normally, false when it was consumed.
     */
    public static boolean handleSend(String message) {
        if (!message.startsWith("/giseed set ")) return true;

        LocalPlayer player = Minecraft.getInstance().player;
        String seedText = message.substring("/giseed set ".length()).trim();
        try {
            long seed = Long.parseLong(seedText);
            WorldSeedStore.setManual(seed);
            if (player != null) {
                player.sendSystemMessage(Component.literal("§aGameinfo: slime-chunk seed " + seed + " saved for this server"));
            }
        } catch (NumberFormatException e) {
            if (player != null) {
                player.sendSystemMessage(Component.literal("§cGameinfo: Invalid seed format!"));
            }
        }
        return false;
    }
}
