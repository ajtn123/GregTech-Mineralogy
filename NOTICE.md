# Notices

[GregTech Mineralogy](https://github.com/ajtn123/GregTech-Mineralogy) is by ajtn123 and contributors.
Our code, artwork and data use [LGPL-3.0-only](LICENSE), which adds permissions to [GPL-3.0](LICENSES/GPL-3.0.txt).
The source for each build is the corresponding commit in this repository. The Ad Astra material described below
retains its MIT terms.

## GregTech CEu

The [GTOCEuM fork](https://github.com/ajtn123/GregTech-Modern/tree/26.1.2-gto) of GregTech CEu by the GregTech
CEu team and contributors supplies the ore factories, unification, weighted selection and dike algorithm under
LGPL-3.0-only. The 40 [default definitions](src/main/resources/veins) in the Overworld stone and deepslate
pools, Nether netherrack pool and End come from
[GregTech Modern at 8036b845](https://github.com/ajtn123/GregTech-Modern/tree/8036b845c50a2b87a0247eb0dd012d9b70cfbc6e/src/generated/resources/data/gtceu/gtceu/ore_vein).
Mineralogy assigns its own dimension-based IDs and adapts the English and Chinese mineral names for GT8's
map, recipe viewer and discovery labels in [lang](src/main/resources/assets/gregtech_mineralogy/lang).
The Scheelite and Apatite definitions use Wolframite and Phosphorite. The same substitutions apply to
the GregTech Odyssey conversions. Cooperite and Niter use the mineral names in their vein IDs.

Mineralogy contributors wrote the 28 [veins](src/main/resources/veins) in the Nether ancient debris,
Alfheim botany, Otherside, Overworld titanium and Moon Stellaris pools. They also wrote the
[replacement rules](src/main/resources/replacements) and matching translations in `assets/gregtech_mineralogy`.
They refer to Minecraft, Terralith, Masterful Botany, Stellaris and World of Silence by ID.
The source mods supply their blocks, models and loot.

## Mineral references

The [Chinese mineral list](https://zh.wikipedia.org/w/index.php?title=%E7%9F%BF%E7%89%A9%E5%88%97%E8%A1%A8&oldid=86775061)
was a starting point for name research. Mineralogy uses a curated selection of mineral names, with original
material definitions, colors and gameplay rules. The processing ratios are game design choices.
[Perkins on tungsten minerals](https://geo.libretexts.org/Bookshelves/Geology/Mineralogy_%28Perkins_et_al.%29/14%3A_Mineral_Descriptions/14.10%3A_Tungstates_Molybdates_and_Chromates)
and [USGS on phosphate rock](https://pubs.usgs.gov/publication/70186702) describe the natural deposits.

## GregTech Odyssey

Copyright GregTech Odyssey (https://github.com/GregTech-Odyssey)

Mineralogy uses public Java code in [GTOCore-Main at 4c4e354d](https://github.com/GregTech-Odyssey/GTOCore-Main/tree/4c4e354d2287be04f1f9ebe92234f104ac60ba3c/src/main/java/com/gtocore),
under the [LGPL at that revision](https://github.com/GregTech-Odyssey/GTOCore-Main/blob/4c4e354d2287be04f1f9ebe92234f104ac60ba3c/LICENSE).
The [catalog converter](https://github.com/ajtn123/GTOCEuM/blob/26.1.2/scripts/port/mineralogy.py) reads those
sources from Git history. The [manifest](scripts/gtoceum.txt) records its outputs.

| In Mineralogy | Source within `com.gtocore` | Adaptation |
| --- | --- | --- |
| `gto/OreMaterial.java` | `common/data/material/MagicMaterial.java` and `MaterialA.java` | 36 deferred GT8 definitions with elements, flags and holders supplied by the pack. |
| `gto/OreProperties.java` | `common/data/material/GTMaterialExtend.java` and `MaterialIgnored.java` | Ore extensions, washing and byproducts for GT8. |
| `gto/HostMaterials.java`, `gto/OreLayers.java` and [hosts](src/main/resources/hosts) except Moon Cheese | `api/data/tag/GTOTagPrefix.java` and `common/data/GTOOres.java` | Per-dimension stone types, allowed materials and GT8 tag paths. |
| [Veins in the manifest](scripts/gtoceum.txt) except `veins/moon/minerals/cheese.json` | `common/data/GTOOres.java` | Expanded 50 definitions into 113 GT8 entries, including layered Pluto quartz and centered Overworld dikes. |
| [Saturn Ring meteorites and Solar Surface deposits](src/main/resources/deposits) | `common/worldgen/feature/MeteoriteFeature.java` and `SolarSurfaceBlobFeature.java` | GT8 placement, lazy palette and material suppliers, with placement data authored for this addon. |

## GTOCEuM and Far Orbits

Copyright (c) 2026 aoi

The author supplies the Ancient World deposits adapted from GTOCEuM's `AncientWorld.java`, their placement data
in `deposits/ancient_certus` and `deposits/ancient_sky_stone`,
the cheese drawing routines and both original cheese textures under LGPL-3.0-only. The cheese art and resource
generators come from [Stellaris Far Orbits](https://github.com/ajtn123/Stellaris-Far-Orbits/tree/6a47663004a4d37c3e199c4e1a9532f8d7a82d87/scripts).
The Moon Cheese dike and its ground tag implement GTOCEuM's mining and storage behavior. GT8 builds its ore
model using the installed lunar terrain by ID.

## Ad Astra

[Ad Astra 1.15.21](https://github.com/terrarium-earth/Ad-Astra/tree/5a98666) by Terrarium supplies the source
code and data for the cheese food and storage properties and the two [storage recipes](src/main/resources/cheese/recipe). These portions are
under MIT as stated in the [Terrarium License v1](LICENSES/MIT-Ad-Astra.txt). The addon includes no Ad Astra
art, models or translation files.

## Build tools

The Gradle wrapper scripts and JAR are by the Gradle authors and distributed under the
[Apache License 2.0](gradle/wrapper/LICENSE). They stay out of the mod JAR.
