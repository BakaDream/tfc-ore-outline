package dev.dream.tfcoreoutline;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

/**
 * Stable resource categories shown to the player. Individual TFC ore blocks
 * (hematite, limonite, malachite, and so on) intentionally collapse into these.
 */
public enum OreResource
{
    COPPER("copper", "tfc:ore/native_copper"),
    GOLD("gold", "tfc:ore/native_gold"),
    CAST_IRON("cast_iron", "tfc:ore/hematite"),
    SILVER("silver", "tfc:ore/native_silver"),
    TIN("tin", "tfc:ore/cassiterite"),
    BISMUTH("bismuth", "tfc:ore/bismuthinite"),
    NICKEL("nickel", "tfc:ore/garnierite"),
    ZINC("zinc", "tfc:ore/sphalerite"),
    GYPSUM("gypsum", "tfc:ore/gypsum"),
    CINNABAR("cinnabar", "tfc:ore/cinnabar"),
    CRYOLITE("cryolite", "tfc:ore/cryolite"),
    BORAX("borax", "tfc:ore/borax"),
    GRAPHITE("graphite", "tfc:ore/graphite"),
    SALTPETER("saltpeter", "tfc:ore/saltpeter"),
    SULFUR("sulfur", "tfc:ore/sulfur"),
    SYLVITE("sylvite", "tfc:ore/sylvite"),
    AMETHYST("amethyst", "tfc:ore/amethyst"),
    DIAMOND("diamond", "tfc:ore/diamond"),
    EMERALD("emerald", "tfc:ore/emerald"),
    LAPIS_LAZULI("lapis_lazuli", "tfc:ore/lapis_lazuli"),
    OPAL("opal", "tfc:ore/opal"),
    PYRITE("pyrite", "tfc:ore/pyrite"),
    RUBY("ruby", "tfc:ore/ruby"),
    SAPPHIRE("sapphire", "tfc:ore/sapphire"),
    TOPAZ("topaz", "tfc:ore/topaz"),
    COAL("coal", "tfc:bituminous_coal"),
    SALT("salt", "tfc:halite");

    private static final Map<ResourceLocation, OreResource> LOOKUP = new HashMap<>();
    private static final Map<String, OreResource> ROOTS = new HashMap<>();
    private static final String ORE_PATH_PREFIX = "ore/";
    private static final String SMALL_ORE_PREFIX = ORE_PATH_PREFIX + "small_";
    private static final String DEPOSIT_PREFIX = "deposit/";

    static
    {
        ROOTS.put("native_copper", COPPER);
        ROOTS.put("malachite", COPPER);
        ROOTS.put("tetrahedrite", COPPER);
        ROOTS.put("native_gold", GOLD);
        ROOTS.put("hematite", CAST_IRON);
        ROOTS.put("magnetite", CAST_IRON);
        ROOTS.put("limonite", CAST_IRON);
        ROOTS.put("native_silver", SILVER);
        ROOTS.put("cassiterite", TIN);
        ROOTS.put("bismuthinite", BISMUTH);
        ROOTS.put("garnierite", NICKEL);
        ROOTS.put("sphalerite", ZINC);
        ROOTS.put("gypsum", GYPSUM);
        ROOTS.put("cinnabar", CINNABAR);
        ROOTS.put("cryolite", CRYOLITE);
        ROOTS.put("borax", BORAX);
        ROOTS.put("graphite", GRAPHITE);
        ROOTS.put("saltpeter", SALTPETER);
        ROOTS.put("sulfur", SULFUR);
        ROOTS.put("sylvite", SYLVITE);
        ROOTS.put("amethyst", AMETHYST);
        ROOTS.put("diamond", DIAMOND);
        ROOTS.put("emerald", EMERALD);
        ROOTS.put("lapis_lazuli", LAPIS_LAZULI);
        ROOTS.put("opal", OPAL);
        ROOTS.put("pyrite", PYRITE);
        ROOTS.put("ruby", RUBY);
        ROOTS.put("sapphire", SAPPHIRE);
        ROOTS.put("topaz", TOPAZ);
        ROOTS.put("bituminous_coal", COAL);
        ROOTS.put("lignite", COAL);
        ROOTS.put("halite", SALT);
    }

    private final String id;
    private final String representativeBlock;

    OreResource(String id, String representativeBlock)
    {
        this.id = id;
        this.representativeBlock = representativeBlock;
    }

    public String id()
    {
        return id;
    }

    public Component displayName()
    {
        return Component.translatable("ore.tfc_ore_outline." + id);
    }

    /**
     * Used as a fallback label when a third-party ore is opted into scanning.
     */
    public Component representativeBlockName()
    {
        final ResourceLocation key = ResourceLocation.tryParse(representativeBlock);
        if (key != null && BuiltInRegistries.BLOCK.containsKey(key))
        {
            return BuiltInRegistries.BLOCK.get(key).getName();
        }
        return displayName();
    }

    public static OreResource byBlock(Block block)
    {
        final ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        if (!"tfc".equals(id.getNamespace()))
        {
            return null;
        }
        return LOOKUP.computeIfAbsent(id, key -> fromRoot(ROOTS, key.getPath()));
    }

    /**
     * Parses TFC's ore block ids without depending on TFC's Java internals:
     * ore/normal_native_copper/granite -> native_copper
     * ore/diamond/granite             -> diamond
     * bituminous_coal                 -> bituminous_coal
     */
    private static OreResource fromRoot(Map<String, OreResource> roots, String path)
    {
        if (path.startsWith(SMALL_ORE_PREFIX))
        {
            return roots.get(path.substring(SMALL_ORE_PREFIX.length()));
        }
        if (path.startsWith(DEPOSIT_PREFIX))
        {
            final String depositPath = path.substring(DEPOSIT_PREFIX.length());
            final int separator = depositPath.indexOf('/');
            return separator < 0 ? null : roots.get(depositPath.substring(0, separator));
        }
        if (path.startsWith(ORE_PATH_PREFIX))
        {
            final String[] segments = path.substring(ORE_PATH_PREFIX.length()).split("/");
            if (segments.length < 2)
            {
                return null;
            }
            String root = segments[0];
            for (String prefix : new String[] {"poor_", "normal_", "rich_"})
            {
                if (root.startsWith(prefix))
                {
                    root = root.substring(prefix.length());
                    break;
                }
            }
            return roots.get(root);
        }
        return roots.get(path);
    }
}
