package com.codar5.gameinfo;

import com.codar5.gameinfo.command.ChunkLoader;
import com.codar5.gameinfo.command.GameInfoCommand;
import com.codar5.gameinfo.command.SeedCommand;
import com.codar5.gameinfo.config.GameInfoConfig;
import com.codar5.gameinfo.gui.GameInfoConfigScreen;
import com.codar5.gameinfo.hud.BlockInfoHudRenderer;
import com.codar5.gameinfo.hud.DamageNumberHudRenderer;
import com.codar5.gameinfo.hud.EntityHealthHudRenderer;
import com.codar5.gameinfo.hud.HudOverlay;
import com.codar5.gameinfo.keybind.KeybindHandler;
import com.codar5.gameinfolib.impl.FloatingTextManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class GameinfoClient {
    public static final String MOD_ID = "gameinfo";
    public static final GameInfoConfig config = new GameInfoConfig();

    private static int cacheCleanupTimer;

    public static void init(IEventBus modBus) {
        modBus.addListener(GameinfoClient::onRegisterKeyMappings);
        modBus.addListener(GameinfoClient::onRegisterGuiLayers);

        NeoForge.EVENT_BUS.addListener(GameinfoClient::onRegisterClientCommands);
        NeoForge.EVENT_BUS.addListener(GameinfoClient::onRegisterServerCommands);
        NeoForge.EVENT_BUS.addListener(GameinfoClient::onClientTickPost);
        NeoForge.EVENT_BUS.addListener(GameinfoClient::onLoggingOut);
        NeoForge.EVENT_BUS.addListener(FloatingTextManager::capture);

        ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory.class,
                () -> (container, parent) -> new GameInfoConfigScreen(parent));
    }

    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        KeybindHandler.register(event);
    }

    private static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerBelow(VanillaGuiLayers.CHAT, ResourceLocation.fromNamespaceAndPath(MOD_ID, "custom_text"), new HudOverlay());
        event.registerBelow(VanillaGuiLayers.CHAT, ResourceLocation.fromNamespaceAndPath(MOD_ID, "block_info"), new BlockInfoHudRenderer());
        event.registerBelow(VanillaGuiLayers.CHAT, ResourceLocation.fromNamespaceAndPath(MOD_ID, "entity_health"), new EntityHealthHudRenderer());
        event.registerBelow(VanillaGuiLayers.CHAT, ResourceLocation.fromNamespaceAndPath(MOD_ID, "damage_number"), new DamageNumberHudRenderer());
    }

    private static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        new GameInfoCommand().register(event.getDispatcher(), event.getBuildContext());
        new SeedCommand().register(event.getDispatcher(), event.getBuildContext());
    }

    private static void onRegisterServerCommands(RegisterCommandsEvent event) {
        new ChunkLoader().register(event.getDispatcher());
    }

    private static void onClientTickPost(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        KeybindHandler.onClientTick(client);
        pruneCaches(client);
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        HudOverlay.serverFurnaceCache.clear();
        HudOverlay.slimeChunkCache.clear();
        FloatingTextManager.clear();
    }

    private static void pruneCaches(Minecraft client) {
        if (++cacheCleanupTimer < 600) return;
        cacheCleanupTimer = 0;
        if (client.level == null || client.player == null) {
            HudOverlay.serverFurnaceCache.clear();
            HudOverlay.slimeChunkCache.clear();
            return;
        }
        BlockPos center = client.player.blockPosition();
        HudOverlay.serverFurnaceCache.keySet().removeIf(pos -> pos.distSqr(center) > 1024);
        if (HudOverlay.slimeChunkCache.size() > 512) {
            HudOverlay.slimeChunkCache.clear();
        }
    }
}
