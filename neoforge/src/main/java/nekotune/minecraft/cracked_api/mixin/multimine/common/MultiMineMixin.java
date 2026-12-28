package nekotune.minecraft.cracked_api.mixin.multimine.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import atomicstryker.multimine.common.MultiMine;
import atomicstryker.multimine.common.MultiMineConfig;
import nekotune.minecraft.cracked_api.common.CrackedConfig;
import net.minecraft.SharedConstants;

@Mixin(value = MultiMine.class)
public abstract class MultiMineMixin {

    @Inject(method = "loadConfig", at = @At("TAIL"))
    private void cracked_api$readFromMultiMineConfig(final CallbackInfo ci) {
        final MultiMine multiMine = (MultiMine) (Object) this;
        final MultiMineConfig config = multiMine.getConfig();

        if (config.isBlockRegenerationEnabled()) {
            CrackedConfig.setDefaultRegenDelayTicks(
                    config.getInitialBlockRegenDelayMillis() / SharedConstants.MILLIS_PER_TICK);
            CrackedConfig.setDefaultRegenPerTick(
                    config.getBlockRegenIntervalMillis() / SharedConstants.MILLIS_PER_TICK / 10f);
        } else {
            CrackedConfig.setDefaultRegenPerTick(0f);
        }

        // TODO support the multimine blacklist block/item config settings
    }
}
