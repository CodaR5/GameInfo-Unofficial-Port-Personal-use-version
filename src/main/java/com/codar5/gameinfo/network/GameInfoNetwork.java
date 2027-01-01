package com.codar5.gameinfo.network;

import com.codar5.gameinfo.hud.DamageNumberHudRenderer;
import com.codar5.gameinfo.hud.HudOverlay;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class GameInfoNetwork {

    public static final ResourceLocation FURNACE_DATA = new ResourceLocation("gameinfo", "furnace_data");
    public static final ResourceLocation SLIME_CHUNK_SYNC = new ResourceLocation("gameinfo", "slime_chunk_sync");
    public static final ResourceLocation DAMAGE_NUMBER = new ResourceLocation("gameinfo", "damage_number");

    public static long chunkKey(int x, int z) {
        return (long) x & 0xFFFFFFFFL | ((long) z & 0xFFFFFFFFL) << 32;
    }

    public static void registerPayloads() {
        // 1.19.2 registers packet channels through the client receivers below.
    }

    public static void registerClientReceiver() {
        ClientPlayNetworking.registerGlobalReceiver(FURNACE_DATA, (client, handler, buf, responseSender) -> {
            FurnaceDataPayload payload = FurnaceDataPayload.read(buf);
            client.execute(() -> {
                HudOverlay.serverFurnaceCache.put(
                        payload.pos(),
                        new ItemStack[]{payload.input(), payload.fuel(), payload.output()}
                );
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(DAMAGE_NUMBER, (client, handler, buf, responseSender) -> {
            DamageNumberPayload payload = DamageNumberPayload.read(buf);
            client.execute(() -> {
                DamageNumberHudRenderer.addDamage(
                        payload.x(), payload.y(), payload.z(), payload.amount()
                );
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(SLIME_CHUNK_SYNC, (client, handler, buf, responseSender) -> {
            SlimeChunkSyncPayload payload = SlimeChunkSyncPayload.read(buf);
            client.execute(() -> {
                HudOverlay.slimeChunkCache.put(
                        chunkKey(payload.chunkX(), payload.chunkZ()),
                        payload.isSlime()
                );
            });
        });
    }

    public static void sendToPlayer(ServerPlayer player, FurnaceDataPayload payload) {
        if (!ServerPlayNetworking.canSend(player, FURNACE_DATA)) return;
        FriendlyByteBuf buf = PacketByteBufs.create();
        payload.write(buf);
        ServerPlayNetworking.send(player, FURNACE_DATA, buf);
    }

    public static void sendToPlayer(ServerPlayer player, SlimeChunkSyncPayload payload) {
        if (!ServerPlayNetworking.canSend(player, SLIME_CHUNK_SYNC)) return;
        FriendlyByteBuf buf = PacketByteBufs.create();
        payload.write(buf);
        ServerPlayNetworking.send(player, SLIME_CHUNK_SYNC, buf);
    }

    public static void sendToPlayer(ServerPlayer player, DamageNumberPayload payload) {
        if (!ServerPlayNetworking.canSend(player, DAMAGE_NUMBER)) return;
        FriendlyByteBuf buf = PacketByteBufs.create();
        payload.write(buf);
        ServerPlayNetworking.send(player, DAMAGE_NUMBER, buf);
    }
}
