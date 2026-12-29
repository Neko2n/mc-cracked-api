package nekotune.minecraft.cracked_api.common.server;

import nekotune.minecraft.cracked_api.common.server.extension.CrackedServerLevel_;
import nekotune.minecraft.cracked_api.common.server.network.CrackedServerNetworkHandler;
import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.platform_api.common.core.IPlatformEvents.ChunkEvent;
import net.minecraft.server.level.ServerLevel;

public final class CrackedModServer {

    public static void init() {
        CrackedServerNetworkHandler.registerPayloadHandlers();

        Platform.get().events().subscribe((final ChunkEvent.Unloaded event) -> {
            if (event.level() instanceof final ServerLevel serverLevel) {
                final CrackedServerLevel_ crackedServerLevel = CrackedServerLevel_.get(serverLevel);
                crackedServerLevel.onChunkUnload(event.chunk());
            }
        });
    }

    private CrackedModServer() {
    }
}
