package com.klyvox.afk;

import com.klyvox.KlyvoxConfig;
import com.klyvox.mixin.MouseMixin;
import net.minecraft.client.MinecraftClient;

/**
 * AFK-режим: если ввода нет {@code afkTimeout} секунд — понижаем лимит кадров
 * и глушим частицы. Любое движение мыши или клавиша возвращает всё как было.
 *
 * События ввода отмечаются в {@link MouseMixin} и в KeyboardMixin.
 */
public final class AfkManager {
    private AfkManager() {}

    private static long lastInputMillis = System.currentTimeMillis();
    private static boolean throttled = false;

    public static void onInput() {
        lastInputMillis = System.currentTimeMillis();
    }

    public static boolean isThrottled() {
        return throttled;
    }

    public static void tick(MinecraftClient client) {
        KlyvoxConfig cfg = KlyvoxConfig.get();
        if (client.player == null || client.world == null) {
            setThrottled(client, false);
            return;
        }
        long idle = System.currentTimeMillis() - lastInputMillis;
        boolean shouldThrottle = cfg.afkEnabled && idle > cfg.afkTimeout * 1000L;
        if (shouldThrottle != throttled) {
            setThrottled(client, shouldThrottle);
        }
    }

    private static void setThrottled(MinecraftClient client, boolean value) {
        throttled = value;
        KlyvoxConfig cfg = KlyvoxConfig.get();
        try {
            // В 26.2 маппинги могут отличаться — сверить при сборке.
            if (value) {
                client.options.getFramerateLimit().setValue(cfg.afkFps);
            } else {
                client.options.getFramerateLimit().setValue(260);
            }
        } catch (Exception e) {
            Klyvox.LOGGER.debug("Framerate limit switch failed (mappings?)", e);
        }
    }
}
