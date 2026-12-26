// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.data.worldgen.GTOreDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.IWorldGenLayer;
import com.gregtechceu.gtceu.api.data.worldgen.SimpleWorldGenLayer;
import com.gregtechceu.gtceu.api.data.worldgen.WorldGeneratorUtils.WeightedVein;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.utils.GTUtil;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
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

    static Stream<Holder<GTOreDefinition>> select(List<IWorldGenLayer> layers, List<WeightedVein> candidates,
                                                  RandomSource random) {
        // GregTech has already applied the dimension and biome filters. Preserve registry order within each pool.
        var byPool = new HashMap<String, List<WeightedVein>>();
        for (var candidate : candidates) {
            var layer = candidate.vein().value().layer();
            if (!layers.contains(layer)) continue;
            var key = pool(layer);
            byPool.computeIfAbsent(key, ignored -> new ArrayList<>()).add(candidate);
        }
        // Draw the new pools last, regardless of mod registration order. Keep the random calls lazy
        // because GT draws a center seed between selections.
        return layers.stream().sorted(Comparator.comparing(NativeLayer.class::isInstance))
                .map(VeinPools::pool).distinct()
                .map(key -> GTUtil.getRandomItem(random, byPool.getOrDefault(key, List.of())))
                .filter(Objects::nonNull)
                .map(WeightedVein::vein);
    }
}
