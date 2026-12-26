// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy.client;

import cc.aoii.mineralogy.MineralCatalog;
import cc.aoii.mineralogy.Mineralogy;
import cc.aoii.mineralogy.client.MineralTextures.Layout;
import com.gregtechceu.gtceu.api.block.MaterialBlock;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconType;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.item.TagPrefixItem;
import com.gregtechceu.gtceu.client.color.GTItemTintSource;
import com.gregtechceu.gtceu.common.data.GTMaterialBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterialItems;
import com.gregtechceu.gtceu.data.pack.GTDynamicResourcePack;
import com.gregtechceu.gtceu.data.pack.event.RegisterDynamicResourcesEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.data.models.model.DelegatedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Apply pack artwork after GT has restored its ordinary icon-set models for this reload. */
@EventBusSubscriber(modid = Mineralogy.ID, value = Dist.CLIENT)
public final class MineralArtwork {
    private final MineralTextures textures;
    private final Set<Identifier> emitted = new HashSet<>();

    private MineralArtwork(MineralTextures textures) {
        this.textures = textures;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void register(RegisterDynamicResourcesEvent event) {
        var manager = Minecraft.getInstance().getResourceManager();
        var priorities = new HashMap<String, Integer>();
        manager.listPacks().forEachOrdered(pack -> priorities.put(pack.packId(), priorities.size()));
        var sprites = new HashMap<String, Integer>();
        scan(manager, "block", priorities, sprites);
        scan(manager, "item", priorities, sprites);
        if (sprites.isEmpty()) return;

        var artwork = new MineralArtwork(new MineralTextures(sprites));
        artwork.blocks();
        artwork.items();
    }

    private static void scan(ResourceManager manager, String type, Map<String, Integer> priorities,
                             Map<String, Integer> sprites) {
        manager.listResources("textures/" + type + "/minerals", id ->
                id.getNamespace().equals(Mineralogy.ID) && id.getPath().endsWith(".png")).forEach((id, resource) -> {
                    String path = GTDynamicResourcePack.TEXTURE_ID_CONVERTER.fileToId(id).getPath();
                    int rank = priorities.computeIfAbsent(resource.sourcePackId(), key -> priorities.size());
                    sprites.put(path, rank);
                });
    }

    private void blocks() {
        GTMaterialBlocks.MATERIAL_BLOCKS.rowMap().forEach((prefix, blocks) -> {
            var ore = TagPrefix.ORES.get(prefix);
            if (ore == null && prefix != TagPrefix.block.value() && prefix != TagPrefix.rawOreBlock.value()) return;
            String form = ore == null ? prefix.materialIconType().name() : "ore";
            if (!textures.has("block", form) && !textures.has("item", form)) return;
            String host = ore == null ? "" : prefix.name;
            String base = ore == null ? "" : ore.baseModelLocation().toString();
            blocks.forEach((material, value) -> {
                var entry = MineralCatalog.entry(material);
                if (entry == null) return;
                var layouts = textures.find("block", entry.artwork(), form, host);
                var icons = textures.find("item", entry.artwork(), form, host);
                if (layouts.isEmpty() && icons.isEmpty()) return;
                if (!(value.get() instanceof MaterialBlock block)) return;

                var itemId = BuiltInRegistries.ITEM.getKey(block.asItem());
                if (!layouts.isEmpty()) {
                    boolean glow = prefix.getMaterialIconType(material) == MaterialIconType.oreEmissive;
                    var models = layouts.stream().map(layout -> model(layout, host, base, glow)).toList();
                    GTDynamicResourcePack.addBlockState(BuiltInRegistries.BLOCK.getKey(block),
                            MineralModels.blockState(models));
                    if (icons.isEmpty()) {
                        GTDynamicResourcePack.addItemModel(itemId, new DelegatedModel(Identifier.parse(models.getFirst())));
                    }
                }
                if (!icons.isEmpty()) icon(itemId, icons.getFirst());
            });
        });
    }

    /** Each host and layout shares one model across all minerals using it. GT supplies the per-material tints. */
    private String model(Layout layout, String host, String base, boolean glow) {
        String suffix = host.isEmpty() ? "" : "/" + host + (glow ? "_emissive" : "");
        var modelId = Identifier.fromNamespaceAndPath(Mineralogy.ID, layout.path() + suffix);
        if (emitted.add(modelId)) {
            GTDynamicResourcePack.addBlockModel(modelId, MineralModels.block(layout, base, glow));
        }
        return modelId.toString();
    }

    private void items() {
        GTMaterialItems.MATERIAL_ITEMS.rowMap().forEach((prefix, items) -> {
            var type = prefix.materialIconType();
            if (type == null || !textures.has("item", type.name())) return;
            items.forEach((material, value) -> {
                var entry = MineralCatalog.entry(material);
                if (entry == null) return;
                var icons = textures.find("item", entry.artwork(), type.name(), "");
                if (!icons.isEmpty() && value.get() instanceof TagPrefixItem item) {
                    icon(BuiltInRegistries.ITEM.getKey(item), icons.getFirst());
                }
            });
        });
    }

    private static void icon(Identifier itemId, Layout layout) {
        var modelId = itemId.withPrefix("item/");
        GTDynamicResourcePack.addModel(modelId, MineralModels.item(layout));
        GTDynamicResourcePack.addResource(GTDynamicResourcePack.CLIENT_ITEM_ID_CONVERTER.idToFile(itemId),
                MineralModels.clientItem(modelId.toString(), layout, GTItemTintSource.ID.toString()));
    }
}
