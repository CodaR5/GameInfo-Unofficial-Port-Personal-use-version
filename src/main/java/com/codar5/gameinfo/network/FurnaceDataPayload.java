package com.codar5.gameinfo.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

public record FurnaceDataPayload(BlockPos pos, ItemStack input, ItemStack fuel, ItemStack output) {

    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.pos);
        buf.writeItem(this.input);
        buf.writeItem(this.fuel);
        buf.writeItem(this.output);
    }

    public static FurnaceDataPayload read(FriendlyByteBuf buf) {
        return new FurnaceDataPayload(
                buf.readBlockPos(),
                buf.readItem(),
                buf.readItem(),
                buf.readItem()
        );
    }
}
