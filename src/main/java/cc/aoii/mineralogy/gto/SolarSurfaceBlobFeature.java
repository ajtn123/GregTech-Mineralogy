// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech Odyssey's GTOCore-Main at 4c4e354d2287be04f1f9ebe92234f104ac60ba3c.
// Source: src/main/java/com/gtocore/common/worldgen/feature/SolarSurfaceBlobFeature.java
// Copyright GregTech Odyssey (https://github.com/GregTech-Odyssey)
// Changes: Bind the dimension, resolve the GT8 ore lazily and restrict placement to Far Orbits lava.
package cc.aoii.mineralogy.gto;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.function.Supplier;

public final class SolarSurfaceBlobFeature extends Feature<NoneFeatureConfiguration> {
    private final ResourceKey<Level> dimension;
    private final Supplier<? extends Holder<Material>> tartarite;

    public SolarSurfaceBlobFeature(ResourceKey<Level> dimension, Supplier<? extends Holder<Material>> tartarite) {
        super(NoneFeatureConfiguration.CODEC);
        this.dimension = dimension;
        this.tartarite = tartarite;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        if (!dimension.equals(level.getLevel().dimension())) return false;
        BlockPos origin = context.origin();
        // WORLD_SURFACE_WG includes the fluid surface, unlike OCEAN_FLOOR_WG.
        if (!level.getBlockState(origin.below()).is(Blocks.LAVA)) return false;

        BlockState ore = ChemicalHelper.getBlockOrThrow(TagPrefix.ore, tartarite.get()).defaultBlockState();
        boolean placed = false;
        RandomSource random = context.random();
        BlockPos.MutableBlockPos center = origin.mutable();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        // Match the three overlapping lobes of vanilla mossy cobblestone boulders.
        for (int lobe = 0; lobe < 3; lobe++) {
            int radiusX = random.nextInt(2);
            int radiusY = random.nextInt(2);
            int radiusZ = random.nextInt(2);
            float radius = (radiusX + radiusY + radiusZ) * 0.333F + 0.5F;
            for (int x = -radiusX; x <= radiusX; x++) {
                for (int y = -radiusY; y <= radiusY; y++) {
                    for (int z = -radiusZ; z <= radiusZ; z++) {
                        if (x * x + y * y + z * z > radius * radius) continue;
                        pos.setWithOffset(center, x, y - 7, z);
                        if (level.isOutsideBuildHeight(pos) || !level.getBlockState(pos).is(Blocks.LAVA)) continue;
                        setBlock(level, pos, ore);
                        placed = true;
                    }
                }
            }
            center.move(-1 + random.nextInt(2), -random.nextInt(2), -1 + random.nextInt(2));
        }
        return placed;
    }
}
