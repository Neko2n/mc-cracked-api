package nekotune.minecraft.persistent_destruction.mixin.multimine.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import atomicstryker.multimine.common.MultiMine;
import atomicstryker.multimine.common.MultiMineConfig;
import nekotune.minecraft.persistent_destruction.common.PersistentDestructionConfig;
import net.minecraft.SharedConstants;

@Mixin(value = MultiMine.class)
public abstract class MultiMineMixin {

    @Inject(method = "loadConfig", at = @At("TAIL"))
    private void persistent_destruction$readFromMultiMineConfig(final CallbackInfo ci) {
        final MultiMine multiMine = (MultiMine) (Object) this;
        final MultiMineConfig config = multiMine.getConfig();

        if (config.isBlockRegenerationEnabled()) {
            PersistentDestructionConfig.setDefaultRegenDelayTicks(
                    config.getInitialBlockRegenDelayMillis() / SharedConstants.MILLIS_PER_TICK);
            PersistentDestructionConfig.setDefaultRegenPerTick(
                    config.getBlockRegenIntervalMillis() / SharedConstants.MILLIS_PER_TICK / 10f);
        } else {
            PersistentDestructionConfig.setDefaultRegenPerTick(0f);
        }

        // TODO support the multimine blacklist block/item config settings
    }
}
