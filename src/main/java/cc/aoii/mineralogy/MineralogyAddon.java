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
import net.minecraft.core.Holder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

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
    public boolean suppliesDefaultVeins() {
        return true;
    }

    @Override
    public boolean managesVanillaFeatures() {
        return true;
    }
}
