package red.celeste.playerleashing.compat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.turtle.Turtle;

/**
 * Minecraft API differences, 1.21.11 edition. Exactly one compat source set is compiled per
 * build, picked by {@code compat=} in versions/&lt;mc_version&gt;.properties.
 */
public final class VersionCompat {
    private VersionCompat() {
    }

    public static EntityType<Turtle> turtleType() {
        return EntityType.TURTLE;
    }

    public static void setInvulnerable(Entity entity, boolean invulnerable) {
        entity.setInvulnerable(invulnerable);
    }
}
