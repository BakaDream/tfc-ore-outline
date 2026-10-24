package dev.dream.tfcoreoutline;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class OreOutlineConfigTest
{
    @Test
    void validatesResourceIds()
    {
        assertTrue(OreOutlineConfig.isValidResourceId("tfc:metal/ingot/copper"));
        assertTrue(OreOutlineConfig.isValidResourceId("minecraft:stick"));
        assertFalse(OreOutlineConfig.isValidResourceId("not a resource id"));
        assertFalse(OreOutlineConfig.isValidResourceId("tfc:"));
    }

    @Test
    void validatesArgbAndRgbColors()
    {
        assertTrue(OreOutlineConfig.isValidColor("0xFFFFFFFF"));
        assertTrue(OreOutlineConfig.isValidColor("0xffaa00"));
        assertFalse(OreOutlineConfig.isValidColor("FFFFFFFF"));
        assertFalse(OreOutlineConfig.isValidColor("#FFFFFFFF"));
        assertFalse(OreOutlineConfig.isValidColor("0xGGGGGG"));
        assertFalse(OreOutlineConfig.isValidColor("0xFFF"));
    }
}
