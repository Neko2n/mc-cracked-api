package nekotune.minecraft.cracked_api.api;

import java.util.function.Function;

import nekotune.minecraft.cracked_api.common.CrackedConfig;
import nekotune.minecraft.cracked_api.common.server.extension.CrackedServerLevel_;
import nekotune.minecraft.cracked_api.common.server.service.IBlockDestructionService;
import net.minecraft.server.level.ServerLevel;

/**
 * Library of useful helper methods for developers.
 * 
 * @see CrackedClientAPI
 * @see CrackedAPI
 */
public final class CrackedServerAPI {

    /**
     * Gets the implementation of {@link IBlockDestructionService} being used to
     * track block destruction in the given level.
     * 
     * @param level The level to get the block destruction service for
     * @return Implementation of {@link IBlockDestructionService}
     * @apiNote Shorthand for {@link CrackedServerLevel_#blockDestruction}
     */
    public static IBlockDestructionService getDestructionInLevel(final ServerLevel level) {
        return CrackedServerLevel_.get(level).blockDestruction();
    }

    /**
     * Changes the implementation of {@link IBlockDestructionService} used for
     * tracking block destruction on the server.
     * 
     * @param modId   The ID of the mod setting the implementation. Used for
     *                debugging.
     * @param factory The factory method used to instantiate the chosen
     *                implementation of {@link IBlockDestructionService}
     * @return The previous factory method, overridden by the call to this method.
     * @apiNote Shorthand for
     *          {@link CrackedConfig#useDestructionService}
     */
    public static Function<ServerLevel, IBlockDestructionService> useDestructionService(final String modId,
            final Function<ServerLevel, IBlockDestructionService> factory) {
        return CrackedConfig.useDestructionService(modId, factory);
    }

    private CrackedServerAPI() {
    }
}
