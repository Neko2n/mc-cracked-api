package nekotune.minecraft.cracked_api.mixin.minecraft.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;

@Mixin(value = MultiPlayerGameMode.class)
public interface MultiPlayerGameModeAccessor {

    @Accessor(value = "destroyBlockPos")
    public BlockPos cracked_api$getDestroyBlockPos();

    @Accessor(value = "destroyProgress")
    public float cracked_api$getDestroyProgress();

    @Accessor(value = "destroyProgress")
    public void cracked_api$setDestroyProgress(final float destroyProgress);
}
