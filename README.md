# GregTech Mineralogy

Mineralogy is a GregTech CEu addon for Minecraft 26.1.2 and NeoForge. It requires the [ore provider API](https://github.com/ajtn123/GregTech-Modern/commit/8036b845c50a2b87a0247eb0dd012d9b70cfbc6e) on the `26.1.2-gto` branch of GregTech Modern 8.0.0. GTOCEuM Core is optional.

## Building

Use JDK 25. In a recursive [GTOCEuM](https://github.com/ajtn123/GTOCEuM) checkout, `.\dev.ps1 build-runtime` builds ModularUI, the GregTech fork and Mineralogy in dependency order. To build just this addon against an existing publication of the fork, run

```sh
./gradlew jar -PworkspaceMaven=/absolute/path/to/local/maven
```

The default Maven directory is `../../local/maven`. The mod JAR goes to `build/libs/`. Install it alongside the matching GregTech fork on both sides.

## Ore blocks and veins

- Mineralogy takes a snapshot of ore materials and host prefixes after GregTech's material events. GregTech registers the chosen factories and indicators under the original IDs. This preserves its block items, models, loot, unification and machine lookups.
- During `PostMaterialEvent`, a pack can call `OreHosts.restrict` to declare the materials a host supports and `OreHosts.alias` to map one additional block state. A layer's target still limits placement.
- Use `VeinPools.registerLayer` to register a single-dimension layer in the caller's namespace. Each applicable layer gets one draw from eligible positive-weight entries in the existing `gtceu:ore_vein` registry. `VeinPools.assign` can group layers into one draw without changing their individual host tests.
- The `gregtech_mineralogy:dike` generator accepts GregTech's dike fields and uses the horizontal center recorded for prospecting and indicators. The original `gtceu:dike` remains available.

## Other ore placements

[The placement catalog](src/main/ore_placements.json) names each affected placed feature. [The Gradle task](gradle/placements.gradle) generates registered replacements and matching biome modifiers. Optional entries use NeoForge mod conditions.

| Sources | Treatment |
| --- | --- |
| 23 vanilla ore placements and extra coal in Terralith caves | Remove when GregTech's `removeVanillaOreGen` is enabled. GregTech's separate large vein switch continues to control copper and iron noise. |
| Both vanilla ancient debris placements | When the same switch is enabled, replace each in its original biome slot while preserving its configured feature. |
| Masterful Botany, Stellaris and World of Silence | Replace 26 placements in their existing slots. Each uses the original distribution filters and configured feature, including its ore blocks and their native drops. |

The `gregtech_mineralogy:ore_placements` biome modifier also accepts a pack's own `biomes`, `remove` list and `replacements` map. It does nothing where the original placement is absent. The distribution filter runs in the replacement's biome context, so the original feature does not run a second time.

These rules cover named placements. Mixed terrain, structures and crystal growth have separate generation paths. Existing chunks and player-placed blocks are left alone.

## License

[LGPL-3.0-only](LICENSE), the same license as the GregTech fork. See [notices](NOTICE.md).
