package nekotune.minecraft.cracked_api.client;

import nekotune.minecraft.cracked_api.common.CrackedMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = CrackedMod.MOD_ID, dist = Dist.CLIENT)
public class CrackedModClient$NeoForge {

    public CrackedModClient$NeoForge(final IEventBus eventBus, final ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        CrackedModClient.init();
    }
}
