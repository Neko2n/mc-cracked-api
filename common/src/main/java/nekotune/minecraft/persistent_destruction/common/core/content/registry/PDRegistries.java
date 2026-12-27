package nekotune.minecraft.persistent_destruction.common.core.content.registry;

import nekotune.minecraft.persistent_destruction.common.PersistentDestruction;
import nekotune.minecraft.persistent_destruction.common.core.content.IDestructionAction;
import nekotune.minecraft.platform_api.api.Platform;
import net.minecraft.core.Registry;

public class PDRegistries {

    public static final Registry<IDestructionAction> DESTRUCTION_ACTIONS = Platform.get()
            .createRegistry(PersistentDestruction.MOD_ID, IDestructionAction.REGISTRY_KEY);

    private PDRegistries() {
    }
}
