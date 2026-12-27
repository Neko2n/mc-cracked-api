package nekotune.minecraft.persistent_destruction.common.server.hook;

import java.util.Collection;

import nekotune.minecraft.persistent_destruction.common.core.BlockDestructionData;
import nekotune.minecraft.persistent_destruction.common.core.network.payload.BlockDestructionBroadcastPayload;
import nekotune.minecraft.persistent_destruction.common.server.extension.PDServerLevel_;
import nekotune.minecraft.persistent_destruction.common.server.service.IBlockDestructionService;
import nekotune.minecraft.persistent_destruction.mixin.minecraft.common.PlayerChunkSenderMixin;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.chunk.LevelChunk;

public final class PlayerChunkSenderHooks {

    /**
     * @see PlayerChunkSenderMixin#persistent_destruction$hookSendChunk
     */
    public static void onSendChunk(final ServerGamePacketListenerImpl packetListener,
            final ServerLevel level, final LevelChunk chunk) {
        final IBlockDestructionService levelDestruction = PDServerLevel_.get(level).blockDestruction();
        final Collection<BlockDestructionData> data = levelDestruction.getActiveInChunk(chunk.getPos());
        if (!data.isEmpty()) {
            levelDestruction.sync(packetListener.player, new BlockDestructionBroadcastPayload(data));
        }
    }

    private PlayerChunkSenderHooks() {
    }
}
