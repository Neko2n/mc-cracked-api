package nekotune.minecraft.cracked_api.mixin.multimine;

import nekotune.minecraft.cracked_api.common.CrackedMod$NeoForge;
import nekotune.minecraft.cracked_api.mixin.plugin.AbstractConditionalMixinPlugin;
import net.neoforged.fml.loading.LoadingModList;

public final class MultiMineMixinPlugin extends AbstractConditionalMixinPlugin {

    @Override
    public boolean condition() {
        return LoadingModList.get().getModFileById(CrackedMod$NeoForge.Dependencies.MULTI_MINE.modId()) != null;
    }
}
