package nekotune.minecraft.cracked_api.mixin.minecraft.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;

@Mixin(ClientLevel.class)
public interface ClientLevelAccessor {

    @Accessor("blockStatePredictionHandler")
    public BlockStatePredictionHandler cracked_api$getBlockStatePredictionHandler();
}
