# GregTech Mineralogy

Mineralogy is a GregTech CEu addon for Minecraft 26.1.2 and NeoForge. It requires the [ore catalog API](https://github.com/ajtn123/GregTech-Modern/commit/72959b89094c1aa7af7193e7959fc0dec17bf8b0) on the `26.1.2-gto` branch of GregTech Modern 8.0.0. GTOCEuM Core is optional.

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

## Editing resources

Start in [src/main/resources](src/main/resources). The [veins](src/main/resources/veins) folder has one
directory per dimension. A dimension with multiple independent draws has one subdirectory per pool.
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

Gradle's `processResources` copies server JSON using [resource-paths.json](gradle/resource-paths.json).
Both sides omit `.json`. An exact entry takes precedence over the folder's `*`, which stands for the
filename stem. For example, `veins/mars/iron.json` becomes `gtoceum_core:mars/iron_vein` in the Stellaris
pack. A file's `layer` and `dimension_filter` still control where it generates. When adding a folder or
renaming a file, check the path map for the intended pack and ID. Gradle builds each pack's metadata from
[one template](src/main/resources/pack.mcmeta.template). Unknown paths and duplicate destinations fail the build.

### Biome filters

Set `"biomes": ["masterfulbotany:golden_fields"]` to restrict eligibility to one biome, as in
[extra gold](src/main/resources/veins/alfheim/botany/extra_gold.json). A list accepts multiple IDs.
A biome tag such as `"biomes": "#minecraft:is_overworld"` also works. Omit the field to allow every
biome in the selected dimensions. GregTech treats an empty biome set as unrestricted.

GT8 samples the biome at Y=0 at the grid's initial position, then picks a center and height per layer.
The dimension and biome determine a cached list of candidates. The filter applies to selection, so a vein
can cross a biome boundary. An empty pool skips its draw.

## Vein catalogs

Mineralogy supplies the 40 default definitions with their original `gtceu` IDs. The fork only mounts its standalone defaults when the provider does not supply a catalog. Edit the addon's copies to change the managed defaults.

The 24 base conversions, [Overworld titanium](src/main/resources/veins/overworld/titanium/titanium.json)
and [three lunar conversions](src/main/resources/veins/moon/stellaris)
use GregTech's layered generator. They place the original blocks directly to preserve their drops.
Each vein's ID is `gregtech_mineralogy:<source namespace>/<placed feature path>`. Each catalog includes
the biome modifiers that remove its original placements after biome additions.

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
