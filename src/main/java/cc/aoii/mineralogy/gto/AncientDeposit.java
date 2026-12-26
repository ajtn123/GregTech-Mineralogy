// SPDX-License-Identifier: LGPL-3.0-only
// Copyright (c) 2026 aoi
// Adapted from GTOCEuM's AncientWorld.java. The pack supplies the dimension and Sky Stone blocks.
package cc.aoii.mineralogy.gto;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.function.Supplier;

/** Ancient World deposits. The placed features specify frequency and height. */
public final class AncientDeposit extends Feature<NoneFeatureConfiguration> {
    private final ResourceKey<Level> dimension;
    private final boolean certus;
    private final Supplier<? extends Block> skyStone;

    private AncientDeposit(ResourceKey<Level> dimension, boolean certus, Supplier<? extends Block> skyStone) {
        super(NoneFeatureConfiguration.CODEC);
        this.dimension = dimension;
        this.certus = certus;
        this.skyStone = skyStone;
    }

    public static AncientDeposit certus(ResourceKey<Level> dimension, Supplier<? extends Block> suspiciousSkyStone) {
        return new AncientDeposit(dimension, true, suspiciousSkyStone);
    }

    public static AncientDeposit skyStone(ResourceKey<Level> dimension, Supplier<? extends Block> skyStone) {
        return new AncientDeposit(dimension, false, skyStone);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        if (!level.getLevel().dimension().equals(dimension)) return false;
        var origin = context.origin();
        var random = context.random();
        int radius = certus ? 4 : 5;
        float density = certus ? 0.25f : 0.8f;
        Block sky = skyStone.get();
        var lower = certus ? ChemicalHelper.getBlockOrThrow(TagPrefix.ore, GTMaterials.Quartzite) : sky;
        var middle = certus ? ChemicalHelper.getBlockOrThrow(TagPrefix.ore, GTMaterials.CertusQuartz) : sky;
        var upper = certus ? ChemicalHelper.getBlockOrThrow(TagPrefix.ore, GTMaterials.Barite) : sky;
        boolean placed = false;
        for (var pos : BlockPos.betweenClosed(origin.offset(-radius, -2, -radius), origin.offset(radius, 2, radius))) {
            int dy = pos.getY() - origin.getY();
            if (pos.distSqr(origin) + 3 * dy * dy > radius * radius) continue;
            if (random.nextFloat() >= density) continue;
            var state = level.getBlockState(pos);
            if (!state.is(BlockTags.STONE_ORE_REPLACEABLES) && !state.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES)) continue;
            Block block = dy < 0 ? lower : dy == 0 ? middle : upper;
            if (certus && random.nextInt(12) == 0) block = sky;
            // The worldgen writer gives brushable blocks a block entity and loot on chunk promotion.
            placed |= level.setBlock(pos.immutable(), block.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        return placed;
    }
}
