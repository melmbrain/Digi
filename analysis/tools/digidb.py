"""Decode Digimon*.DB assets: AES-128/ECB/PKCS5, key[i]=(i*929)&0xFF, then Java serialization.
Usage: python -I digidb.py <file.DB> [...]  (add --render to draw sprites)"""
import sys, struct
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes

KEY = bytes((i * 929) & 0xFF for i in range(16))

def decrypt(data):
    d = Cipher(algorithms.AES(KEY), modes.ECB()).decryptor()
    out = d.update(data) + d.finalize()
    return out[:-out[-1]]

class R:
    def __init__(s, b): s.b, s.p, s.handles = b, 0, []
    def u(s, fmt):
        v = struct.unpack_from('>' + fmt, s.b, s.p); s.p += struct.calcsize('>' + fmt); return v[0]
    def utf(s):
        n = s.u('H'); v = s.b[s.p:s.p+n].decode('utf-8', 'replace'); s.p += n; return v
    def newh(s, obj): s.handles.append(obj); return len(s.handles) - 1

PRIM = {'B': 'b', 'C': 'H', 'D': 'd', 'F': 'f', 'I': 'i', 'J': 'q', 'S': 'h', 'Z': '?'}

def read_classdesc(r):
    tc = r.u('B')
    if tc == 0x70: return None
    if tc == 0x71: return r.handles[r.u('I') - 0x7E0000]
    assert tc == 0x72, hex(tc)
    name = r.utf(); suid = r.u('q'); cd = {'name': name, 'suid': suid}
    r.newh(cd)
    flags = r.u('B'); n = r.u('H'); fields = []
    for _ in range(n):
        t = chr(r.u('B')); fn = r.utf(); cls = None
        if t in 'L[': cls = read_content(r)
        fields.append((t, fn, cls))
    cd['flags'], cd['fields'] = flags, fields
    while r.u('B') != 0x78: pass  # skip class annotations (expect TC_ENDBLOCKDATA)
    cd['super'] = read_classdesc(r)
    return cd

def read_content(r):
    tc = r.u('B')
    if tc == 0x70: return None
    if tc == 0x71: return r.handles[r.u('I') - 0x7E0000]
    if tc == 0x74: s = r.utf(); r.newh(s); return s
    if tc == 0x75:  # array
        cd = read_classdesc(r); n = r.u('I'); h = r.newh(None); et = cd['name'][1]
        if et == 'B': v = r.b[r.p:r.p+n]; r.p += n
        elif et in PRIM: v = [r.u(PRIM[et]) for _ in range(n)]
        else: v = [read_content(r) for _ in range(n)]
        r.handles[h] = v; return v
    if tc == 0x73:  # object
        cd = read_classdesc(r); obj = {'__class__': cd['name']}; r.newh(obj)
        chain = []; c = cd
        while c: chain.insert(0, c); c = c['super']
        for c in chain:
            for t, fn, _ in c['fields']:
                obj[fn] = r.u(PRIM[t]) if t in PRIM else read_content(r)
            if c['flags'] & 0x01:  # SC_WRITE_METHOD: custom data
                ann = []
                while True:
                    b = r.b[r.p]
                    if b == 0x78: r.p += 1; break
                    if b == 0x77: r.p += 1; n = r.u('B'); ann.append(r.b[r.p:r.p+n]); r.p += n
                    else: ann.append(read_content(r))
                obj['__ann__' + c['name']] = ann
        if cd['name'] == 'java.util.ArrayList':
            a = obj['__ann__java.util.ArrayList']; return a[1:]  # first is blockdata(capacity)
        if cd['name'] in ('java.lang.Long', 'java.lang.Integer', 'java.lang.Short', 'java.lang.Byte'):
            return obj['value']
        return obj
    raise ValueError('tc %x at %d' % (tc, r.p - 1))

def parse(b):
    r = R(b); assert r.u('H') == 0xACED and r.u('H') == 5
    return read_content(r)

def render(pairs, w=32, h=16):
    g = [['.'] * w for _ in range(h)]
    for i in range(0, len(pairs) - 1, 2):
        y, x = pairs[i], pairs[i+1]
        if 0 <= y < h and 0 <= x < w: g[y][x] = '#'
    return '\n'.join(''.join(row) for row in g)

if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    rend = '--render' in sys.argv
    for f in [a for a in sys.argv[1:] if not a.startswith('--')]:
        raw = open(f, 'rb').read(); plain = decrypt(raw); obj = parse(plain)
        print('==', f, 'cipher', len(raw), 'plain', len(plain))
        if isinstance(obj, list):
            print('ArrayList len', len(obj), 'first 12:', obj[:12])
            continue
        for k, v in obj.items():
            if isinstance(v, (bytes, bytearray)):
                print('  %-9s byte[%d] max=%s' % (k, len(v), (max(v) if v else '-')))
                if rend and v: print(render(v))
            else:
                print('  %-9s %r' % (k, v))
