package com.codar5.gameinfo.mixin;

import com.codar5.gameinfo.command.SeedChatListener;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {

    @Redirect(
            method = "handleChatInput",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;commandSigned(Ljava/lang/String;Lnet/minecraft/network/chat/Component;)V")
    )
    private void gameinfo$interceptSeedCommand(LocalPlayer player, String command, Component preview) {
        if (SeedChatListener.handleSend("/" + command)) {
            player.commandSigned(command, preview);
        }
    }
}
