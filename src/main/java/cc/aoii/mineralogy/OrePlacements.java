// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.config.ConfigHolder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

import java.util.Map;
import java.util.Optional;

/** Change existing biome slots after additions. Missing slots stay absent, including in other dimensions. */
record OrePlacements(Optional<HolderSet<Biome>> biomes, boolean followVanillaConfig, HolderSet<PlacedFeature> remove,
                     Map<ResourceKey<PlacedFeature>, Holder<PlacedFeature>> replacements) implements BiomeModifier {
    static final MapCodec<OrePlacements> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Biome.LIST_CODEC.optionalFieldOf("biomes").forGetter(OrePlacements::biomes),
            Codec.BOOL.optionalFieldOf("follow_vanilla_config", false).forGetter(OrePlacements::followVanillaConfig),
            PlacedFeature.LIST_CODEC.optionalFieldOf("remove", HolderSet.empty()).forGetter(OrePlacements::remove),
            Codec.unboundedMap(ResourceKey.codec(Registries.PLACED_FEATURE),
                            RegistryFixedCodec.create(Registries.PLACED_FEATURE))
                    .optionalFieldOf("replacements", Map.of()).forGetter(OrePlacements::replacements)
    ).apply(instance, OrePlacements::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.AFTER_EVERYTHING || (biomes.isPresent() && !biomes.get().contains(biome))) return;
        if (followVanillaConfig && !ConfigHolder.INSTANCE.worldgen.oreVeins.removeVanillaOreGen) return;
        for (var step : Decoration.values()) {
            var slots = builder.getGenerationSettings().getFeatures(step);
            if (remove.size() > 0) slots.removeIf(remove::contains);
            if (!replacements.isEmpty()) {
                slots.replaceAll(slot -> slot.unwrapKey().map(replacements::get).orElse(slot));
            }
        }
    }

    @Override
    public MapCodec<OrePlacements> codec() {
        return CODEC;
    }
}
