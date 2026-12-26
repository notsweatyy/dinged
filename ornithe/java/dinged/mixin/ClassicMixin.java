package dinged.mixin;

import dinged.Ornithe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.mojang.minecraft.Minecraft", remap = false)
public abstract class ClassicMixin {
    @Inject(method = {"m_67975642()V", "m_8832598()V", "tick()V"}, at = @At("RETURN"), require = 0)
    private void dinged$tick(CallbackInfo ci) {
        Ornithe.tick(this);
    }
}
