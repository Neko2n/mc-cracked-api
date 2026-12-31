package nekotune.minecraft.cracked_api.common.server.network;

import java.util.Collection;
import java.util.HashMap;
import java.util.WeakHashMap;

import nekotune.minecraft.cracked_api.common.core.BlockDestructionData;
import nekotune.minecraft.cracked_api.common.core.content.IDestructionAction;
import nekotune.minecraft.cracked_api.common.core.network.payload.DestructionActionPayload;
import nekotune.minecraft.cracked_api.common.core.network.util.TokenLimiter;
import nekotune.minecraft.cracked_api.common.server.extension.CrackedServerLevel_;
import nekotune.minecraft.cracked_api.common.server.network.CrackedServerNetworkHandler.PayloadHandler;
import nekotune.minecraft.cracked_api.common.server.service.IBlockDestructionService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class DestructionActionPayloadHandler implements PayloadHandler<DestructionActionPayload> {

    private final WeakHashMap<ServerPlayer, HashMap<IDestructionAction, TokenLimiter>> rateLimiters = new WeakHashMap<>();

    @Override
    public void accept(final DestructionActionPayload payload, final ServerPlayer sender) {
        this.tryAction(payload.action(), payload.blockPos(), payload.blockFace(), sender);

        // Acknowledge the client's block state predictions
        final int sequence = payload.predictionSequence();
        if (sequence >= 0)
            sender.connection.ackBlockChangesUpTo(sequence);
    }

    private void tryAction(final IDestructionAction action, final BlockPos blockPos,
            final Direction blockFace, final ServerPlayer sender) {

        // Rate limit
        final int now = sender.server.getTickCount();
        final TokenLimiter rateLimiter = this.rateLimiters
                .computeIfAbsent(sender, $ -> new HashMap<>())
                .computeIfAbsent(action, $ -> new TokenLimiter(now));
        if (!rateLimiter.tryConsume(now, action.rateLimitTicks()))
            return;

        final ServerLevel level = sender.serverLevel();
        if (!action.validate(blockPos, blockFace, sender, level))
            return;

        final Collection<BlockDestructionData> destruction = action
                .simulate(blockPos, blockFace, sender, level);
        final boolean cancelled = !action.pre(blockPos, blockFace, sender, level, destruction);
        if (cancelled)
            return;
        final CrackedServerLevel_ crackedServerLevel = CrackedServerLevel_.get(level);
        final IBlockDestructionService levelDestruction = crackedServerLevel.blockDestruction();
        levelDestruction.add(sender, destruction, action.blockBreakHandler());
        action.post(blockPos, blockFace, sender, level, destruction);
    }
}
