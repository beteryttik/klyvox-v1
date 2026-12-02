package com.klyvox.mixin;

import com.klyvox.afk.AfkManager;
import net.minecraft.client.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardMixin {
    @Inject(method = "onKey*", at = @At("HEAD"))
    private void klyvox$onKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        AfkManager.onInput();
    }
}
