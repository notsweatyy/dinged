package dinged.mixin;

import dinged.Dinged;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.minecraft.class_534", remap = false)
public abstract class TextureReloadMixin {
    @Inject(method = "method_1425()V", at = @At("RETURN"), require = 1)
    private void dinged$reloadTextures(CallbackInfo ci) {
        Dinged.reload();
    }
}
