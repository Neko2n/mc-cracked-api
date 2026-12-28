package nekotune.minecraft.cracked_api.api;

import nekotune.minecraft.cracked_api.client.CrackedModClient;
import nekotune.minecraft.cracked_api.client.extension.CrackedLevelRenderer_;
import nekotune.minecraft.cracked_api.common.core.BlockDestructionData;
import nekotune.minecraft.cracked_api.common.core.content.IDestructionAction;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * Library of useful helper methods for developers.
 * 
 * @see CrackedAPI
 */
public final class CrackedClientAPI {

    /**
     * Disables the mod's custom block damage rendering.
     * Only use this if incompatibility with another mod's block cracks is
     * unavoidable.
     * 
     * @apiNote Shorthand for setting
     *          {@link CrackedLevelRenderer_#blockDamageRendererEnabled} to false.
     */
    public static void disableBlockDestructionRenderer() {
        CrackedLevelRenderer_.blockDamageRendererEnabled = false;
    }

    /**
     * Get the local destruction data for the given block.
     * 
     * @param pos The block to get the destruction of
     * @return The local destruction data for the given block
     * @apiNote Shorthand for
     *          {@link CrackedModClient#getBlockDestruction}
     */
    public static BlockDestructionData getBlockDestruction(final BlockPos pos) {
        return CrackedModClient.getBlockDestruction(pos);
    }

    /**
     * Executes a destruction action on the given block position.
     * 
     * @param action    The destruction action to execute
     * @param blockPos  The position of the block to use the action on
     * @param blockFace The targeted face of <code>blockPos</code>
     * @apiNote Shorthand for
     *          {@link CrackedModClient#localPlayerUseDestructionAction}
     */
    public static void localPlayerUseDestructionAction(final IDestructionAction action,
            final BlockPos blockPos, final Direction blockFace) {
        CrackedModClient.localPlayerUseDestructionAction(action, blockPos, blockFace);
    }

    /**
     * Get the destruction level being rendered for the given block.
     * 
     * @param pos The block to get the destruction level for
     * @return The destruction stage being rendered for the given block
     * @apiNote Shorthand for {@link CrackedLevelRenderer_#getBlockDestruction}
     */
    public static int getRenderedBlockDestructionStage(final BlockPos pos) {
        return CrackedLevelRenderer_.get(Minecraft.getInstance().levelRenderer)
                .getRenderedBlockDestructionStage(pos);
    }

    private CrackedClientAPI() {
    }
}
