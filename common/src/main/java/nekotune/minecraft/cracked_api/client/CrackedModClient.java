package nekotune.minecraft.cracked_api.client;

import java.util.Collection;
import java.util.HashMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import nekotune.minecraft.cracked_api.client.extension.CrackedLevelRenderer_;
import nekotune.minecraft.cracked_api.client.network.CrackedClientNetworkHandler;
import nekotune.minecraft.cracked_api.common.CrackedMod;
import nekotune.minecraft.cracked_api.common.core.BlockDestructionData;
import nekotune.minecraft.cracked_api.common.core.content.IDestructionAction;
import nekotune.minecraft.cracked_api.common.core.network.payload.DestructionActionPayload;
import nekotune.minecraft.cracked_api.common.core.network.util.TokenLimiter;
import nekotune.minecraft.cracked_api.mixin.minecraft.client.ClientLevelAccessor;
import nekotune.minecraft.cracked_api.mixin.minecraft.client.ClientLevelMixin;
import nekotune.minecraft.cracked_api.mixin.minecraft.client.MinecraftMixin;
import nekotune.minecraft.cracked_api.mixin.minecraft.client.MultiPlayerGameModeAccessor;
import nekotune.minecraft.platform_api.api.Platform;
import nekotune.minecraft.platform_api.common.core.IPlatformEvents.ChunkEvent;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;

public final class CrackedModClient {

    private static final CompletableFuture<Void> MOD_LOADED = new CompletableFuture<>();

    private static final Long2ObjectMap<Long2ObjectMap<BlockDestructionData>> BLOCK_DESTRUCTION = new Long2ObjectOpenHashMap<>();
    private static final HashMap<IDestructionAction, TokenLimiter> RATE_LIMITERS = new HashMap<>();
    private static final Long2IntMap PENDING_PREDICTIONS = new Long2IntOpenHashMap();
    private static final Long2ObjectMap<BlockDestructionData> DEFERRED_SERVER_STATE = new Long2ObjectOpenHashMap<>();

    public static CompletionStage<Void> onModLoaded() {
        return MOD_LOADED.minimalCompletionStage();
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
        return BLOCK_DESTRUCTION.getOrDefault(ChunkPos.asLong(pos), Long2ObjectMaps.emptyMap())
                .getOrDefault(pos.asLong(), new BlockDestructionData(pos, 0f));
    }

    /**
     * Executes a destruction action on the given block position.
     * 
     * @param action    The destruction action to execute
     * @param blockPos  The position of the block to use the action on
     * @param blockFace The targeted face of <code>blockPos</code>
     */
    public static void localPlayerUseDestructionAction(final IDestructionAction action,
            final BlockPos blockPos, final Direction blockFace) {
        final Minecraft mc = Minecraft.getInstance();
        final @Nullable ClientLevel level = mc.level;
        final @Nullable LocalPlayer player = mc.player;
        if (level == null || player == null
                || !action.validate(blockPos, blockFace, player, level))
            return;

        // Rate limit
        final long now = level.getGameTime();
        final TokenLimiter rateLimiter = RATE_LIMITERS.computeIfAbsent(action, $ -> new TokenLimiter(now));
        if (!rateLimiter.tryConsume(now, action.rateLimitTicks())) {
            CrackedMod.LOG.warn("Attempted action of type {} was rate-limited; this should never happen",
                    action.getClass().getName());
            return;
        }

        final Collection<BlockDestructionData> destruction = action
                .simulate(blockPos, blockFace, player, level);
        final boolean cancelled = !action.pre(blockPos, blockFace, player, level, destruction);
        if (!cancelled) {
            final int predictionSequence = predict(level, predictionHandler -> {
                destruction.forEach(d -> {
                    final float totalDamage = getBlockDestruction(d.pos()).damage() + d.damage();
                    final var added = new BlockDestructionData(d.pos(), totalDamage);
                    setBlockDestruction(added, predictionHandler);
                });
                action.post(blockPos, blockFace, player, level, destruction);
            });
            final var payload = new DestructionActionPayload(action, blockPos, blockFace, predictionSequence);
            Platform.get().network().sendToServer(payload);
        }
    }

    private static int predict(final ClientLevel level,
            final Consumer<BlockStatePredictionHandler> predicted) {
        final BlockStatePredictionHandler levelPredictionHandler = ((ClientLevelAccessor) level)
                .cracked_api$getBlockStatePredictionHandler();
        if (levelPredictionHandler.isPredicting()) {
            predicted.accept(levelPredictionHandler);
            return levelPredictionHandler.currentSequence();
        }
        try (BlockStatePredictionHandler blockPredictionHandler = levelPredictionHandler.startPredicting()) {
            predicted.accept(blockPredictionHandler);
            return blockPredictionHandler.currentSequence();
        }
    }

    /**
     * Syncs local destruction data with the given destruction data.
     * 
     * @param destruction The destruction data to sync
     * @apiNote This should only be called in server-to-client payload handlers. For
     *          adding destruction predictively, see
     *          {@link CrackedModClient#addBlockDestructionPredictive}.
     */
    public static void syncBlockDestruction(final BlockDestructionData destruction) {
        final long blockIndex = destruction.pos().asLong();
        if (PENDING_PREDICTIONS.containsKey(blockIndex)) {
            DEFERRED_SERVER_STATE.put(blockIndex, destruction);
            return;
        }
        setBlockDestruction(destruction, null);
    }

