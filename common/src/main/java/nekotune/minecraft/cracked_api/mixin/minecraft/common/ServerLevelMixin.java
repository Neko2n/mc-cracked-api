package nekotune.minecraft.cracked_api.mixin.minecraft.common;

import java.util.function.BooleanSupplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import nekotune.minecraft.cracked_api.common.server.extension.CrackedServerLevel_;
import nekotune.minecraft.cracked_api.mixin.ClassExtensionMixin;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(value = ServerLevel.class)
public abstract class ServerLevelMixin implements ClassExtensionMixin<CrackedServerLevel_> {

    @Unique
    private final CrackedServerLevel_ cracked_api$levelExtension = new CrackedServerLevel_(
            (ServerLevel) (Object) this);

    @Override
    public CrackedServerLevel_ cracked_api$getExtension() {
        return this.cracked_api$levelExtension;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void cracked_api$hookTick(final BooleanSupplier hasTimeLeft, final CallbackInfo ci) {
        this.cracked_api$levelExtension.tick(hasTimeLeft);
    }

    @Inject(method = "onBlockStateChange", at = @At("HEAD"))
    private void cracked_api$hookOnBlockStateChange(final BlockPos pos, final BlockState oldState,
            final BlockState newState, final CallbackInfo ci) {
        this.cracked_api$levelExtension.onBlockStateChange(pos, oldState, newState);
    }
}
