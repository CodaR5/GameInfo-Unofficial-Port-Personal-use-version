package com.codar5.gameinfo.network;

import net.minecraft.network.FriendlyByteBuf;

public record SlimeChunkSyncPayload(int chunkX, int chunkZ, boolean isSlime) {

    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.chunkX);
        buf.writeVarInt(this.chunkZ);
        buf.writeBoolean(this.isSlime);
    }

    public static SlimeChunkSyncPayload read(FriendlyByteBuf buf) {
        return new SlimeChunkSyncPayload(
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readBoolean()
        );
    }
}
