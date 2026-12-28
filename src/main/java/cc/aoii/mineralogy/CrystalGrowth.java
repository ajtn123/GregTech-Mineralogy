// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.utils.GTUtil;
import com.gregtechceu.gtceu.utils.WeightedEntry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

/** One optional growing crystal per deposit. Resolve native blocks lazily so their mods stay optional. */
public record CrystalGrowth(int oneIn, List<Variant> variants) {
    public record Variant(Identifier block, int weight) implements WeightedEntry {
        private static final Codec<Variant> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Identifier.CODEC.fieldOf("block").forGetter(Variant::block),
                Codec.intRange(1, 10000).fieldOf("weight").forGetter(Variant::weight))
                .apply(instance, Variant::new));
    }

    public static final Codec<CrystalGrowth> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("one_in").forGetter(CrystalGrowth::oneIn),
            Variant.CODEC.listOf(1, 32).fieldOf("variants").forGetter(CrystalGrowth::variants))
            .apply(instance, CrystalGrowth::new));

    public @Nullable BlockState roll(RandomSource random) {
        if (random.nextInt(oneIn) != 0) return null;
        var id = Objects.requireNonNull(GTUtil.getRandomItem(random, variants)).block();
        return BuiltInRegistries.BLOCK.getOptional(id).map(Block::defaultBlockState)
                .filter(state -> !state.isAir() && !state.hasBlockEntity() && state.getFluidState().isEmpty())
                .orElse(null);
    }
}
