package dev.dream.tfcoreoutline;

import java.util.regex.Pattern;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class OreOutlineConfig
{
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final Pattern COLOR_PATTERN = Pattern.compile("^0x(?:[0-9a-fA-F]{6}|[0-9a-fA-F]{8})$");

    public static final ModConfigSpec.ConfigValue<String> TRIGGER_ITEM;
    public static final ModConfigSpec.BooleanValue TRIGGER_WHILE_SNEAKING;
    public static final ModConfigSpec.IntValue RADIUS;
    public static final ModConfigSpec.IntValue MIN_RADIUS;
    public static final ModConfigSpec.IntValue MAX_RADIUS;
    public static final ModConfigSpec.IntValue COOLDOWN_TICKS;
    public static final ModConfigSpec.IntValue OUTLINE_DURATION_TICKS;
    public static final ModConfigSpec.BooleanValue INCLUDE_SMALL_ORES;
    public static final ModConfigSpec.BooleanValue INCLUDE_DEPOSITS;
    public static final ModConfigSpec.BooleanValue INCLUDE_THIRD_PARTY_ORES;
    public static final ModConfigSpec.BooleanValue RESOURCE_COLORS;
    public static final ModConfigSpec.ConfigValue<String> UNIFORM_COLOR;
    public static final ModConfigSpec.DoubleValue LINE_WIDTH;
    public static final ModConfigSpec.BooleanValue SHOW_SUMMARY;
    public static final ModConfigSpec.IntValue MAX_SUMMARY_ENTRIES;
    public static final ModConfigSpec.IntValue RANGE_HUD_DURATION_TICKS;
    public static final ModConfigSpec SPEC;

    static
    {
        BUILDER.translation("tfc_ore_outline.configuration.section.scan").push("scan");
        TRIGGER_ITEM = BUILDER
            .translation("tfc_ore_outline.configuration.scan.trigger_item")
            .comment("Item id which triggers a scan. Only the main hand is checked.")
            .define("triggerItem", "tfc:metal/ingot/copper", value -> value instanceof String itemId && isValidTriggerItem(itemId));
        TRIGGER_WHILE_SNEAKING = BUILDER
            .translation("tfc_ore_outline.configuration.scan.trigger_while_sneaking")
            .comment("Allow scans while sneaking. Off preserves TFC ingot-pile placement.")
            .define("triggerWhileSneaking", false);
        RADIUS = BUILDER
            .translation("tfc_ore_outline.configuration.scan.radius")
            .comment("Detection radius in blocks, measured as a sphere.")
            .defineInRange("radius", 25, 5, 50);
        MIN_RADIUS = BUILDER
            .translation("tfc_ore_outline.configuration.scan.min_radius")
            .comment("Lower bound for Shift + mouse-wheel radius adjustment.")
            .defineInRange("minRadius", 5, 1, 50);
        MAX_RADIUS = BUILDER
            .translation("tfc_ore_outline.configuration.scan.max_radius")
            .comment("Upper bound for Shift + mouse-wheel radius adjustment.")
            .defineInRange("maxRadius", 50, 5, 128);
        COOLDOWN_TICKS = BUILDER
            .translation("tfc_ore_outline.configuration.scan.cooldown_ticks")
            .comment("Cooldown in client ticks. 20 ticks is approximately one second.")
            .defineInRange("cooldownTicks", 60, 0, 1200);
        OUTLINE_DURATION_TICKS = BUILDER
            .translation("tfc_ore_outline.configuration.scan.outline_duration_ticks")
            .comment("How long scan results remain visible.")
            .defineInRange("outlineDurationTicks", 200, 20, 2400);
        BUILDER.pop();

        BUILDER.translation("tfc_ore_outline.configuration.section.filters").push("filters");
        INCLUDE_SMALL_ORES = BUILDER
            .translation("tfc_ore_outline.configuration.filters.include_small_ores")
            .comment("Also scan TFC small ore groundcover blocks.")
            .define("includeSmallOres", false);
        INCLUDE_DEPOSITS = BUILDER
            .translation("tfc_ore_outline.configuration.filters.include_deposits")
            .comment("Also scan TFC surface deposits.")
            .define("includeDeposits", false);
        INCLUDE_THIRD_PARTY_ORES = BUILDER
            .translation("tfc_ore_outline.configuration.filters.include_third_party_ores")
            .comment("Allow blocks in the c:ores tag from namespaces other than tfc.")
            .define("includeThirdPartyOres", false);
        BUILDER.pop();

        BUILDER.translation("tfc_ore_outline.configuration.section.rendering").push("rendering");
        RESOURCE_COLORS = BUILDER
            .translation("tfc_ore_outline.configuration.rendering.resource_colors")
            .comment("Use a different outline color for each resource category.")
            .define("resourceColors", true);
        UNIFORM_COLOR = BUILDER
            .translation("tfc_ore_outline.configuration.rendering.uniform_color")
            .comment("ARGB or RGB color used when resourceColors is false, for example 0xFFFFFFFF or 0xFFFFFF.")
            .define("uniformColor", "0xFFFFFFFF", value -> value instanceof String color && isValidColor(color));
        LINE_WIDTH = BUILDER
            .translation("tfc_ore_outline.configuration.rendering.line_width")
            .comment("Outline line width. Values above 2 may not be supported by every graphics driver.")
            .defineInRange("lineWidth", 2.0, 1.0, 4.0);
        BUILDER.pop();

        BUILDER.translation("tfc_ore_outline.configuration.section.hud").push("hud");
        SHOW_SUMMARY = BUILDER
            .translation("tfc_ore_outline.configuration.hud.show_summary")
            .comment("Show aggregated ore counts above the experience bar.")
            .define("showSummary", true);
        MAX_SUMMARY_ENTRIES = BUILDER
            .translation("tfc_ore_outline.configuration.hud.max_summary_entries")
            .comment("Maximum number of resource categories shown in the summary.")
            .defineInRange("maxSummaryEntries", 5, 1, 20);
        RANGE_HUD_DURATION_TICKS = BUILDER
            .translation("tfc_ore_outline.configuration.hud.range_hud_duration_ticks")
            .comment("How long the radius HUD remains visible after mouse-wheel adjustment.")
            .defineInRange("rangeHudDurationTicks", 40, 10, 400);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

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

    static boolean isValidResourceId(String value)
    {
        if (value == null)
        {
            return false;
        }
        final ResourceLocation id = ResourceLocation.tryParse(value);
        return id != null && !id.getPath().isEmpty();
    }

    static boolean isValidTriggerItem(String value)
    {
        if (value == null)
        {
            return false;
        }
        final ResourceLocation id = ResourceLocation.tryParse(value);
        return id != null && !id.getPath().isEmpty() && BuiltInRegistries.ITEM.containsKey(id);
    }

    static boolean isValidColor(String value)
    {
        return value != null && COLOR_PATTERN.matcher(value).matches();
    }
}