    private static void setBlockDestruction(final BlockDestructionData destruction,
            final @Nullable BlockStatePredictionHandler predictionHandler) {
        final BlockPos pos = destruction.pos();
        final Minecraft mc = Minecraft.getInstance();

        // If the block isn't currently loaded by the client, skip it
        final @Nullable ClientLevel level = mc.level;
        if (level == null || !level.isLoaded(pos))
            return;

        final long chunkIndex = ChunkPos.asLong(pos);
        final long blockIndex = pos.asLong();
        final boolean predictive;
        if (predictionHandler != null) {
            PENDING_PREDICTIONS.put(blockIndex, predictionHandler.currentSequence());
            predictive = true;
        } else {
            predictive = false;
        }

        // Prioritize destruction from active mining
        float damage = destruction.damage();
        final @Nullable MultiPlayerGameMode gameMode = mc.gameMode;
        if (gameMode != null
                && gameMode.isDestroying()
                && (predictive || !destruction.isBroken())) {
            final var accessor = (MultiPlayerGameModeAccessor) gameMode;
            if (accessor.cracked_api$getDestroyBlockPos().equals(pos)) {
                damage = Math.max(accessor.cracked_api$getDestroyProgress(), damage);
                accessor.cracked_api$setDestroyProgress(damage);
            }
        }
        final BlockDestructionData updated = new BlockDestructionData(pos, damage);

        // If the block should not have cracks, remove the local destruction data
        final CrackedLevelRenderer_ renderer = CrackedLevelRenderer_.get(mc.levelRenderer);
        if (updated.isBroken() || !updated.isDamaged()) {
            final @Nullable Long2ObjectMap<BlockDestructionData> chunkDestruction = BLOCK_DESTRUCTION.get(chunkIndex);
            if (chunkDestruction != null) {
                chunkDestruction.remove(blockIndex);
                if (chunkDestruction.isEmpty())
                    BLOCK_DESTRUCTION.remove(chunkIndex);
            }
            renderer.clearRenderedBlockDestruction(pos);
        } else {

            // Otherwise, if the block should have cracks, store the destruction data
            BLOCK_DESTRUCTION.computeIfAbsent(chunkIndex, $ -> new Long2ObjectOpenHashMap<>())
                    .put(blockIndex, updated);
            if (level.getBlockState(pos).isAir()) {
                renderer.clearRenderedBlockDestruction(pos);
            } else {
                renderer.setRenderedBlockDestructionStage(pos, updated.stage());
            }
        }

        // Predict block breaking
        if (updated.isBroken() && predictive)
            predictBlockBreak(pos);
    }

    private static void predictBlockBreak(final BlockPos pos) {
        final Minecraft mc = Minecraft.getInstance();
        final @Nullable MultiPlayerGameMode gameMode = mc.gameMode;
        final @Nullable ClientLevel level = mc.level;
        if (gameMode == null || level == null || !level.isLoaded(pos))
            return;
        final var gameModeAccessor = (MultiPlayerGameModeAccessor) gameMode;
        if (gameMode.isDestroying()
                && gameModeAccessor.cracked_api$getDestroyBlockPos().equals(pos))
            return;
        if (level.getBlockState(pos).isAir())
            return;
        gameMode.destroyBlock(pos);
    }

    /**
     * @see ClientLevelMixin#cracked_api$hookHandleBlockChangedAck
     */
    public static void onHandleBlockChangedAck(final int sequence) {
        final ObjectIterator<Long2IntMap.Entry> iterator = PENDING_PREDICTIONS
                .long2IntEntrySet()
                .iterator();
        while (iterator.hasNext()) {
            final Long2IntMap.Entry entry = iterator.next();
            final int pendingSequence = entry.getIntValue();
            if (pendingSequence > sequence)
                continue;
            final long blockIndex = entry.getLongKey();
            iterator.remove();
            final @Nullable BlockDestructionData deferred = DEFERRED_SERVER_STATE.remove(blockIndex);
            if (deferred != null) {
                setBlockDestruction(deferred, null);
            }
        }
    }

    /**
     * @see MinecraftMixin#cracked_api$hookSetLevel
     */
    public static void onSetLevel(final ClientLevel level,
            final ReceivingLevelScreen.Reason reason) {
        BLOCK_DESTRUCTION.clear();
        RATE_LIMITERS.clear();
        PENDING_PREDICTIONS.clear();
        DEFERRED_SERVER_STATE.clear();
    }

    public static void init() {
        CrackedClientNetworkHandler.registerPayloadHandlers();

        // Clear destruction data in chunks when they unload
        Platform.get().events().subscribe((final ChunkEvent.Unloaded event) -> {
            if (event.level().isClientSide())
                BLOCK_DESTRUCTION.remove(event.chunk().getPos().toLong());
        });

        MOD_LOADED.complete(null);
    }

    private CrackedModClient() {
    }
}
