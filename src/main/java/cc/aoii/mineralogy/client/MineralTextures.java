// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** One reload's visible sprite paths, without the namespace, textures/ prefix or .png suffix. */
final class MineralTextures {
    record Layer(String sprite, int tint) {}
    record Layout(String path, List<Layer> layers) {}

    private static final Pattern SPRITE = Pattern.compile("(block|item)/minerals/(.+)/([a-z0-9_]+)");
    private static final Pattern COMPANION = Pattern.compile("_(secondary|[0-9]+)$");
    private final Map<String, Map<String, List<Layout>>> forms = new HashMap<>();

    MineralTextures(Map<String, Integer> sources) {
        // Index once per reload so a pack containing one gem skips every unrelated GT prefix.
        for (String sprite : sources.keySet()) {
            String stem = sprite.endsWith("_overlay") ? sprite.substring(0, sprite.length() - "_overlay".length()) : sprite;
            var path = SPRITE.matcher(stem);
            if (!path.matches() || COMPANION.matcher(path.group(3)).find()) continue;
            String key = path.group(1) + "/" + path.group(3);
            var folders = forms.computeIfAbsent(key, ignored -> new HashMap<>());
            folders.computeIfAbsent(path.group(2), ignored -> collect(sources, stem));
        }
    }

    boolean has(String type, String form) {
        return forms.containsKey(type + "/" + form);
    }

    List<Layout> find(String type, List<String> scopes, String form, String host) {
        var folders = forms.get(type + "/" + form);
        if (folders == null) return List.of();
        for (String scope : scopes) {
            if (!host.isEmpty()) {
                var specific = folders.get(scope + "/hosts/" + host);
                if (specific != null) return specific;
            }
            var generic = folders.get(scope);
            if (generic != null) return generic;
        }
        return List.of();
    }

    private static List<Layout> collect(Map<String, Integer> sources, String path) {
        // A replacement owns the complete set. Never leak a lower pack's accents or extra layouts.
        int source = Math.max(sources.getOrDefault(path, -1), sources.getOrDefault(path + "_overlay", -1));
        var layouts = new ArrayList<Layout>();
        for (int index = 1; ; index++) {
            String stem = index == 1 ? path : path + "_" + index;
            var layers = new ArrayList<Layer>(3);
            if (sources.getOrDefault(stem, -1) == source) {
                layers.add(new Layer(stem, 0));
                if (sources.getOrDefault(stem + "_secondary", -1) == source) {
                    layers.add(new Layer(stem + "_secondary", 1));
                }
            }
            if (sources.getOrDefault(stem + "_overlay", -1) == source) {
                layers.add(new Layer(stem + "_overlay", -1));
            }
            if (layers.isEmpty()) break;
            layouts.add(new Layout(stem, List.copyOf(layers)));
            if (path.startsWith("item/")) break;
        }
        return List.copyOf(layouts);
    }
}
