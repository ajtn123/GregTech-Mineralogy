// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.worldgen.GTOreDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.ores.OreGenerationProvider;
import com.gregtechceu.gtceu.utils.GTUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Larger industrial occurrences share the existing ore definitions, registration and eligibility rules. */
public final class OreDistricts implements OreGenerationProvider.ChunkOres {
    public record Prospect(BlockPos centre, String size, Material primary) {}
    private record Selection(GTOreDefinition vein, DepositGenerator deposit, BlockPos centre) {}

    private final WorldGenLevel level;
    private final ChunkGenerator generator;
    private final ChunkAccess chunk;
    private final OreStrata strata = new OreStrata();

    OreDistricts(WorldGenLevel level, ChunkGenerator generator, ChunkAccess chunk) {
        this.level = level;
        this.generator = generator;
        this.chunk = chunk;
    }

    @Override
    public void placed(BlockPos pos, BlockState state) {
        strata.placed(chunk, pos, state);
    }

    private static long seed(WorldGenLevel level) {
        return level.getSeed() ^ (0x9e3779b97f4a7c15L * level.getLevel().dimension().identifier().hashCode());
    }

    private static Selection select(WorldGenLevel level, ChunkGenerator generator, DistrictBody body) {
        var dimension = level.getLevel().dimension();
        var centre = new BlockPos(body.x(), 0, body.z());
        var options = VeinPools.options(level, centre, entry ->
                entry.vein().value().veinGenerator() instanceof DepositGenerator deposit &&
                        deposit.bulkWeight() > 0 && !VeinPools.restricted(entry.vein().value()) &&
                        entry.vein().value().layer().isApplicableForLevel(dimension))
                .stream().sorted(Comparator.comparing(entry -> entry.vein().getKey().identifier())).toList();
        if (options.isEmpty()) return null;
        var random = new XoroshiroRandomSource(body.seed());
        var selected = GTUtil.getRandomItem(random, options);
        if (selected == null) return null;
        var vein = selected.vein().value();
        var deposit = (DepositGenerator) vein.veinGenerator();
        var context = new PlacementContext(level, generator, Optional.empty());
        return deposit.heightRange(vein, level.getSeed(), centre).getPositions(context, random, centre)
                .findFirst().map(pos -> new Selection(vein, deposit, pos)).orElse(null);
    }

    @Override
    public void finish(BulkSectionAccess access) {
        int x = chunk.getPos().getMinBlockX(), z = chunk.getPos().getMinBlockZ();
        var body = DistrictBody.at(seed(level), Math.floorDiv(x, DistrictBody.CELL), Math.floorDiv(z, DistrictBody.CELL));
        if (body != null && body.intersects(x, z)) {
            var selection = select(level, generator, body);
            if (selection != null) place(access, x, z, body, selection);
        }
        strata.save(chunk);
    }

    private void place(BulkSectionAccess access, int x, int z, DistrictBody body, Selection selected) {
        var pos = new BlockPos.MutableBlockPos();
        var random = new XoroshiroRandomSource(body.seed() ^ chunk.getPos().pack());
        var vein = selected.vein();
        var deposit = selected.deposit();
        var target = vein.layer().getTarget();
        body.visit(x, z, vein.density(), deposit.bulkWeight(), (bx, dy, bz, ticket) -> {
            int y = selected.centre().getY() + dy;
            var ore = deposit.bulkOre(ticket);
            if (level.isOutsideBuildHeight(y) || y < ore.minY() || y > ore.maxY()) return;
            pos.set(bx, y, bz);
            var section = access.getSection(pos);
            if (section == null) return;
            var previous = section.getBlockState(bx & 15, y & 15, bz & 15);
            if (!target.test(previous, random) || previous.hasBlockEntity()) return;
            ore.place(access, section, pos, vein, deposit.hosts(), body.seed() ^ pos.asLong());
            var state = section.getBlockState(bx & 15, y & 15, bz & 15);
            if (state != previous) placed(pos, state);
        });
    }

    /** Predictions require neither block reads nor chunk tickets. A live assay distinguishes a lead from a reserve. */
    public static List<Prospect> nearby(ServerLevel level, BlockPos origin) {
        var generator = level.getChunkSource().getGenerator();
        if (generator instanceof FlatLevelSource) return List.of();
        int x = Math.floorDiv(origin.getX(), DistrictBody.CELL);
        int z = Math.floorDiv(origin.getZ(), DistrictBody.CELL);
        var leads = new ArrayList<Prospect>();
        for (int i = x - 1; i <= x + 1; i++) {
            for (int j = z - 1; j <= z + 1; j++) {
                var body = DistrictBody.at(seed(level), i, j);
                if (body == null) continue;
                var selected = select(level, generator, body);
                if (selected == null || !level.getWorldBorder().isWithinBounds(selected.centre())) continue;
                var material = selected.deposit().bulkOre(0).block().right().orElseThrow();
                leads.add(new Prospect(selected.centre(), body.size().name().toLowerCase(Locale.ROOT), material));
            }
        }
        leads.sort(Comparator.comparingDouble(lead -> lead.centre().distSqr(origin)));
        return List.copyOf(leads);
    }
}
