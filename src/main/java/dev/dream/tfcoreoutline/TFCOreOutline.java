package dev.dream.tfcoreoutline;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(TFCOreOutline.MOD_ID)
public final class TFCOreOutline
{
    public static final String MOD_ID = "tfc_ore_outline";

    public TFCOreOutline(ModContainer container)
    {
        OreOutlineConfig.register(container);
    }
}
