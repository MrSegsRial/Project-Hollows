import subprocess,json,hashlib,numpy as np,ctypes as C
from pathlib import Path
from PIL import Image
root=Path('src/main/resources/assets/projecthollow')
data=json.load(open('src/main/resources/ascension/audio.json'))
events=json.load(open(root/'sounds.json'))
sf=C.CDLL('libsndfile.so.1');sf.sf_open.restype=C.c_void_p
seen=set();peaks=[]
for key,d in data.items():
 assert events['essence.'+key]['sounds']==d['files']
 for f in d['files']:
  path=root/'sounds'/(f.split(':')[1]+'.ogg')
  info=(C.c_int*8)()
  stream=C.c_void_p(sf.sf_open(str(path).encode(),16,C.byref(info)))
  assert stream and info[2]==24000 and info[3]==1 and info[4]==0x200060
  samples=np.empty(info[0],dtype='f')
  assert sf.sf_read_float(stream,C.c_void_p(samples.ctypes.data),len(samples))==len(samples)
  sf.sf_close(stream)
  peaks.append(abs(samples).max())
  assert .01<peaks[-1]<1 and abs(len(samples)/24000-d['seconds'])<.001
  seen.add(hashlib.sha256(samples.tobytes()).digest())
assert len(seen)==122
print(len(data),'events',len(seen),'mono Vorbis clips. Highest decoded peak',max(peaks))
icons=set()
for path in (root/'textures/items').glob('essence_*.png'):
 im=Image.open(path);assert im.size==(32,32);icons.add(im.tobytes())
 assert json.load(open(root/'models/item'/(path.stem+'.json')))['textures']['layer0']=='projecthollow:items/'+path.stem
 assert 'item.projecthollow.'+path.stem+'.name=' in (root/'lang/en_us.lang').read_text()
assert len(icons)==36
print('36 unique sprites, model links and English keys')
