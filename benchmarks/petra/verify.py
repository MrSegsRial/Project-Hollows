import numpy as np,json,struct
for file in ['Obsidian.glb','Reserve.glb']:
 data=open(file,'rb').read();end=20+struct.unpack_from('<I',data,12)[0];g=json.loads(data[20:end])
 def arr(i):
  a=g['accessors'][i];v=g['bufferViews'][a['bufferView']]
  return np.frombuffer(data,{5121:'u1',5123:'<u2',5126:'<f4',5125:'<u4'}[a['componentType']],a['count']*{'VEC2':2,'VEC3':3,'VEC4':4,'SCALAR':1}[a['type']],end+8+v.get('byteOffset',0)+a.get('byteOffset',0)).reshape(a['count'],-1)
 vs=ts=weighted=0
 for p in g['meshes'][0]['primitives']:
  a={n:arr(i) for n,i in p['attributes'].items()};n=len(a['POSITION']);idx=arr(p['indices'])
  assert idx.max()<n and all(np.isfinite(x).all() for x in a.values())
  assert np.allclose(a['WEIGHTS_0'].sum(1),1) and a['JOINTS_0'].max()<45
  assert a['TEXCOORD_0'].min()>=-1e-5 and a['TEXCOORD_0'].max()<=1.00001
  weighted+=np.sum(a['WEIGHTS_0'][:,1]>0)
  vs+=n;ts+=idx.size//3
 assert len(g['skins'][0]['joints'])==45 and weighted
 print(file,vs,ts,weighted,len(g['materials']),len(g['animations'][0]['channels']))
