// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import cc.aoii.mineralogy.gto.OreLayers;
import cc.aoii.mineralogy.gto.VeinPack;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.data.worldgen.IWorldGenLayer;
import com.gregtechceu.gtceu.api.data.worldgen.SimpleWorldGenLayer;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Set;

/** Native ores keep their individual target predicates. Mixed veins also test each GT host explicitly. */
public final class NativeLayer extends SimpleWorldGenLayer {
    private NativeLayer(Identifier id, ResourceKey<Level> dimension) {
        super(id, () -> AlwaysTrueTest.INSTANCE, Set.of(dimension));
    }

    static void register(IEventBus bus) {
        var layers = DeferredRegister.<IWorldGenLayer>create(GTRegistries.Keys.WORLD_GEN_LAYER, Mineralogy.ID);
        layers.register("nether_debris", id -> new NativeLayer(id, Level.NETHER));
        if (ModList.get().isLoaded("masterfulbotany")) {
            layers.register("alfheim", id -> new NativeLayer(id, dimension("masterfulbotany:alfheim")));
        }
        if (VeinPack.STELLARIS.enabled()) {
            layers.register("titanium", id -> new NativeLayer(id, Level.OVERWORLD));
            layers.register("moon", id -> new NativeLayer(id, dimension("stellaris:moon")));
        }
        if (ModList.get().isLoaded("world_of_silence")) {
            var owner = GTRegistrate.create(Mineralogy.ID);
            OreLayers.prefix(owner, Identifier.parse("world_of_silence:sculkstone"), "sculkstone", "Sculkstone",
                    Identifier.parse("world_of_silence:block/x-ray"));
            OreLayers.prefix(owner, Identifier.parse("world_of_silence:echo_slade"), "echo_slade", "Echo Slade",
                    Identifier.parse("world_of_silence:block/echo_slade"));
            var otherside = dimension("world_of_silence:otherside");
            layers.register("echo_slade", id -> new NativeLayer(id, otherside));
            layers.register("sculkstone", id -> new NativeLayer(id, otherside));
            layers.register("upper_sculkstone", id -> new NativeLayer(id, otherside));
        }
        layers.register(bus);
    }

    private static ResourceKey<Level> dimension(String name) {
        return ResourceKey.create(Registries.DIMENSION, Identifier.parse(name));
    }
}
