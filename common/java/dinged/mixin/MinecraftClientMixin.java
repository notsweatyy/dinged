package dinged.mixin;

import dinged.Dinged;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"net.minecraft.client.Minecraft", "net.minecraft.class_310", "net.minecraft.client.MinecraftClient"}, remap = false)
public abstract class MinecraftClientMixin {
    @Inject(method = {"tick()V", "method_1574()V", "m_91398_()V"}, at = @At("RETURN"), require = 0)
    private void dinged$afterTick(CallbackInfo ci) {
        Dinged.tick(this);
    }
}
