package nekotune.minecraft.persistent_destruction.common.core.network;

import nekotune.minecraft.persistent_destruction.common.core.network.payload.BlockDestructionBroadcastPayload;
import nekotune.minecraft.persistent_destruction.common.core.network.payload.DestructionActionPayload;
import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.platform_api.common.core.IPlatformNetwork;

public final class PDNetworkRegistry {

    public static void registerPayloads() {
        final IPlatformNetwork network = Platform.get().network();

        network.register$S2C(BlockDestructionBroadcastPayload.TYPE, BlockDestructionBroadcastPayload.STREAM_CODEC);
        
        network.register$C2S(DestructionActionPayload.TYPE, DestructionActionPayload.STREAM_CODEC);
    }

    private PDNetworkRegistry() {
    }
}
