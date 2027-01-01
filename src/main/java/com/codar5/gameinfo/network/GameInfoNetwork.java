package com.codar5.gameinfo.network;

import com.codar5.gameinfo.hud.DamageNumberHudRenderer;
import com.codar5.gameinfo.hud.HudOverlay;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class GameInfoNetwork {

    public static long chunkKey(int x, int z) {
        return (long) x & 0xFFFFFFFFL | ((long) z & 0xFFFFFFFFL) << 32;
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(FurnaceDataPayload.TYPE, FurnaceDataPayload.CODEC, (payload, context) ->
                context.enqueueWork(() -> {
                    HudOverlay.serverFurnaceCache.put(
                            payload.pos(),
                            new ItemStack[]{payload.input(), payload.fuel(), payload.output()}
                    );
                })
        );
        registrar.playToClient(DamageNumberPayload.TYPE, DamageNumberPayload.CODEC, (payload, context) ->
                context.enqueueWork(() -> {
                    DamageNumberHudRenderer.addDamage(
                            payload.x(), payload.y(), payload.z(), payload.amount()
                    );
                })
        );
        registrar.playToClient(SlimeChunkSyncPayload.TYPE, SlimeChunkSyncPayload.CODEC, (payload, context) ->
                context.enqueueWork(() -> {
                    HudOverlay.slimeChunkCache.put(
                            chunkKey(payload.chunkX(), payload.chunkZ()),
                            payload.isSlime()
                    );
                })
        );
    }

    public static void sendToPlayer(ServerPlayer player, FurnaceDataPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToPlayer(ServerPlayer player, SlimeChunkSyncPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToPlayer(ServerPlayer player, DamageNumberPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }
}
