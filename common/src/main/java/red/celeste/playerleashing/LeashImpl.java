package red.celeste.playerleashing;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public interface LeashImpl {
    Entity playerleashing$getHolder();
    boolean playerleashing$shouldCancel();
    InteractionResult playerleashing$interact(Player player, InteractionHand hand);
}
