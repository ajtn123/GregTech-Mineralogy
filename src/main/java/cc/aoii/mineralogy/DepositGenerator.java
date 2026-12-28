// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.data.worldgen.GTOreDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.generator.VeinGenerator;
import com.gregtechceu.gtceu.api.data.worldgen.ores.OreBlockPlacer;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

final class DepositGenerator extends VeinGenerator {
    private static final Codec<OreBody.Shape> SHAPE = Codec.stringResolver(
            shape -> shape.name().toLowerCase(Locale.ROOT), name -> {
                for (var shape : OreBody.Shape.values()) if (shape.name().equalsIgnoreCase(name)) return shape;
                return null;
            });

    private static final MapCodec<DepositGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SHAPE.fieldOf("shape").forGetter(g -> g.shape),
            Codec.STRING.listOf(1, 32).fieldOf("hosts").forGetter(g -> g.hosts),
            DepositOre.CODEC.listOf(1, 64).fieldOf("main").forGetter(g -> g.main),
            DepositOre.CODEC.listOf(0, 64).optionalFieldOf("band", List.of()).forGetter(g -> g.band),
            DepositOre.CODEC.listOf(0, 64).optionalFieldOf("trace", List.of()).forGetter(g -> g.trace),
            Region.CODEC.optionalFieldOf("region").forGetter(DepositGenerator::region),
            GemPocket.CODEC.optionalFieldOf("pocket").forGetter(DepositGenerator::pocket),
            CrystalGrowth.CODEC.optionalFieldOf("growth").forGetter(g -> g.growth),
            Codec.STRING.optionalFieldOf("hint").forGetter(DepositGenerator::hint),
            Codec.BOOL.optionalFieldOf("district", false).forGetter(g -> g.district))
            .apply(instance, DepositGenerator::new));
    static final VeinGeneratorType<DepositGenerator> TYPE = new VeinGeneratorType<>(CODEC,
            () -> new DepositGenerator(OreBody.Shape.LENS, List.of(), List.of(), List.of(), List.of(),
                    Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), false));

    private final OreBody.Shape shape;
    private final List<String> hosts;
    private final List<DepositOre> main, band, trace, palette;
    private final Optional<Region> region;
    private final Optional<GemPocket> pocket;
    private final Optional<CrystalGrowth> growth;
    private final Optional<String> hint;
    private final int total, traceStart;
    private final boolean district;
    private final List<DepositOre> bulk;
    private final int bulkWeight;

    private DepositGenerator(OreBody.Shape shape, List<String> hosts, List<DepositOre> main, List<DepositOre> band,
                             List<DepositOre> trace, Optional<Region> region, Optional<GemPocket> pocket,
                             Optional<CrystalGrowth> growth, Optional<String> hint, boolean district) {
        this.shape = shape;
        this.hosts = hosts;
        this.main = main;
        this.band = band;
        this.trace = trace;
        this.region = region;
        this.pocket = pocket;
        this.growth = growth;
        this.hint = hint;
        this.district = district;
        // Regional tonnage comes from the same industrial bands. No collectible, trace or native rule is multiplied.
        this.bulk = !district ? List.of() : Stream.concat(main.stream(), band.stream())
                .filter(ore -> ore.block().right().filter(m -> !MineralCatalog.isCollectible(m)).isPresent()).toList();
        this.bulkWeight = bulk.stream().mapToInt(DepositOre::weight).sum();
        this.palette = Stream.of(main, band, trace).flatMap(List::stream).toList();
        this.total = palette.stream().mapToInt(DepositOre::weight).sum();
        this.traceStart = total - trace.stream().mapToInt(DepositOre::weight).sum();
    }

    int bulkWeight() {
        return bulkWeight;
    }

    DepositOre bulkOre(int ticket) {
        for (var ore : bulk) {
            ticket -= ore.weight();
            if (ticket < 0) return ore;
        }
        throw new IllegalArgumentException("Invalid district weight");
    }

    List<String> hosts() {
        return hosts;
    }

    Optional<Region> region() {
        return region;
    }

    Optional<GemPocket> pocket() {
        return pocket;
    }

    Optional<String> hint() {
        return hint;
    }

    // The ordinary palette has weights. Collectible pockets have separate odds in the vein hints.
    @Override
    public List<VeinEntry> getAllEntries() {
        return DepositOre.combined(palette.stream().flatMap(DepositOre::entries));
    }

    @Override
    public Map<BlockPos, OreBlockPlacer> generate(WorldGenLevel level, RandomSource random, GTOreDefinition entry,
                                                 BlockPos origin) {
        if (palette.isEmpty()) return Map.of();
        int size = entry.clusterSize().sample(random);
        long seed = random.nextLong() ^ origin.asLong();
        var body = new OreBody(size, entry.density(), seed);
        var blocks = new Object2ObjectOpenHashMap<BlockPos, OreBlockPlacer>();
        var site = pocket.isPresent() ? pocket.get().roll(seed) : null;
        body.generate(shape, total, (x, y, z, ticket) -> {
            boolean eligible = site != null && ticket < traceStart;
            int height = origin.getY() + y;
            if (level.isOutsideBuildHeight(height)) return;
            for (var ore : palette) {
                ticket -= ore.weight();
                if (ticket >= 0) continue;
                if (height < ore.minY() || height > ore.maxY()) return;
                var pos = origin.offset(x, y, z);
                if (eligible) site.candidates().add(pos);
                blocks.put(pos, (access, section) -> ore.place(access, section, pos, entry, hosts, seed ^ pos.asLong()));
                return;
            }
        });
        if (site != null) {
            var ore = new DepositOre(Either.right(pocket.orElseThrow().block()), 1, Integer.MIN_VALUE, Integer.MAX_VALUE);
            for (var pos : site.positions()) {
                blocks.replace(pos, (access, section) -> ore.place(access, section, pos, entry, hosts, seed ^ pos.asLong()));
            }
        }
        if (shape == OreBody.Shape.VUG && !blocks.isEmpty()) {
            int radius = body.cavityRadius();
            blocks.put(origin, (access, section) -> openPocket(access, origin, radius, seed));
        }
        return blocks;
    }

    // Inspect the pocket and its entire one-block wall before removing a single block. The wall
    // can contain earlier ore placements. The interior must be plain host rock in this same chunk.
    private void openPocket(BulkSectionAccess access, BlockPos center, int radius, long seed) {
        int shell = radius + 1;
        int cx = center.getX() & 15, cz = center.getZ() & 15;
        if (cx < shell || cx + shell > 15 || cz < shell || cz + shell > 15) return;
        var pos = new BlockPos.MutableBlockPos();
        for (int x = -shell; x <= shell; x++) {
            for (int z = -shell; z <= shell; z++) {
                for (int y = -shell; y <= shell; y++) {
                    int distance = x * x + y * y + z * z;
                    if (distance > shell * shell) continue;
                    pos.setWithOffset(center, x, y, z);
                    var state = access.getBlockState(pos);
                    if (state.hasBlockEntity() || !state.getFluidState().isEmpty() || !state.isSolidRender()) return;
                    if (distance <= radius * radius) {
                        var host = OreHosts.extraHost(state);
                        if (host == null || !hosts.contains(host.name)) return;
                    }
                }
            }
        }
        // Use one wall-adjacent cell of the verified hollow. The centre stays free even at radius one.
        var air = Blocks.CAVE_AIR.defaultBlockState();
        var lining = air;
        var site = center;
        if (growth.isPresent()) {
            var random = new XoroshiroRandomSource(seed ^ 0x5469F631C957BE21L);
            var crystal = growth.get().roll(random);
            if (crystal != null) {
                site = center.relative(Direction.getRandom(random), radius);
                lining = crystal;
            }
        }
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = -radius; y <= radius; y++) {
                    if (x * x + y * y + z * z > radius * radius) continue;
                    pos.setWithOffset(center, x, y, z);
                    var section = access.getSection(pos);
                    if (section != null) section.setBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15,
                            pos.equals(site) ? lining : air, false);
                }
            }
        }
    }

    @Override public int getSearchSize(IntProvider size) { return size.maxInclusive(); }
    @Override public VeinGenerator build() { return this; }
    @Override public VeinGenerator copy() { return this; }
    @Override public VeinGeneratorType<?> type() { return TYPE; }
}
