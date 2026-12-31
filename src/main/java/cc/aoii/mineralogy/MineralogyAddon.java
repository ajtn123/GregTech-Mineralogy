// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.data.worldgen.GTOreDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.IWorldGenLayer;
import com.gregtechceu.gtceu.api.data.worldgen.WorldGeneratorUtils.WeightedVein;
import com.gregtechceu.gtceu.api.data.worldgen.ores.OreGenerationProvider;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.common.block.SurfaceRockBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

import static com.gregtechceu.gtceu.utils.FormattingUtil.formatNumbers;

@GTAddon(Mineralogy.ID)
public final class MineralogyAddon extends OreGenerationProvider implements IGTAddon {
    private OreHosts.Catalog catalog;

    @Override
    public GTRegistrate getRegistrate() {
        return GTRegistrate.create(Mineralogy.ID).defaultCreativeTab((ResourceKey<CreativeModeTab>) null);
    }

    @Override
    public void addRecipes(RecipeOutput provider) {
        Minerals.recipes(provider);
        Atmospheres.baseRecipes(provider);
    }

    @Override
    protected void prepare() {
        catalog = OreHosts.freeze();
        VeinPools.freeze();
    }

    @Override
    public @Nullable OreFactories ore(TagPrefix prefix, Material material) {
        var host = catalog.hosts().get(prefix);
        return host.materials().contains(material) ? host.factories() : null;
    }

    @Override
    public @Nullable Function<Block.Properties, SurfaceRockBlock> indicator(Material material) {
        return catalog.indicators().contains(material) ? properties -> new SurfaceRockBlock(properties, material) : null;
    }

    @Override
    public Optional<TagPrefix> extraHost(BlockState state) {
        return Optional.ofNullable(OreHosts.extraHost(state));
    }

    @Override
    public Stream<Holder<GTOreDefinition>> selectVeins(List<IWorldGenLayer> layers, List<WeightedVein> candidates,
                                                       RandomSource random) {
        return VeinPools.select(layers, candidates, random);
    }

    @Override
    public Stream<Selection> selectPlacements(WorldGenLevel level, ChunkPos chunk, BlockPos center,
                                               List<IWorldGenLayer> layers, RandomSource random) {
        return VeinPools.placements(level, chunk, center, layers, random);
    }

    @Override
    public ChunkOres beginChunk(WorldGenLevel level, ChunkGenerator generator, ChunkAccess chunk) {
        return new OreDistricts(level, generator, chunk);
    }

    @Override
    public Stream<Block> oreBlocks(GTOreDefinition vein, Material material) {
        var generator = vein.veinGenerator();
        List<String> hosts;
        if (generator instanceof DepositGenerator deposit) hosts = deposit.hosts();
        else if (generator instanceof CenteredDike dike) hosts = dike.hosts(material);
        else if (vein.layer().getSerializedName().equals("gtceu:endstone")) hosts = List.of("endstone");
        else return super.oreBlocks(vein, material);
        return TagPrefix.ORES.keySet().stream().filter(host -> hosts.contains(host.name))
                .map(host -> com.gregtechceu.gtceu.common.data.GTMaterialBlocks.MATERIAL_BLOCKS.get(host, material))
                .filter(Objects::nonNull).map(entry -> entry.get());
    }

    @Override
    public List<Component> veinHints(GTOreDefinition vein) {
        var hints = new ArrayList<Component>();
        if (vein.veinGenerator() instanceof DepositGenerator deposit) {
            if (deposit.bulkWeight() > 0 && !VeinPools.restricted(vein)) {
                hints.add(Component.translatable("mineralogy.district"));
            }
            deposit.hint().ifPresent(key -> hints.add(Component.translatable(key)));
            deposit.pocket().ifPresent(p -> hints.add(Component.translatable("mineralogy.pocket",
                    p.block().getLocalizedOreName(), formatNumbers(p.oneIn()), formatNumbers(p.minBlocks()),
                            formatNumbers(p.maxBlocks()))));
            deposit.region().ifPresent(rule -> {
                hints.add(Component.translatable(rule.only() ? "mineralogy.region.only" : "mineralogy.region.boost",
                        rule.y(), formatNumbers(rule.amount())));
                for (var id : rule.biomes()) hints.add(biome(id));
            });
        } else if (VeinPools.restricted(vein)) {
            hints.add(Component.translatable("mineralogy.region.only", 80));
            vein.biomes().forEach(b -> hints.add(biome(b.getKey().identifier())));
        }
        return hints;
    }

    private static Component biome(Identifier id) {
        return Component.translatableWithFallback(id.toLanguageKey("biome"), id.getPath().replace('_', ' '));
    }

    @Override
    public boolean suppliesDefaultVeins() {
        return true;
    }

    @Override
    public boolean managesVanillaFeatures() {
        return true;
    }
}
