package nekotune.minecraft.cracked_api.common.server.hook;

import java.util.Collection;

import nekotune.minecraft.cracked_api.common.core.BlockDestructionData;
import nekotune.minecraft.cracked_api.common.core.network.payload.BlockDestructionBroadcastPayload;
import nekotune.minecraft.cracked_api.common.server.extension.CrackedServerLevel_;
import nekotune.minecraft.cracked_api.common.server.service.IBlockDestructionService;
import nekotune.minecraft.cracked_api.mixin.minecraft.common.PlayerChunkSenderMixin;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.chunk.LevelChunk;

public final class PlayerChunkSenderHooks {

    /**
     * @see PlayerChunkSenderMixin#cracked_api$hookSendChunk
     */
    public static void onSendChunk(final ServerGamePacketListenerImpl packetListener,
            final ServerLevel level, final LevelChunk chunk) {
        final IBlockDestructionService levelDestruction = CrackedServerLevel_.get(level).blockDestruction();
        final Collection<BlockDestructionData> data = levelDestruction.getActiveInChunk(chunk.getPos());
        if (!data.isEmpty()) {
            levelDestruction.sync(packetListener.player, new BlockDestructionBroadcastPayload(data));
        }
    }

    private PlayerChunkSenderHooks() {
    }
}
