# GregTech Mineralogy

Mineralogy supplies GregTech's ore and natural fluid catalogs for Minecraft 26.1.2 and NeoForge. It requires GregTech Modern
8.0.0 from the [26.1.2-gto branch](https://github.com/ajtn123/GregTech-Modern/tree/26.1.2-gto),
including the [deposit and atmospheric collection hooks](https://github.com/ajtn123/GregTech-Modern/commit/f013911b33680b6b3c1fe3462c74bfc2d659634d).
GTOCEuM Core is optional. The full pack includes 157 grid veins and four feature deposits across 20 worlds.

## Building

Use JDK 25. In a recursive [GTOCEuM](https://github.com/ajtn123/GTOCEuM) checkout, `.\dev.ps1 build-runtime` builds ModularUI, the GregTech fork and Mineralogy in dependency order. To build just this addon against an existing publication of the fork, run

```sh
./gradlew jar -PworkspaceMaven=/absolute/path/to/local/maven
```

The default Maven directory is `../../local/maven`. The mod JAR goes to `build/libs/`. Install it alongside the matching GregTech fork on both sides.

## Mineral catalog

[minerals.json](src/main/catalog/minerals.json) groups entries by mineral class or other origin. The
catalog can describe existing GT8 and Core materials without registering them again. A species or
rock has its own ID. A variety points to its immediate parent. Members of a group can include other
groups using `#` before the group name. Selecting a parent also selects its descendants.
Certus Quartz and Nether Quartz are special entries in `silica_quartz`. Each keeps its own GT
processing and sample tag. Ordinary Quartz and its varieties form a separate recipe family.

[Specimens](src/main/java/cc/aoii/mineralogy/Specimens.java) supplies the colors, icons and item forms of
213 additional materials. These include 173 species, 38 varieties, Amber as an organic specimen and
Chert as a rock. Each has a deposit in the full pack. Iolite is the gem name for Cordierite.

New varieties retain distinct ores, raw pieces, crushed forms, impure and pure dusts, gems and gem grades.
They inherit their final parent's ore settings where available and refine to its clean dust in all three
sizes. For example, Moss Agate descends from Agate, Chalcedony and Quartz. It produces Quartz dust.
The 12 existing varieties such as Emerald and Ruby retain their own processing and recipes.

- Use [MineralCatalog](src/main/java/cc/aoii/mineralogy/MineralCatalog.java) to look up an entry, family,
  group or specimen status. An empty group creates no placeholder material.
- Use `#gregtech_mineralogy:families/beryl/gems` to accept Beryl and its varieties including Aquamarine,
  Morganite, Red Beryl and Emerald. `#gregtech_mineralogy:groups/feldspar/gems` accepts regular gems of that group.
  Chipped, flawed, flawless and exquisite gems have separate tags. Exact tags such as `#c:gems/beryl`
  still identify the original material.
- Use `#gregtech_mineralogy:specimens/aquamarine` to accept one identifiable sample across hosts,
  gem grades and processing stages. Clean Beryl dust belongs only to Beryl. These item tags cover
  all 407 catalog entries, including existing GT and Core materials. They are independent of the
  narrower set of 213 additional materials selected by `MineralCatalog.isSpecimen`.
  [Additional items](src/main/catalog/sample_items.json) cover vanilla and mod substitutions.
  The first entry can supply a display icon in the pack. Missing forms and optional mods are skipped.
- [Minerals](src/main/java/cc/aoii/mineralogy/Minerals.java) defines Wolframite and Phosphorite.
  They supply the industrial tungsten and phosphate routes. Lithium tungstate and tricalcium phosphate
  keep their GT dust forms. The same class registers Fluorite for the base Overworld and Core's
  calcium fluoride recipes. Fluorite electrolysis uses 60 EU/t, matching Lepidolite.
- Use GregTech's [Blacklight](src/main/java/cc/aoii/mineralogy/Blacklight.java) on exposed ore to test
  for fluorescence. Willemite gives a green flash, Calcite orange-red and Fluorite violet.
- Use `material.<namespace>.<name>.ore` for deposits named differently from their products, such as
  Halite, Sylvite, Niter and Limonite. The build merges the [translations](src/localization/gregtech_mineralogy)
  in English and Simplified Chinese into the language files. They come from
  [GTOCEuM](https://github.com/ajtn123/GTOCEuM/tree/26.1.2/localization/mit), so edit them there and run its `port-lang`.

## Natural fluids

The [reservoirs](src/main/resources/reservoirs) directory holds eight base fields and twenty
planetary fields. The base data uses the same IDs as GT8's standalone pack, which stays disabled
while Mineralogy supplies the catalog. GT8 persists each field and applies depletion during drilling.
[Reservoirs](src/main/java/cc/aoii/mineralogy/Reservoirs.java) exposes the local yield and a
dimension survey for scanners, drilling and remote machinery. A plain dimension record cannot select
a biome-only field such as an ocean saltwater deposit.

[Atmospheres](src/main/java/cc/aoii/mineralogy/Atmospheres.java) defines collector sites, phases,
amounts and circuit settings. Core binds the additional sites to its own controllers and space travel
rules. The three basic GT8 collector recipes work without Core.

The planetary pack also supplies [oil and lunar lakes](src/main/resources/lakes). They replace
the original Stellaris features under the same IDs. With Stellaris and GregTech Chemistry installed,
Mineralogy disables the independent pumpjack reserve roll. Chemistry provides the fluids and
processing. Mineralogy has no required dependency on Chemistry.

## Resource packs

[The artwork guide](RESOURCE_PACKS.md) covers mineral, family, group and host overrides. For example,
put `ore.png` and `ore_2.png` under `assets/gregtech_mineralogy/textures/block/minerals/families/beryl/`
to vary the ore pattern by position. A single `item/minerals/materials/red_beryl/gem_overlay.png`
under the same textures root supplies a hand-painted Red Beryl gem. Every omitted form keeps its
usual GT model. The selector and model tests run with `./gradlew test` without starting Minecraft.

## Ore blocks

[compileMineralCatalog](gradle/catalog.gradle) runs during resource processing. It expands the hierarchy,
writes the gem and specimen tags and computes the rock and mineral pairs needed by each built-in pack. It reads the
[vein definitions](src/main/resources/veins), [feature configurations](src/main/resources/deposits) and
[managed hosts](src/main/catalog/hosts.json). Meteorite recipes select from those existing forms.

The ore provider freezes the active inventory after material registration, before Minecraft loads world
data. GT8 creates the selected blocks, items, models, loot, tags and processing recipes. Established
industrial materials retain a stone form for recipes. Specimens only receive their assigned ore hosts
and have no surface indicators. A datapack can tune a deposit within the available hosts. Adding a new
rock and mineral pair requires rebuilding the addon and restarting the game.

Use `OreHosts.restrict` to limit a host and `OreHosts.alias` to resolve another block state or deferred
block ID to that host during `PostMaterialEvent`. A layer's target and a deposit's host list still
limit placement.

## Editing the distribution

| Source | Purpose |
| --- | --- |
| [veins](src/main/resources/veins) | One directory per dimension. The path without the extension becomes the ID under `gregtech_mineralogy`. |
| [hosts](src/main/resources/hosts) | Block tags that define replaceable rocks for each layer. |
| [native_finds](src/main/resources/native_finds) | Seven optional item tags for Minecraft, World of Silence, Stellaris and AE2 finds outside the mineral catalog. |
| [deposits](src/main/resources/deposits) | Frequency, placement, ore bands and weighted fringes of the four feature deposits. |
| [replacements](src/main/resources/replacements) | Biome modifiers that remove named placements after biome additions. |
| [reservoirs](src/main/resources/reservoirs) | Bedrock fluids by dimension with weights, yields and depletion rates. |
| [lakes](src/main/resources/lakes) | Stellaris configured and placed features for oil and Blue Liquid. |
| [cheese](src/main/resources/cheese) | Storage recipes, loot and common tags. |
| [assets](src/main/resources/assets/gregtech_mineralogy) | Client models, textures and four names adapted from other projects. |

For example, [Mars iron](src/main/resources/veins/mars/iron.json) becomes `gregtech_mineralogy:mars/iron`.
The map, discovery message and recipe viewer use `ore_vein.gregtech_mineralogy.mars/iron`. The
[pack rules](gradle/resource-paths.json) route the resources according to installed mods.
Unlisted files go into the base addon.

- A [shaped deposit](src/main/resources/veins/overworld/iron.json) has a shape, allowed hosts and
  weighted minerals in `main`, `band` and `trace` order. [OreBody](src/main/java/cc/aoii/mineralogy/OreBody.java)
  supports `bed`, `fold`, `lens`, `fork`, `bar`, `pan`, `pods`, `pipe`, `arc` and `vug`.
  The longest span can range from 16 to 64 blocks. Actual yield depends on the surrounding terrain.
  Use an optional `generator.hint` translation key for a field clue in the recipe viewer, as in
  [Dreamwood Agates](src/main/resources/veins/alfheim/agate.json).
- A [centered dike](src/main/resources/veins/ancient_world/ley.json) has vertical bands with individual
  height bounds. A secondary edge or fold can add minerals around those bands.
- A [composite seam](src/main/resources/veins/moon/native.json) chooses a complete native profile,
  including its height distribution, size, density and target blocks. The lunar draw weights iron,
  titanium and desh at 16, 10 and 6.
- [Naquadah in the End](src/main/resources/veins/end/naquadah.json) uses GT's centered cuboid option.

### Industrial deposits

Set `generator.district` to `true` on a shaped deposit to let it form a larger occurrence in addition
to its grid veins. The full pack enables this on 55 definitions in 16 worlds. [OreDistricts](src/main/java/cc/aoii/mineralogy/OreDistricts.java)
selects an eligible vein using its dimension, biome, regional weights, height and hosts. Only industrial
materials from `main` and `band` participate. Trace entries, explicit native block rules, specimens,
pockets and region-exclusive definitions remain confined to their existing sources.

Each 768 × 768 cell has one deterministic roll. An empty roll takes 32%, a large deposit 52%, a giant
14% and a supergiant 2%. Their horizontal radii are 48 × 36, 100 × 76 and 188 × 144 blocks. The folded
bed fits inside its cell. A chunk evaluates only its own columns. Unsuitable rock, caves and absent
definitions can leave a predicted site empty.

[OreStrata](src/main/java/cc/aoii/mineralogy/OreStrata.java) saves one count per productive Y level in
a server-side chunk attachment. It records successful GT placements at formation and omits collectibles.
The host pack uses these counts for estimates and scans live blocks for surveys and mining. The two
estimates can differ after a player works a vein.

### Growing crystals

The [Pluto violet vein](src/main/resources/veins/pluto/violet.json) and
[Ancient World Certus deposit](src/main/resources/deposits/ancient_certus/configured.json) each have
a `growth` rule. `one_in` applies once per deposit. On a hit, `variants` selects a native block by
weight. Missing blocks are skipped, so the addon can run without AE2. Crystal growth uses a separate
random stream and leaves mineral weights and drops unchanged.

- A vug opens only if the entire pocket and its solid wall fit inside the chunk. The Pluto vein
  can place one budding block against the wall, leaving the centre open.
- [AncientDeposit](src/main/java/cc/aoii/mineralogy/gto/AncientDeposit.java) registers both Ancient
  World features when Core supplies the dimension and AE2 blocks. It checks the exposed faces of
  Certus ore for two open cells. The first cell holds the budding block and the second allows growth.
  The deposit keeps its ore layers and brushable blocks.

### Collectible pockets

A shaped deposit can declare one optional `generator.pocket`. The [Beryllium Root](src/main/resources/veins/nether/beryl.json)
uses this definition for Red Beryl.

```json
{
  "block": "gregtech_mineralogy:red_beryl",
  "one_in": 64,
  "min_blocks": 2,
  "max_blocks": 4
}
```

[GemPocket](src/main/java/cc/aoii/mineralogy/GemPocket.java) rolls once per planned vein on a separate
random stream. On a hit it replaces a face-connected set of main or band samples. The requested size
must fit within 2–8 blocks. If no such set fits, it skips the pocket. Ordinary host and exposure checks
still apply. Changing the odds leaves the shape, trace samples and pool weights alone.

The catalog compiler includes the pocket material in host registration and supplies the display hints.
Keep it out of the ordinary mineral weights. The [Corundum Belt](src/main/resources/veins/overworld/sapphire.json)
rolls for Taaffeite at 1 in 128 and [Mana Tourmalines](src/main/resources/veins/alfheim/mana.json)
for Grandidierite at 1 in 256. All three currently target two to four blocks.

### Selection and biomes

[VeinPools](src/main/java/cc/aoii/mineralogy/VeinPools.java) chooses one vein per eligible pool on GT's
grid. The full pack has 27 layers in 26 pools. Use `VeinPools.registerLayer` for a new dimension layer and
`VeinPools.assign` to make layers compete. [Moon Cheese](src/main/resources/veins/moon/cheese.json)
shares its draw with lunar minerals. Only its ground filter allows Moon sand.

Each pool uses its horizontal center when a biome sample is needed. Worlds with fixed weights can
skip biome noise entirely. The default sample is at Y 80, Y 96 on the Moon
and Y 48 in the Nether and End. Use `biomes` for a list or biome tag such as the
[Golden Fields harvest](src/main/resources/veins/alfheim/harvest.json). A shaped deposit can use
`region` to transfer weight from another vein in the same pool at a specified height. In the
[Badlands example](src/main/resources/veins/overworld/oxide.json), `only` limits the oxide cap to matching
biomes. With `only` false, a deposit also keeps its base weight elsewhere. The donor retains at least one
ticket. A deposit may extend past the biome boundary.

## Pack integration

Mineralogy supplies its own distribution. GT8 retains its standalone default set for use without the addon.
At default settings 18 veins represent 28 original placements, preserving the native target blocks and drops.
GT's `removeVanillaOreGen` switch controls the Nether debris vein, vanilla removals and Terralith cave coal.
A separate switch controls the large copper and iron noise veins. Structures, terrain and crystal growth
have separate generation paths.

[OreMaterial](src/main/java/cc/aoii/mineralogy/gto/OreMaterial.java) defines 36 materials in Core's namespace.
Core supplies registration order, elements and flags. The four [built-in packs](src/main/java/cc/aoii/mineralogy/gto/VeinPack.java)
add the following resources to the 66 base definitions, which include entries conditional on their source mods.

| Pack | Required alongside Core | Grid veins | Other deposits |
| --- | --- | ---: | --- |
| Overworld | None | 2 | |
| Alfheim | Masterful Botany | 7 | |
| Ancient World | AE2 | 1 | Certus and Sky Stone |
| Stellaris | Stellaris and [Far Orbits](https://github.com/ajtn123/Stellaris-Far-Orbits) | 80 | Saturn Ring meteorites and Solar Surface Tartarite |

Stellaris contributes one Overworld titanium vein, eight lunar veins, seven Martian veins and 64 veins in
Far Orbits worlds. When this pack is disabled, Stellaris retains its original four placements. GT8 builds
Moon Cheese ore from the `moon_stone` host and the edible cheese material. Nine pieces form a storage block.

Run `.\dev.ps1 port-mineralogy --check` from a parent GTOCEuM checkout with GTOCore-Main history to check
the [generated material declarations](scripts/gtoceum.txt). The converter leaves vein files and hosts
alone. Use `.\dev.ps1 audit-ores --built --origins` to compare packaged definitions and block registrations
with the source inventory. In this addon, `python scripts/far_orbits.py` generates cheese models, recipes,
tags, loot and labels. `python scripts/make_cheese_textures.py` uses Pillow for the two cheese textures.

## License

[LGPL-3.0-only](LICENSE), the same license as the GregTech fork. Ad Astra's code and data retain their MIT
notice. See [notices](NOTICE.md).
