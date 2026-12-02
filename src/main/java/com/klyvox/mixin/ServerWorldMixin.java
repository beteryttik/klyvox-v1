package com.klyvox.mixin;

import com.klyvox.server.BlockCascadeQueue;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Точка входа серверного модуля: сюда подключается перехват массовых
 * разрушений (например, из событий лавины блоков) с перенаправлением
 * в BlockCascadeQueue. Актуальные цели миксинов сверяются под 26.2.
 */
@Mixin(ServerWorld.class)
public class ServerWorldMixin {
}
