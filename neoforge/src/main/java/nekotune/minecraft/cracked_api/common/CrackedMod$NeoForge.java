package nekotune.minecraft.cracked_api.common;

import java.util.Set;

import nekotune.minecraft.platform_api.api.ModDependency;
import nekotune.minecraft.platform_api.common.core.Enums.Loader;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(CrackedMod.MOD_ID)
public class CrackedMod$NeoForge {

    public CrackedMod$NeoForge(final IEventBus eventBus, final ModContainer container) {
        CrackedMod.init();
        
        if (Dependencies.MULTI_MINE.isLoaded()) {
            CrackedMod.LOG.warn("MultiMine detected running alongside {}. MultiMine is replaced by {}'s systems. Do not report issues to MultiMine.",
                    CrackedMod.MOD_NAME,
                    CrackedMod.MOD_NAME);
            CrackedConfig.enableDefaultPersistentDestruction();
        }
    }

    public static final class Dependencies {

        public static final ModDependency MULTI_MINE = new ModDependency(
                "multimine", Set.of(Loader.NEOFORGE));

        private Dependencies() {
        }
    }
}
