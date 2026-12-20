from court import *

config=json.loads(Path('bosses.json').read_text())
index={}
for r in order:
 m=load(r)
 assert m['rank']==config[r]['rank']
 names=set()
 count=0
 size=len(p.tex)
 for b in p.bones:
  assert b['name'] not in names and ('parent' not in b or b['parent'] in names)
  names.add(b['name'])
  for c in b.get('cubes',[]):
   w,h,d=c['size'];u,v=c['uv']
   assert min(u,v)>=0 and u+2*(w+d)<=size and v+h+d<=size
   count+=1
 for k,c in m['clips'].items():
  a=p.clips['animation.'+p.actor+'.'+k]
  assert a['loop']==c['loop'] and a['animation_length']==(c['ticks']-(0 if c['loop'] else 2))/20
  assert set(a['bones'])<=names
  if c['loop']:
   for channels in a['bones'].values():
    for values in channels.values():
     if type(values)==dict:assert np.allclose(values['0'],list(values.values())[-1])
  if 'telegraph' in c:
   assert 0<=c['telegraph'][1]<c['recovery'][0]<c['ticks']
   assert all(c['telegraph'][1]<t<c['recovery'][0] for t in c['physical'])
   assert all(0<=t<c['ticks'] for t in c['events'].values())
   if r!='chieftain':
    assert c['physical']==[e['tick'] for e in c['contacts']]
    assert all(e['socket'] in names for e in c['contacts'])
 paths=[A/f'geo/{p.actor}.geo.json',A/f'animations/{p.actor}.animation.json',A/f'textures/entity/{p.actor}.png']
 index[r]=dict(id=p.actor,rank=m['rank'],timing=r+'.json',resources=[str(f.relative_to(D)) for f in paths],bones=len(names),triangles=count*12,atlas=size,clips=len(m['clips']),sockets=sorted(n for n in names if n.startswith('socket')))
 print(r,count*12,len(names),len(m['clips']))
Path('boss_index.json').write_text(json.dumps(index,indent=2)+'\n')
