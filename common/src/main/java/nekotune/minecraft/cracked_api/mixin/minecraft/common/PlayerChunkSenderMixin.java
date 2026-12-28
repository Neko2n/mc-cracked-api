package nekotune.minecraft.cracked_api.mixin.minecraft.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import nekotune.minecraft.cracked_api.common.server.hook.PlayerChunkSenderHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.PlayerChunkSender;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.chunk.LevelChunk;

@Mixin(value = PlayerChunkSender.class)
public abstract class PlayerChunkSenderMixin {

    @Inject(method = "sendChunk", at = @At("TAIL"))
    private static void cracked_api$hookSendChunk(final ServerGamePacketListenerImpl packetListener,
            final ServerLevel level, final LevelChunk chunk, final CallbackInfo ci) {
        PlayerChunkSenderHooks.onSendChunk(packetListener, level, chunk);
    }
}
