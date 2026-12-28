package nekotune.minecraft.cracked_api.mixin.minecraft.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import nekotune.minecraft.cracked_api.client.CrackedModClient;
import net.minecraft.client.multiplayer.ClientLevel;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {

    @Inject(method = "handleBlockChangedAck", at = @At("TAIL"))
    private void cracked_api$hookHandleBlockChangedAck(final int sequence,
            final CallbackInfo ci) {
        CrackedModClient.onHandleBlockChangedAck(sequence);
    }
}
