package nekotune.minecraft.persistent_destruction.mixin.multimine;

import nekotune.minecraft.persistent_destruction.common.PersistentDestruction$NeoForge;
import nekotune.minecraft.persistent_destruction.mixin.plugin.AbstractConditionalMixinPlugin;
import net.neoforged.fml.loading.LoadingModList;

public final class MultiMineMixinPlugin extends AbstractConditionalMixinPlugin {

    @Override
    public boolean condition() {
        return LoadingModList.get().getModFileById(PersistentDestruction$NeoForge.Dependencies.MULTI_MINE.modId()) != null;
    }
}
