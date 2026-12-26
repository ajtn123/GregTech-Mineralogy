// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.data.worldgen.GTOreDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.IWorldGenLayer;
import com.gregtechceu.gtceu.api.data.worldgen.SimpleWorldGenLayer;
import com.gregtechceu.gtceu.api.data.worldgen.WorldGeneratorUtils.WeightedVein;
import com.gregtechceu.gtceu.api.data.worldgen.WorldGeneratorUtils;
import com.gregtechceu.gtceu.api.data.worldgen.ores.OreGenerationProvider.Selection;
import com.gregtechceu.gtceu.api.data.worldgen.ores.OreVeinUtil;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.utils.GTUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.stream.Stream;

/** Each layer gets one weighted draw unless the pack explicitly groups several layers into a single pool. */
public final class VeinPools {
    private static final Map<String, String> assignments = new HashMap<>();
    private static boolean frozen;

    private VeinPools() {}

    /** Register through the caller's namespace so existing vein IDs and serialized layers stay valid. */
    public static void registerLayer(GTRegistrate owner, String name, ResourceKey<Level> dimension,
                                     IWorldGenLayer.RuleTestSupplier target) {
        var id = owner.makeResourceLocation(name);
        owner.simple(name, GTRegistries.Keys.WORLD_GEN_LAYER,
                () -> new SimpleWorldGenLayer(id, target, Set.of(dimension)));
    }

    /** Layers sharing a pool still have independent rock targets. Call before block registration. */
    public static void assign(Identifier layer, Identifier pool) {
        if (frozen) throw new IllegalStateException("Vein pools are already registered");
        var previous = assignments.putIfAbsent(layer.toString(), pool.toString());
        if (previous != null) throw new IllegalArgumentException("Layer " + layer + " already belongs to " + previous);
    }

    static void freeze() {
        frozen = true;
    }

    private static String pool(IWorldGenLayer layer) {
        String id = layer.getSerializedName();
        return assignments.getOrDefault(id, id);
    }

    public static boolean restricted(GTOreDefinition vein) {
        if (vein.veinGenerator() instanceof DepositGenerator deposit) {
            return deposit.region().map(Region::only).orElse(false);
        }
        // A named biome list (Golden Fields) is a gate. Broad dimension tags are not.
        return vein.biomes() != null && vein.biomes().unwrap().right().filter(list -> !list.isEmpty()).isPresent();
    }

    /** Apply all matching transfers together. An unavailable donor leaves its dependent bonus inactive. */
    public static List<WeightedVein> regionalWeights(List<WeightedVein> candidates, IntFunction<Identifier> biome) {
        var indices = new HashMap<Identifier, Integer>();
        int[] weights = new int[candidates.size()];
        for (int i = 0; i < candidates.size(); i++) {
            var candidate = candidates.get(i);
            indices.put(candidate.vein().getKey().identifier(), i);
            weights[i] = candidate.weight();
        }
        for (int i = 0; i < candidates.size(); i++) {
            var generator = candidates.get(i).vein().value().veinGenerator();
            if (!(generator instanceof DepositGenerator deposit) || deposit.region().isEmpty()) continue;
            var region = deposit.region().get();
            if (region.only()) weights[i] = 0;
            var source = indices.get(region.from());
            if (source == null || !region.biomes().contains(biome.apply(region.y()))) continue;
            // An external pack may reduce a donor's weight. Keep at least one ticket on its base route.
            int amount = Math.clamp(region.amount(), 0, Math.max(0, weights[source] - 1));
            weights[source] -= amount;
            weights[i] += amount;
        }
        var result = new ArrayList<WeightedVein>(weights.length);
        for (int i = 0; i < weights.length; i++) {
            var candidate = candidates.get(i);
            if (weights[i] > 0) result.add(weights[i] == candidate.weight() ? candidate :
                    new WeightedVein(candidate.vein(), weights[i]));
        }
        return result;
    }

    private static Stream<String> pools(List<IWorldGenLayer> layers) {
        return layers.stream().sorted(Comparator.comparing(NativeLayer.class::isInstance))
                .map(VeinPools::pool).distinct();
    }

    private static List<WeightedVein> poolMembers(String name, List<WeightedVein> candidates) {
        return candidates.stream().filter(entry -> pool(entry.vein().value().layer()).equals(name)).toList();
    }

    static Stream<Holder<GTOreDefinition>> select(List<IWorldGenLayer> layers, List<WeightedVein> candidates,
                                                  RandomSource random) {
        return pools(layers).map(name -> GTUtil.getRandomItem(random, poolMembers(name, candidates)))
                .filter(Objects::nonNull).map(WeightedVein::vein);
    }

    /** Sample the same climate at the deposit centre for grid veins, districts and satellite leads. */
    static List<WeightedVein> options(WorldGenLevel level, BlockPos origin, Predicate<WeightedVein> eligible) {
        var dimension = level.getLevel().dimension();
        int baseY = dimension == Level.NETHER || dimension == Level.END ? 48 :
                dimension.identifier().getPath().equals("moon") ? 96 : 80;
        var samples = new HashMap<Integer, Holder<Biome>>();
        IntFunction<Holder<Biome>> sample = y -> samples.computeIfAbsent(y, height -> level.getUncachedNoiseBiome(
                QuartPos.fromBlock(origin.getX()), QuartPos.fromBlock(height), QuartPos.fromBlock(origin.getZ())));
        var candidates = WorldGeneratorUtils.getCachedBiomeVeins(level.getLevel(), () -> sample.apply(baseY));
        var options = candidates.stream().filter(eligible).toList();
        if (options.stream().anyMatch(v -> v.vein().value().veinGenerator() instanceof DepositGenerator deposit &&
                deposit.region().isPresent())) {
            return regionalWeights(options, y -> sample.apply(y).getKey().identifier());
        }
        return options;
    }

    static Stream<Selection> placements(WorldGenLevel level, ChunkPos chunk, BlockPos center,
                                       List<IWorldGenLayer> layers, RandomSource gridRandom) {
        long seed = gridRandom.nextLong();
        return pools(layers).map(name -> {
            // One independent offset per pool. Selection and placement use exactly the same X/Z.
            var random = new XoroshiroRandomSource(seed ^ name.hashCode());
            var origin = OreVeinUtil.getVeinCenter(chunk, random).orElse(center);
            var options = options(level, origin, entry -> pool(entry.vein().value().layer()).equals(name));
            var selected = GTUtil.getRandomItem(random, options);
            return selected == null ? null : new Selection(selected.vein(), origin, random);
        }).filter(Objects::nonNull);
    }
}
