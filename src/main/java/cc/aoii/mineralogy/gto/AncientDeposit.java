// SPDX-License-Identifier: LGPL-3.0-only
// Copyright (c) 2026 aoi
// Adapted from GTOCEuM's AncientWorld.java. The pack supplies the dimension and Sky Stone blocks.
package cc.aoii.mineralogy.gto;

import cc.aoii.mineralogy.CrystalGrowth;
import cc.aoii.mineralogy.Mineralogy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Ancient World deposits. The placed features specify frequency and height. */
public final class AncientDeposit extends Feature<DepositConfig> {
    private static final Direction[] FACES = Direction.values();
    private final ResourceKey<Level> dimension;
    private final boolean certus;
    private final Supplier<? extends Block> skyStone;

    private AncientDeposit(ResourceKey<Level> dimension, boolean certus, Supplier<? extends Block> skyStone) {
        super(DepositConfig.codec(certus ? 3 : 0));
        this.dimension = dimension;
        this.certus = certus;
        this.skyStone = skyStone;
    }

    /** Core supplies the Ancient World and the two native blocks only when its AE2 fork is present. */
    public static void register(IEventBus bus, ResourceKey<Level> dimension, Supplier<? extends Block> skyStone,
                                Supplier<? extends Block> suspiciousSkyStone) {
        var features = DeferredRegister.<Feature<?>>create(Registries.FEATURE, Mineralogy.ID);
        features.register("ancient_certus", () -> new AncientDeposit(dimension, true, suspiciousSkyStone));
        features.register("ancient_sky_stone", () -> new AncientDeposit(dimension, false, skyStone));
        features.register(bus);
        bus.addListener(VeinPack.ANCIENT_WORLD::add);
    }

    @Override
    public boolean place(FeaturePlaceContext<DepositConfig> context) {
        var level = context.level();
        if (!level.getLevel().dimension().equals(dimension)) return false;
        var origin = context.origin();
        var random = context.random();
        int radius = certus ? 4 : 5;
        float density = certus ? 0.25f : 0.8f;
        var sky = skyStone.get().defaultBlockState();
        var lower = certus ? context.config().band(0) : sky;
        var middle = certus ? context.config().band(1) : sky;
        var upper = certus ? context.config().band(2) : sky;
        var contacts = new ArrayList<BlockPos>();
        for (var pos : BlockPos.betweenClosed(origin.offset(-radius, -2, -radius), origin.offset(radius, 2, radius))) {
            int dy = pos.getY() - origin.getY();
            if (pos.distSqr(origin) + 3 * dy * dy > radius * radius) continue;
            if (random.nextFloat() >= density) continue;
            var state = level.getBlockState(pos);
            if (!state.is(BlockTags.STONE_ORE_REPLACEABLES) && !state.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES)) continue;
            var block = dy < 0 ? lower : dy == 0 ? middle : upper;
            if (certus && random.nextInt(12) == 0) block = sky;
            // The worldgen writer gives brushable blocks a block entity and loot on chunk promotion.
            var contact = pos.immutable();
            if (level.setBlock(contact, block, Block.UPDATE_CLIENTS)) contacts.add(contact);
        }
        if (contacts.isEmpty()) return false;
        (certus ? DepositFringe.CERTUS : DepositFringe.SKY).place(level, origin, contacts, context.config());
        if (certus) context.config().growth().ifPresent(growth -> grow(level, origin, contacts, middle, growth));
        return true;
    }

    // Use an existing opening next to an actual Certus block. Preserve all three bands and brushable loot.
    private static void grow(WorldGenLevel level, BlockPos origin, List<BlockPos> contacts, BlockState certus,
                             CrystalGrowth growth) {
        var random = new XoroshiroRandomSource(level.getSeed() ^ origin.asLong() ^ 0x4890AA76DB88934EL);
        var crystal = growth.roll(random);
        if (crystal == null) return;
        int start = random.nextInt(contacts.size());
        int face = random.nextInt(FACES.length);
        for (int i = 0; i < contacts.size(); i++) {
            var wall = contacts.get((start + i) % contacts.size());
            if (wall.getY() != origin.getY() || !level.getBlockState(wall).is(certus.getBlock())) continue;
            for (int j = 0; j < FACES.length; j++) {
                var direction = FACES[(face + j) % FACES.length];
                var site = wall.relative(direction);
                var space = site.relative(direction);
                if ((site.getX() >> 4) != (origin.getX() >> 4) || (site.getZ() >> 4) != (origin.getZ() >> 4)
                        || level.isOutsideBuildHeight(space) || !level.isEmptyBlock(site) || !level.isEmptyBlock(space)
                        || !level.ensureCanWrite(site)) continue;
                if (level.setBlock(site, crystal, Block.UPDATE_CLIENTS)) return;
            }
        }
    }
}
