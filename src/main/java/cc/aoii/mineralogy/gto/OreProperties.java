// SPDX-License-Identifier: LGPL-3.0-only
// Ported from GregTech Odyssey, GTOCore-Main at 4c4e354d, GTMaterialExtend.java and MaterialIgnored.java.
// Keep GT8's existing ore properties and apply the original byproducts through its holder API. See NOTICE.md.
package cc.aoii.mineralogy.gto;

import cc.aoii.mineralogy.Mineralogy;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.OreProperty;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import static com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey.ORE;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

/** Applied at the two original PostMaterialEvent priorities when the pack supplies its processing materials. */
public final class OreProperties {
    private OreProperties() {}

    private static OreProperty ore(MaterialRegistryEntry material, OreProperty fallback) {
        if (!material.hasProperty(ORE)) material.setProperty(ORE, fallback);
        return material.getPropertyOrThrow(ORE);
    }

    private static OreProperty specimen(String name) {
        var id = Identifier.fromNamespaceAndPath(Mineralogy.ID, name);
        return GTRegistries.MATERIALS.getValueOrThrow(ResourceKey.create(GTRegistries.Keys.MATERIAL, id))
                .getPropertyOrThrow(ORE);
    }

    public static void extend(MaterialRegistryEntry oxide, MaterialRegistryEntry palladiumMetal,
                              MaterialRegistryEntry platinumMetal) {
        ore(Tellurium, new OreProperty());
        ore(Rubidium, new OreProperty()).setOreByProducts(Caesium, Potassium, Sodium);
        ore(Titanium, new OreProperty()).setOreByProducts(Aluminium, Iron);
        ore(Tungsten, new OreProperty()).setOreByProducts(Lithium, Calcium);
        ore(Indium, new OreProperty()).setOreByProducts(Aluminium, Zinc);
        ore(Borax, new OreProperty(2, 1, false)).setOreByProducts(Lithium, Boron);
        ore(NaquadahEnriched, new OreProperty()).setOreByProducts(Naquadah, Sulfur);
        // Core supplies dust forms for both elements. Keep lepidolite's existing crushing byproducts.
        Lepidolite.getPropertyOrThrow(ORE).setSeparatedInto(Rubidium);
        specimen("sylvanite").setOreByProducts(Silver, Gold, Tellurium);
        specimen("calaverite").setOreByProducts(Gold, Tellurium);
        Naquadah.getPropertyOrThrow(ORE).setOreByProducts(oxide);
        Palladium.getPropertyOrThrow(ORE).setOreByProducts(palladiumMetal);
        Cooperite.getPropertyOrThrow(ORE).setOreByProducts(Nickel, Nickel, Cobalt, palladiumMetal);
        Nickel.getPropertyOrThrow(ORE).setOreByProducts(Cobalt, Iron, platinumMetal);
    }

    public static void processing(MaterialRegistryEntry refinedSamarium, MaterialRegistryEntry gaiaCore,
                                  MaterialRegistryEntry perditio, MaterialRegistryEntry ember,
                                  MaterialRegistryEntry gaia, MaterialRegistryEntry ciphers, MaterialRegistryEntry undine) {
        Bastnasite.getPropertyOrThrow(ORE).setOreByProducts(Neodymium, Monazite);
        Redstone.getPropertyOrThrow(ORE).setOreByProducts(Cinnabar, Ruby, Glowstone);
        Neodymium.getPropertyOrThrow(ORE).setOreByProducts(refinedSamarium);
        Monazite.getPropertyOrThrow(ORE).setOreByProducts(Thorium, Neodymium, Bastnasite);
        var core = gaiaCore.getPropertyOrThrow(ORE);
        core.setOreByProducts(perditio, ember, ember, gaia);
        core.setWashedIn(ciphers, 500);
        var nether = ember.getPropertyOrThrow(ORE);
        nether.setOreByProducts(perditio, gaiaCore, gaiaCore, NetherStar);
        nether.setWashedIn(undine, 500);
    }
}
