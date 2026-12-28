package nekotune.minecraft.cracked_api.common.server.extension;

import java.util.function.BooleanSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

import nekotune.minecraft.cracked_api.common.CrackedConfig;
import nekotune.minecraft.cracked_api.common.server.service.IBlockDestructionService;
import nekotune.minecraft.cracked_api.common.server.service.IChunkAware;
import nekotune.minecraft.cracked_api.common.server.service.ITickable;
import nekotune.minecraft.cracked_api.mixin.ClassExtensionMixin;
import nekotune.minecraft.cracked_api.mixin.minecraft.common.ServerLevelMixin;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * Extended logic appended to ServerLevels.
 *
 * @see ServerLevelMixin
 */
@ParametersAreNonnullByDefault
public final class CrackedServerLevel_ {

    /**
     * Returns the extension associated with the given server level.
     *
     * @param level The server level to get the extension for
     * @return SlashedServerLevel extension for the given server level
     */
    @SuppressWarnings("unchecked")
    public static CrackedServerLevel_ get(final ServerLevel level) {
        return ((ClassExtensionMixin<CrackedServerLevel_>) level).cracked_api$getExtension();
    }

    public final ServerLevel level;
    private final IBlockDestructionService blockDestruction;

    public CrackedServerLevel_(final ServerLevel level) {
        this.level = level;
        this.blockDestruction = CrackedConfig.getDestructionService().apply(level);
    }

    /**
     * @return Service for persistent block damage
     */
    public IBlockDestructionService blockDestruction() {
        return this.blockDestruction;
    }

    /**
     * @see ServerLevelMixin#cracked_api$hookTick
     */
    public void tick(final BooleanSupplier hasTimeLeft) {
        final IBlockDestructionService blockDestruction = this.blockDestruction();
        if (blockDestruction instanceof final ITickable tickable) {
            tickable.tick();
        }
    }

    /**
     * @see ServerLevelMixin#cracked_api$hookOnBlockStateChange
     */
    public void onBlockStateChange(final BlockPos pos, final BlockState oldState,
            final BlockState newState) {
        if (oldState.getBlock() != newState.getBlock()) {
            this.blockDestruction().clear(pos);
        }
    }

    public void onChunkUnload(final ChunkAccess chunk) {
        if (this.blockDestruction() instanceof final IChunkAware chunkAware) {
            chunkAware.onChunkUnload(chunk);
        }
    }
}
