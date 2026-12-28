package nekotune.minecraft.persistent_destruction.api;

import nekotune.minecraft.persistent_destruction.client.PersistentDestructionClient;
import nekotune.minecraft.persistent_destruction.client.extension.PDLevelRenderer_;
import nekotune.minecraft.persistent_destruction.common.core.BlockDestructionData;
import nekotune.minecraft.persistent_destruction.common.core.content.IDestructionAction;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * Library of useful helper methods for developers.
 * 
 * @see PersistentDestructionAPI
 */
public final class PersistentDestructionClientAPI {

    /**
     * Disables the mod's custom block damage rendering.
     * Only use this if incompatibility with another mod's block cracks is
     * unavoidable.
     * 
     * @apiNote Shorthand for setting
     *          {@link PDLevelRenderer_#blockDamageRendererEnabled} to false.
     */
    public static void disableBlockDestructionRenderer() {
        PDLevelRenderer_.blockDamageRendererEnabled = false;
    }

    /**
     * Get the local destruction data for the given block.
     * 
     * @param pos The block to get the destruction of
     * @return The local destruction data for the given block
     * @apiNote Shorthand for
     *          {@link PersistentDestructionClient#getBlockDestruction}
     */
    public static BlockDestructionData getBlockDestruction(final BlockPos pos) {
        return PersistentDestructionClient.getBlockDestruction(pos);
    }

    /**
     * Executes a destruction action on the given block position.
     * 
     * @param action    The destruction action to execute
     * @param blockPos  The position of the block to use the action on
     * @param blockFace The targeted face of <code>blockPos</code>
     * @apiNote Shorthand for
     *          {@link PersistentDestructionClient#localPlayerUseDestructionAction}
     */
    public static void localPlayerUseDestructionAction(final IDestructionAction action,
            final BlockPos blockPos, final Direction blockFace) {
        PersistentDestructionClient.localPlayerUseDestructionAction(action, blockPos, blockFace);
    }

    /**
     * Get the destruction level being rendered for the given block.
     * 
     * @param pos The block to get the destruction level for
     * @return The destruction stage being rendered for the given block
     * @apiNote Shorthand for {@link PDLevelRenderer_#getBlockDestruction}
     */
    public static int getRenderedBlockDestructionStage(final BlockPos pos) {
        return PDLevelRenderer_.get(Minecraft.getInstance().levelRenderer)
                .getRenderedBlockDestructionStage(pos);
    }

    private PersistentDestructionClientAPI() {
    }
}
