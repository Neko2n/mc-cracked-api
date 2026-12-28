package nekotune.minecraft.cracked_api.common.core.content.registry;

import nekotune.minecraft.cracked_api.common.CrackedMod;
import nekotune.minecraft.cracked_api.common.core.content.IDestructionAction;
import nekotune.minecraft.platform_api.api.Platform;
import net.minecraft.core.Registry;

public class CrackedRegistries {

    public static final Registry<IDestructionAction> DESTRUCTION_ACTIONS = Platform.get()
            .createRegistry(CrackedMod.MOD_ID, IDestructionAction.REGISTRY_KEY);

    private CrackedRegistries() {
    }
}
