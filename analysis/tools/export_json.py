import sys, os, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from digidb import decrypt, parse
A, out = sys.argv[1], sys.argv[2]
res = {'checksums': parse(decrypt(open(os.path.join(A,'Digimon.DB'),'rb').read())), 'digimon': []}
for i in range(752):
    o = parse(decrypt(open(os.path.join(A,'Digimon%d.DB'%i),'rb').read())); o.pop('__class__')
    res['digimon'].append({k: (list(v) if isinstance(v,(bytes,bytearray)) else v) for k,v in o.items()})
json.dump(res, open(out,'w',encoding='utf-8'), ensure_ascii=False)
print('wrote', out, os.path.getsize(out))
