package com.codar5.gameinfo;

import com.codar5.gameinfo.network.DamageNumberPayload;
import com.codar5.gameinfo.network.FurnaceDataPayload;
import com.codar5.gameinfo.network.GameInfoNetwork;
import com.codar5.gameinfo.network.SlimeChunkSyncPayload;
import com.codar5.gameinfo.util.SlimeChunkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Map;
import java.util.WeakHashMap;

@Mod(Gameinfo.MOD_ID)
public class Gameinfo {

    public static final String MOD_ID = "gameinfoup";

    private static final Map<LivingEntity, Float> PRE_HIT_HEALTH = new WeakHashMap<>();

    public Gameinfo(IEventBus modBus) {
        modBus.addListener(GameInfoNetwork::registerPayloads);

        NeoForge.EVENT_BUS.addListener(Gameinfo::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(Gameinfo::onDamageApplied);
        NeoForge.EVENT_BUS.addListener(Gameinfo::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(Gameinfo::onServerTick);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            GameinfoClient.init(modBus);
        }
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) return;
        PRE_HIT_HEALTH.put(entity, entity.getHealth());
    }

    private static void onDamageApplied(LivingDamageEvent.Post event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) return;
        PRE_HIT_HEALTH.remove(entity);
        float damage = event.getNewDamage();
        if (damage <= 0.0f) return;
        sendDamageNumber(entity, damage);
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) return;
        Float preHealth = PRE_HIT_HEALTH.remove(entity);
        if (preHealth == null || preHealth <= 0.0f) return;
        sendDamageNumber(entity, preHealth);
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        var server = event.getServer();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!(player.level() instanceof ServerLevel level)) continue;
            if (player.tickCount % 10 != 0) continue;

            BlockPos center = player.blockPosition();
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-6, -3, -6), center.offset(6, 3, 6))) {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof AbstractFurnaceBlockEntity furnace) {
                    GameInfoNetwork.sendToPlayer(player, new FurnaceDataPayload(
                            pos.immutable(),
                            furnace.getItem(0).copy(),
                            furnace.getItem(1).copy(),
                            furnace.getItem(2).copy()
                    ));
                }
            }

            int chunkX = center.getX() >> 4;
            int chunkZ = center.getZ() >> 4;
            boolean slime = SlimeChunkUtil.isSlimeChunk(level.getSeed(), chunkX, chunkZ);
            GameInfoNetwork.sendToPlayer(player, new SlimeChunkSyncPayload(chunkX, chunkZ, slime));
        }
    }

    private static void sendDamageNumber(LivingEntity entity, float damage) {
        if (!(entity.level() instanceof ServerLevel level)) return;

        double x = entity.getX() + (level.getRandom().nextDouble() - 0.5) * 0.3;
        double y = entity.getY() + entity.getBbHeight() * 0.5;
        double z = entity.getZ() + (level.getRandom().nextDouble() - 0.5) * 0.3;
        DamageNumberPayload payload = new DamageNumberPayload(x, y, z, damage);
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(x, y, z) <= 1024.0) {
                GameInfoNetwork.sendToPlayer(player, payload);
            }
        }
    }
}
