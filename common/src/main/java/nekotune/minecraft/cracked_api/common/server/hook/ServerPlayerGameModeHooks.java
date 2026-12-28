package nekotune.minecraft.cracked_api.common.server.hook;

import nekotune.minecraft.cracked_api.common.CrackedConfig;
import nekotune.minecraft.cracked_api.common.core.IBlockBreakHandler;
import nekotune.minecraft.cracked_api.common.server.extension.CrackedServerLevel_;
import nekotune.minecraft.cracked_api.common.server.service.IBlockDestructionService;
import nekotune.minecraft.cracked_api.mixin.minecraft.common.ServerPlayerGameModeMixin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

public final class ServerPlayerGameModeHooks {

    /**
     * @see ServerPlayerGameModeMixin#cracked_api$hookIncrementDestroyProgress
     */
    public static void onIncrementDestroyProgress(final BlockState state, final BlockPos pos,
            final int startTick, final ServerLevel level, final ServerPlayer player) {
        if (!CrackedConfig.isDefaultPersistentDestructionEnabled())
            return;
        if (!player.mayInteract(level, pos))
            return;
        final IBlockDestructionService levelDestruction = CrackedServerLevel_.get(level).blockDestruction();
        final float damage = state.getDestroyProgress(player, level, pos);
        levelDestruction.add(player, pos, damage, IBlockBreakHandler.DEFAULT);
    }

    /**
     * @see ServerPlayerGameModeMixin#cracked_api$hookHandleBlockBreakAction
     */
    public static void onHandleBlockBreakAction(final BlockPos pos,
            final ServerboundPlayerActionPacket.Action action, final Direction face,
            final int maxBuildHeight, final int sequence,
            final ServerLevel level, final ServerPlayer player) {
        final IBlockDestructionService levelDestruction = CrackedServerLevel_.get(level).blockDestruction();
        if (action == ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK)
            levelDestruction.sync(player, pos);
    }

    private ServerPlayerGameModeHooks() {
    }
}
