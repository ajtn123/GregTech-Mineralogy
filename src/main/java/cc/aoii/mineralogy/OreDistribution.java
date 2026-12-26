// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

import java.util.stream.Stream;

/**
 * Borrow count, height and host filters from a named placement. The biome check must see the
 * replacement as its top feature because the original no longer occupies a biome slot.
 */
final class OreDistribution extends PlacementModifier {
    static final PlacementModifierType<OreDistribution> TYPE = () -> OreDistribution.CODEC;
    private static final MapCodec<OreDistribution> CODEC = RegistryFixedCodec.create(Registries.PLACED_FEATURE)
            .fieldOf("source").xmap(OreDistribution::new, distribution -> distribution.source);

    private final Holder<PlacedFeature> source;

    private OreDistribution(Holder<PlacedFeature> source) {
        this.source = source;
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos origin) {
        Stream<BlockPos> positions = Stream.of(origin);
        for (var filter : source.value().placement()) {
            if (filter instanceof OreDistribution) {
                throw new IllegalStateException("Recursive ore distribution at " + source.getKey().identifier());
            }
            positions = positions.flatMap(pos -> filter.getPositions(context, random, pos));
        }
        return positions;
    }

    @Override
    public PlacementModifierType<?> type() {
        return TYPE;
    }
}
