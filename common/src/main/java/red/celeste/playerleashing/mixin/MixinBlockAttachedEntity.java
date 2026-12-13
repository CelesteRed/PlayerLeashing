package red.celeste.playerleashing.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import red.celeste.playerleashing.LeashImpl;

@Mixin(BlockAttachedEntity.class)
public class MixinBlockAttachedEntity {
    @Inject(at = @At("HEAD"), method = "skipAttackInteraction", cancellable = true)
    private void playerleashing$onInteractBlockDefaultTriger(Entity attacker, CallbackInfoReturnable<Boolean> cir) {
        if (attacker instanceof LeashImpl impl && impl.playerleashing$shouldCancel()) {
            cir.setReturnValue(true);
        }
    }
}
