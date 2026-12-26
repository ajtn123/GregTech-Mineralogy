// SPDX-License-Identifier: LGPL-3.0-only
// Cheese properties follow Terrarium's Ad Astra 1.15.21 and Stellaris-Far-Orbits at 6a476630. See NOTICE.md.
package cc.aoii.mineralogy;

import cc.aoii.mineralogy.gto.OreLayers;
import cc.aoii.mineralogy.gto.VeinPack;
import com.gregtechceu.gtceu.api.data.chemical.material.event.PostMaterialEvent;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/** Terrain is supplied by Far Orbits and Stellaris. Every ore block is built by GTMaterialBlocks. */
final class FarOrbitsOres {
    static final String ID = "stellaris_far_orbits";
    private static final String CORE = "gtoceum_core";
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Mineralogy.ID);

    private FarOrbitsOres() {}

    static void register(IEventBus bus) {
        var owner = GTRegistrate.create(Mineralogy.ID);
        var cheese = owner.material("cheese", b -> b.ore().color(0xffc345).iconSet(MaterialIconSet.FINE)
                .flags(MaterialFlags.DISABLE_MATERIAL_RECIPES, MaterialFlags.NO_ORE_PROCESSING_TAB));
        var blocks = DeferredRegister.createBlocks(Mineralogy.ID);
        var storage = blocks.registerBlock("cheese_block", Block::new,
                () -> BlockBehaviour.Properties.ofFullCopy(Blocks.SPONGE).sound(SoundType.SLIME_BLOCK));
        ITEMS.registerSimpleBlockItem(storage);
        var food = ITEMS.registerSimpleItem("cheese", properties -> properties.food(
                new FoodProperties.Builder().nutrition(4).saturationModifier(1.0F).build()));
        blocks.register(bus);
        ITEMS.register(bus);

        // Cheese competes in the lunar draw. Only its layer also accepts Moon sand.
        var moon = ResourceKey.create(Registries.DIMENSION, Identifier.parse("stellaris:moon"));
        var ground = TagKey.create(Registries.BLOCK, owner.makeResourceLocation("moon_cheese_ore_replaceables"));
        VeinPools.registerLayer(owner, "moon_cheese", moon, () -> new TagMatchTest(ground));
        if (ModList.get().isLoaded(CORE)) {
            VeinPools.assign(owner.makeResourceLocation("moon_cheese"), Identifier.parse("gtoceum_core:moon"));
        } else {
            var lunar = OreLayers.stonePrefix(owner, moon.identifier());
            bus.addListener((PostMaterialEvent event) ->
                    OreHosts.restrict(lunar.value(), List.of(cheese.value())));
            standalone(owner, bus);
        }
        bus.addListener((PostMaterialEvent event) -> {
            // GT's normal silk-touch and raw-ore loot paths now return the ore and edible cheese.
            TagPrefix.rawOre.setIgnored(cheese, List.of(food));
            TagPrefix.rawOreBlock.setIgnored(cheese, List.of(storage));
            for (var prefix : List.of(TagPrefix.block, TagPrefix.crushed, TagPrefix.crushedPurified,
                    TagPrefix.crushedRefined, TagPrefix.dustImpure, TagPrefix.dustPure, TagPrefix.dust,
                    TagPrefix.dustSmall, TagPrefix.dustTiny, TagPrefix.surfaceRock)) {
                prefix.setIgnored(cheese);
            }
            for (var host : TagPrefix.ORES.keySet()) {
                if (host.name.equals("moon_stone")) {
                    OreHosts.alias(Identifier.parse("stellaris:moon_sand"), host);
                } else {
                    host.setIgnored(cheese);
                }
            }
        });
        bus.addListener(FarOrbitsOres::creative);
        bus.addListener(FarOrbitsOres::packs);
    }

    /** Core normally supplies its own planet list and the full set of materials for each stone. */
    private static void standalone(GTRegistrate owner, IEventBus bus) {
        for (String planet : List.of("glacio", "venus", "mercury")) {
            var world = ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(ID, planet));
            var prefix = OreLayers.stonePrefix(owner, world.identifier());
            var ground = TagKey.create(Registries.BLOCK, owner.makeResourceLocation(planet + "_stone_replaceables"));
            VeinPools.registerLayer(owner, planet, world, () -> new TagMatchTest(ground));
            if (planet.equals("glacio")) {
                VeinPools.registerLayer(owner, "glacio_deepslate", world,
                        () -> new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES));
            }
            bus.addListener((PostMaterialEvent event) -> {
                var host = prefix.value();
                switch (planet) {
                    case "glacio" -> {
                        OreHosts.restrict(host, List.of(GTMaterials.Coal.get(), GTMaterials.Copper.get(),
                                GTMaterials.Iron.get(), GTMaterials.Lapis.get()));
                        OreHosts.alias(Identifier.parse("stellaris_far_orbits:permafrost"), host);
                    }
                    case "venus" -> OreHosts.restrict(host, List.of(GTMaterials.Coal.get(),
                            GTMaterials.Gold.get(), GTMaterials.Diamond.get()));
                    case "mercury" -> OreHosts.restrict(host, List.of(GTMaterials.Iron.get()));
                }
            });
        }
    }

    private static void creative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().identifier().equals(Identifier.fromNamespaceAndPath(ID, ID))) {
            ITEMS.getEntries().forEach(entry -> event.accept(entry.get()));
        }
    }

    private static void packs(AddPackFindersEvent event) {
        add(event, "far_orbits");
        VeinPack.MOON_CHEESE.add(event);
        if (!ModList.get().isLoaded(CORE)) add(event, "far_orbits_standalone");
    }

    private static void add(AddPackFindersEvent event, String name) {
        event.addPackFinders(Identifier.fromNamespaceAndPath(Mineralogy.ID, name), PackType.SERVER_DATA,
                Component.literal("GregTech Mineralogy (" + name + ")"), PackSource.BUILT_IN, true, Pack.Position.TOP);
    }
}
