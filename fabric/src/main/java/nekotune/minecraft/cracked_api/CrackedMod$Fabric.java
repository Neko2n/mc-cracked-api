package nekotune.minecraft.cracked_api;

import nekotune.minecraft.cracked_api.common.CrackedMod;
import net.fabricmc.api.ModInitializer;

public class CrackedMod$Fabric implements ModInitializer {

    @Override
    public void onInitialize() {
        CrackedMod.init();
    }
}
