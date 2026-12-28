// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.data.worldgen.WorldGeneratorUtils;
import com.gregtechceu.gtceu.api.data.worldgen.bedrockfluid.BedrockFluidVeinSavedData;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Read through GT's saved field data and the live, reloadable bedrock fluid registry. */
public final class Reservoirs {
    private Reservoirs() {}

    public record Field(Fluid fluid, long yieldPerOperation, int operations) {}

    /** Sampling a field does not consume it. A normal drilling operation commits depletion in GT. */
    public static Optional<Field> sample(ServerLevel level, BlockPos pos) {
        var storage = BedrockFluidVeinSavedData.getOrCreate(level);
        var entry = storage.getFluidVeinWorldEntry(pos.getX() >> 4, pos.getZ() >> 4);
        if (entry == null || entry.getDefinition() == null) return Optional.empty();
        var reservoir = entry.getDefinition().value();
        int remaining = entry.getOperationsRemaining();
        long current = (long) entry.getFluidYield() * remaining / BedrockFluidVeinSavedData.MAXIMUM_VEIN_OPERATIONS;
        return Optional.of(new Field(reservoir.getStoredFluid(), Math.max(current, reservoir.getDepletedYield()), remaining));
    }

    public record Deposit(Identifier id, Fluid fluid, int weight, int minimum, int maximum) {
        public long average() {
            return ((long) minimum + maximum) / 2;
        }

        public long abundance() {
            return (long) weight * maximum;
        }
    }

    /**
     * A dimension record has no biome. Include deposits with base weight only. For example, salt water
     * remains available to physical rigs in an ocean, but a generic Overworld record cannot select it.
     */
    public static List<Deposit> survey(RegistryAccess registries, ResourceKey<Level> dimension) {
        return registries.lookupOrThrow(GTRegistries.Keys.BEDROCK_FLUID).listElements()
                .filter(entry -> entry.value().getWeight() > 0 && entry.value().getMaximumYield() > 0)
                .filter(entry -> entry.value().getDimensionFilter().isEmpty() ||
                        entry.value().getDimensionFilter().stream()
                                .anyMatch(key -> WorldGeneratorUtils.isSameDimension(key, dimension)))
                .map(entry -> {
                    var deposit = entry.value();
                    return new Deposit(entry.key().identifier(), deposit.getStoredFluid(), deposit.getWeight(),
                            deposit.getMinimumYield(), deposit.getMaximumYield());
                })
                .sorted(Comparator.comparing(Deposit::id))
                .toList();
    }

    public static Optional<Deposit> select(ServerLevel target, int circuit) {
        if (circuit < 0) return Optional.empty();
        var choices = survey(target.registryAccess(), target.dimension());
        return choices.isEmpty() ? Optional.empty() : Optional.of(choices.get(Math.min(circuit, choices.size() - 1)));
    }
}
