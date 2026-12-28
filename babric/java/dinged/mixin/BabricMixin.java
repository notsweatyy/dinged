package dinged.mixin;

import dinged.Dinged;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"net.minecraft.client.Minecraft"}, remap = false)
public abstract class BabricMixin {
    @Inject(method = {"method_2137()V", "runTick()V"}, at = @At("RETURN"), require = 0)
    private void dinged$tick(CallbackInfo ci) {
        Dinged.tick(this);
    }

    @Inject(method = {"method_2105()V", "forceReload()V"}, at = @At("RETURN"), require = 0)
    private void dinged$reload(CallbackInfo ci) {
        Dinged.reload();
    }
}
