// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy.client;

import cc.aoii.mineralogy.Mineralogy;
import cc.aoii.mineralogy.client.MineralTextures.Layout;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.List;

/** JSON only. Texture loading, animation, tinting and position-based selection stay with the client. */
final class MineralModels {
    private static final List<String> FACES = List.of("down", "up", "north", "south", "west", "east");

    private MineralModels() {}

    static JsonObject block(Layout layout, String baseModel, boolean emissive) {
        var mask = parent("minecraft:block/block");
        var textures = new JsonObject();
        var elements = new JsonArray();
        for (var layer : layout.layers()) {
            String slot = "layer" + elements.size();
            textures.addProperty(slot, Mineralogy.ID + ":" + layer.sprite());
            var cube = new JsonObject();
            cube.add("from", corner(0));
            cube.add("to", corner(16));
            if (emissive) cube.addProperty("light_emission", 15);
            var faces = new JsonObject();
            for (String direction : FACES) {
                var face = new JsonObject();
                face.addProperty("texture", "#" + slot);
                face.addProperty("cullface", direction);
                if (layer.tint() >= 0) face.addProperty("tintindex", layer.tint());
                faces.add(direction, face);
            }
            cube.add("faces", faces);
            elements.add(cube);
        }
        textures.addProperty("particle", "#layer0");
        mask.add("textures", textures);
        mask.add("elements", elements);
        if (baseModel.isEmpty()) return mask;

        var ore = parent("minecraft:block/block");
        ore.addProperty("loader", "neoforge:composite");
        var particle = new JsonObject();
        particle.addProperty("particle", textures.get("layer0").getAsString());
        ore.add("textures", particle);
        var children = new JsonObject();
        children.add("base_stone", parent(baseModel));
        children.add("ore_texture", mask);
        ore.add("children", children);
        return ore;
    }

    private static JsonArray corner(int coordinate) {
        var point = new JsonArray(3);
        for (int i = 0; i < 3; i++) point.add(coordinate);
        return point;
    }

    static JsonObject blockState(List<String> models) {
        var variants = new JsonArray();
        for (String model : models) {
            var variant = new JsonObject();
            variant.addProperty("model", model);
            variants.add(variant);
        }
        var states = new JsonObject();
        states.add("", variants.size() == 1 ? variants.get(0) : variants);
        var result = new JsonObject();
        result.add("variants", states);
        return result;
    }

    static JsonObject item(Layout layout) {
        var model = parent("minecraft:item/generated");
        var textures = new JsonObject();
        for (var layer : layout.layers()) {
            textures.addProperty("layer" + textures.size(), Mineralogy.ID + ":" + layer.sprite());
        }
        model.add("textures", textures);
        return model;
    }

    // GT's addClientItem would assign a material tint to every slot, including hand-painted layers.
    static JsonObject clientItem(String modelId, Layout layout, String gtTint) {
        var model = new JsonObject();
        model.addProperty("type", "minecraft:model");
        model.addProperty("model", modelId);
        var tints = new JsonArray();
        for (var layer : layout.layers()) {
            var tint = new JsonObject();
            if (layer.tint() >= 0) {
                tint.addProperty("type", gtTint);
                tint.addProperty("index", layer.tint());
            } else {
                tint.addProperty("type", "minecraft:constant");
                tint.addProperty("value", 0xFFFFFF);
            }
            tints.add(tint);
        }
        model.add("tints", tints);
        var definition = new JsonObject();
        definition.add("model", model);
        return definition;
    }

    private static JsonObject parent(String id) {
        var model = new JsonObject();
        model.addProperty("parent", id);
        return model;
    }
}
