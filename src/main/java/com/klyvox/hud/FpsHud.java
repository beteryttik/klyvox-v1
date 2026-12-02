package com.klyvox.hud;

import com.klyvox.Klyvox;
import com.klyvox.KlyvoxConfig;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Встроенный счётчик FPS: компактный полупрозрачный бейдж с настраиваемым
 * масштабом и позицией. Не зависит от сторонних HUD-модов.
 */
public final class FpsHud {
    private FpsHud() {}

    public static void register() {
        HudRenderCallback.EVENT.register((DrawContext ctx, float tickDelta) -> {
            KlyvoxConfig cfg = KlyvoxConfig.get();
            if (!cfg.fpsCounter) return;

            MinecraftClient client = MinecraftClient.getInstance();
            // Скрываем в паузе/меню — счётчик «для игры».
            if (client.options.debugEnabled || client.world == null) return;

            int fps = client.getCurrentFps();
            String text = "FPS: " + fps;

            float scale = Math.max(0.5f, Math.min(1.5f, cfg.fpsScale));
            var matrices = ctx.getMatrices();
            matrices.push();
            matrices.translate(cfg.fpsX, cfg.fpsY, 0);
            matrices.scale(scale, scale, 1f);

            int w = client.textRenderer.getWidth(text) + 8;
            int h = 14;
            ctx.fill(0, 0, w, h, 0x90000000);
            ctx.drawTextWithShadow(client.textRenderer, text, 4, 4, 0x55FF55);

            matrices.pop();
        });
    }
}
