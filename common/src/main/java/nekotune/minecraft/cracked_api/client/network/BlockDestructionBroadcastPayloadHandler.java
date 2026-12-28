package nekotune.minecraft.cracked_api.client.network;

import java.util.function.Consumer;

import nekotune.minecraft.cracked_api.client.CrackedModClient;
import nekotune.minecraft.cracked_api.common.core.network.payload.BlockDestructionBroadcastPayload;

public final class BlockDestructionBroadcastPayloadHandler implements Consumer<BlockDestructionBroadcastPayload> {

    @Override
    public void accept(final BlockDestructionBroadcastPayload payload) {
        payload.destruction().forEach(CrackedModClient::syncBlockDestruction);
    }
}
