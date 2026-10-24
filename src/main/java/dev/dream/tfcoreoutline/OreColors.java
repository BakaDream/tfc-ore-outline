package dev.dream.tfcoreoutline;

import java.util.EnumMap;
import java.util.Map;

final class OreColors
{
    private static final Map<OreResource, Integer> COLORS = new EnumMap<>(OreResource.class);

    static
    {
        COLORS.put(OreResource.COPPER, 0xFFFF7A45);
        COLORS.put(OreResource.GOLD, 0xFFFFD447);
        COLORS.put(OreResource.CAST_IRON, 0xFFD9C6B0);
        COLORS.put(OreResource.SILVER, 0xFFE8EEF2);
        COLORS.put(OreResource.TIN, 0xFFBFD8E8);
        COLORS.put(OreResource.BISMUTH, 0xFF70D6B5);
        COLORS.put(OreResource.NICKEL, 0xFFAFC58A);
        COLORS.put(OreResource.ZINC, 0xFFD0D5D9);
        COLORS.put(OreResource.GYPSUM, 0xFFFFF4DD);
        COLORS.put(OreResource.CINNABAR, 0xFFFF4A4A);
        COLORS.put(OreResource.CRYOLITE, 0xFF9AD9FF);
        COLORS.put(OreResource.BORAX, 0xFFD9E7FF);
        COLORS.put(OreResource.GRAPHITE, 0xFF777777);
        COLORS.put(OreResource.SALTPETER, 0xFFF0E6A6);
        COLORS.put(OreResource.SULFUR, 0xFFFFE34A);
        COLORS.put(OreResource.SYLVITE, 0xFFF4C2D7);
        COLORS.put(OreResource.AMETHYST, 0xFFB97AFF);
        COLORS.put(OreResource.DIAMOND, 0xFF5DE8F2);
        COLORS.put(OreResource.EMERALD, 0xFF3FE17A);
        COLORS.put(OreResource.LAPIS_LAZULI, 0xFF4866FF);
        COLORS.put(OreResource.OPAL, 0xFFB9FFE8);
        COLORS.put(OreResource.PYRITE, 0xFFFFC63D);
        COLORS.put(OreResource.RUBY, 0xFFFF3F68);
        COLORS.put(OreResource.SAPPHIRE, 0xFF4D86FF);
        COLORS.put(OreResource.TOPAZ, 0xFFFFB64D);
        COLORS.put(OreResource.COAL, 0xFF414141);
        COLORS.put(OreResource.SALT, 0xFFF1F1F1);
    }

    private OreColors() {}

    static int color(OreResource resource)
    {
        if (!OreOutlineConfig.RESOURCE_COLORS.get())
        {
            return parseColor(OreOutlineConfig.UNIFORM_COLOR.get(), 0xFFFFFFFF);
        }
        return COLORS.getOrDefault(resource, 0xFFFFFFFF);
    }

    private static int parseColor(String value, int fallback)
    {
        if (!OreOutlineConfig.isValidColor(value))
        {
            return fallback;
        }
        try
        {
            final String normalized = value.startsWith("0x") || value.startsWith("0X")
                ? value.substring(2)
                : value;
            final long parsed = Long.parseLong(normalized, 16);
            return (int) (normalized.length() == 6 ? parsed | 0xFF000000L : parsed);
        }
        catch (NumberFormatException ignored)
        {
            return fallback;
        }
    }
}
