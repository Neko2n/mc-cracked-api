package nekotune.minecraft.cracked_api.common.core.content;

import java.util.Collection;

import javax.annotation.Nullable;

import nekotune.minecraft.cracked_api.client.CrackedModClient;
import nekotune.minecraft.cracked_api.common.CrackedMod;
import nekotune.minecraft.cracked_api.common.core.BlockDestructionData;
import nekotune.minecraft.cracked_api.common.core.IBlockBreakHandler;
import nekotune.minecraft.cracked_api.common.server.network.DestructionActionPayloadHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public interface IDestructionAction {

    public static final ResourceKey<Registry<IDestructionAction>> REGISTRY_KEY = ResourceKey.createRegistryKey(
            ResourceLocation.fromNamespaceAndPath(CrackedMod.MOD_ID, "destruction_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, IDestructionAction> STREAM_CODEC = ByteBufCodecs
            .registry(REGISTRY_KEY);

    /**
     * Simulates the destruction action on the given block.
     * 
     * @param blockPos  The block position being targeted
     * @param blockFace The targeted face of <code>blockPos</code>
     * @param actor     The entity to treat as the executor of the action, or null
     *                  if no entity is responsible
     * @param blockData The accessor for data about blocks (a level)
     * @return The destruction to apply to the level, represented by a collection of
     *         destruction data objects
     * @apiNote This method should not mutate external state. To use the results of
     *          the action to manipulate external state, use
     *          {@link IDestructionAction#post} and {@link IDestructionAction#pre}.
     */
    public Collection<BlockDestructionData> simulate(final BlockPos blockPos,
            final Direction blockFace, final @Nullable Entity actor,
            final BlockGetter blockData);

    /**
     * Runs on the results of the action before it is executed.
     * May mutate the results.
     * 
     * @param blockPos    The block position that was targeted
     * @param blockFace   The targeted face of <code>blockPos</code>
     * @param actor       The entity who executed the action, or null if
     *                    no entity is responsible
     * @param level       The level this action was taken in
     * @param destruction The destruction caused by this action
     * @return Whether the action succeeded or failed.
     * @apiNote Use this method to play particles/sounds, or other effects which
     *          should be predicted when run on the client.
     * @apiNote This method is not for handling the persistent destruction itself,
     *          which is handled internally by
     *          {@link DestructionActionPayloadHandler} or
     *          {@link CrackedModClient}.
     * @apiNote Return false to cancel the action.
     */
    public boolean pre(final BlockPos blockPos,
            final Direction blockFace, final @Nullable Entity actor,
            final Level level, final Collection<BlockDestructionData> destruction);

    /**
     * Runs on the results of the action after it is executed.
     * 
     * @param blockPos    The block position that was targeted
     * @param blockFace   The targeted face of <code>blockPos</code>
     * @param actor       The entity who executed the action, or null if
     *                    no entity is responsible
     * @param level       The level this action was taken in
     * @param destruction The destruction caused by this action
     * @apiNote Use this method to play particles/sounds, or other effects which
     *          should be predicted when run on the client.
     * @apiNote This method is not for handling the persistent destruction itself,
     *          which is handled internally by
     *          {@link DestructionActionPayloadHandler} or
     *          {@link CrackedModClient}.
     */
    public void post(final BlockPos blockPos, final Direction blockFace,
            final @Nullable Entity actor, final Level level,
            final Collection<BlockDestructionData> destruction);

    /**
     * Checks whether or not the destruction action may be executed by the given
     * actor on the given block position.
     * 
     * @param blockPos  The block position being targeted
     * @param blockFace The targeted face of <code>blockPos</code>
     * @param actor     The entity to treat as the executor of the action, or null
     *                  if no entity is responsible
     * @param level     The level this action would be taken in
     * @return Whether the given actor can execute this action at the given block
     *         position.
     * @apiNote This method should never mutate external state. To fire events and
     *          cancel destruction before it happens, use
     *          {@link IDestructionAction#pre}.
     */
    public boolean validate(final BlockPos blockPos, final Direction blockFace,
            final @Nullable Entity actor, final Level level);

    /**
     * @return The number of ticks a player must wait between actions
     * @see DestructionActionPayloadHandler
     */
    public int rateLimitTicks();

    /**
     * @return How to handle when blocks break as a result of this action
     */
    public default IBlockBreakHandler blockBreakHandler() {
        return IBlockBreakHandler.DEFAULT;
    }
}