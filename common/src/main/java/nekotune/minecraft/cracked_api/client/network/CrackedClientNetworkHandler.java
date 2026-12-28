package nekotune.minecraft.cracked_api.client.network;

import nekotune.minecraft.cracked_api.common.core.network.payload.BlockDestructionBroadcastPayload;
import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.platform_api.common.core.IPlatformNetwork;

public final class CrackedClientNetworkHandler {

    public static void registerPayloadHandlers() {
        final IPlatformNetwork network = Platform.get().network();

        network.handle$S2C(BlockDestructionBroadcastPayload.TYPE, new BlockDestructionBroadcastPayloadHandler());
    }

    private CrackedClientNetworkHandler() {
    }
}
