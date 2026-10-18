package dev.dream.tfcoreoutline;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

final class OreScanner
{
    private static final ResourceLocation TFC_ORES = ResourceLocation.fromNamespaceAndPath("c", "ores");

    record Hit(BlockPos pos, OreResource resource, Block block) {}

    record ScanResult(Map<BlockPos, Hit> hits, Map<OreResource, Integer> counts, int centerChunkX, int centerChunkZ)
    {
        static ScanResult empty()
        {
            return new ScanResult(Collections.emptyMap(), Collections.emptyMap(), 0, 0);
        }

        int count(OreResource resource)
        {
            return counts.getOrDefault(resource, 0);
        }
    }

    private OreScanner() {}

    static ScanResult scan(Level level, BlockPos center, int radius, int sectionBudget)
    {
        final int minChunkX = SectionPos.blockToSectionCoord(center.getX() - radius);
        final int maxChunkX = SectionPos.blockToSectionCoord(center.getX() + radius);
        final int minChunkZ = SectionPos.blockToSectionCoord(center.getZ() - radius);
        final int maxChunkZ = SectionPos.blockToSectionCoord(center.getZ() + radius);
        final int minSectionY = Math.max(level.getMinSection(), SectionPos.blockToSectionCoord(center.getY() - radius));
        final int maxSectionY = Math.min(level.getMaxSection() - 1, SectionPos.blockToSectionCoord(center.getY() + radius));
        final long radiusSquared = (long) radius * radius;
        final Map<BlockPos, Hit> hits = new LinkedHashMap<>();
        final Map<OreResource, Integer> counts = new EnumMap<>(OreResource.class);

        int remainingSections = Math.max(1, sectionBudget);
        scan:
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++)
        {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++)
            {
                if (!level.hasChunkAt(new BlockPos(chunkX << 4, center.getY(), chunkZ << 4)))
                {
                    continue;
                }
                final LevelChunk chunk = level.getChunk(chunkX, chunkZ);
                for (int sectionY = minSectionY; sectionY <= maxSectionY; sectionY++)
                {
                    if (--remainingSections < 0)
                    {
                        break scan;
                    }
                    final int minY = Math.max(SectionPos.sectionToBlockCoord(sectionY), center.getY() - radius);
                    final int maxY = Math.min(SectionPos.sectionToBlockCoord(sectionY) + 15, center.getY() + radius);
                    scanSection(level, center, radius, radiusSquared, chunk, chunkX, chunkZ, sectionY, minY, maxY, hits, counts);
                }
            }
        }
        return new ScanResult(hits, counts, SectionPos.blockToSectionCoord(center.getX()), SectionPos.blockToSectionCoord(center.getZ()));
    }

    private static void scanSection(
        Level level,
        BlockPos center,
        int radius,
        long radiusSquared,
        LevelChunk chunk,
        int chunkX,
        int chunkZ,
        int sectionY,
        int minY,
        int maxY,
        Map<BlockPos, Hit> hits,
        Map<OreResource, Integer> counts
    )
    {
        final var section = chunk.getSection(sectionY - level.getMinSection());
        if (section.hasOnlyAir())
        {
            return;
        }
        final int minX = Math.max(chunkX << 4, center.getX() - radius);
        final int maxX = Math.min((chunkX << 4) + 15, center.getX() + radius);
        final int minZ = Math.max(chunkZ << 4, center.getZ() - radius);
        final int maxZ = Math.min((chunkZ << 4) + 15, center.getZ() + radius);
        for (int y = minY; y <= maxY; y++)
        {
            for (int z = minZ; z <= maxZ; z++)
            {
                for (int x = minX; x <= maxX; x++)
                {
                    final long dx = x - center.getX();
                    final long dy = y - center.getY();
                    final long dz = z - center.getZ();
                    if (dx * dx + dy * dy + dz * dz > radiusSquared)
                    {
                        continue;
                    }
                    final BlockState state = section.getBlockState(
                        x & 15,
                        y & 15,
                        z & 15
                    );
                    if (!isConfiguredOre(state))
                    {
                        continue;
                    }
                    final OreResource resource = OreResource.byBlock(state.getBlock());
                    if (resource == null)
                    {
                        continue;
                    }
                    final BlockPos pos = new BlockPos(x, y, z);
                    hits.put(pos, new Hit(pos, resource, state.getBlock()));
                    counts.merge(resource, 1, Integer::sum);
                }
            }
        }
    }

    private static boolean isConfiguredOre(BlockState state)
    {
        if (state.isAir())
        {
            return false;
        }
        final Block block = state.getBlock();
        final ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        final String path = id.getPath();
        final boolean tfcBlock = "tfc".equals(id.getNamespace());
        if (path.startsWith("ore/small_"))
        {
            return tfcBlock && OreOutlineConfig.INCLUDE_SMALL_ORES.get();
        }
        if (path.startsWith("deposit/"))
        {
            return tfcBlock && OreOutlineConfig.INCLUDE_DEPOSITS.get();
        }
        if (state.is(BlockTags.create(TFC_ORES)))
        {
            if (tfcBlock)
            {
                return true;
            }
            return OreOutlineConfig.INCLUDE_THIRD_PARTY_ORES.get();
        }
        return false;
    }

    static List<Map.Entry<OreResource, Integer>> sortedCounts(ScanResult result, int limit)
    {
        final List<Map.Entry<OreResource, Integer>> entries = new ArrayList<>(result.counts().entrySet());
        entries.sort(Map.Entry.<OreResource, Integer>comparingByValue().reversed()
            .thenComparing(entry -> entry.getKey().id()));
        return entries.subList(0, Math.min(limit, entries.size()));
    }
}
