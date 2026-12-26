// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.worldgen.GTOreDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.generator.VeinGenerator;
import com.gregtechceu.gtceu.api.data.worldgen.ores.OreVeinUtil;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTMaterialBlocks;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration.TargetBlockState;
import net.neoforged.fml.ModList;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Stream;

/** A weighted GT material or an ordered set of native replacement rules. */
record DepositOre(Either<List<TargetBlockState>, Material> block, int weight, int minY, int maxY) {
    static final Codec<DepositOre> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            target().forGetter(DepositOre::block),
            Codec.intRange(1, 10000).fieldOf("weight").forGetter(DepositOre::weight),
            Codec.INT.optionalFieldOf("min_y", Integer.MIN_VALUE).forGetter(DepositOre::minY),
            Codec.INT.optionalFieldOf("max_y", Integer.MAX_VALUE).forGetter(DepositOre::maxY))
            .apply(instance, DepositOre::new));

    // A Core trace can split an existing band without changing the standalone deposit's weight or positions.
    private static MapCodec<Either<List<TargetBlockState>, Material>> target() {
        var target = Codec.either(TargetBlockState.CODEC.listOf(1, 64), GTRegistries.MATERIALS.byNameCodec());
        var block = target.fieldOf("block");
        if (ModList.get().isLoaded("gtoceum_core")) return block;
        return Codec.mapEither(target.fieldOf("without_core"), block).xmap(Either::unwrap, value -> Either.right(value));
    }

    Stream<VeinGenerator.VeinEntry> entries() {
        return VeinGenerator.mapTarget(block, weight).distinct();
    }

    /** Collapse repeated outputs from alternative profiles or overlapping dike bands for display. */
    static List<VeinGenerator.VeinEntry> combined(Stream<VeinGenerator.VeinEntry> entries) {
        var weights = new LinkedHashMap<Either<BlockState, Material>, Integer>();
        entries.forEach(entry -> weights.merge(entry.vein(), entry.chance(), Integer::sum));
        return weights.entrySet().stream()
                .map(entry -> new VeinGenerator.VeinEntry(entry.getKey(), entry.getValue())).toList();
    }

    void place(BulkSectionAccess access, LevelChunkSection section, BlockPos pos, GTOreDefinition entry,
               List<String> hosts, long seed) {
        int x = pos.getX() & 15, y = pos.getY() & 15, z = pos.getZ() & 15;
        var current = section.getBlockState(x, y, z);
        var material = block.right().orElse(null);
        if (material != null) {
            // GT's placer has already tested the layer. The per-deposit host further narrows mixed layers.
            var prefix = OreHosts.extraHost(current);
            if (prefix == null || !hosts.contains(prefix.name)) return;
            var ore = GTMaterialBlocks.MATERIAL_BLOCKS.get(prefix, material);
            if (ore == null) return;
            if (entry.discardChanceOnAirExposure() > 0 && !OreVeinUtil.canPlaceOre(current, access::getBlockState,
                    new XoroshiroRandomSource(seed), entry, pos.mutable())) return;
            section.setBlockState(x, y, z, ore.get().defaultBlockState(), false);
            return;
        }
        var random = new XoroshiroRandomSource(seed);
        for (var target : block.left().orElseThrow()) {
            if (!target.state.isAir() && OreVeinUtil.canPlaceOre(current, access::getBlockState,
                    random, entry, target, pos.mutable())) {
                section.setBlockState(x, y, z, target.state, false);
                return;
            }
        }
    }
}
