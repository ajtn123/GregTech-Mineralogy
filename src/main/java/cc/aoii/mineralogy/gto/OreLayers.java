// SPDX-License-Identifier: LGPL-3.0-only
// Layer and rock names follow GregTech Odyssey's GTOCore-Main at 4c4e354d (GTOTagPrefix.java, GTOOres.java).
// Uses GregTech Modern's ore tag builder conventions and resolves optional terrain by block ID. See NOTICE.md.
package cc.aoii.mineralogy.gto;

import cc.aoii.mineralogy.OreHosts;
import cc.aoii.mineralogy.VeinPools;
import com.gregtechceu.gtceu.api.block.OreBlock;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconType;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.entry.TagPrefixEntry;
import com.gregtechceu.gtceu.utils.TagUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The pack provides the ordered list of installed destinations and the registry namespace. */
public final class OreLayers {
    private final Map<ResourceKey<Level>, TagPrefixEntry> prefixes = new HashMap<>();

    public void register(GTRegistrate owner, List<ResourceKey<Level>> destinations) {
        for (var dimension : destinations) {
            String name = dimension.identifier().getPath();
            if (name.equals("barnarda_c")) {
                VeinPools.registerLayer(owner, name, dimension, () -> new BlockMatchTest(Blocks.STONE));
            } else if (!HostMaterials.ids(name).isEmpty()) {
                var stone = dimension.identifier().withSuffix("_stone");
                if (name.equals("glacio") || name.equals("moon")) {
                    tagged(owner, name, dimension, name);
                } else {
                    stone(owner, dimension, stone);
                }
                prefixes.put(dimension, stonePrefix(owner, dimension.identifier()));
            }
        }
        if (ModList.get().isLoaded("masterfulbotany")) {
            var alfheim = ResourceKey.create(Registries.DIMENSION, Identifier.parse("masterfulbotany:alfheim"));
            var host = Identifier.parse("botania:livingrock");
            stone(owner, alfheim, host);
            prefixes.put(alfheim, prefix(owner, host, "living_rock", "Livingrock"));
        }
        tagged(owner, "ancient_world", ResourceKey.create(Registries.DIMENSION,
                owner.makeResourceLocation("ancient_world")), "ancient");
        tagged(owner, "overworld", Level.OVERWORLD, "overworld");
    }

    private static void tagged(GTRegistrate owner, String layer, ResourceKey<Level> world, String name) {
        var tag = TagKey.create(Registries.BLOCK, owner.makeResourceLocation(name + "_ore_replaceables"));
        VeinPools.registerLayer(owner, layer, world, () -> new TagMatchTest(tag));
    }

    private static void stone(GTRegistrate owner, ResourceKey<Level> world, Identifier host) {
        VeinPools.registerLayer(owner, world.identifier().getPath(), world,
                () -> new BlockMatchTest(BuiltInRegistries.BLOCK.getValue(host)));
    }

    public static TagPrefixEntry stonePrefix(GTRegistrate owner, Identifier dimension) {
        String name = dimension.getPath();
        var stone = dimension.withSuffix("_stone");
        String label = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        return prefix(owner, stone, stone.getPath(), label);
    }

    private static TagPrefixEntry prefix(GTRegistrate owner, Identifier host, String name, String label) {
        // The stock ore prefix also resolves c:ores/<material> for ignored pairs. Those pairs must not
        // generate macerator or hammer recipes for a rock that has no matching ore.
        return owner.tagPrefix(name)
                .customTagPath("ores/%s", (prefix, material) -> TagUtil.createItemTag(
                        (prefix.isIgnored(material) ? "ores_in_ground/" + name + "/" : "ores/") + material.getName()))
                .prefixOnlyTagPath("ores_in_ground/%s").unformattedTagPath("ores")
                .materialIconType(MaterialIconType.ore).miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
                .unificationEnabled(true).blockConstructor(OreBlock::new)
                .generationCondition(TagPrefix.Conditions.hasOreProperty)
                .lang(label + " %s Ore")
                .registerOre(() -> BuiltInRegistries.BLOCK.getValue(host).defaultBlockState(), null,
                        BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops()
                                .strength(3.0F, 3.0F), host.withPrefix("block/"))
                .register();
    }

    public void restrictMaterials() {
        prefixes.forEach((world, prefix) -> OreHosts.restrict(prefix.value(),
                HostMaterials.resolve(world.identifier().getPath())));
    }

    public @Nullable TagPrefix prefix(ResourceKey<Level> world) {
        var entry = prefixes.get(world);
        return entry == null ? null : entry.value();
    }
}
