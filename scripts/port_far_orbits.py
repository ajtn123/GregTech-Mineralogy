# SPDX-License-Identifier: LGPL-3.0-only
"""Build the optional Mineralogy veins for Far Orbits with no GTOCEuM Core.

Run python scripts/port_far_orbits.py <Ad Astra checkout> with Terrarium's 1.15.21 revision 5a98666.
Only MIT-licensed data files are read. Far Orbits' supported block set, host tags and biome names
follow GTOCEuM's Stellaris-Far-Orbits at 6a476630. See NOTICE.md.
"""
import json
import sys
from pathlib import Path

BASE = Path(__file__).resolve().parents[1] / 'src/main/resources'
NS = 'stellaris_far_orbits'
PLANETS = {
    'glacio': (('glacio_ice_peaks', 'glacio_snowy_barrens'), ('coal', 'copper', 'iron', 'lapis')),
    'venus': (('infernal_venus_barrens', 'venus_wastelands'), ('coal', 'gold', 'diamond')),
    'mercury': (('mercury_deltas',), ('iron',)),
}


def write(file, value):
    path = BASE / file
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent=2) + '\n', encoding='utf-8', newline='\n')


def convert(root):
    sources = [root / section / 'resources/data/ad_astra/worldgen' for section in ('', 'generated')]

    def read(kind, name):
        for base in sources:
            path = base / kind / f'{name}.json'
            if path.is_file():
                return json.loads(path.read_text(encoding='utf-8').replace('ad_astra:', NS + ':'))
        raise FileNotFoundError(f'Missing Ad Astra {kind}/{name}.json in {root}')

    for pack in ('far_orbits', 'far_orbits_standalone'):
        write(f'{pack}/pack.mcmeta', {'pack': {
            'description': f'GregTech Mineralogy ({pack})', 'min_format': [101, 1], 'max_format': [101, 1]}})
    standalone = 'far_orbits_standalone/data'
    for planet, (biomes, minerals) in PLANETS.items():
        rock = [f'{NS}:{planet}_stone']
        if planet == 'glacio':
            rock.append(f'{NS}:permafrost')
        write(f'{standalone}/gregtech_mineralogy/tags/block/{planet}_stone_replaceables.json', {'values': rock})
        layers = (planet, 'glacio_deepslate') if planet == 'glacio' else (planet,)
        for layer in layers:
            for mineral in minerals:
                name = f'{layer}_{mineral}_ore'
                config = read('configured_feature', name)['config']
                placement = read('placed_feature', name)['placement']
                count = next(part['count'] for part in placement if 'count' in part)
                height = next(part['height'] for part in placement if 'height' in part)
                # Keep separate depth distributions for Glacio's two hosts. Attempts set relative odds.
                pattern = {'min_size': 1, 'max_size': 3, 'weight': 1, 'targets': [f'gtceu:{mineral}']}
                write(f'{standalone}/gregtech_mineralogy/gtceu/ore_vein/far_orbits/{name}.json', {
                    'dimension_filter': [f'{NS}:{planet}'], 'biomes': [f'{NS}:{biome}' for biome in biomes],
                    'layer': f'gregtech_mineralogy:{layer}', 'weight': count,
                    'height_range': {'height': height}, 'cluster_size': max(10, config['size']), 'density': 0.25,
                    'discard_chance_on_air_exposure': config.get('discard_chance_on_air_exposure', 0.0),
                    'generator': {'type': 'gtceu:layer', 'layer_patterns': [[pattern]]}, 'indicators': [],
                })


if __name__ == '__main__':
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    convert(Path(sys.argv[1]) / 'common/src/main')
