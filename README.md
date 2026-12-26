# GregTech Mineralogy

Mineralogy is a GregTech CEu addon for Minecraft 26.1.2 and NeoForge. Use the [ore and vein naming API](https://github.com/ajtn123/GregTech-Modern/commit/7131338597945afff9e7882560150904dce20380) on the `26.1.2-gto` branch of GregTech Modern 8.0.0. GTOCEuM Core is optional.

## Building

Use JDK 25. In a recursive [GTOCEuM](https://github.com/ajtn123/GTOCEuM) checkout, `.\dev.ps1 build-runtime` builds ModularUI, the GregTech fork and Mineralogy in dependency order. To build just this addon against an existing publication of the fork, run

```sh
./gradlew jar -PworkspaceMaven=/absolute/path/to/local/maven
```

The default Maven directory is `../../local/maven`. The mod JAR goes to `build/libs/`. Install it alongside the matching GregTech fork on both sides.

## Ore blocks and veins

- Mineralogy takes a snapshot of ore materials and host prefixes after GregTech's material events. GT8 registers the chosen ore blocks and indicators and supplies their block items, models, loot and unification.
- During `PostMaterialEvent`, a pack can call `OreHosts.restrict` to declare the materials a host supports and `OreHosts.alias` to map an extra block state or a deferred block ID. A layer's target still limits placement.
- Use `VeinPools.registerLayer` to register a single-dimension layer in the caller's namespace. Each applicable layer gets one draw from eligible positive-weight entries in the existing `gtceu:ore_vein` registry. `VeinPools.assign` can group layers into one draw without changing their individual host tests.
- The `gregtech_mineralogy:dike` generator accepts GregTech's dike fields and uses the horizontal center recorded for prospecting and indicators. The original `gtceu:dike` remains available.

## Minerals and specimens

Start with [Specimens](src/main/java/cc/aoii/mineralogy/Specimens.java) for the 205 unassigned specimens.
Entries are grouped by mineral family, followed by varieties and rocks. Each one declares a GT material,
color and icon set. Use `gem` for a distinct gem form or `dust` for a powdered product. Both provide GT ore
blocks in stone and deepslate. These entries have no veins, surface rocks or custom processing recipes.
Planetary ores use the separate [host lists](src/main/java/cc/aoii/mineralogy/gto/HostMaterials.java).

[Minerals](src/main/java/cc/aoii/mineralogy/Minerals.java) defines the two deposits used in existing veins.
Wolframite occupies the former lithium tungstate slots in Scheelite veins. Its chemical bath takes the same
acid and power per tungsten unit as Scheelite. The byproducts are iron(II) chloride and manganese(II) chloride.
Phosphorite replaces the tricalcium phosphate slots in Apatite veins. Four dust separate into three tricalcium
phosphate and one calcite. Both industrial compounds retain their GT dusts and recipes.

Use `material.<namespace>.<name>.ore` for a mineral name that differs from its refined product, as with
Halite, Sylvite, Niter and Limonite. The exact gem item label gives Cordierite its gem name, Iolite.
English and Simplified Chinese labels live in [lang](src/main/resources/assets/gregtech_mineralogy/lang).

## Editing resources

Start in [src/main/resources](src/main/resources). The [veins](src/main/resources/veins) folder has one
directory per dimension. Subdirectories group competing veins in dimensions with multiple draws.
Overworld titanium has its own draw and uses a single file.
For example, [Mars iron](src/main/resources/veins/mars/iron.json) competes with all the other Mars veins.
[Moon Cheese](src/main/resources/veins/moon/minerals/cheese.json) shares the Moon minerals draw and has
its own host test.

| Folder | Contents |
| --- | --- |
| [veins](src/main/resources/veins) | GT8 vein definitions, grouped into 26 pools across 18 dimensions. |
| [hosts](src/main/resources/hosts) | Block tags for rocks that a layer can replace. |
| [replacements](src/main/resources/replacements) | Biome modifiers that remove the original ore placements. |
| [deposits](src/main/resources/deposits) | Configured and placed features for the Ancient World, Saturn Ring and Solar Surface. |
| [cheese](src/main/resources/cheese) | Storage recipes, loot and common tags. |
| [assets](src/main/resources/assets/gregtech_mineralogy) | Client models, textures and translations. |

### Registry IDs

Each vein ID is `gregtech_mineralogy:` followed by the path below `veins/` without `.json`.

| Source file | Registry ID |
| --- | --- |
| `veins/mars/iron.json` | `gregtech_mineralogy:mars/iron` |
| `veins/overworld/titanium.json` | `gregtech_mineralogy:overworld/titanium` |
| `veins/moon/minerals/cheese.json` | `gregtech_mineralogy:moon/minerals/cheese` |
| `hosts/moon.json` | `gregtech_mineralogy:hosts/moon` |
| `deposits/meteorite/placed.json` | `gregtech_mineralogy:meteorite` |

Gradle's [resource rules](gradle/resource-paths.json) select the optional pack by source file or folder.
Unlisted sources load with the base addon. The eight path rules handle the registry directories for every pack.
Adding a vein to an existing pool requires a vein JSON and its labels. The recipe viewer, map and discoveries
share one `ore_vein.gregtech_mineralogy.<path>` key per language.
The JSON's `layer` and `dimension_filter` control where it generates. Each built-in pack uses the same
[metadata template](src/main/resources/pack.mcmeta.template).

### Biome filters

Set `"biomes": ["masterfulbotany:golden_fields"]` to restrict eligibility to one biome, as in
[extra gold](src/main/resources/veins/alfheim/botany/extra_gold.json). A list accepts multiple IDs.
A biome tag such as `"biomes": "#minecraft:is_overworld"` also works. Omit the field to allow every
biome in the selected dimensions. GregTech treats an empty biome set as unrestricted.

GT8 samples the biome at Y=0 at the grid's initial position, then picks a center and height per layer.
The dimension and biome determine a cached list of candidates. The filter applies to selection, so a vein
can cross a biome boundary. An empty pool skips its draw.

## Vein catalogs

Mineralogy supplies 40 adapted defaults on GregTech's existing layers. The fork only mounts its standalone
defaults when the provider does not supply a catalog.

The 24 base conversions, [Overworld titanium](src/main/resources/veins/overworld/titanium.json)
and [three lunar conversions](src/main/resources/veins/moon/stellaris)
use GregTech's layered generator. They place the original blocks directly to preserve their drops.
Each catalog includes the biome modifiers that remove its original placements after biome additions.

| Source | Weighted draws per eligible grid cell |
| --- | --- |
| Minecraft | One Nether draw between the two ancient debris height distributions. |
| Masterful Botany | One Alfheim draw among dragonstone, elementium and gold, with an extra gold candidate in Golden Fields. |
| Stellaris | One Overworld titanium draw and one lunar draw among desh, iron and titanium. |
| World of Silence | Three Otherside draws, with 7 echo slade, 8 sculkstone and 3 upper sculkstone candidates. |

Each pool is drawn after the existing GT and pack layers. An original attempt count becomes a relative weight, defaulting to one. Heights, air exposure and the individual host tests still apply. Cluster sizes and densities are new tuning values for the GT grid. The number of blocks per chunk and exact positions change. Biome restrictions use GT's grid sample, so a cluster may cross a biome boundary.

GregTech's `removeVanillaOreGen` setting controls the two Nether veins and the removal of both debris placements, 23 other vanilla ore placements and extra Terralith cave coal. Its separate large vein switch controls copper and iron noise. Optional mod entries require their source mods. Packs can use `gregtech_mineralogy:ore_placements` with a `remove` list and an optional `biomes` filter.

These rules cover named placements. Mixed terrain, structures and crystal growth have separate generation paths. Existing chunks and player-placed blocks are left alone.

## GTOCEuM and Far Orbits

[OreMaterial](src/main/java/cc/aoii/mineralogy/gto/OreMaterial.java) defines 36 pack materials.
Core supplies the registration order, its namespace, elements and flags. The four [built-in packs](src/main/java/cc/aoii/mineralogy/gto/VeinPack.java)
contain 114 generated veins and the four Stellaris conversions. The full pack has 182 veins at default settings.

The Stellaris pack requires GTOCEuM Core, Stellaris and
[Far Orbits](https://github.com/ajtn123/Stellaris-Far-Orbits) together. Its 109 veins cover the Overworld
(1 titanium vein), the Moon (11), Mars (12) and Far Orbits worlds (85). The pack also includes Solar Surface
Tartarite, Saturn Ring meteorites and Moon Cheese recipes. When the pack is disabled, Stellaris keeps its
original four ore placements.

GT8 builds Moon Cheese ore from Core's `moon_stone` prefix and the `gregtech_mineralogy:cheese` material.
The edible item is its raw ore. Nine pieces form a storage block. Only the cheese dike accepts lunar sand
in the pack's lunar pool.

Run `.\dev.ps1 port-mineralogy --check` from the parent GTOCEuM checkout with the GTOCore-Main reference
history available. Drop `--check` to regenerate the [listed files](scripts/gtoceum.txt). In this addon,
run `python scripts/far_orbits.py` for the cheese models, recipes, tags, loot and labels and
`python scripts/make_cheese_textures.py` with Pillow for the two cheese textures.

## License

[LGPL-3.0-only](LICENSE), the same license as the GregTech fork. Ad Astra's code and data retain their MIT
notice. See [notices](NOTICE.md).
