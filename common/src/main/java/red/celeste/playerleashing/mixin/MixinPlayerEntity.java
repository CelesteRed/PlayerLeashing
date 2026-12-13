package red.celeste.playerleashing.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import red.celeste.playerleashing.LeashImpl;

@Mixin(Player.class)
public abstract class MixinPlayerEntity {
    // interactOn(Entity, InteractionHand) on 1.21.11, interactOn(Entity, InteractionHand, Vec3) on 26.x:
    // the arguments are taken with @Local so one handler matches both signatures.
    @Inject(method = "interactOn", at = @At("RETURN"), cancellable = true)
    private void playerleashing$onInteract(
        CallbackInfoReturnable<InteractionResult> info,
        @Local(argsOnly = true) Entity entity,
        @Local(argsOnly = true) InteractionHand hand
    ) {
        if (info.getReturnValue() != InteractionResult.PASS) return;

        if ((Object) this instanceof ServerPlayer player && entity instanceof LeashImpl impl) {
            info.setReturnValue(impl.playerleashing$interact(player, hand));
        }
    }
}
