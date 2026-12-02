package com.klyvox.entities;

import com.klyvox.KlyvoxConfig;
import net.minecraft.client.render.Frustum;
import net.minecraft.entity.Entity;

/**
 * Куллинг сущностей по дистанции: мобы, падающие блоки и предметы дальше
 * entityCullDistance не рендерятся (существуют на сервере как обычно).
 * Вызывается из клиентского mixin на рендер сущностей (подключается при
 * отладке рендера; базовая проверка — дистанс до камеры).
 */
public final class EntityCull {
    private EntityCull() {}

    public static boolean shouldRender(Entity entity, double cameraX, double cameraY, double cameraZ) {
        int d = KlyvoxConfig.get().entityCullDistance;
        if (d <= 0) return true;
        double dx = entity.getX() - cameraX;
        double dy = entity.getY() - cameraY;
        double dz = entity.getZ() - cameraZ;
        return dx * dx + dy * dy + dz * dz <= (double) d * d;
    }
}
