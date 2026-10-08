import sys, os, collections
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from digidb import decrypt, parse
A = sys.argv[1]
allc = parse(decrypt(open(os.path.join(A,'Digimon.DB'),'rb').read()))
st=collections.Counter(); ty=collections.Counter(); bad=0; maxr=maxc=0; minr=minc=99; imgs=collections.Counter(); sl=collections.Counter(); cc=collections.Counter(); mh=collections.Counter(); nummis=0
for i in range(752):
    o = parse(decrypt(open(os.path.join(A,'Digimon%d.DB'%i),'rb').read()))
    st[o['stage']]+=1; ty[o['type']]+=1; sl[o['sleeptime']]+=1; cc[o['callCycle']]+=1; mh[o['megahit']]+=1
    if o['number']!=i: nummis+=1
    if allc[i]!=o['checkSum'] or o['checkSum']%929: bad+=1
    imgs[o['img']]+=1
    for k,v in o.items():
        if isinstance(v,(bytes,bytearray)) and v:
            vv=[x-256 if x>127 else x for x in v]
            maxr=max(maxr,max(vv[0::2])); maxc=max(maxc,max(vv[1::2])); minr=min(minr,min(vv[0::2])); minc=min(minc,min(vv[1::2]))
    if i in (1,2,3,5,40,100,500,751): print(i,{k:v for k,v in o.items() if not isinstance(v,(bytes,bytearray))})
print('stage',sorted(st.items())); print('type',sorted(ty.items())); print('sleep',sorted(sl.items())); print('callCycle',sorted(cc.items())); print('megahit',sorted(mh.items()))
print('checksum mismatches',bad,'number mismatches',nummis,'row',minr,maxr,'col',minc,maxc); print('imgs',imgs.most_common(5))
