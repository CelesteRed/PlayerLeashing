package red.celeste.playerleashing.fabric;

import net.fabricmc.api.ModInitializer;
import red.celeste.playerleashing.PlayerLeashing;

public final class PlayerLeashingFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        PlayerLeashing.init();
    }
}
