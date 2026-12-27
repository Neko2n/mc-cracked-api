package nekotune.minecraft.persistent_destruction.client.network;

import java.util.function.Consumer;

import nekotune.minecraft.persistent_destruction.client.PersistentDestructionClient;
import nekotune.minecraft.persistent_destruction.common.core.network.payload.BlockDestructionBroadcastPayload;

public final class BlockDestructionBroadcastPayloadHandler implements Consumer<BlockDestructionBroadcastPayload> {

    @Override
    public void accept(final BlockDestructionBroadcastPayload payload) {
        payload.destruction().forEach(PersistentDestructionClient::syncBlockDestruction);
    }
}
