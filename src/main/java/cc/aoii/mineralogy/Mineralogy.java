// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import cc.aoii.mineralogy.gto.VeinPack;
import com.gregtechceu.gtceu.api.data.worldgen.generator.VeinGenerator.VeinGeneratorType;
import com.gregtechceu.gtceu.api.data.worldgen.ores.OreGenerationProvider;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.mojang.serialization.MapCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod(Mineralogy.ID)
public final class Mineralogy {
    public static final String ID = "gregtech_mineralogy";

    public Mineralogy(IEventBus bus) {
        Minerals.register(bus);
        NativeLayer.register(bus);
        OreStrata.register(bus);
        if (VeinPack.STELLARIS.enabled()) MoonCheese.register(bus);

        var generators = DeferredRegister.<VeinGeneratorType<?>>create(GTRegistries.Keys.VEIN_GENERATOR, ID);
        generators.register("dike", () -> CenteredDike.TYPE);
        generators.register("deposit", () -> DepositGenerator.TYPE);
        generators.register("seam", () -> SeamGenerator.TYPE);
        generators.register(bus);

        var modifiers = DeferredRegister.<MapCodec<? extends BiomeModifier>>create(
                NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, ID);
        modifiers.register("ore_placements", () -> OrePlacements.CODEC);
        modifiers.register(bus);

        var conditions = DeferredRegister.<MapCodec<? extends ICondition>>create(
                NeoForgeRegistries.Keys.CONDITION_CODECS, ID);
        conditions.register("replace_vanilla_ores", () -> OrePlacements.ReplaceVanilla.CODEC);
        conditions.register(bus);
        bus.addListener(Mineralogy::setup);
    }

    private static void setup(FMLCommonSetupEvent event) {
        if (!(OreGenerationProvider.get() instanceof MineralogyAddon)) {
            throw new IllegalStateException("GregTech did not install the Mineralogy ore provider");
        }
        OreHosts.checkAliases();
    }
}
