package dev.dream.tfcoreoutline;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

final class OreResourceMappingTest
{
    @Test
    void mapsTfcOreBlockPathsToResourceCategories() throws Exception
    {
        final Method fromRoot = OreResource.class.getDeclaredMethod("fromRoot", Map.class, String.class);
        fromRoot.setAccessible(true);
        final java.lang.reflect.Field rootsField = OreResource.class.getDeclaredField("ROOTS");
        rootsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        final Map<String, OreResource> roots = (Map<String, OreResource>) rootsField.get(null);

        assertEquals(OreResource.COPPER, fromRoot.invoke(null, roots, "ore/normal_native_copper/granite"));
        assertEquals(OreResource.COPPER, fromRoot.invoke(null, roots, "ore/rich_malachite/limestone"));
        assertEquals(OreResource.CAST_IRON, fromRoot.invoke(null, roots, "ore/poor_magnetite/basalt"));
        assertEquals(OreResource.CAST_IRON, fromRoot.invoke(null, roots, "ore/hematite/granite"));
        assertEquals(OreResource.DIAMOND, fromRoot.invoke(null, roots, "ore/diamond/granite"));
        assertEquals(OreResource.COAL, fromRoot.invoke(null, roots, "bituminous_coal"));
        assertEquals(OreResource.COAL, fromRoot.invoke(null, roots, "ore/small_lignite"));
        assertEquals(OreResource.GOLD, fromRoot.invoke(null, roots, "deposit/native_gold/granite"));
        assertNull(fromRoot.invoke(null, roots, "ore/unknown/granite"));
    }
}
