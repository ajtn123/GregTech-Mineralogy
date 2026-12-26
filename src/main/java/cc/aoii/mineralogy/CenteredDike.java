// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.data.worldgen.generator.veins.DikeVeinGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;

import java.util.ArrayList;

/** The recorded vein center anchors both the column and its surface indicator, even after a cache miss. */
final class CenteredDike extends DikeVeinGenerator {
    static final VeinGeneratorType<CenteredDike> TYPE = new VeinGeneratorType<>(
            DikeVeinGenerator.CODEC.xmap(CenteredDike::new, dike -> dike), CenteredDike::new);

    private CenteredDike() {}

    private CenteredDike(DikeVeinGenerator source) {
        super(new ArrayList<>(source.blocks), source.minYLevel, source.maxYLevel);
    }

    @Override
    protected BlockPos horizontalCenter(WorldGenLevel level, BlockPos origin) {
        return origin;
    }

    @Override
    public CenteredDike copy() {
        return new CenteredDike(this);
    }

    @Override
    public VeinGeneratorType<?> type() {
        return TYPE;
    }
}
