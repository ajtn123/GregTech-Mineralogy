// SPDX-License-Identifier: LGPL-3.0-only
// Cheese properties follow Terrarium's Ad Astra 1.15.21 and Stellaris-Far-Orbits at 6a476630. See NOTICE.md.
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.data.chemical.material.event.PostMaterialEvent;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/** GT8 builds the lunar ore from Core's Moon stone prefix and the edible cheese material. */
final class MoonCheese {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Mineralogy.ID);

    private MoonCheese() {}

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
        VeinPools.assign(owner.makeResourceLocation("moon_cheese"), Identifier.parse("gtoceum_core:moon"));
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
        bus.addListener(MoonCheese::creative);
    }

    private static void creative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().identifier().equals(Identifier.parse("stellaris_far_orbits:stellaris_far_orbits"))) {
            ITEMS.getEntries().forEach(entry -> event.accept(entry.get()));
        }
    }
}
