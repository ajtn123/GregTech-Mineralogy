// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy.gto;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

/** Small additions to successful features. Each contact is a block the parent actually placed. */
enum DepositFringe {
    CERTUS, SKY, METEORITE, SOLAR;

    private static final Direction[] FACES = Direction.values();
    private static final ResourceKey<Biome> TARTARITE_SEA = ResourceKey.create(Registries.BIOME,
            Identifier.parse("stellaris_far_orbits:solar_surface_tartarite_biome"));

    void place(WorldGenLevel level, BlockPos origin, List<BlockPos> contacts, DepositConfig config) {
        if (contacts.isEmpty()) return;
        // Extra draws must not shift the next parent feature or its palette.
        var random = new XoroshiroRandomSource(level.getSeed() ^ origin.asLong() ^ name().hashCode());
        int count = config.size().sample(random);
        var start = contacts.get(random.nextInt(contacts.size()));
        contacts.sort(Comparator.comparingDouble(pos -> priority(pos, origin, start)));
        var frontier = new ArrayDeque<>(contacts);
        var occupied = new HashSet<>(contacts);
        int placed = 0;
        while (!frontier.isEmpty()) {
            var contact = frontier.removeFirst();
            int offset = random.nextInt(FACES.length);
            for (int i = 0; i < FACES.length; i++) {
                var pos = contact.relative(FACES[(i + offset) % FACES.length]);
                if ((pos.getX() >> 4) != (origin.getX() >> 4) || (pos.getZ() >> 4) != (origin.getZ() >> 4) ||
                        level.isOutsideBuildHeight(pos) || !occupied.add(pos) || !level.ensureCanWrite(pos)) continue;
                var state = level.getBlockState(pos);
                if (state.hasBlockEntity() || !accepts(level, pos, state)) continue;
                if (!level.setBlock(pos, config.sample(random), Block.UPDATE_CLIENTS)) continue;
                if (++placed == count) return;
                if (this == METEORITE) {
                    // Grow just one connected nodule from the first free face.
                    if (placed == 1) frontier.clear();
                    frontier.addLast(pos);
                    if (placed == 1) break;
                }
            }
        }
    }

    private double priority(BlockPos pos, BlockPos origin, BlockPos start) {
        if (this == SOLAR || this == METEORITE) return pos.distSqr(start);
        // Trace the lens perimeter, folding the Sky Stone band above and below its equator.
        int fold = this == SKY ? Math.abs(Math.floorMod(pos.getX() + pos.getZ(), 6) - 3) - 1 : 0;
        return 32 * Math.abs(pos.getY() - origin.getY() - fold) - pos.distSqr(origin);
    }

    private boolean accepts(WorldGenLevel level, BlockPos pos, BlockState state) {
        return switch (this) {
            case CERTUS, SKY -> state.is(BlockTags.STONE_ORE_REPLACEABLES) || state.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
            case METEORITE -> state.isAir();
            case SOLAR -> state.is(Blocks.LAVA) && level.getBiome(pos).unwrapKey().filter(TARTARITE_SEA::equals).isPresent();
        };
    }
}
