package nekotune.minecraft.cracked_api.client.hook;

import javax.annotation.Nullable;

import nekotune.minecraft.cracked_api.client.CrackedModClient;
import nekotune.minecraft.cracked_api.mixin.minecraft.client.MultiPlayerGameModeAccessor;
import nekotune.minecraft.cracked_api.mixin.minecraft.client.MultiPlayerGameModeMixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class MultiPlayerGameModeHooks {

    /**
     * @see MultiPlayerGameModeMixin#cracked_api$hookStartDestroyBlock
     */
    public static void onStartDestroyBlock(final BlockPos pos, final Direction face) {
        final Minecraft mc = Minecraft.getInstance();
        final @Nullable MultiPlayerGameMode gameMode = mc.gameMode;
        if (gameMode == null || !gameMode.isDestroying())
            return;
        final var accessor = (MultiPlayerGameModeAccessor) gameMode;
        final float damage = CrackedModClient.getBlockDestruction(pos).damage();
        accessor.cracked_api$setDestroyProgress(damage);
    }

    private MultiPlayerGameModeHooks() {
    }
}
