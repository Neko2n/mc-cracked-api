package nekotune.minecraft.cracked_api.mixin.multimine.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import atomicstryker.multimine.client.MultiMineClient;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Disable MultiMine in favor of Cracked API
 */
@Mixin(value = MultiMineClient.class, remap = false)
public abstract class MultiMineClientMixin {

    // Remove the only client entrypoint
    @Inject(method = "onClickBlockInstance", at = @At("HEAD"), cancellable = true)
    private void cracked_api$disableOnClickBlockInstance(
            final PlayerInteractEvent.LeftClickBlock event, final CallbackInfo ci) {
        ci.cancel();
    }
}
