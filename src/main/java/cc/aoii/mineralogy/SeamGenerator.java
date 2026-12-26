// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.data.worldgen.GTOreDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.generator.VeinGenerator;
import com.gregtechceu.gtceu.api.data.worldgen.generator.veins.LayeredVeinGenerator;
import com.gregtechceu.gtceu.api.data.worldgen.ores.OreBlockPlacer;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.gregtechceu.gtceu.utils.WeightedEntry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Select a whole native seam, including its height distribution, once per deposit. */
final class SeamGenerator extends VeinGenerator {
    private record Profile(int weight, HeightRangePlacement height, int size, float density,
                           LayeredVeinGenerator layers) implements WeightedEntry {
        static final Codec<Profile> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.intRange(1, 10000).fieldOf("weight").forGetter(Profile::weight),
                HeightRangePlacement.CODEC.fieldOf("height_range").forGetter(Profile::height),
                Codec.intRange(1, 64).fieldOf("size").forGetter(Profile::size),
                Codec.floatRange(0, 1).fieldOf("density").forGetter(Profile::density),
                LayeredVeinGenerator.CODEC.forGetter(Profile::layers)).apply(instance, Profile::new));
    }

    static final VeinGeneratorType<SeamGenerator> TYPE = new VeinGeneratorType<>(
            Profile.CODEC.listOf(1, 32).fieldOf("profiles").xmap(SeamGenerator::new, seam -> seam.profiles),
            () -> new SeamGenerator(List.of()));

    private final List<Profile> profiles;

    private SeamGenerator(List<Profile> profiles) {
        this.profiles = List.copyOf(profiles);
    }

    // Metadata and the chunk cache can be rebuilt separately. Never keep a mutable "last selection".
    private Profile profile(long seed, BlockPos center) {
        var random = new XoroshiroRandomSource(seed ^ BlockPos.asLong(center.getX(), 0, center.getZ()));
        return Objects.requireNonNull(GTUtil.getRandomItem(random, profiles));
    }

    @Override
    public HeightRangePlacement heightRange(GTOreDefinition entry, long seed, BlockPos center) {
        return profile(seed, center).height();
    }

    @Override
    public List<VeinEntry> getAllEntries() {
        return DepositOre.combined(profiles.stream().flatMap(profile -> profile.layers().getAllEntries().stream()
                .map(layer -> new VeinEntry(layer.vein(), layer.chance() * profile.weight()))));
    }

    @Override
    public Map<BlockPos, OreBlockPlacer> generate(WorldGenLevel level, RandomSource random,
                                                 GTOreDefinition entry, BlockPos origin) {
        var profile = profile(level.getSeed(), origin);
        var definition = new GTOreDefinition(entry).clusterSize(profile.size()).density(profile.density());
        return profile.layers().generate(level, random, definition, origin);
    }

    @Override
    public int getSearchSize(IntProvider size) {
        return profiles.stream().mapToInt(Profile::size).max().orElse(size.maxInclusive());
    }

    @Override public VeinGenerator build() { return this; }
    @Override public VeinGenerator copy() { return new SeamGenerator(profiles); }
    @Override public VeinGeneratorType<?> type() { return TYPE; }
}
