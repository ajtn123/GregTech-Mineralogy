// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.config.ConfigHolder;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

import java.util.Optional;

/** Remove named ore slots after all additions. Veins are placed independently by GregTech. */
public record OrePlacements(Optional<HolderSet<Biome>> biomes, HolderSet<PlacedFeature> remove) implements BiomeModifier {
    static final MapCodec<OrePlacements> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Biome.LIST_CODEC.optionalFieldOf("biomes").forGetter(OrePlacements::biomes),
            PlacedFeature.LIST_CODEC.fieldOf("remove").forGetter(OrePlacements::remove)
    ).apply(instance, OrePlacements::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.AFTER_EVERYTHING || (biomes.isPresent() && !biomes.get().contains(biome))) return;
        for (var step : Decoration.values()) {
            builder.getGenerationSettings().getFeatures(step).removeIf(remove::contains);
        }
    }

    @Override
    public MapCodec<OrePlacements> codec() {
        return CODEC;
    }

    /** Gate both the removal and the debris definitions on the same GregTech startup setting. */
    enum ReplaceVanilla implements ICondition {
        INSTANCE;

        static final MapCodec<ReplaceVanilla> CODEC = MapCodec.unit(INSTANCE);

        @Override
        public boolean test(IContext context) {
            return ConfigHolder.INSTANCE.worldgen.oreVeins.removeVanillaOreGen;
        }

        @Override
        public MapCodec<ReplaceVanilla> codec() {
            return CODEC;
        }
    }
}
