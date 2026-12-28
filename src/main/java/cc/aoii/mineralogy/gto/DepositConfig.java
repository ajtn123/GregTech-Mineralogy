// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy.gto;

import cc.aoii.mineralogy.CrystalGrowth;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTMaterialBlocks;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.gregtechceu.gtceu.utils.WeightedEntry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** GT ore bands and edge minerals. The same configured feature data selects blocks at build time. */
public record DepositConfig(List<Material> core, IntProvider size, List<Inclusion> fringe,
                            Optional<CrystalGrowth> growth)
        implements FeatureConfiguration {
    public record Inclusion(Material block, int weight) implements WeightedEntry {
        static final Codec<Inclusion> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                GTRegistries.MATERIALS.byNameCodec().fieldOf("block").forGetter(Inclusion::block),
                Codec.intRange(1, 10000).fieldOf("weight").forGetter(Inclusion::weight))
                .apply(instance, Inclusion::new));
    }

    static Codec<DepositConfig> codec(int bands) {
        // Sky Stone and the meteorite palette come from the pack. Only Certus and Tartarite need ore bands.
        return RecordCodecBuilder.create(instance -> instance.group(
                (bands == 0 ? MapCodec.<List<Material>>unit(List.of()) :
                        GTRegistries.MATERIALS.byNameCodec().listOf(bands, bands).fieldOf("core"))
                        .forGetter(DepositConfig::core),
                IntProviders.codec(1, 64).fieldOf("size").forGetter(DepositConfig::size),
                Inclusion.CODEC.listOf(1, 32).fieldOf("fringe").forGetter(DepositConfig::fringe),
                CrystalGrowth.CODEC.optionalFieldOf("growth").forGetter(DepositConfig::growth))
                .apply(instance, DepositConfig::new));
    }

    BlockState band(int index) {
        return stone(core.get(index));
    }

    BlockState sample(RandomSource random) {
        return stone(Objects.requireNonNull(GTUtil.getRandomItem(random, fringe)).block());
    }

    private static BlockState stone(Material material) {
        var block = GTMaterialBlocks.MATERIAL_BLOCKS.get(TagPrefix.ore.value(), material);
        return Objects.requireNonNull(block, () -> "Missing stone ore for " + material).get().defaultBlockState();
    }
}
