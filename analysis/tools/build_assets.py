"""digimon_db.json -> lightweight app assets (species.json + sprites.bin)

Usage: python -I build_assets.py <digimon_db.json> <output dir> [names_ja.json]
  If names_ja.json is given, each species gets a Japanese name (nameJa) (names in the original data are Korean)

sprites.bin format (little-endian)
  0  'DGSP'          magic
  4  u16 version     = 1
  6  u16 count       = number of species (752)
  8  u8  kinds       = sprites per species (SPRITE_KINDS order)
  9  ...             species 0..count-1 × kinds × 16 rows × u16
                     bit c of row r = pixel (r, c) on. All zero = empty sprite.
"""
import json
import os
import struct
import sys

SPRITE_KINDS = [
    'move0', 'move1', 'move2', 'cry', 'bu', 'happy', 'angry', 'weapon',
    'attack', 'disease0', 'disease1', 'sleep0', 'sleep1',
]
META_KEYS = [
    'number', 'stage', 'type', 'battle', 'jogress', 'life', 'callCycle',
    'sleeptime', 'minGiga', 'maxGiga', 'maxDp', 'megahit',
]


def pack(points):
    rows = [0] * 16
    for i in range(0, len(points), 2):
        r, c = points[i], points[i + 1]
        if not (0 <= r < 16 and 0 <= c < 16):
            raise ValueError(f'pixel out of range: ({r},{c})')
        rows[r] |= 1 << c
    return rows


def unpack(rows):
    return {(r, c) for r in range(16) for c in range(16) if rows[r] >> c & 1}


def main(src, out_dir, names_ja=None):
    db = json.load(open(src, encoding='utf-8'))['digimon']
    ja = json.load(open(names_ja, encoding='utf-8')) if names_ja else {}
    os.makedirs(out_dir, exist_ok=True)

    species = []
    blob = bytearray(b'DGSP' + struct.pack('<HHB', 1, len(db), len(SPRITE_KINDS)))
    for i, rec in enumerate(db):
        assert rec['number'] == i
        meta = {k: rec[k] for k in META_KEYS}
        meta['name'] = rec.get('img', '')
        meta['nameJa'] = ja.get(str(i), {}).get('ja', '')
        species.append(meta)
        for kind in SPRITE_KINDS:
            pts = rec.get(kind, [])
            rows = pack(pts)
            # round-trip check (compare as sets because of duplicate points)
            assert unpack(rows) == {(pts[j], pts[j + 1]) for j in range(0, len(pts), 2)}
            blob += struct.pack('<16H', *rows)

    with open(os.path.join(out_dir, 'species.json'), 'w', encoding='utf-8') as f:
        json.dump({'spriteKinds': SPRITE_KINDS, 'species': species}, f,
                  ensure_ascii=False, separators=(',', ':'))
    with open(os.path.join(out_dir, 'sprites.bin'), 'wb') as f:
        f.write(blob)
    for name in ('species.json', 'sprites.bin'):
        print(name, os.path.getsize(os.path.join(out_dir, name)), 'bytes')


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2], sys.argv[3] if len(sys.argv) > 3 else None)
