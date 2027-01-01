package com.codar5.gameinfo.network;

import net.minecraft.network.FriendlyByteBuf;

public record DamageNumberPayload(double x, double y, double z, float amount) {

    public void write(FriendlyByteBuf buf) {
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.z);
        buf.writeFloat(this.amount);
    }

    public static DamageNumberPayload read(FriendlyByteBuf buf) {
        return new DamageNumberPayload(
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readFloat()
        );
    }
}
