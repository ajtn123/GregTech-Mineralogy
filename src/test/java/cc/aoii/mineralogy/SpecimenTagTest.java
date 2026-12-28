// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Exercise the packaged datapack with no Minecraft or optional dependency registries. */
final class SpecimenTagTest {
    private static JsonObject resource(String path) throws IOException {
        try (var stream = SpecimenTagTest.class.getResourceAsStream("/" + path + ".json")) {
            assertNotNull(stream, path);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    private static Set<String> samples(String name) throws IOException {
        return items("specimens/" + name);
    }

    private static Set<String> items(String name) throws IOException {
        var tag = resource("data/gregtech_mineralogy/tags/item/" + name);
        var ids = new HashSet<String>();
        for (var value : tag.getAsJsonArray("values")) {
            var item = value.getAsJsonObject();
            assertFalse(item.get("required").getAsBoolean(), name);
            var id = item.get("id").getAsString();
            assertFalse(id.startsWith("#"), id);
            assertTrue(ids.add(id), id);
        }
        assertFalse(ids.isEmpty(), name);
        return ids;
    }

    @Test
    void catalogCoverageAndUniqueItems() throws IOException {
        var catalog = resource("META-INF/mineralogy/catalog");
        var owners = new HashMap<String, String>();
        var minerals = catalog.getAsJsonObject("minerals");
        assertEquals(407, minerals.size());
        for (var entry : minerals.entrySet()) {
            var id = entry.getKey();
            var items = samples(id.split(":")[1]);
            for (var item : items) assertNull(owners.put(item, id), item);
            if (!entry.getValue().getAsJsonObject().get("processing").getAsString().equals(id)) {
                for (var prefix : new String[] { "", "small_", "tiny_" }) {
                    assertFalse(items.contains("gregtech_mineralogy:" + prefix + id.split(":")[1] + "_dust"), id);
                }
            }
        }
        for (var name : Set.of("ancient_debris", "resonant_quarz", "sculk_ore",
                "silence_ore", "novite", "astrum_vitreus")) {
            for (var item : items("native_finds/" + name)) {
                assertFalse(minerals.has(item), item);
                assertNull(owners.put(item, name), item);
            }
        }
        for (var profile : catalog.getAsJsonObject("hosts").entrySet()) {
            for (var host : profile.getValue().getAsJsonObject().entrySet()) {
                var prefix = host.getKey().equals("stone") ? "" : host.getKey() + "_";
                for (var value : host.getValue().getAsJsonArray()) {
                    var parts = value.getAsString().split(":");
                    var block = parts[0] + ":" + prefix + parts[1] + "_ore";
                    assertEquals(value.getAsString(), owners.get(block), block);
                }
            }
        }
    }

    @Test
    void distinctMembersAndReplacements() throws IOException {
        assertTrue(samples("aquamarine").containsAll(Set.of("gregtech_mineralogy:raw_aquamarine",
                "gregtech_mineralogy:exquisite_aquamarine_gem", "gregtech_mineralogy:crushed_aquamarine_ore")));
        assertFalse(samples("aquamarine").contains("gregtech_mineralogy:beryl_dust"));
        assertTrue(samples("beryl").contains("gregtech_mineralogy:beryl_dust"));
        assertTrue(samples("ruby").contains("gtceu:ruby_dust"));
        assertTrue(samples("bloodstone").contains("gtoceum_core:bloodstone_ore"));
        assertTrue(samples("diamond").contains("minecraft:diamond"));
        assertTrue(samples("nether_quartz").contains("minecraft:nether_quartz_ore"));
        assertFalse(samples("quartz").contains("minecraft:nether_quartz_ore"));
        assertTrue(samples("certus_quartz").contains("ae2:certus_quartz_crystal"));
        assertTrue(samples("sourcegem").contains("ars_nouveau:source_gem"));
        assertTrue(samples("desh").contains("stellaris:raw_desh"));
        assertTrue(samples("titanium").contains("stellaris:raw_titanium"));
        assertTrue(samples("elementium").contains("masterfulbotany:raw_elementium"));
        assertTrue(items("native_finds/resonant_quarz").contains("world_of_silence:resonant_quarz"));
        assertTrue(items("native_finds/sculk_ore").contains("world_of_silence:sculk_scraps"));
        assertTrue(items("native_finds/silence_ore").contains("world_of_silence:silence_scraps"));
        assertTrue(items("native_finds/novite").contains("stellaris:raw_novite"));
        assertEquals(Set.of("gregtech_mineralogy:cheese", "gregtech_mineralogy:cheese_block",
                "gregtech_mineralogy:moon_stone_cheese_ore"), samples("cheese"));
    }
}
