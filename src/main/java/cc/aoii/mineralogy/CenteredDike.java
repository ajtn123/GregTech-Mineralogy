// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.data.worldgen.GTOreDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.generator.veins.DikeVeinGenerator;
import com.gregtechceu.gtceu.api.data.worldgen.ores.OreBlockPlacer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Keep GT's vertical bands anchored to the reported center. Leylines can also have a narrow outer zone. */
final class CenteredDike extends DikeVeinGenerator {
    private record Fringe(String host, String shape, int minY, int maxY, List<DepositOre> blocks) {
        static final Codec<Fringe> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("host").forGetter(Fringe::host),
                Codec.STRING.fieldOf("shape").forGetter(Fringe::shape),
                Codec.INT.fieldOf("min_y").forGetter(Fringe::minY),
                Codec.INT.fieldOf("max_y").forGetter(Fringe::maxY),
                DepositOre.CODEC.listOf(1, 32).fieldOf("blocks").forGetter(Fringe::blocks))
                .apply(instance, Fringe::new));

        Fringe {
            if (!shape.equals("fold") && !shape.equals("edge")) throw new IllegalArgumentException(shape);
            if (minY > maxY) throw new IllegalArgumentException("Empty dike fringe");
        }
    }

    private static final MapCodec<CenteredDike> CENTERED = RecordCodecBuilder.mapCodec(instance -> instance.group(
            DikeVeinGenerator.CODEC.forGetter(d -> d),
            Codec.STRING.listOf(1, 32).fieldOf("hosts").forGetter(d -> d.hosts),
            Fringe.CODEC.optionalFieldOf("fringe").forGetter(d -> d.fringe)).apply(instance, CenteredDike::new));

    static final VeinGeneratorType<CenteredDike> TYPE = new VeinGeneratorType<>(CENTERED, CenteredDike::new);

    private final List<String> hosts;
    private final Optional<Fringe> fringe;

    private CenteredDike() {
        super(new ArrayList<>(), -64, 320);
        hosts = List.of();
        fringe = Optional.empty();
    }

    private CenteredDike(DikeVeinGenerator source, List<String> hosts, Optional<Fringe> fringe) {
        super(new ArrayList<>(source.blocks), source.minYLevel, source.maxYLevel);
        this.hosts = hosts;
        this.fringe = fringe;
    }

    List<String> hosts(Material material) {
        if (fringe.isPresent() && fringe.get().blocks.stream().anyMatch(ore -> ore.block().right().orElse(null) == material)) {
            return List.of(fringe.get().host);
        }
        return hosts;
    }

    @Override
    protected @Nullable TagPrefix oreHost(BlockState state) {
        var host = OreHosts.extraHost(state);
        return host != null && hosts.contains(host.name) ? host : null;
    }

    @Override
    protected BlockPos horizontalCenter(WorldGenLevel level, BlockPos origin) {
        return origin;
    }

    @Override
    public List<VeinEntry> getAllEntries() {
        var entries = super.getAllEntries();
        fringe.ifPresent(f -> f.blocks.stream().flatMap(DepositOre::entries).forEach(entries::add));
        return DepositOre.combined(entries.stream());
    }

    @Override
    public Map<BlockPos, OreBlockPlacer> generate(WorldGenLevel level, RandomSource random, GTOreDefinition entry,
                                                 BlockPos origin) {
        var placements = super.generate(level, random, entry, origin);
        if (fringe.isEmpty() || placements.isEmpty()) return placements;
        var rim = fringe.get();
        int total = rim.blocks.stream().mapToInt(DepositOre::weight).sum();
        long seed = random.nextLong() ^ origin.asLong();
        var target = List.of(rim.host);
        if (rim.shape.equals("fold")) {
            var center = origin.atY(Math.floorDiv(rim.minY + rim.maxY, 2));
            new OreBody(40, 0.34, seed).generate(OreBody.Shape.FOLD, total, (x, y, z, ticket) -> {
                var pos = center.offset(x, y, z);
                if (pos.getY() < rim.minY || pos.getY() > rim.maxY) return;
                add(placements, entry, rim, target, pos, ticket, seed);
            });
        } else {
            // Only grow on the outside of the upper column. Never displace one of the four parent bands.
            var edge = new ArrayList<BlockPos>();
            for (var pos : placements.keySet()) {
                if (pos.getY() < rim.minY || pos.getY() > rim.maxY || random.nextInt(12) != 0) continue;
                int x = pos.getX() - origin.getX(), z = pos.getZ() - origin.getZ();
                var outside = Math.abs(x) > Math.abs(z) ? pos.offset(Integer.signum(x), 0, 0) :
                        pos.offset(0, 0, Integer.signum(z));
                if (!placements.containsKey(outside)) edge.add(outside);
            }
            for (var pos : edge) add(placements, entry, rim, target, pos, random.nextInt(total), seed);
        }
        return placements;
    }

    private static void add(Map<BlockPos, OreBlockPlacer> placements, GTOreDefinition entry, Fringe rim,
                            List<String> target, BlockPos pos, int ticket, long seed) {
        for (var ore : rim.blocks) {
            ticket -= ore.weight();
            if (ticket >= 0) continue;
            placements.putIfAbsent(pos, (access, section) ->
                    ore.place(access, section, pos, entry, target, seed ^ pos.asLong()));
            return;
        }
    }

    @Override
    public int getSearchSize(IntProvider size) {
        int diameter = super.getSearchSize(size);
        if (fringe.isEmpty()) return diameter;
        return fringe.get().shape.equals("fold") ? Math.max(40, diameter) : diameter + 2;
    }

    @Override
    public CenteredDike copy() {
        return new CenteredDike(this, hosts, fringe);
    }

    @Override public VeinGeneratorType<?> type() { return TYPE; }
}
