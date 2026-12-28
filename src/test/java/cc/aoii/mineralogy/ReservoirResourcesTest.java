// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReservoirResourcesTest {
    private static final String PLANETS = "gtoceum/stellaris/data/";

    private static JsonObject packaged(String path) throws IOException {
        try (var stream = ReservoirResourcesTest.class.getResourceAsStream("/" + path + ".json")) {
            assertNotNull(stream, path);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    @Test
    void allFieldsKeepTheirDimensionsAndDepletionSettings() throws IOException {
        Path source = Path.of("src/main/resources/reservoirs");
        int base = 0;
        int planets = 0;
        try (var paths = Files.walk(source)) {
            for (var file : paths.filter(p -> p.toString().endsWith(".json")).toList()) {
                var world = file.getParent().getFileName().toString();
                var name = file.getFileName().toString().replace(".json", "");
                var vein = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                var dimension = vein.getAsJsonArray("dimension_filter").get(0).getAsString();
                String destination;
                if (world.equals("overworld") || world.equals("nether")) {
                    assertEquals(world.equals("nether") ? "minecraft:the_nether" : "minecraft:overworld", dimension);
                    if (world.equals("nether") && name.equals("natural_gas")) name = "nether_natural_gas";
                    destination = "data/gtceu/gtceu/bedrock_fluid/" + name + "_deposit";
                    base++;
                } else {
                    assertEquals(world, dimension.split(":")[1]);
                    destination = PLANETS + "gregtech_mineralogy/gtceu/bedrock_fluid/" + world + "/" + name;
                    planets++;
                }
                assertEquals(vein, packaged(destination));
                assertTrue(vein.get("weight").getAsInt() > 0 || vein.has("weight_modifier"), name);
                var rates = vein.getAsJsonObject("yield");
                assertTrue(rates.get("max").getAsInt() >= rates.get("min").getAsInt(), name);
                assertTrue(vein.get("depletion_amount").getAsInt() > 0, name);
                assertTrue(vein.get("depletion_chance").getAsInt() > 0, name);
            }
        }
        assertEquals(8, base);
        assertEquals(20, planets);
    }

    @Test
    void stellarisLakeReplacementsMatchTheNativeKeys() throws IOException {
        String root = PLANETS + "stellaris/worldgen/";
        var oil = packaged(root + "configured_feature/lake_oil").getAsJsonObject("config");
        assertEquals("gtceu:oil", oil.getAsJsonObject("fluid").getAsJsonObject("state").get("Name").getAsString());
        assertEquals("stellaris:crater_lake_blue_liquid",
                packaged(root + "configured_feature/lake_blue_liquid").get("type").getAsString());
        for (String path : List.of("oil_surface", "oil_underground", "blue_liquid_underground")) {
            var lake = packaged(root + "placed_feature/lake_" + path);
            assertEquals("stellaris:lake_" + path.substring(0, path.lastIndexOf('_')), lake.get("feature").getAsString());
        }
    }
}
