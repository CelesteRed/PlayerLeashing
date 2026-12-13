package red.celeste.playerleashing.neoforge;

import net.neoforged.fml.common.Mod;
import red.celeste.playerleashing.PlayerLeashing;

@Mod(PlayerLeashing.MOD_ID)
public final class PlayerLeashingNeoForge {
    public PlayerLeashingNeoForge() {
        PlayerLeashing.init();
    }
}
