import json
from pathlib import Path
from PIL import Image

root=Path('assets/projecthollow')
index={}
for geo in sorted((root/'geo').glob('*.geo.json')):
 r=geo.name.split('.')[0]
 meta=Path(r+'.json')
 m=json.loads(meta.read_text())
 anim=root/f'animations/{r}.animation.json'
 tex=root/f'textures/entity/{r}.png'
 bank=json.loads(anim.read_text())['animations']
 g=json.loads(geo.read_text())['minecraft:geometry'][0]
 size=m['atlas']
 assert Image.open(tex).size==(size,size)
 assert g['description']['texture_width']==g['description']['texture_height']==size
 names=set();count=0
 for b in g['bones']:
  assert b['name'] not in names and ('parent' not in b or b['parent'] in names)
  names.add(b['name'])
  for cube in b.get('cubes',[]):
   u,v=cube['uv'];w,h,d=cube['size']
   assert min(u,v)>=0 and min(w,h,d)>0 and u+2*(w+d)<=size and v+h+d<=size
   count+=1
 assert 250<=count*12==m['triangles']<=500 and len(names)==m['bones']
 assert len(m['clips'])==len(bank)
 for key,c in m['clips'].items():
  a=bank[f'animation.{r}.{key}']
  assert a['loop']==c['loop'] and a['animation_length']==(c['ticks']-(0 if c['loop'] else 2))/20
  assert set(a['bones'])<=names
  for channels in a['bones'].values():
   for values in channels.values():
    if isinstance(values,dict):
     assert max(map(float,values))==a['animation_length']
     if c['loop']:assert values['0']==list(values.values())[-1],(r,key)
  if 'windows' in c:
   assert c['telegraph'][1]<c['recovery'][0]<c['ticks']
   assert all(0<=t<c['ticks'] for t in c['events'].values())
   assert sorted(set(w['ticks'][0] for w in c['windows']))==c['physical']
   for w in c['windows']:
    start,end=w['ticks']
    assert w['socket'] in names and c['telegraph'][1]<=start<end<=c['recovery'][0]
 index[r]=dict(rank=m['rank'],geometry=str(geo),texture=str(tex),animation=str(anim),combat=str(meta),clips=len(bank),triangles=count*12)
 print(r,count*12,len(bank))
assert len(index)==6
Path('index.json').write_text(json.dumps(index,indent=2)+'\n')
