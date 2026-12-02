package com.klyvox.mixin;

import com.klyvox.afk.AfkManager;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseButton*", at = @At("HEAD"))
    private void klyvox$onButton(long window, int button, int action, int mods, CallbackInfo ci) {
        AfkManager.onInput();
    }
}
