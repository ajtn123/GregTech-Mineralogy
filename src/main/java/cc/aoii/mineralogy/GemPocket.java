// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.SplittableRandom;

/** One independent roll per planned body, before GT splits placements between chunks. */
record GemPocket(Material block, int oneIn, int minBlocks, int maxBlocks) {
    static final Codec<GemPocket> CODEC = RecordCodecBuilder.<GemPocket>create(instance -> instance.group(
            GTRegistries.MATERIALS.byNameCodec().fieldOf("block").forGetter(GemPocket::block),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("one_in").forGetter(GemPocket::oneIn),
            Codec.intRange(2, 8).fieldOf("min_blocks").forGetter(GemPocket::minBlocks),
            Codec.intRange(2, 8).fieldOf("max_blocks").forGetter(GemPocket::maxBlocks))
            .apply(instance, GemPocket::new)).validate(pocket -> pocket.minBlocks > pocket.maxBlocks
                    ? DataResult.error(() -> "Pocket minimum exceeds maximum")
                    : DataResult.success(pocket));

    @Nullable Site roll(long seed) {
        // Separate stream. Changing the odds leaves the body, its bands and other veins unchanged.
        var random = new SplittableRandom(seed ^ 0x53e7b496fa21580dL);
        if (random.nextInt(oneIn) != 0) return null;
        return new Site(random.nextInt(minBlocks, maxBlocks + 1), random);
    }

    /** Allocated only on a successful roll. Insertion order is the deterministic order of OreBody samples. */
    record Site(int size, SplittableRandom random, LinkedHashSet<BlockPos> candidates) {
        Site(int size, SplittableRandom random) {
            this(size, random, new LinkedHashSet<>());
        }

        List<BlockPos> positions() {
            if (candidates.size() < size) return List.of();
            var starts = new ArrayList<>(candidates);
            Collections.rotate(starts, random.nextInt(starts.size()));
            var directions = Direction.values();
            int turn = random.nextInt(directions.length);
            var cluster = new ArrayList<BlockPos>(size);
            for (var start : starts) {
                cluster.clear();
                cluster.add(start);
                // Grow through occupied faces only. Never bridge air gaps or expand the ore body.
                for (int i = 0; i < cluster.size(); i++) {
                    for (int j = 0; j < directions.length; j++) {
                        var next = cluster.get(i).relative(directions[(turn + j) % directions.length]);
                        if (!candidates.contains(next) || cluster.contains(next)) continue;
                        cluster.add(next);
                        if (cluster.size() == size) return cluster;
                    }
                }
            }
            return List.of();
        }
    }
}
