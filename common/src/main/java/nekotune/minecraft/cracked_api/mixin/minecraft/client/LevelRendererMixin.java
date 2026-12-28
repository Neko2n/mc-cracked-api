package nekotune.minecraft.cracked_api.mixin.minecraft.client;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import nekotune.minecraft.cracked_api.client.extension.CrackedLevelRenderer_;
import nekotune.minecraft.cracked_api.mixin.ClassExtensionMixin;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(value = LevelRenderer.class)
public abstract class LevelRendererMixin implements ClassExtensionMixin<CrackedLevelRenderer_> {

    @Unique
    private final CrackedLevelRenderer_ cracked_api$levelRendererExtension = new CrackedLevelRenderer_(
            (LevelRenderer) (Object) this);

    @Override
    public CrackedLevelRenderer_ cracked_api$getExtension() {
        return this.cracked_api$levelRendererExtension;
    }

    @Inject(method = "setLevel", at = @At("HEAD"))
    private void cracked_api$hookSetLevel(final @Nullable ClientLevel level,
            final CallbackInfo ci) {
        this.cracked_api$levelRendererExtension.setLevel(level);
    }

    @Inject(method = "blockChanged", at = @At("HEAD"))
    private void cracked_api$hookBlockChanged(final BlockGetter level, final BlockPos pos,
            final BlockState oldState, final BlockState newState, final int flags, final CallbackInfo ci) {
        this.cracked_api$levelRendererExtension.blockChanged(level, pos, oldState, newState, flags);
    }

    @Inject(method = "destroyBlockProgress", at = @At("HEAD"), cancellable = true)
    private void cracked_api$hookDestroyBlockProgress(final int breakerId,
            final BlockPos pos, final int progress, final CallbackInfo ci) {
        this.cracked_api$levelRendererExtension.destroyBlockProgress(breakerId, pos, progress, ci);
    }
}
