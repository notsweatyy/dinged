package dinged.fabric.mixin;

import dinged.Dinged;
import dinged.fabric.ConfigKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"net.minecraft.class_309", "net.minecraft.client.KeyboardHandler"}, remap = false)
public abstract class KeyboardMixin {
    @Inject(method = "method_1466(JIIII)V", at = @At("RETURN"), require = 0)
    private void dinged$legacyKey(long window, int key, int scan, int action, int mods, CallbackInfo ci) {
        if (action == 1 && key == 297) Dinged.openFromTitle();
    }

    @Inject(method = {"method_1466(JILnet/minecraft/class_11908;)V",
            "keyPress(JILnet/minecraft/client/input/KeyEvent;)V"}, at = @At("RETURN"), require = 0)
    private void dinged$key(long window, int action, @Coerce Object event, CallbackInfo ci) {
        if (action == 1) ConfigKey.pressed(event);
    }
}
