package red.celeste.playerleashing.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import red.celeste.playerleashing.LeashImpl;

@Mixin(LeashFenceKnotEntity.class)
public class MixinLeashKnotEntity {
    // interact(Player, InteractionHand) on 1.21.11, interact(Player, InteractionHand, Vec3) on 26.x:
    // the player is taken with @Local so one handler matches both signatures.
    @Inject(at = @At("HEAD"), method = "interact", cancellable = true)
    private void playerleashing$onInteract(CallbackInfoReturnable<InteractionResult> cir, @Local(argsOnly = true) Player player) {
        if (player instanceof LeashImpl impl && impl.playerleashing$shouldCancel()) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }
}
