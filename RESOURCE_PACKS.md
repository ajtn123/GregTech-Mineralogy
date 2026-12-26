# Mineral artwork for resource packs

Put PNGs in an ordinary resource pack under `assets/gregtech_mineralogy/textures/`. Mineralogy builds
the matching models during client resource reload. No model, blockstate, item definition, atlas or
server files are required. Existing GT icon-set art still supplies every form without a match.

## A first pack

To vary the ore in the Beryl family and draw a custom Red Beryl gem, use these paths.

```text
pack.mcmeta
assets/gregtech_mineralogy/textures/
├── block/minerals/families/beryl/
│   ├── ore.png
│   └── ore_2.png
└── item/minerals/materials/red_beryl/
    └── gem_overlay.png
```

Use a transparent background and draw just the mineral flecks in grayscale in both ore images.
Make the two patterns different. The registered host model supplies the rock. GT tints each pattern
for the mineral, including Emerald and Aquamarine. Draw the gem in its final colors. Only the
ordinary Red Beryl gem uses it. Raw pieces, crushed ore and gem grades retain their existing models.

For a new pack on Minecraft 26.1.2, this is a complete `pack.mcmeta`.

```json
{
  "pack": {
    "description": "Mineral artwork",
    "min_format": [84, 0],
    "max_format": [84, 0]
  }
}
```

Enable the pack, then use **F3 + T** to reload edited textures. To check variation, place a wall of
`gregtech_mineralogy:netherrack_red_beryl_ore` and compare it with `gregtech_mineralogy:red_beryl_gem`
in the inventory. Removing the pack restores the underlying GT assets.

## Choose a scope

Use `block/minerals/<scope>/<form>.png` for placed blocks and `item/minerals/<scope>/<form>.png`
for flat inventory art. The client chooses the first matching scope **separately for each form**.

| Priority | Example scope | Applies to |
| ---: | --- | --- |
| 1 | `materials/red_beryl` | One exact material. Varieties have their own material names. |
| 2 | `families/beryl` | Beryl and its descendants, even when their processing differs. Nearest family first. |
| 3 | `groups/tourmaline` | Every member including subgroups and varieties. Smaller expanded groups win, then alphabetical order. |
| 4 | `sections/ring_silicates` | A whole section of the mineral catalog. |
| 5 | `kinds/varieties` | An entry kind across all sections, such as `species`, `varieties` or `rocks`. |
| 6 | `all` | Every catalog material with this GT form. |

For example, `materials/beryl` changes Beryl alone. `families/beryl` includes Red Beryl, Emerald and
other varieties. Moss Agate checks its own material, the Agate family, Chalcedony, then Quartz.
A group such as `groups/potassium_feldspar` wins over the wider `groups/feldspar` for Amazonite.

Use the short IDs from [minerals.json](src/main/catalog/minerals.json), including for GT and Core materials.
The build checks these names for collisions. For generators, read
`META-INF/mineralogy/catalog.json` inside the JAR or `build/generated/mineralogy/META-INF/mineralogy/catalog.json`
after a build. Each `minerals["namespace:id"].artwork` array gives the exact folder order.
For example, `minerals["gregtech_mineralogy:watermelon_tourmaline"].artwork` contains

```json
["materials/watermelon_tourmaline", "families/elbaite", "groups/tourmaline", "sections/ring_silicates", "kinds/varieties", "all"]
```

### Limit an ore to one host

Inside any scope insert `hosts/<host>/` immediately before the filename. For example,
`block/minerals/materials/red_beryl/hosts/netherrack/ore.png` targets Red Beryl in Netherrack.
`item/minerals/groups/tourmaline/hosts/living_rock/ore.png` supplies flat icons for that group's
Living Rock ores. Use [host IDs](src/main/catalog/hosts.json) such as `stone`, `deepslate` and
`moon_stone`. A host-specific match wins within its scope. An exact mineral's generic art still
wins over a family's host-specific art.

## Choose a form

| Folder | Filename without extension | What to draw |
| --- | --- | --- |
| `block` | `ore` | Transparent flecks over GT's original host. Emissive ores retain their glow. |
| `block` | `raw_ore_block`, `block` | Complete cube faces for raw and refined storage blocks. |
| `item` | `ore`, `raw_ore_block`, `block` | Optional flat icons for the corresponding blocks. By default a block item shows its first 3D layout. |
| `item` | `raw_ore` | A loose raw piece. |
| `item` | `crushed`, `crushed_purified`, `crushed_refined` | Individual crushed stages. |
| `item` | `gem_chipped`, `gem_flawed`, `gem`, `gem_flawless`, `gem_exquisite` | Individual gem grades. |
| `item` | `dust_impure`, `dust_pure`, `dust`, `dust_small`, `dust_tiny` | Individual dust forms. |

Other ordinary GT material items use their GT icon type in snake case, for example `ingot` or
`plate`. Only registered forms can match. For example, Red Beryl refines to Beryl dust, so target
`item/minerals/materials/beryl/dust.png` for that product. These paths leave vanilla items,
other mods' native ores, surface indicators and special models such as frames alone.

## Tint, paint and variation

| Filename | Rendering |
| --- | --- |
| `ore.png` | Primary GT tint. White pixels take the material color, darker grays shade it. |
| `ore_secondary.png` | Optional second tint on top of the primary image. Requires `ore.png`. |
| `ore_overlay.png` | Final colors with no tint. Use alone for fully painted art, or over the tinted layers for highlights. |

Use the same suffixes for every form. For instance, a Watermelon Tourmaline gem can use
`gem.png` for the pink core, `gem_secondary.png` for the green rim and `gem_overlay.png` for white highlights.
Keep the layers aligned and use transparent pixels wherever the lower layers should show through.

For any placed block, start with the unnumbered layout and add `_2`, `_3`, and so on without gaps.
Put the number before the layer suffix, as in `ore_2_secondary.png`. A painted-only set can use
`ore_overlay.png`, `ore_2_overlay.png` and `ore_3_overlay.png`. Selection stops at the first missing layout.
Minecraft gives each layout equal weight and chooses by block position. The same choice applies to
all faces of that block. Adjacent blocks can still match. No extra block IDs, per-tick logic or
world-generation changes are involved. Flat item icons use only the unnumbered layout.

## Layering packs

A match supplies a complete form, including its layers and numbered layouts. At the same path the
highest-priority pack supplying the first primary or painted image owns that set. A single replacement
PNG therefore clears lower packs' secondary layers and additional layouts. Different scopes follow
the priority table above. To override another pack's exact mineral, supply that same exact scope.
Ordinary high-priority model and blockstate JSON overrides remain available for custom geometry.
