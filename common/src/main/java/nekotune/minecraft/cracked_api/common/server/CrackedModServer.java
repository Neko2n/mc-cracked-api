package nekotune.minecraft.cracked_api.common.server;

import nekotune.minecraft.cracked_api.common.server.extension.CrackedServerLevel_;
import nekotune.minecraft.cracked_api.common.server.network.CrackedServerNetworkHandler;
import nekotune.minecraft.platform_api.api.Platform;
import net.minecraft.server.level.ServerLevel;

public final class CrackedModServer {

    public static void init() {
        CrackedServerNetworkHandler.registerPayloadHandlers();

        Platform.get().events().onChunkUnloadEvent().subscribe(payload -> {
            if (payload.level() instanceof final ServerLevel serverLevel) {
                final CrackedServerLevel_ crackedServerLevel = CrackedServerLevel_.get(serverLevel);
                crackedServerLevel.onChunkUnload(payload.chunk());
            }
        });
    }

    private CrackedModServer() {
    }
}
