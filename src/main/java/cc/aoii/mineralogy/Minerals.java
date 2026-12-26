// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.data.chemical.material.event.PostMaterialEvent;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import net.minecraft.data.recipes.RecipeOutput;
import net.neoforged.bus.api.IEventBus;

import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey.ORE;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.CHEMICAL_BATH_RECIPES;

/** Deposits with processing routes. Core uses these entries for its miners as well. */
public final class Minerals {
    private static final GTRegistrate OWNER = GTRegistrate.create(Mineralogy.ID);

    // Model equal parts ferberite and hübnerite for batch arithmetic.
    public static final MaterialRegistryEntry WOLFRAMITE = OWNER.material("wolframite", b -> b
            .dust(3).ore().oreByproducts(Manganese, Silver, Lithium).washedIn(Mercury)
            .color(0x514442).secondaryColor(0xb49c79).iconSet(METALLIC)
            .components(Iron, 1, Manganese, 1, Tungsten, 2, Oxygen, 8)
            .formula("(Fe,Mn)WO4", true).flags(DISABLE_DECOMPOSITION));

    // Four parts rock recover the previous three parts phosphate and one part calcite.
    public static final MaterialRegistryEntry PHOSPHORITE = OWNER.material("phosphorite", b -> b
            .dust().ore(4, 1).oreByproducts(Apatite, Phosphate, Pyrochlore)
            .color(0xb4a887).secondaryColor(0x75685c).iconSet(ROUGH)
            .components(TricalciumPhosphate, 3, Calcite, 1)
            .flags(NO_SMASHING, NO_SMELTING, DECOMPOSITION_BY_CENTRIFUGING));

    private static final MaterialRegistryEntry MANGANESE_CHLORIDE = OWNER.material("manganese_ii_chloride", b -> b
            .dust().color(0xf6cecf).iconSet(FINE).components(Manganese, 1, Chlorine, 2));

    private Minerals() {}

    static void register(IEventBus bus) {
        new Specimens(OWNER).register();
        bus.addListener((PostMaterialEvent event) -> {
            // Keep the industrial dusts and their recipes. Only the deposits have ore forms.
            Tungstate.removeProperty(ORE);
            TricalciumPhosphate.removeProperty(ORE);
            MineralCatalog.linkProcessing();
        });
    }

    static void recipes(RecipeOutput output) {
        // Two tungsten units per batch, at the same cost per unit as GT's scheelite bath.
        CHEMICAL_BATH_RECIPES.recipeBuilder(OWNER.makeResourceLocation("tungstic_acid_from_wolframite"))
                .inputItems(dust, WOLFRAMITE, 12)
                .inputFluids(HydrochloricAcid.getFluid(4000))
                .outputItems(dust, TungsticAcid, 14)
                .outputItems(dust, MANGANESE_CHLORIDE, 3)
                .outputFluids(Iron2Chloride.getFluid(1000))
                .duration(420).EUt(960).save(output);
    }
}
