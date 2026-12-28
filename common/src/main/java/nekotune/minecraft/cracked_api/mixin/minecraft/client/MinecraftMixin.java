package nekotune.minecraft.cracked_api.mixin.minecraft.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import nekotune.minecraft.cracked_api.client.CrackedModClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.multiplayer.ClientLevel;

@Mixin(value = Minecraft.class)
public abstract class MinecraftMixin {

    @Inject(method = "setLevel", at = @At("RETURN"))
    private void cracked_api$hookSetLevel(final ClientLevel level,
            final ReceivingLevelScreen.Reason reason, final CallbackInfo ci) {
        CrackedModClient.onSetLevel(level, reason);
    }
}
