package com.codar5.gameinfo.renderer;

import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

public class FurnaceEventHandler {
    
    public static void registerEvents() {
        // 监听方块破坏事件
        NeoForge.EVENT_BUS.addListener((BlockEvent.BreakEvent event) -> {
            // 检查是否是熔炉方块
            var state = event.getState();
            if (state.is(Blocks.FURNACE) || state.is(Blocks.BLAST_FURNACE) || state.is(Blocks.SMOKER)) {
                // 从缓存中删除数据
                FurnaceDataCache.removeFurnaceData(event.getPos());
                System.out.println("Removed furnace data for position: " + event.getPos());
            }
        });
    }
}
