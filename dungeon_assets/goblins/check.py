import json,struct,numpy as np,sys
from pathlib import Path
out=[]
for role in 'scout fighter archer assassin shaman chieftain'.split():
 d=Path(role);meta=json.loads((d/'combat.json').read_text());data=(d/'model.glb').read_bytes()
 end=20+struct.unpack_from('<I',data,12)[0];g=json.loads(data[20:end])
 def arr(i):
  a=g['accessors'][i];v=g['bufferViews'][a['bufferView']]
  return np.frombuffer(data,{5121:'u1',5123:'<u2',5126:'<f4',5125:'<u4'}[a['componentType']],a['count']*{'VEC2':2,'VEC3':3,'VEC4':4,'SCALAR':1}[a['type']],end+8+v.get('byteOffset',0)+a.get('byteOffset',0)).reshape(a['count'],-1)
 vs=ts=0
 for p in g['meshes'][0]['primitives']:
  a={n:arr(i) for n,i in p['attributes'].items()};n=len(a['POSITION']);idx=arr(p['indices'])
  assert idx.max()<n and all(np.isfinite(x).all() for x in a.values())
  assert np.allclose(a['WEIGHTS_0'].sum(1),1) and a['JOINTS_0'].max()<meta['bones']
  assert a['TEXCOORD_0'].min()>=-1e-5 and a['TEXCOORD_0'].max()<=1.00001
  vs+=n;ts+=idx.size//3
 assert ts==meta['triangles'] and (ts<=3500 or role=='chieftain')
 assert set(meta['sockets'])<={n['name'] for n in g['nodes'] if 'name' in n}
 anim=g['animations'][0]
 assert len(g['skins'][0]['joints'])==meta['bones']
 assert all(np.isfinite(arr(a['output'])).all() for a in anim['samplers'])
 last=max(arr(a['input']).max() for a in anim['samplers'])
 assert np.isclose(last*20,max(c['first']+c['ticks'] for c in meta['clips'].values()))
 for k,c in meta['clips'].items():
  assert all(0<=t<c['ticks'] for t in c['physical']+list(c['events'].values()))
  if 'recovery' in c:assert c['telegraph'][1]<c['recovery'][0]<=c['ticks']
 out.append(dict(role=role,rank=meta['rank'],triangles=ts,bones=meta['bones'],clips=len(meta['clips']),vertices=vs,glb_bytes=len(data),geometry_bytes=48*vs+ts*6,manifest=role+'/combat.json'))
 print(list(out[-1].values()))
json.dump(out,open('index.json','w'),indent=2)
