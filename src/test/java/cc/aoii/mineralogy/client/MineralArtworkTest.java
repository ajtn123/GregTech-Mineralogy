// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy.client;

import cc.aoii.mineralogy.client.MineralTextures.Layer;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class MineralArtworkTest {
    private static final String ORE = "block/minerals/families/beryl/ore";
    private static final String GEM = "item/minerals/materials/red_beryl/gem";
    private static final String HOST = "block/minerals/families/beryl/hosts/netherrack/ore";
    private static final String RED = "block/minerals/materials/red_beryl/ore";

    private record Mineral(List<String> artwork) {}
    private record Catalog(Map<String, Mineral> minerals) {}

    private static List<String> scopes(String mineral) throws IOException {
        var stream = MineralArtworkTest.class.getResourceAsStream("/META-INF/mineralogy/catalog.json");
        try (var reader = new InputStreamReader(Objects.requireNonNull(stream), StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, Catalog.class).minerals().get(mineral).artwork();
        }
    }

    @Test
    void generatedCatalogOrdersNestedFamiliesAndGroups() throws IOException {
        assertEquals(List.of("materials/agate", "families/agate", "families/chalcedony", "families/quartz",
                "sections/silica_quartz", "kinds/varieties", "all"), scopes("gregtech_mineralogy:agate"));
        assertEquals(List.of("materials/amazonite", "families/microcline", "groups/potassium_feldspar",
                "groups/feldspar", "sections/framework_silicates", "kinds/varieties", "all"),
                scopes("gregtech_mineralogy:amazonite"));
        assertEquals("families/beryl", scopes("gtceu:emerald").get(1));
    }

    @Test
    void aGemDoesNotMaskTheFamilyOreOrAffectOtherForms() throws IOException {
        var red = scopes("gregtech_mineralogy:red_beryl");
        var art = new MineralTextures(Map.of(ORE, 0, HOST, 0, GEM, 1, "block/minerals/all/ore", 2));
        assertEquals(GEM, art.find("item", red, "gem", "").getFirst().path());
        assertEquals(HOST, art.find("block", red, "ore", "netherrack").getFirst().path());
        assertEquals(ORE, art.find("block", red, "ore", "stone").getFirst().path());
        assertTrue(art.find("item", red, "raw_ore", "").isEmpty());
        assertTrue(art.find("item", red, "gem_flawless", "").isEmpty());
        assertTrue(art.find("item", red, "ore", "netherrack").isEmpty());
        assertTrue(art.find("item", scopes("gtceu:emerald"), "gem", "").isEmpty());
    }

    @Test
    void flatBlockIconsAndOtherItemFormsResolveIndependently() throws IOException {
        var red = scopes("gregtech_mineralogy:red_beryl");
        String icon = "item/minerals/families/beryl/hosts/netherrack/ore";
        String raw = "item/minerals/kinds/varieties/raw_ore";
        String storage = "block/minerals/all/raw_ore_block";
        var art = new MineralTextures(Map.of(icon + "_overlay", 1, raw, 1, storage, 1,
                GEM + "_secondary", 1, RED + "_2", 1, "item/minerals/gem", 1));
        assertTrue(art.has("item", "ore"));
        assertFalse(art.has("block", "ore"));
        assertFalse(art.has("item", "gem"));
        assertEquals(icon, art.find("item", red, "ore", "netherrack").getFirst().path());
        assertTrue(art.find("item", red, "ore", "stone").isEmpty());
        assertEquals(raw, art.find("item", red, "raw_ore", "").getFirst().path());
        assertEquals(storage, art.find("block", red, "raw_ore_block", "").getFirst().path());
        assertTrue(art.find("item", red, "raw_ore_block", "").isEmpty());
    }

    @Test
    void specificityComesBeforeHostOrPackOrderAndReloadDropsOldChoices() throws IOException {
        var red = scopes("gregtech_mineralogy:red_beryl");
        var art = new MineralTextures(Map.of(RED, 0, HOST, 2, ORE, 2, ORE + "_secondary", 2, ORE + "_2", 2));
        var result = art.find("block", red, "ore", "netherrack");
        assertEquals(1, result.size());
        assertEquals(List.of(new Layer(RED, 0)), result.getFirst().layers());
        assertTrue(new MineralTextures(Map.of()).find("block", red, "ore", "netherrack").isEmpty());
    }

    @Test
    void packReplacementsOwnTheirEntireLayerAndVariantSet() throws IOException {
        var red = scopes("gregtech_mineralogy:red_beryl");
        var art = new MineralTextures(Map.of(ORE, 2, ORE + "_secondary", 1, ORE + "_overlay", 1, ORE + "_2", 1,
                RED + "_secondary", 3, GEM, 1, GEM + "_overlay", 2));
        var layouts = art.find("block", red, "ore", "netherrack");
        assertEquals(1, layouts.size());
        assertEquals(List.of(new Layer(ORE, 0)), layouts.getFirst().layers());
        assertEquals(List.of(new Layer(GEM + "_overlay", -1)), art.find("item", red, "gem", "").getFirst().layers());
    }

    @Test
    void variantsAreContiguousAndInventoryIsStable() throws IOException {
        var red = scopes("gregtech_mineralogy:red_beryl");
        var art = new MineralTextures(Map.of(ORE, 1, ORE + "_2", 1, ORE + "_2_secondary", 1,
                ORE + "_3_overlay", 1, ORE + "_5", 1, GEM, 1, GEM + "_2", 1));
        var layouts = art.find("block", red, "ore", "netherrack");
        assertEquals(3, layouts.size());
        assertEquals(ORE, layouts.getFirst().path());
        assertEquals(new Layer(ORE + "_2_secondary", 1), layouts.get(1).layers().getLast());
        assertEquals(new Layer(ORE + "_3_overlay", -1), layouts.getLast().layers().getFirst());
        assertEquals(1, art.find("item", red, "gem", "").size());

        var variants = MineralModels.blockState(List.of("a:first", "a:second")).getAsJsonObject("variants");
        assertEquals(2, variants.getAsJsonArray("").size());
        assertEquals("a:first", variants.getAsJsonArray("").get(0).getAsJsonObject().get("model").getAsString());
        assertTrue(MineralModels.blockState(List.of("a:first")).getAsJsonObject("variants").get("").isJsonObject());
    }

    @Test
    void onlyTheOreLayersAreTintedOrEmissive() throws IOException {
        var art = new MineralTextures(Map.of(ORE, 0, ORE + "_secondary", 0, ORE + "_overlay", 0));
        var layout = art.find("block", scopes("gtceu:emerald"), "ore", "deepslate").getFirst();
        var model = MineralModels.block(layout, "minecraft:block/deepslate", true);
        assertEquals("neoforge:composite", model.get("loader").getAsString());
        var children = model.getAsJsonObject("children");
        var base = children.getAsJsonObject("base_stone");
        assertEquals("minecraft:block/deepslate", base.get("parent").getAsString());
        assertFalse(base.has("elements"));
        var mask = children.getAsJsonObject("ore_texture");
        var elements = mask.getAsJsonArray("elements");
        assertEquals(3, elements.size());
        for (int i = 0; i < elements.size(); i++) {
            var cube = elements.get(i).getAsJsonObject();
            assertEquals(15, cube.get("light_emission").getAsInt());
            var faces = cube.getAsJsonObject("faces");
            assertEquals(6, faces.size());
            for (String side : faces.keySet()) {
                var face = faces.getAsJsonObject(side);
                assertEquals(side, face.get("cullface").getAsString());
                assertEquals("#layer" + i, face.get("texture").getAsString());
                if (i == 2) assertFalse(face.has("tintindex"));
                else assertEquals(i, face.get("tintindex").getAsInt());
            }
        }
        var solid = MineralModels.block(layout, "", false);
        assertFalse(solid.has("children"));
        assertFalse(solid.getAsJsonArray("elements").get(0).getAsJsonObject().has("light_emission"));
    }

    @Test
    void itemSlotsStayContiguousAndPaintNeverGetsGtTinted() throws IOException {
        var red = scopes("gregtech_mineralogy:red_beryl");
        for (var sprites : List.of(Map.of(GEM + "_overlay", 1), Map.of(GEM, 1, GEM + "_overlay", 1),
                Map.of(GEM, 1, GEM + "_secondary", 1, GEM + "_overlay", 1))) {
            var layout = new MineralTextures(sprites).find("item", red, "gem", "").getFirst();
            var textures = MineralModels.item(layout).getAsJsonObject("textures");
            var model = MineralModels.clientItem("a:item/gem", layout, "gtceu:item_tint").getAsJsonObject("model");
            var tints = model.getAsJsonArray("tints");
            assertEquals(sprites.size(), tints.size());
            for (int i = 0; i < tints.size(); i++) {
                var tint = tints.get(i).getAsJsonObject();
                String sprite = textures.get("layer" + i).getAsString();
                if (i == tints.size() - 1) {
                    assertEquals("minecraft:constant", tint.get("type").getAsString());
                    assertEquals(0xFFFFFF, tint.get("value").getAsInt());
                    assertEquals("gregtech_mineralogy:" + GEM + "_overlay", sprite);
                } else {
                    assertEquals("gtceu:item_tint", tint.get("type").getAsString());
                    assertEquals(i, tint.get("index").getAsInt());
                }
            }
        }
    }
}
