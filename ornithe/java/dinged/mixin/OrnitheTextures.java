package dinged.mixin;

import dinged.Ornithe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"net.minecraft.unmapped.C_82920792", "net.minecraft.unmapped.C_0876962"}, remap = false)
public abstract class OrnitheTextures {
    @Inject(method = {"m_94505059()V", "m_8394980()V"}, at = @At("RETURN"), require = 0)
    private void dinged$reload(CallbackInfo ci) {
        Ornithe.reload(true);
    }
}
