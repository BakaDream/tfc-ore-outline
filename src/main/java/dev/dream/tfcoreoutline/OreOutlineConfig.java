package dev.dream.tfcoreoutline;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class OreOutlineConfig
{
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.ConfigValue<String> TRIGGER_ITEM = BUILDER
        .comment("Item id which triggers a scan. Only the main hand is checked.")
        .define("triggerItem", "tfc:metal/ingot/copper");
    public static final ModConfigSpec.BooleanValue TRIGGER_WHILE_SNEAKING = BUILDER
        .comment("Allow scans while sneaking. Off preserves TFC ingot-pile placement.")
        .define("triggerWhileSneaking", false);
    public static final ModConfigSpec.IntValue RADIUS = BUILDER
        .comment("Detection radius in blocks, measured as a sphere.")
        .defineInRange("radius", 25, 5, 50);
    public static final ModConfigSpec.IntValue MIN_RADIUS = BUILDER
        .comment("Lower bound for Shift + mouse-wheel radius adjustment.")
        .defineInRange("minRadius", 5, 1, 50);
    public static final ModConfigSpec.IntValue MAX_RADIUS = BUILDER
        .comment("Upper bound for Shift + mouse-wheel radius adjustment.")
        .defineInRange("maxRadius", 50, 5, 128);
    public static final ModConfigSpec.IntValue COOLDOWN_TICKS = BUILDER
        .comment("Cooldown in client ticks. 20 ticks is approximately one second.")
        .defineInRange("cooldownTicks", 60, 0, 1200);
    public static final ModConfigSpec.IntValue OUTLINE_DURATION_TICKS = BUILDER
        .comment("How long scan results remain visible.")
        .defineInRange("outlineDurationTicks", 200, 20, 2400);
    public static final ModConfigSpec.BooleanValue RESOURCE_COLORS = BUILDER
        .comment("Use a different outline color for each resource category.")
        .define("resourceColors", true);
    public static final ModConfigSpec.ConfigValue<String> UNIFORM_COLOR = BUILDER
        .comment("ARGB color used when resourceColors is false, for example 0xFFFFFFFF.")
        .define("uniformColor", "0xFFFFFFFF");
    public static final ModConfigSpec.DoubleValue LINE_WIDTH = BUILDER
        .comment("Outline line width. Values above 2 may not be supported by every graphics driver.")
        .defineInRange("lineWidth", 2.0, 1.0, 4.0);
    public static final ModConfigSpec.BooleanValue SHOW_SUMMARY = BUILDER
        .comment("Show aggregated ore counts above the experience bar.")
        .define("showSummary", true);
    public static final ModConfigSpec.IntValue MAX_SUMMARY_ENTRIES = BUILDER
        .comment("Maximum number of resource categories shown in the summary.")
        .defineInRange("maxSummaryEntries", 5, 1, 20);
    public static final ModConfigSpec.IntValue RANGE_HUD_DURATION_TICKS = BUILDER
        .comment("How long the radius HUD remains visible after mouse-wheel adjustment.")
        .defineInRange("rangeHudDurationTicks", 40, 10, 400);
    public static final ModConfigSpec.BooleanValue INCLUDE_SMALL_ORES = BUILDER
        .comment("Also scan TFC small ore groundcover blocks.")
        .define("includeSmallOres", false);
    public static final ModConfigSpec.BooleanValue INCLUDE_DEPOSITS = BUILDER
        .comment("Also scan TFC surface deposits.")
        .define("includeDeposits", false);
    public static final ModConfigSpec.BooleanValue INCLUDE_THIRD_PARTY_ORES = BUILDER
        .comment("Allow blocks in the c:ores tag from namespaces other than tfc.")
        .define("includeThirdPartyOres", false);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private OreOutlineConfig() {}

    public static void register(ModContainer container)
    {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC);
    }

    public static int normalizedRadius()
    {
        final int min = Math.min(MIN_RADIUS.get(), MAX_RADIUS.get());
        final int max = Math.max(MIN_RADIUS.get(), MAX_RADIUS.get());
        return Math.clamp(RADIUS.get(), min, max);
    }
}
