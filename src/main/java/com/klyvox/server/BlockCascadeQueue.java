package com.klyvox.server;

import com.klyvox.Klyvox;
import com.klyvox.KlyvoxConfig;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Серверная очередь разрушений.
 *
 * Моды вида "every block breaks" генерируют лавину обновлений блоков за один
 * тик. Klyvox позволяет вынести такую лавину в очередь и обрабатывать её
 * частями: максимум blocksPerTick позиций за тик, TPS не проседает.
 *
 * Public API для других модов:
 *   BlockCascadeQueue.enqueue(world, pos) — поставить блок в очередь разрушения.
 *
 * NOTE: точные сигнатуры 26.2 сверяются при первой сборке — это заготовка
 * с изолированной логикой, не завязанной на приватные поля.
 */
public final class BlockCascadeQueue {
    private BlockCascadeQueue() {}

    private record Entry(ServerWorld world, BlockPos pos) {}

    private static final Deque<Entry> QUEUE = new ArrayDeque<>();
    private static int processedLastTick = 0;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            KlyvoxConfig cfg = KlyvoxConfig.get();
            if (!cfg.serverQueue) return;

            int budget = cfg.blocksPerTick;
            int processed = 0;
            while (processed < budget && !QUEUE.isEmpty()) {
                Entry e = QUEUE.poll();
                if (e == null) break;
                try {
                    applyDestruction(e.world, e.pos);
                    processed++;
                } catch (Exception ex) {
                    Klyvox.LOGGER.warn("Queued destruction failed at {}", e.pos, ex);
                }
            }
            processedLastTick = processed;
        });
    }

    /** Поставить позицию блока в очередь разрушения (вызывается серверной логикой). */
    public static void enqueue(ServerWorld world, BlockPos pos) {
        if (QUEUE.size() < 200_000) { // жёсткий потолок очереди — защита от OOM
            QUEUE.add(new Entry(world, pos.immutable()));
        }
    }

    /** Прямое разрушение одного блока без физики дропов — самая дешёвая операция. */
    private static void applyDestruction(ServerWorld world, BlockPos pos) {
        // TODO: сверить маппинги 26.2. Дешевле, чем removeBlock: сброс в воздух
        // с запретом дропов, чтобы лавина не спавнила тысячи item-сущностей.
        world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState(),
                net.minecraft.block.Block.NOTIFY_ALL & ~net.minecraft.block.Block.NOTIFY_LISTENERS);
    }

    public static int lastTickProcessed() {
        return processedLastTick;
    }

    public static int queued() {
        return QUEUE.size();
    }
}
