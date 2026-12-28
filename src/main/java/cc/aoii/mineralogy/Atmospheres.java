// SPDX-License-Identifier: LGPL-3.0-only
// Surface and orbit yields adapted from GregTech CEu and GTOCore-Main 4c4e354d, data/recipe/classified.
// Copyright GregTech Odyssey. Core binds the optional dimensions and collectors.
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.level.Level;

import java.util.List;

/** Sources live beside the deposits. A new collecting machine can consume the same atmospheric catalog. */
public final class Atmospheres {
    private Atmospheres() {}

    public enum Site { EARTH, NETHER, END, VOID, FLAT, BARNARDA_C, IO, GANYMEDE, GLACIO }
    public enum Sample { AIR, NETHER_AIR, ENDER_AIR, BARNARDA, JUPITER, GLACIO }

    public record Collection(String name, Site site, Sample sample, int circuit, boolean liquid,
                             int amount, int power, int ticks) {}

    private static Collection surface(String name, Site site, Sample sample, int circuit, int amount, int power) {
        return new Collection(name, site, sample, circuit, false, amount, power, 20);
    }

    private static Collection remote(int index, Site site, Sample sample, boolean liquid, int power) {
        return new Collection(Integer.toString(index), site, sample, liquid ? 0 : 1, liquid,
                100_000, power, liquid ? 2000 : 200);
    }

    private static Collection orbit(int circuit, Site site, Sample sample, boolean liquid, int power) {
        return new Collection(circuit == 7 ? "bnd" : Integer.toString(circuit), site, sample, circuit, liquid,
                256_000, power * 16, liquid ? 160 : 40);
    }

    public static final List<Collection> SURFACE = List.of(
            surface("void", Site.VOID, Sample.AIR, 4, 10_000, 16),
            surface("flat", Site.FLAT, Sample.AIR, 5, 10_000, 16),
            surface("barnarda_c", Site.BARNARDA_C, Sample.BARNARDA, 6, 10_000, 1024),
            surface("jupiter_air", Site.IO, Sample.JUPITER, 7, 1000, 16),
            surface("jupiter_air2", Site.GANYMEDE, Sample.JUPITER, 8, 1000, 16),
            surface("glacial_air", Site.GLACIO, Sample.GLACIO, 9, 1000, 16));

    public static final List<Collection> REMOTE = List.of(
            remote(1, Site.EARTH, Sample.AIR, false, 120),
            remote(2, Site.NETHER, Sample.NETHER_AIR, false, 480),
            remote(3, Site.END, Sample.ENDER_AIR, false, 1920),
            remote(4, Site.EARTH, Sample.AIR, true, 480),
            remote(5, Site.NETHER, Sample.NETHER_AIR, true, 1920),
            remote(6, Site.END, Sample.ENDER_AIR, true, 7680));

    public static final List<Collection> ORBIT = List.of(
            orbit(1, Site.EARTH, Sample.AIR, false, 120),
            orbit(2, Site.EARTH, Sample.ENDER_AIR, false, 1920),
            orbit(3, Site.EARTH, Sample.NETHER_AIR, false, 480),
            orbit(4, Site.EARTH, Sample.NETHER_AIR, true, 7680),
            orbit(5, Site.EARTH, Sample.AIR, true, 1920),
            orbit(6, Site.EARTH, Sample.ENDER_AIR, true, 30720),
            orbit(7, Site.BARNARDA_C, Sample.BARNARDA, false, 122880),
            orbit(8, Site.IO, Sample.JUPITER, true, 30720),
            orbit(9, Site.IO, Sample.JUPITER, false, 7680),
            orbit(10, Site.GANYMEDE, Sample.JUPITER, true, 30720),
            orbit(11, Site.GANYMEDE, Sample.JUPITER, false, 7680),
            orbit(12, Site.GLACIO, Sample.GLACIO, true, 30720),
            orbit(13, Site.GLACIO, Sample.GLACIO, false, 7680));

    static void baseRecipes(RecipeOutput output) {
        var type = GTRecipeTypes.GAS_COLLECTOR_RECIPES;
        type.recipeBuilder("air").circuitMeta(1).outputFluids(GTMaterials.Air.getFluid(10_000))
                .dimension(Level.OVERWORLD).duration(200).EUt(16).save(output);
        type.recipeBuilder("nether_air").circuitMeta(2).outputFluids(GTMaterials.NetherAir.getFluid(10_000))
                .dimension(Level.NETHER).duration(200).EUt(64).save(output);
        type.recipeBuilder("ender_air").circuitMeta(3).outputFluids(GTMaterials.EnderAir.getFluid(10_000))
                .dimension(Level.END).duration(200).EUt(256).save(output);
    }
}
