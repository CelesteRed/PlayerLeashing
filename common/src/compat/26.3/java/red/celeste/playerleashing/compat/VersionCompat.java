package red.celeste.playerleashing.compat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.turtle.Turtle;

/**
 * Minecraft API differences, 26.3+ edition: entity type constants live in {@code EntityTypes}
 * and {@code Entity#setInvulnerable} became {@code setPermanentlyInvulnerable}. Exactly one
 * compat source set is compiled per build, picked by {@code compat=} in
 * versions/&lt;mc_version&gt;.properties.
 */
public final class VersionCompat {
    private VersionCompat() {
    }

    public static EntityType<Turtle> turtleType() {
        return EntityTypes.TURTLE;
    }

    public static void setInvulnerable(Entity entity, boolean invulnerable) {
        entity.setPermanentlyInvulnerable(invulnerable);
    }
}
