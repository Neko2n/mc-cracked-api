package nekotune.minecraft.cracked_api.client;

import net.fabricmc.api.ClientModInitializer;

public class CrackedModClient$Fabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        CrackedModClient.init();
    }
}
