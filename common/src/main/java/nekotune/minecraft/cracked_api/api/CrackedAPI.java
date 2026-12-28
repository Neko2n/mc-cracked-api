package nekotune.minecraft.cracked_api.api;

import nekotune.minecraft.cracked_api.common.CrackedConfig;
import nekotune.minecraft.cracked_api.common.core.content.IDestructionAction;
import nekotune.minecraft.cracked_api.common.core.content.registry.CrackedRegistries;
import net.minecraft.core.Registry;

/**
 * Library of useful helper methods for developers.
 * 
 * @see CrackedClientAPI
 * @see CrackedServerAPI
 */
public final class CrackedAPI {

    /**
     * Makes all block damage persistent by default.
     * 
     * @apiNote Shorthand for
     *          {@link CrackedConfig#enableDefaultPersistentDestruction}
     */
    public static void enableDefaultPersistentDestruction() {
        CrackedConfig.enableDefaultPersistentDestruction();
    }

    /**
     * @return Whether all block damage should be persistent by default.
     * 
     * @apiNote Shorthand for
     *          {@link CrackedConfig#isDefaultPersistentDestructionEnabled}
     */
    public static boolean isDefaultPersistentDestructionEnabled() {
        return CrackedConfig.isDefaultPersistentDestructionEnabled();
    }

    public static final class Registries {

        public static final Registry<IDestructionAction> DESTRUCTION_ACTIONS = CrackedRegistries.DESTRUCTION_ACTIONS;

        private Registries() {
        }
    }

    private CrackedAPI() {
    }
}
