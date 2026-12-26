// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import cc.aoii.mineralogy.gto.VeinPack;
import com.google.gson.Gson;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** A classification can describe an existing GT/Core material without changing its processing. */
public final class MineralCatalog {
    /** Artwork folders are ordered from the exact mineral to the catalog-wide fallback. */
    public record Entry(String section, String kind, @Nullable String parent, String processing, List<String> artwork) {
        public Entry {
            artwork = List.copyOf(artwork);
        }
    }

    /** A possible collectible in the built-in catalog, separate from a guaranteed mineral band. */
    public record Pocket(String profile, String vein, int oneIn, int minBlocks, int maxBlocks) {}

    private record Catalog(Map<String, Entry> minerals, Map<String, List<String>> groups,
                           Map<String, List<String>> families, Set<String> managed,
                           Map<String, Map<String, Set<String>>> hosts, Map<String, List<Pocket>> pockets) {}

    private static final Catalog DATA = read();
    private static final Set<String> SPECIMENS = new HashSet<>();
    private static final Set<Identifier> COLLECTIBLES = new HashSet<>();

    private MineralCatalog() {}

    private static Catalog read() {
        var source = MineralCatalog.class.getResourceAsStream("/META-INF/mineralogy/catalog.json");
        try (var reader = new InputStreamReader(Objects.requireNonNull(source, "Mineralogy catalog"),
                StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, Catalog.class);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load Mineralogy catalog", e);
        }
    }

    static void specimen(String name) {
        String id = Mineralogy.ID + ":" + name;
        if (!DATA.minerals.containsKey(id) || !SPECIMENS.add(id)) {
            throw new IllegalArgumentException("Unclassified or duplicate specimen " + id);
        }
    }

    static void linkProcessing() {
        DATA.pockets.forEach((id, places) -> {
            if (places.stream().anyMatch(place -> enabled(place.profile()))) COLLECTIBLES.add(Identifier.parse(id));
        });
        for (var id : SPECIMENS) {
            COLLECTIBLES.add(Identifier.parse(id));
            var root = DATA.minerals.get(id).processing;
            if (id.equals(root)) continue;
            var material = Objects.requireNonNull(GTRegistries.MATERIALS.getValue(Identifier.parse(id)), id);
            var parent = Objects.requireNonNull(GTRegistries.MATERIALS.getValue(Identifier.parse(root)), root);
            material.inheritOreProcessing(parent);
        }
    }

    public static @Nullable Entry entry(Material material) {
        return DATA.minerals.get(material.getResourceLocation().toString());
    }

    public static boolean isSpecimen(Material material) {
        return SPECIMENS.contains(material.getResourceLocation().toString());
    }

    /** Hot path during world generation and live surveys. No per-block strings or pocket lists. */
    public static boolean isCollectible(Material material) {
        return COLLECTIBLES.contains(material.getResourceLocation());
    }

    /** Includes subgroups and their varieties. Empty groups have no placeholder material. */
    public static List<Material> group(String name) {
        return resolve(DATA.groups.getOrDefault(name, List.of()));
    }

    /** Includes the given parent. Processing overrides remain members for opt-in recipes. */
    public static List<Material> family(Material parent) {
        String id = parent.getResourceLocation().toString();
        return resolve(DATA.families.getOrDefault(id, List.of(id)));
    }

    private static List<Material> resolve(List<String> ids) {
        return ids.stream().map(Identifier::parse).map(GTRegistries.MATERIALS::getValue)
                .filter(Objects::nonNull).toList();
    }

    public static List<Pocket> pockets(Material material) {
        var places = DATA.pockets.get(material.getResourceLocation().toString());
        return places == null ? List.of() : places.stream().filter(p -> enabled(p.profile())).toList();
    }

    private static boolean enabled(String profile) {
        return profile.equals("base") || VeinPack.valueOf(profile.toUpperCase(Locale.ROOT)).enabled();
    }

    public static boolean manages(String host) {
        return DATA.managed.contains(host);
    }

    /** Works before material registration. Only include enabled packs in the block inventory. */
    public static Set<String> ores(String host) {
        var result = new HashSet<String>();
        DATA.hosts.forEach((profile, hosts) -> {
            if (enabled(profile)) {
                result.addAll(hosts.getOrDefault(host, Set.of()));
            }
        });
        return Set.copyOf(result);
    }
}
