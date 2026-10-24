package dev.dream.tfcoreoutline;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

final class OreOutlineConfigScreen
{
    private OreOutlineConfigScreen() {}

    static void register(ModContainer container)
    {
        container.registerExtensionPoint(
            IConfigScreenFactory.class,
            (mod, parent) -> new ConfigurationScreen(mod, parent)
        );
    }
}
