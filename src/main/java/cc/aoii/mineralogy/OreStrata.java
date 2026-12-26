// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.block.OreBlock;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Arrays;
import java.util.function.Supplier;
import java.util.stream.IntStream;

/** Server-only geological baseline. One integer per productive Y level, with no material or pocket locations. */
public final class OreStrata {
    private static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Mineralogy.ID);
    private static final Supplier<AttachmentType<int[]>> LAYERS = TYPES.register("ore_strata",
            () -> AttachmentType.builder(() -> new int[0])
                    .serialize(Codec.INT_STREAM.xmap(IntStream::toArray, Arrays::stream).fieldOf("layers")).build());

    static void register(IEventBus bus) {
        TYPES.register(bus);
    }

    private int[] counts;

    void placed(ChunkAccess chunk, BlockPos pos, BlockState state) {
        if (!state.is(Tags.Blocks.ORES)) return;
        if (state.getBlock() instanceof OreBlock ore && MineralCatalog.isCollectible(ore.material)) return;
        if (counts == null) counts = new int[chunk.getHeight()];
        counts[pos.getY() - chunk.getMinY()]++;
    }

    void save(ChunkAccess chunk) {
        if (counts == null) return;
        int[] packed = IntStream.range(0, counts.length).filter(i -> counts[i] > 0)
                .map(i -> ((i + chunk.getMinY()) << 9) | Math.min(counts[i], 256)).toArray();
        chunk.setData(LAYERS, packed);
    }

    @FunctionalInterface
    public interface LayerConsumer {
        void accept(int y, int count);
    }

    /** This is what actually formed, not a guarantee that any given block is still present. */
    public static void original(ChunkAccess chunk, LayerConsumer consumer) {
        int[] packed = chunk.getExistingDataOrNull(LAYERS);
        if (packed == null) return;
        for (int word : packed) consumer.accept(word >> 9, word & 511);
    }
}
