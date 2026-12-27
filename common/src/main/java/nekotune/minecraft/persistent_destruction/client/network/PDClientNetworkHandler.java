package nekotune.minecraft.persistent_destruction.client.network;

import nekotune.minecraft.persistent_destruction.common.core.network.payload.BlockDestructionBroadcastPayload;
import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.platform_api.common.core.IPlatformNetwork;

public final class PDClientNetworkHandler {

    public static void registerPayloadHandlers() {
        final IPlatformNetwork network = Platform.get().network();

        network.handle$S2C(BlockDestructionBroadcastPayload.TYPE, new BlockDestructionBroadcastPayloadHandler());
    }

    private PDClientNetworkHandler() {
    }
}
