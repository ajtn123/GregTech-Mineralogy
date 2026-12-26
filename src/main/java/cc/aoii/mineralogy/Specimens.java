// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.data.chemical.material.MaterialBuilder;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import net.minecraft.core.Holder;

import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.surfaceRock;

/** Visuals and item forms. Classification, processing ancestry and groups live in the mineral catalog. */
record Specimens(GTRegistrate owner) {
    private static MaterialBuilder oreForms(MaterialBuilder builder, int color, Holder<MaterialIconSet> icon) {
        return builder.ore().color(color).iconSet(icon).ignoredTagPrefixes(surfaceRock);
    }

    private void dust(String id, int color, Holder<MaterialIconSet> icon) {
        MineralCatalog.specimen(id);
        owner.material(id, builder -> oreForms(builder.dust(), color, icon));
    }

    private void gem(String id, int color, Holder<MaterialIconSet> icon) {
        MineralCatalog.specimen(id);
        owner.material(id, builder -> oreForms(builder.gem(), color, icon));
    }

    private void gem(String id, int core, Holder<MaterialIconSet> icon, int rim) {
        MineralCatalog.specimen(id);
        owner.material(id, builder -> oreForms(builder.gem(), core, icon).secondaryColor(rim));
    }

    void register() {
        // Native elements
        dust("kamacite", 0x989fa8, METALLIC);
        gem("moissanite", 0xdceff4, DIAMOND);
        dust("taenite", 0xc4c4b6, SHINY);

        // Phosphides
        dust("schreibersite", 0xc7aa7b, METALLIC);

        // Sulfides & sulfosalts
        dust("acanthite", 0x605d64, METALLIC);
        dust("alabandite", 0x61554b, DULL);
        dust("argentite", 0x96989b, SHINY);
        dust("arsenopyrite", 0xc6c3a7, METALLIC);
        dust("bismuthinite", 0x8d918b, METALLIC);
        dust("bournonite", 0x888892, SHINY);
        dust("calaverite", 0xc4b37f, METALLIC);
        dust("covellite", 0x294c99, SHINY);
        dust("cubanite", 0x9c793e, METALLIC);
        dust("digenite", 0x49637c, DULL);
        dust("enargite", 0x4e484c, METALLIC);
        dust("greenockite", 0xe3a822, FINE);
        dust("marcasite", 0xddc89e, SHINY);
        dust("millerite", 0xd9b251, METALLIC);
        dust("nickeline", 0xc98566, METALLIC);
        dust("orpiment", 0xf0bf13, FINE);
        gem("proustite", 0xdf4234, RUBY);
        gem("pyrargyrite", 0x812d43, RUBY);
        dust("pyrrhotite", 0x896849, METALLIC);
        dust("stannite", 0x63594a, DULL);
        dust("sylvanite", 0xb6bbad, SHINY);
        dust("troilite", 0x997543, DULL);
        dust("wurtzite", 0xb06732, ROUGH);

        // Oxides & hydroxides
        gem("anatase", 0x47526e, GEM_VERTICAL);
        dust("baddeleyite", 0x937453, ROUGH);
        dust("boehmite", 0xd1c5a8, FINE);
        gem("brookite", 0x9e4c31, GEM_HORIZONTAL);
        dust("brucite", 0xb9d6c8, FINE);
        dust("bunsenite", 0x536948, DULL);
        gem("chrysoberyl", 0xc8dc58, GEM_HORIZONTAL);
        dust("columbite_fe", 0x494857, METALLIC);
        gem("corundum", 0x9ba8bd, GEM_VERTICAL);
        gem("cuprite", 0xb72735, RUBY);
        gem("diaspore", 0xd1d298, GEM_VERTICAL);
        dust("franklinite", 0x3a2e39, METALLIC);
        dust("gibbsite", 0xe6e2d7, FINE);
        dust("hausmannite", 0x504744, METALLIC);
        dust("lepidocrocite", 0xa95332, ROUGH);
        dust("litharge", 0xe4733c, FINE);
        gem("painite", 0x863431, GEM_VERTICAL);
        dust("periclase", 0xc9d3b3, FINE);
        dust("perovskite", 0x705642, METALLIC);
        gem("spinel", 0xc9477b, DIAMOND);
        gem("taaffeite", 0xc298ea, DIAMOND);
        dust("tenorite", 0x393738, DULL);

        // Silica & quartz
        gem("coesite", 0xc3bcce, GLASS);
        dust("cristobalite", 0xe6dccd, FINE);
        gem("quartz", 0xeceef1, QUARTZ);
        gem("stishovite", 0xc6ccd6, GEM_VERTICAL);
        dust("tridymite", 0xf3e8d9, ROUGH);

        // Halides
        dust("atacamite", 0x319452, ROUGH);
        dust("carnallite", 0xfab39b, FINE);
        dust("chlorargyrite", 0xc6b889, DULL);
        dust("sal_ammoniac", 0xeae6bd, FINE);

        // Carbonates
        dust("ankerite", 0xb59b71, ROUGH);
        gem("aragonite", 0xf4d5a5, GEM_VERTICAL);
        gem("azurite", 0x1f4ebd, LAPIS);
        gem("cerussite", 0xd5cdb8, GEM_HORIZONTAL);
        dust("dolomite", 0xd9c2b9, ROUGH);
        dust("hydrozincite", 0xe5edee, FINE);
        gem("rhodochrosite", 0xe0849a, OPAL);
        dust("siderite", 0x9e6d40, DULL);
        gem("smithsonite", 0x73c5bf, OPAL);
        dust("strontianite", 0xd5deae, ROUGH);
        dust("witherite", 0xf1e7c7, FINE);

        // Nitrates
        dust("nitratine", 0xeae7cd, FINE);

        // Borates
        dust("colemanite", 0xe7e4d5, ROUGH);
        gem("kernite", 0xc4d3d4, GLASS);
        dust("ulexite", 0xf3f4ec, FINE);

        // Sulfates
        gem("anglesite", 0xf4df83, DIAMOND);
        dust("anhydrite", 0xa7b6ca, ROUGH);
        dust("brochantite", 0x398e72, ROUGH);
        gem("chalcanthite", 0x246dee, GEM_VERTICAL);
        dust("epsomite", 0xecf6f8, FINE);
        dust("jarosite", 0xcd963b, ROUGH);
        dust("kieserite", 0xcdd2be, FINE);
        dust("melanterite", 0x7bb8a1, FINE);
        dust("polyhalite", 0xd49b8d, ROUGH);
        dust("thenardite", 0xf8f4e8, FINE);

        // Chromates
        gem("crocoite", 0xf45821, GEM_VERTICAL);

        // Phosphates & allies
        gem("adamite", 0xb4d942, GEM_HORIZONTAL);
        gem("amblygonite", 0xe4db9b, GEM_HORIZONTAL);
        dust("autunite", 0xd5e92c, RADIOACTIVE);
        dust("carnotite", 0xead122, RADIOACTIVE);
        gem("chlorapatite", 0x9cc878, GEM_VERTICAL);
        dust("erythrite", 0xcc5183, ROUGH);
        gem("fluorapatite", 0x46babe, GEM_VERTICAL);
        gem("mimetite", 0xe7ad2f, GEM_VERTICAL);
        dust("monazite_ce", 0xb06427, ROUGH);
        gem("pyromorphite", 0x92b832, GEM_VERTICAL);
        gem("scorodite", 0x6ba399, GEM_HORIZONTAL);
        gem("turquoise", 0x34caba, OPAL);
        gem("vanadinite", 0xdf4932, GEM_HORIZONTAL);
        gem("variscite", 0x75ce9e, OPAL);
        gem("vivianite", 0x30717c, GEM_VERTICAL);
        dust("wavellite", 0x90bd66, ROUGH);
        gem("xenotime_y", 0xa77646, GEM_VERTICAL);

        // Tungstates & molybdates
        dust("ferberite", 0x3a3738, METALLIC);
        dust("hubnerite", 0x814332, SHINY);
        gem("stolzite", 0xd4a755, GEM_HORIZONTAL);

        // Island silicates
        gem("andalusite", 0xa37555, GEM_VERTICAL);
        gem("dumortierite", 0x4b609a, LAPIS);
        dust("fayalite", 0x806136, ROUGH);
        gem("forsterite", 0xacc86e, GEM_HORIZONTAL);
        gem("grandidierite", 0x20bbae, GEM_VERTICAL);
        gem("sillimanite", 0xceb693, GEM_VERTICAL);
        dust("staurolite", 0x81513d, ROUGH);
        gem("titanite", 0xa19b3b, GEM_HORIZONTAL);
        gem("willemite", 0x88c358, GEM_VERTICAL);

        // Paired silicates
        dust("allanite_ce", 0x574a3e, DULL);
        gem("danburite", 0xf3ddd5, GEM_VERTICAL);
        gem("epidote", 0x719430, GEM_VERTICAL);
        gem("hemimorphite", 0x75c7d9, OPAL);
        gem("vesuvianite", 0x9db448, GEM_VERTICAL);
        dust("zoisite", 0x909b7e, ROUGH);

        // Ring silicates
        gem("benitoite", 0x427fee, DIAMOND);
        gem("beryl", 0xa2d7ac, EMERALD);
        gem("cordierite", 0x5965ae, GEM_HORIZONTAL);
        gem("dioptase", 0x10b995, EMERALD);
        gem("dravite", 0x8b5337, GEM_VERTICAL);
        gem("elbaite", 0x46bf8a, GEM_VERTICAL);
        gem("schorl", 0x353743, GEM_VERTICAL);
        gem("sugilite", 0x914db7, OPAL);

        // Chain silicates
        dust("actinolite", 0x5c926d, ROUGH);
        gem("aegirine", 0x294839, GEM_VERTICAL);
        dust("anthophyllite", 0xa08c72, ROUGH);
        dust("augite", 0x434c42, DULL);
        gem("diopside", 0x58b541, EMERALD);
        gem("enstatite", 0x918763, GEM_VERTICAL);
        dust("glaucophane", 0x55628a, ROUGH);
        dust("hedenbergite", 0x314c37, ROUGH);
        gem("jadeite", 0x40c17f, OPAL);
        dust("magnesio_hornblende", 0x344b42, ROUGH);
        dust("pectolite", 0xdce9db, ROUGH);
        dust("pigeonite", 0x887456, DULL);
        gem("rhodonite", 0xe2778a, OPAL);
        dust("riebeckite", 0x424962, DULL);
        gem("tremolite", 0xcaead4, GEM_VERTICAL);
        dust("wollastonite", 0xe2dfda, FINE);

        // Sheet silicates
        dust("annite", 0x443832, SHINY);
        dust("antigorite", 0x779f54, ROUGH);
        gem("cavansite", 0x008ae5, GEM_VERTICAL);
        gem("chrysocolla", 0x33aeac, OPAL);
        dust("chrysotile", 0xb0c587, ROUGH);
        dust("clinochlore", 0x659973, SHINY);
        dust("glauconite", 0x638056, SAND);
        dust("halloysite", 0xe2d3bc, FINE);
        dust("kaolinite", 0xf0ebe1, FINE);
        dust("lizardite", 0xa2b95e, ROUGH);
        dust("montmorillonite", 0xbba78b, FINE);
        dust("muscovite", 0xe0d8be, SHINY);
        dust("palygorskite", 0xd8c4a2, FINE);
        gem("petalite", 0xe3d3de, GEM_VERTICAL);
        dust("phlogopite", 0xb3864f, SHINY);
        gem("prehnite", 0xb0d877, OPAL);
        dust("pyrophyllite", 0xd6d5ac, ROUGH);
        dust("sepiolite", 0xe5d6b1, FINE);
        dust("vermiculite", 0xa9834e, ROUGH);

        // Framework silicates
        dust("albite", 0xe8edf6, ROUGH);
        gem("analcime", 0xe5d5cf, GLASS);
        dust("anorthite", 0xc0c2be, ROUGH);
        gem("labradorite", 0x477b94, OPAL);
        dust("leucite", 0xcccbc5, ROUGH);
        dust("microcline", 0xd5a094, ROUGH);
        dust("mordenite", 0xe8dfca, FINE);
        gem("natrolite", 0xdce5ea, GEM_VERTICAL);
        dust("nepheline", 0xbdb6ab, ROUGH);
        dust("orthoclase", 0xe6b89a, ROUGH);
        gem("sanidine", 0xd6c6b5, GLASS);

        // Varieties
        gem("carbonado", 0x474451, DIAMOND);
        gem("alexandrite", 0x198d75, EMERALD);
        gem("cobalt_bearing_spinel", 0x2254cb, DIAMOND);
        gem("agate", 0xc18767, OPAL);
        gem("ametrine", 0xba77e2, QUARTZ);
        gem("carnelian", 0xe3592d, OPAL);
        gem("cats_eye", 0xc6af40, OPAL);
        gem("chalcedony", 0x9aaed4, OPAL);
        gem("chrysoprase", 0x66d994, OPAL);
        gem("citrine", 0xf2b932, QUARTZ);
        gem("milky_quartz", 0xfffff5, QUARTZ);
        gem("moss_agate", 0x567660, OPAL);
        gem("onyx", 0x292631, OPAL);
        gem("rose_quartz", 0xf2accc, QUARTZ);
        gem("sardonyx", 0x9a472c, OPAL);
        gem("tigers_eye", 0xce8b2f, OPAL);
        gem("desert_rose", 0xd8a578, GEM_HORIZONTAL);
        gem("hokutolite", 0xc6ac84, GEM_HORIZONTAL);
        gem("selenite", 0xeffbff, GEM_VERTICAL);
        gem("demantoid", 0x69da3f, DIAMOND);
        gem("peridot", 0xb5dc2c, GEM_HORIZONTAL);
        gem("tsavorite", 0x31c75b, EMERALD);
        gem("tanzanite", 0x6854c7, GEM_VERTICAL);
        gem("aquamarine", 0x70d5f3, EMERALD);
        gem("heliodor", 0xffd158, EMERALD);
        gem("morganite", 0xf9bac2, EMERALD);
        gem("red_beryl", 0xd82752, EMERALD);
        gem("rubellite", 0xd83e76, GEM_VERTICAL);
        gem("watermelon_tourmaline", 0xff7099, DIAMOND, 0x63ff73);
        gem("bronzite", 0xa26f42, GEM_HORIZONTAL);
        gem("hiddenite", 0x9bea84, GEM_VERTICAL);
        gem("kunzite", 0xecb5f0, GEM_VERTICAL);
        gem("larimar", 0x55c6da, OPAL);
        gem("nephrite", 0x3e8d5e, OPAL);
        gem("adularia", 0xe2dfce, GLASS);
        gem("amazonite", 0x4bcbb4, OPAL);
        gem("moonstone", 0xb7d5ff, OPAL);
        gem("sunstone", 0xf79358, GEM_HORIZONTAL);

        // Organic specimens
        gem("amber", 0xf59619, OPAL);

        // Rocks & mixtures
        dust("chert", 0x786c60, FLINT);
    }
}
