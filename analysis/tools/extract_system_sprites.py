"""SystemPix.java / SystemPix2.java (jadx output) -> system_sprites.json

Usage: python -I extract_system_sprites.py <SystemPix.java> <SystemPix2.java> <output.json>

Output: {"name": [row0, ..., row15]}  each row is a 32-bit int, bit c = pixel (row, c) on.
Original coordinate system as-is (columns 0..31). Offset relative to the Digimon position (pm) is handled by game logic.
"""
import json
import re
import sys

CONSTANTS = {'HttpConstants.f89CR': '13', 'HttpConstants.f92SP': '32'}
# restore field names renamed by jadx
RENAMES = {'f39BJ': 'BJ', 'f40hp': 'hp', 'f41no': 'no', 'f42on': 'on', 'f43TL': 'TL'}
ARRAY = re.compile(r'(?:static byte\[\]\s+)?(\w+)\s*=\s*(?:new byte\[\]\s*)?\{([^}]*)\}')


def extract(path):
    src = open(path, encoding='utf-8').read()
    for k, v in CONSTANTS.items():
        src = src.replace(k, v)
    out = {}
    for name, body in ARRAY.findall(src):
        vals = [int(x) for x in body.replace('\n', ' ').split(',') if x.strip()]
        if len(vals) % 2:
            raise ValueError(f'{name}: odd number of coordinates')
        out[RENAMES.get(name, name)] = vals
    return out


def main(pix1, pix2, dst):
    arrays = {}
    for p in (pix1, pix2):
        for name, vals in extract(p).items():
            if name in arrays and arrays[name] != vals:
                raise ValueError(f'{name}: contents differ between the two files')
            arrays[name] = vals

    sprites = {}
    for name, vals in sorted(arrays.items()):
        rows = [0] * 16
        for i in range(0, len(vals), 2):
            r, c = vals[i], vals[i + 1]
            if not (0 <= r < 16 and 0 <= c < 32):
                raise ValueError(f'{name}: out of range ({r},{c})')
            rows[r] |= 1 << c
        sprites[name] = rows

    with open(dst, 'w', encoding='utf-8') as f:
        json.dump(sprites, f, separators=(',', ':'))
    print(len(sprites), 'sprites ->', dst)


if __name__ == '__main__':
    main(*sys.argv[1:4])
