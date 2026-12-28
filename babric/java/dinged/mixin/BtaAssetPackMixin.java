package dinged.mixin;

import dinged.Dinged;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.minecraft.client.render.texturepack.TexturePackList", remap = false)
public abstract class BtaAssetPackMixin {
    @Inject(method = "refresh()V", at = @At("RETURN"), require = 0)
    private void dinged$packsApplied(CallbackInfo ci) {
        Dinged.reload();
    }

    @Inject(method = "setTexturePack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/RenderGlobal;loadRenderers()V", shift = At.Shift.AFTER), require = 0)
    private void dinged$packChanged(CallbackInfo ci) {
        Dinged.reload();
    }
}
