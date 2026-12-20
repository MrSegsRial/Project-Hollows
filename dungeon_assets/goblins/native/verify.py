from gallery import *
index={}
for r in roles:
 m=load(r);n=p.actor
 old=json.loads((D.parent/r/'combat.json').read_text())['clips']
 for k,v in old.items():
  v.pop('first')
  assert v==m['clips'][k],(r,k)
 names=set();count=0
 for b in p.bones:
  assert b['name'] not in names and ('parent' not in b or b['parent'] in names)
  names.add(b['name'])
  for box in b.get('cubes',[]):
   count+=1
   w,h,d=box['size'];u,v=box['uv']
   assert min(w,h,d)>0 and min(u,v)>=0 and u+2*(w+d)<=64 and v+h+d<=64
 assert p.tex.shape==(64,64,3) and (count*12<=400 or r=='chieftain')
 for k,c in p.clips.items():
  assert set(c['bones'])<=names
  if c['loop']:
   for b in c['bones'].values():
    for track in b.values():
     if isinstance(track,dict):assert np.allclose(list(track.values())[0],list(track.values())[-1]),(r,k)
 files=[A/f'geo/{n}.geo.json',A/f'animations/{n}.animation.json',A/f'textures/entity/{n}.png']
 index[n]=dict(rank=m['rank'],triangles=count*12,bones=len(names),actions=len(old),timing='timing.json' if r=='fighter' else r+'.json',resources={str(f.relative_to(D)):f.stat().st_size for f in files},sockets=sorted(x for x in names if x.startswith(('socket','string','nock'))))
 print(n,count*12,len(names),len(old),index[n]['sockets'])
Path('roster.json').write_text(json.dumps(index,indent=2)+'\n')
