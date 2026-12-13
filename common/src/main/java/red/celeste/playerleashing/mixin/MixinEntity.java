package red.celeste.playerleashing.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import red.celeste.playerleashing.LeashImpl;
import red.celeste.playerleashing.LeashProxyEntity;

@Mixin(Entity.class)
public class MixinEntity {
    @Inject(at = @At("HEAD"), method = "canUsePortal", cancellable = true)
    private void playerleashing$canUsePortal(boolean allowVehicles, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LeashProxyEntity) {
            cir.setReturnValue(false);
        } else if ((Object) this instanceof LeashImpl impl && impl.playerleashing$getHolder() != null) {
            cir.setReturnValue(false);
        }
    }
}
