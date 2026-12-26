// SPDX-License-Identifier: LGPL-3.0-only
// Host lists derived from GregTech Odyssey's GTOCore-Main at 4c4e354d (GTOOres.java and GTOTagPrefix.java).
// GregTech Mineralogy contributors mapped the material names and layer IDs for GT8. See NOTICE.md.
package cc.aoii.mineralogy.gto;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.List;

/** Only these planets and Alfheim have their own ore prefixes. Barnarda C uses GT's ordinary stone prefix. */
public final class HostMaterials {
    private HostMaterials() {}

    /** Safe during mod construction, before materials are registered. */
    public static List<String> ids(String layer) {
        return switch (layer) {
            // BEGIN port-mineralogy
            case "alfheim" -> List.of(
                    "gtoceum_core:dragonstone", "gtoceum_core:elementium", "gtoceum_core:gaia_core",
                    "gtoceum_core:gnome_crystal", "gtoceum_core:infused_gold", "gtoceum_core:mana_diamond",
                    "gtoceum_core:manasteel", "gtoceum_core:nether_ember", "gtoceum_core:origin_core_crystal",
                    "gtoceum_core:perditio_crystal", "gtoceum_core:remnant_spirit_stone", "gtoceum_core:salamander_crystal",
                    "gtoceum_core:soul_jade_crystal", "gtoceum_core:sourcegem", "gtoceum_core:star_blood_crystal",
                    "gtoceum_core:sylph_crystal", "gtoceum_core:thaumium", "gtoceum_core:undine_crystal");
            case "ceres" -> List.of(
                    "gregtech_mineralogy:wolframite", "gtceu:bastnasite", "gtceu:bentonite",
                    "gtceu:borax", "gtceu:cassiterite", "gtceu:chalcopyrite",
                    "gtceu:glauconite_sand", "gtceu:goethite", "gtceu:gold",
                    "gtceu:grossular", "gtceu:hematite", "gtceu:lepidolite",
                    "gtceu:lithium", "gtceu:magnetite", "gtceu:malachite",
                    "gtceu:monazite", "gtceu:neodymium", "gtceu:olivine",
                    "gtceu:pentlandite", "gtceu:pyrolusite", "gtceu:realgar",
                    "gtceu:rock_salt", "gtceu:salt", "gtceu:scheelite",
                    "gtceu:soapstone", "gtceu:spessartine", "gtceu:talc",
                    "gtceu:tantalite", "gtceu:yellow_limonite", "gtceu:zeolite",
                    "gtoceum_core:ostrum");
            case "enceladus" -> List.of(
                    "gtceu:blue_topaz", "gtceu:bornite", "gtceu:chalcocite",
                    "gtceu:chalcopyrite", "gtceu:cinnabar", "gtceu:cooperite",
                    "gtceu:copper", "gtceu:galena", "gtceu:ilmenite",
                    "gtceu:iron", "gtceu:lead", "gtceu:molybdenite",
                    "gtceu:molybdenum", "gtceu:palladium", "gtceu:platinum",
                    "gtceu:powellite", "gtceu:pyrite", "gtceu:redstone",
                    "gtceu:ruby", "gtceu:silver", "gtceu:titanium",
                    "gtceu:topaz", "gtceu:wulfenite");
            case "ganymede" -> List.of(
                    "gtceu:aluminium", "gtceu:bauxite", "gtceu:beryllium",
                    "gtceu:cassiterite", "gtceu:chalcopyrite", "gtceu:cobaltite",
                    "gtceu:emerald", "gtceu:garnierite", "gtceu:glauconite_sand",
                    "gtceu:ilmenite", "gtceu:kyanite", "gtceu:mica",
                    "gtceu:nickel", "gtceu:pentlandite", "gtceu:pollucite",
                    "gtceu:realgar", "gtceu:soapstone", "gtceu:talc",
                    "gtceu:tin", "gtceu:zeolite");
            case "glacio" -> List.of(
                    "gregtech_mineralogy:wolframite", "gtceu:asbestos", "gtceu:bastnasite",
                    "gtceu:bornite", "gtceu:calcite", "gtceu:cassiterite",
                    "gtceu:cassiterite_sand", "gtceu:coal", "gtceu:cooperite",
                    "gtceu:diatomite", "gtceu:garnet_sand", "gtceu:gold",
                    "gtceu:kyanite", "gtceu:lapis", "gtceu:lazurite",
                    "gtceu:lepidolite", "gtceu:lithium", "gtceu:mica",
                    "gtceu:monazite", "gtceu:neodymium", "gtceu:oilsands",
                    "gtceu:palladium", "gtceu:platinum", "gtceu:pollucite",
                    "gtceu:pyrolusite", "gtceu:rock_salt", "gtceu:salt",
                    "gtceu:scheelite", "gtceu:sodalite", "gtceu:spodumene",
                    "gtceu:tantalite", "gtceu:tin", "gtceu:trona",
                    "gtceu:tungsten", "gtoceum_core:celestine", "gtoceum_core:ostrum",
                    "gtoceum_core:zircon");
            case "io" -> List.of(
                    "gtceu:basaltic_mineral_sand", "gtceu:bentonite", "gtceu:coal",
                    "gtceu:cooperite", "gtceu:diamond", "gtceu:fullers_earth",
                    "gtceu:glauconite_sand", "gtceu:goethite", "gtceu:granitic_mineral_sand",
                    "gtceu:graphite", "gtceu:gypsum", "gtceu:hematite",
                    "gtceu:magnetite", "gtceu:malachite", "gtceu:molybdenite",
                    "gtceu:molybdenum", "gtceu:naquadah", "gtceu:olivine",
                    "gtceu:plutonium_239", "gtceu:powellite", "gtceu:pyrite",
                    "gtceu:sphalerite", "gtceu:sulfur", "gtceu:trona",
                    "gtceu:wulfenite", "gtceu:yellow_limonite", "gtoceum_core:celestine");
            case "mars" -> List.of(
                    "gregtech_mineralogy:phosphorite", "gregtech_mineralogy:wolframite", "gtceu:alunite",
                    "gtceu:amethyst", "gtceu:apatite", "gtceu:basaltic_mineral_sand",
                    "gtceu:borax", "gtceu:bornite", "gtceu:chalcopyrite",
                    "gtceu:cooperite", "gtceu:copper", "gtceu:diatomite",
                    "gtceu:electrotine", "gtceu:fullers_earth", "gtceu:goethite",
                    "gtceu:gold", "gtceu:granitic_mineral_sand", "gtceu:gypsum",
                    "gtceu:hematite", "gtceu:iron", "gtceu:kyanite",
                    "gtceu:lepidolite", "gtceu:lithium", "gtceu:magnetite",
                    "gtceu:malachite", "gtceu:mica", "gtceu:opal",
                    "gtceu:palladium", "gtceu:platinum", "gtceu:pollucite",
                    "gtceu:pyrite", "gtceu:pyrochlore", "gtceu:red_garnet",
                    "gtceu:rock_salt", "gtceu:salt", "gtceu:saltpeter",
                    "gtceu:scheelite", "gtceu:stibnite", "gtceu:tetrahedrite",
                    "gtceu:vanadium_magnetite", "gtceu:yellow_garnet", "gtceu:yellow_limonite");
            case "mercury" -> List.of(
                    "gtceu:alunite", "gtceu:blue_topaz", "gtceu:bornite",
                    "gtceu:cassiterite", "gtceu:chalcocite", "gtceu:chalcopyrite",
                    "gtceu:cobalt", "gtceu:cobaltite", "gtceu:cooperite",
                    "gtceu:diatomite", "gtceu:electrotine", "gtceu:garnierite",
                    "gtceu:grossular", "gtceu:nickel", "gtceu:palladium",
                    "gtceu:pentlandite", "gtceu:platinum", "gtceu:pyrochlore",
                    "gtceu:pyrolusite", "gtceu:realgar", "gtceu:saltpeter",
                    "gtceu:spessartine", "gtceu:tantalite", "gtceu:topaz",
                    "gtceu:zeolite", "gtoceum_core:calorite");
            case "moon" -> List.of(
                    "gtceu:aluminium", "gtceu:asbestos", "gtceu:bastnasite",
                    "gtceu:bauxite", "gtceu:cassiterite", "gtceu:cassiterite_sand",
                    "gtceu:diatomite", "gtceu:garnet_sand", "gtceu:glauconite_sand",
                    "gtceu:gold", "gtceu:ilmenite", "gtceu:magnetite",
                    "gtceu:monazite", "gtceu:neodymium", "gtceu:pentlandite",
                    "gtceu:pitchblende", "gtceu:soapstone", "gtceu:talc",
                    "gtceu:tin", "gtceu:uraninite", "gtceu:vanadium_magnetite");
            case "pluto" -> List.of(
                    "gregtech_mineralogy:phosphorite", "gtceu:amethyst", "gtceu:apatite",
                    "gtceu:barite", "gtceu:certus_quartz", "gtceu:galena",
                    "gtceu:kyanite", "gtceu:lead", "gtceu:mica",
                    "gtceu:naquadah", "gtceu:opal", "gtceu:pitchblende",
                    "gtceu:plutonium_239", "gtceu:pollucite", "gtceu:pyrochlore",
                    "gtceu:pyrolusite", "gtceu:quartzite", "gtceu:red_garnet",
                    "gtceu:silver", "gtceu:tantalite", "gtceu:tungsten",
                    "gtceu:uraninite", "gtceu:yellow_garnet", "gtoceum_core:zircon");
            case "titan" -> List.of(
                    "gregtech_mineralogy:phosphorite", "gtceu:almandine", "gtceu:apatite",
                    "gtceu:asbestos", "gtceu:cassiterite_sand", "gtceu:chromite",
                    "gtceu:copper", "gtceu:diatomite", "gtceu:garnet_sand",
                    "gtceu:goethite", "gtceu:green_sapphire", "gtceu:hematite",
                    "gtceu:magnesite", "gtceu:magnetite", "gtceu:malachite",
                    "gtceu:pitchblende", "gtceu:pyrochlore", "gtceu:pyrope",
                    "gtceu:sapphire", "gtceu:stibnite", "gtceu:tetrahedrite",
                    "gtceu:uraninite", "gtceu:vanadium_magnetite", "gtceu:yellow_limonite",
                    "gtoceum_core:desh");
            case "venus" -> List.of(
                    "gtceu:bentonite", "gtceu:borax", "gtceu:chromite",
                    "gtceu:coal", "gtceu:diamond", "gtceu:galena",
                    "gtceu:glauconite_sand", "gtceu:goethite", "gtceu:gold",
                    "gtceu:graphite", "gtceu:hematite", "gtceu:lead",
                    "gtceu:lepidolite", "gtceu:magnesite", "gtceu:magnetite",
                    "gtceu:molybdenite", "gtceu:molybdenum", "gtceu:olivine",
                    "gtceu:powellite", "gtceu:pyrite", "gtceu:rock_salt",
                    "gtceu:salt", "gtceu:silver", "gtceu:sphalerite",
                    "gtceu:sulfur", "gtceu:vanadium_magnetite", "gtceu:wulfenite",
                    "gtceu:yellow_limonite", "gtoceum_core:desh");
            // END port-mineralogy
            default -> List.of();
        };
    }

    /** Resolve the whitelist in PostMaterialEvent, once GT and the pack have supplied all the materials. */
    public static List<Material> resolve(String layer) {
        var names = ids(layer).stream();
        if (layer.equals("moon") && VeinPack.STELLARIS.enabled()) {
            names = java.util.stream.Stream.concat(names, java.util.stream.Stream.of("gregtech_mineralogy:cheese"));
        }
        return names
                .map(name -> ResourceKey.create(GTRegistries.Keys.MATERIAL, Identifier.parse(name)))
                .map(GTRegistries.MATERIALS::getValueOrThrow)
                .toList();
    }
}
