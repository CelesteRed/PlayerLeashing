package red.celeste.playerleashing.mixin;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import red.celeste.playerleashing.LeashImpl;
import red.celeste.playerleashing.LeashProxyEntity;
import red.celeste.playerleashing.LeashSettings;
import red.celeste.playerleashing.PlayerLeashing;

@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayerEntity implements LeashImpl {
    @Unique
    private ServerPlayer getSelf() {
        return (ServerPlayer) (Object) this;
    }

    @Shadow
    public abstract boolean hasDisconnected();

    @Unique
    private final LeashSettings playerleashing$settings = PlayerLeashing.getSettings(getSelf().level());

    @Unique
    private LeashProxyEntity playerleashing$proxy;
    @Unique
    private Entity playerleashing$holder;

    @Override
    public Entity playerleashing$getHolder() {
        return this.playerleashing$holder;
    }

    @Override
    public boolean playerleashing$shouldCancel() {
        return playerleashing$getHolder() != null && !playerleashing$settings.allowLeashedRemoveFenceKnot();
    }

    @Unique
    private int playerleashing$lastage;

    @Unique
    private boolean playerleashing$disabled() {
        return !playerleashing$settings.isEnabled();
    }

    @Unique
    private void playerleashing$update() {
        if (
            playerleashing$holder != null && (
                playerleashing$disabled()
                || !playerleashing$holder.isAlive()
                || hasDisconnected()
                || getSelf().isPassenger()
            )
        ) {
            playerleashing$detach();
            playerleashing$drop();
        }

        if (playerleashing$proxy != null) {
            if (playerleashing$proxy.proxyIsRemoved()) {
                playerleashing$proxy = null;
            } else {
                playerleashing$proxy.setInvisible(true);
                Entity holderActual = playerleashing$holder;
                Entity holderTarget = playerleashing$proxy.getLeashHolder();

                if (holderTarget == null && holderActual != null) {
                    playerleashing$detach();
                    playerleashing$drop();
                } else if (holderTarget != holderActual) {
                    playerleashing$attach(holderTarget);
                }
            }
        }

        playerleashing$apply();
    }

    @Unique
    private void playerleashing$apply() {
        ServerPlayer player = getSelf();
        Entity holder = playerleashing$holder;
        if (holder == null) return;
        if (holder.level() != player.level()) return;

        float distance = player.distanceTo(holder);
        if (distance < playerleashing$settings.getDistanceMin()) {
            return;
        }
        if (distance > playerleashing$settings.getDistanceMax()) {
            playerleashing$detach();
            playerleashing$drop();
            return;
        }

        double dx = (holder.getX() - player.getX()) / (double) distance;
        double dy = (holder.getY() - player.getY()) / (double) distance;
        double dz = (holder.getZ() - player.getZ()) / (double) distance;

        player.push(
            Math.copySign(dx * dx * 0.4D, dx),
            Math.copySign(dy * dy * 0.4D, dy),
            Math.copySign(dz * dz * 0.4D, dz)
        );

        // Players move client-side, so the pull only takes effect once the client gets the new
        // velocity; push() does not request a velocity sync, so send it directly. The velocity
        // sync flag (hurtMarked, renamed syncVelocity in 26.3) is deliberately not touched.
        player.connection.send(new ClientboundSetEntityMotionPacket(player));
    }

    @Unique
    private void playerleashing$attach(Entity holder) {
        playerleashing$holder = holder;
        ServerPlayer leashed = getSelf();

        if (playerleashing$proxy == null) {
            playerleashing$proxy = new LeashProxyEntity(leashed);
            leashed.level().addFreshEntity(playerleashing$proxy);
            playerleashing$proxy.snapTo(leashed.getX(), leashed.getY(), leashed.getZ(), 0.0F, 0.0F);
            playerleashing$proxy.snapTo(new Vec3(leashed.getX(), leashed.getY(), leashed.getZ()));
        }
        playerleashing$proxy.setLeashedTo(playerleashing$holder, true);
        playerleashing$lastage = leashed.tickCount;
    }

    @Unique
    private void playerleashing$detach() {
        playerleashing$holder = null;

        if (playerleashing$proxy != null) {
            if (playerleashing$proxy.isAlive() || !playerleashing$proxy.proxyIsRemoved()) {
                playerleashing$proxy.proxyRemove();
            }
            playerleashing$proxy = null;
        }
    }

    @Unique
    private void playerleashing$drop() {
        getSelf().spawnAtLocation(getSelf().level(), Items.LEAD);
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void playerleashing$tick(CallbackInfo info) {
        playerleashing$update();
    }

    @Override
    public InteractionResult playerleashing$interact(Player player, InteractionHand hand) {
        if (playerleashing$disabled()) return InteractionResult.PASS;

        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.LEAD) && playerleashing$holder == null) {
            if (!player.isCreative()) {
                stack.shrink(1);
            }
            playerleashing$attach(player);
            return InteractionResult.SUCCESS;
        }

        if (playerleashing$holder == player && playerleashing$lastage + 20 < getSelf().tickCount) {
            if (!player.isCreative()) {
                playerleashing$drop();
            }
            playerleashing$detach();
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Inject(method = "disconnect", at = @At("RETURN"))
    private void playerleashing$disconnect(CallbackInfo ci) {
        if (playerleashing$holder != null) {
            playerleashing$detach();
            playerleashing$drop();
        }
    }

    @Inject(method = "die", at = @At("RETURN"))
    private void playerleashing$onDeath(CallbackInfo ci) {
        if (playerleashing$holder != null) {
            playerleashing$detach();
            playerleashing$drop();
        }
    }
}
