package com.klyvox;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/**
 * Экран настроек Klyvox в стиле Sodium: категории слева, тумблеры и слайдеры
 * справа. Открывается через Mod Menu (шестерёнка) и, если ванильный экран
 * видео пропатчен, через кнопку "Klyvox..." в настройках графики.
 */
public class KlyvoxConfigScreen {
    public static net.minecraft.client.gui.screen.Screen build(net.minecraft.client.gui.screen.Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.translatable("klyvox.title"));
        builder.setSavingRunnable(KlyvoxConfig::save);

        KlyvoxConfig cfg = KlyvoxConfig.get();
        ConfigEntryBuilder eb = builder.entryBuilder();

        // --- General ---
        ConfigCategory general = builder.getOrCreateCategory(Text.translatable("klyvox.category.general"));
        general.addEntry(eb.startBooleanToggle(Text.translatable("klyvox.fps_counter"), cfg.fpsCounter)
                .setTooltip(Text.translatable("klyvox.fps_counter.tooltip"))
                .setSaveConsumer(v -> cfg.fpsCounter = v)
                .build());
        general.addEntry(eb.startFloatSlider(Text.translatable("klyvox.fps_scale"), cfg.fpsScale, 0.5f, 1.5f)
                .setTooltip(Text.translatable("klyvox.fps_scale.tooltip"))
                .setSaveConsumer(v -> cfg.fpsScale = v)
                .build());

        // --- Particles ---
        ConfigCategory particles = builder.getOrCreateCategory(Text.translatable("klyvox.category.particles"));
        particles.addEntry(eb.startIntSlider(Text.translatable("klyvox.particle_limit"), cfg.particleLimit, 64, 4096)
                .setTooltip(Text.translatable("klyvox.particle_limit.tooltip"))
                .setSaveConsumer(v -> cfg.particleLimit = v)
                .build());
        particles.addEntry(eb.startBooleanToggle(Text.translatable("klyvox.storm_mode"), cfg.stormMode)
                .setTooltip(Text.translatable("klyvox.storm_mode.tooltip"))
                .setSaveConsumer(v -> cfg.stormMode = v)
                .build());

        // --- Entities ---
        ConfigCategory entities = builder.getOrCreateCategory(Text.translatable("klyvox.category.entities"));
        entities.addEntry(eb.startIntSlider(Text.translatable("klyvox.entity_cull_distance"), cfg.entityCullDistance, 0, 256)
                .setTooltip(Text.translatable("klyvox.entity_cull_distance.tooltip"))
                .setSaveConsumer(v -> cfg.entityCullDistance = v)
                .build());

        // --- Performance ---
        ConfigCategory perf = builder.getOrCreateCategory(Text.translatable("klyvox.category.performance"));
        perf.addEntry(eb.startBooleanToggle(Text.translatable("klyvox.afk_enabled"), cfg.afkEnabled)
                .setTooltip(Text.translatable("klyvox.afk_enabled.tooltip"))
                .setSaveConsumer(v -> cfg.afkEnabled = v)
                .build());
        perf.addEntry(eb.startIntSlider(Text.translatable("klyvox.afk_timeout"), cfg.afkTimeout, 30, 600)
                .setTooltip(Text.translatable("klyvox.afk_timeout.tooltip"))
                .setSaveConsumer(v -> cfg.afkTimeout = v)
                .build());
        perf.addEntry(eb.startIntSlider(Text.translatable("klyvox.afk_fps"), cfg.afkFps, 5, 60)
                .setSaveConsumer(v -> cfg.afkFps = v)
                .build());

        // --- Server ---
        ConfigCategory server = builder.getOrCreateCategory(Text.translatable("klyvox.category.server"));
        server.addEntry(eb.startBooleanToggle(Text.translatable("klyvox.server_queue"), cfg.serverQueue)
                .setTooltip(Text.translatable("klyvox.server_queue.tooltip"))
                .setSaveConsumer(v -> cfg.serverQueue = v)
                .build());
        server.addEntry(eb.startIntSlider(Text.translatable("klyvox.queue_per_tick"), cfg.blocksPerTick, 256, 16384)
                .setSaveConsumer(v -> cfg.blocksPerTick = v)
                .build());

        return builder.build();
    }

    // Совместимость с фабрикой ModMenu: конструктор (Screen) -> Screen
    public KlyvoxConfigScreen(net.minecraft.client.gui.screen.Screen parent) {
        MinecraftClient.getInstance().setScreen(build(parent));
    }
}
