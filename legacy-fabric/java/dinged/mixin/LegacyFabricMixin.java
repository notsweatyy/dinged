package dinged.mixin;

import dinged.Dinged;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"net.minecraft.class_1600", "net.minecraft.client.Minecraft"}, remap = false)
public abstract class LegacyFabricMixin {
    @Inject(method = "method_2954()V", at = @At("RETURN"), require = 1)
    private void dinged$tick(CallbackInfo ci) {
        Dinged.tick(this);
    }

    @Inject(method = {"method_2918()V", "method_5576()V"}, at = @At("RETURN"), require = 1)
    private void dinged$reload(CallbackInfo ci) {
        Dinged.reload();
    }
}
