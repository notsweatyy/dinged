package dinged.mixin;

import dinged.Ornithe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"net.minecraft.client.Minecraft", "net.minecraft.unmapped.C_8105098"}, remap = false)
public abstract class OrnitheMixin {
    @Inject(method = {"m_67975642()V", "m_8832598()V"}, at = @At("RETURN"), require = 0)
    private void dinged$tick(CallbackInfo ci) {
        Ornithe.tick(this);
    }

    @Inject(method = {"m_16950819()V", "m_5411275()V"}, at = @At("RETURN"), require = 0)
    private void dinged$reload(CallbackInfo ci) {
        Ornithe.reload(false);
    }
}
