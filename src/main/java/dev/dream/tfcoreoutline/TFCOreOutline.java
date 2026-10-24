package dev.dream.tfcoreoutline;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(TFCOreOutline.MOD_ID)
public final class TFCOreOutline
{
    public static final String MOD_ID = "tfc_ore_outline";

    public TFCOreOutline(ModContainer container)
    {
        OreOutlineConfig.register(container);
        if (FMLEnvironment.dist == Dist.CLIENT)
        {
            OreOutlineConfigScreen.register(container);
        }
    }
}
