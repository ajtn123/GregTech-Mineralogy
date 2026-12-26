// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.data.worldgen.ores.OreGenerationProvider.OreFactories;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Pack rules are declared during PostMaterialEvent and frozen before GregTech registers ore blocks. */
public final class OreHosts {
    private static final Set<TagPrefix> restricted = new HashSet<>();
    private static final Map<BlockState, TagPrefix> aliases = new HashMap<>();
    private static final Map<Identifier, TagPrefix> deferred = new HashMap<>();
    private static volatile Map<BlockState, TagPrefix> resolved = Map.of();
    private static boolean frozen;

    private OreHosts() {}

    /** Restrict this host without removing the material's standard ore or processing forms. */
    public static void restrict(TagPrefix host, Collection<Material> materials) {
        checkHost(host);
        var allowed = Set.copyOf(materials);
        if (!restricted.add(host)) throw new IllegalStateException("Duplicate ore restriction for " + host.name);
        // Prefix tags and recipes must see the same exclusions as the block registrar.
        for (var material : GTRegistries.MATERIALS) {
            if (!allowed.contains(material)) host.setIgnored(material);
        }
    }

    /** Map one extra state. Layer targets still decide where the resulting ore can be placed. */
    public static void alias(BlockState state, TagPrefix host) {
        checkHost(host);
        putAlias(state, host);
    }

    /** Resolve a mod block's default state after block registration. */
    public static void alias(Identifier block, TagPrefix host) {
        checkHost(host);
        if (deferred.putIfAbsent(block, host) != null) {
            throw new IllegalArgumentException("Duplicate ore host for " + block);
        }
    }

    private static void putAlias(BlockState state, TagPrefix host) {
        if (state.isAir()) throw new IllegalArgumentException("Air cannot host ores");
        var previous = aliases.putIfAbsent(state, host);
        if (previous != null) {
            throw new IllegalArgumentException("Conflicting ore hosts for " + state + ": " +
                    previous.name + " and " + host.name);
        }
    }

    private static void checkHost(TagPrefix host) {
        if (frozen) throw new IllegalStateException("Ore blocks are already registering");
        if (!TagPrefix.ORES.containsKey(host)) throw new IllegalArgumentException("Unknown ore host " + host.name);
    }

    /** Canonical host suppliers can be read once all block registry events have completed. */
    static void checkAliases() {
        deferred.forEach((id, host) -> putAlias(BuiltInRegistries.BLOCK.getValue(id).defaultBlockState(), host));
        if (aliases.isEmpty()) return;
        TagPrefix.ORES.forEach((prefix, type) -> {
            var state = type.stoneType().get();
            if (aliases.containsKey(state)) {
                throw new IllegalStateException("Ore host alias for " + state + " overlaps " + prefix.name);
            }
        });
        resolved = Map.copyOf(aliases);
    }

    static @Nullable TagPrefix extraHost(BlockState state) {
        return resolved.get(state);
    }

    record Host(Set<Material> materials, OreFactories factories) {}

    record Catalog(Map<TagPrefix, Host> hosts, Set<Material> indicators) {}

    static Catalog freeze() {
        frozen = true;
        var materials = new HashSet<Material>();
        for (var material : GTRegistries.MATERIALS) {
            if (material.hasProperty(PropertyKey.ORE)) materials.add(material);
        }
        var hosts = new HashMap<TagPrefix, Host>();
        for (var prefix : TagPrefix.ORES.keySet()) {
            var allowed = new HashSet<>(materials);
            allowed.removeIf(prefix::isIgnored);
            var factories = new OreFactories(prefix.blockConstructor(), prefix.blockItemConstructor());
            hosts.put(prefix, new Host(Set.copyOf(allowed), factories));
        }
        materials.removeIf(TagPrefix.surfaceRock::isIgnored);
        return new Catalog(Map.copyOf(hosts), Set.copyOf(materials));
    }
}
