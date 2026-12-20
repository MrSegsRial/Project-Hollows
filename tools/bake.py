"""Build combat tracks from the 7044161 dungeon_assets checkout."""
import json,sys,numpy as np
from pathlib import Path
from scipy.spatial.transform import Rotation
base=Path(sys.argv[1])
out=Path('src/main/resources/assets/projecthollow')
def read(p):return json.loads(p.read_text())
def sample(d,t):
 if isinstance(d,list):return np.array(d)
 return np.array([np.interp(t,list(map(float,d)),v) for v in zip(*d.values())])
ranks=['F','F+','E','E+','D','D+']
roster=[]
themes={}
for group in ['goblins/native','undead','undead_bosses']:
 folder=base/group
 for f in sorted(folder.glob('*.json')):
  d=read(f)
  if not isinstance(d,dict) or 'clips' not in d or 'id' not in d:continue
  id=d['id'];g=id.startswith('goblin')
  boss=group=='undead_bosses' or g and id[7:] in read(folder/'boss_index.json')
  data=read(folder/'bosses.json').get(id[7:],{}) if g else {}
  if data:d['rank']=data['rank']
  i=ranks.index(d['rank'])
  bones=read(out/'geo'/f'{id}.geo.json')['minecraft:geometry'][0]['bones']
  animations=read(out/'animations'/f'{id}.animation.json')['animations']
  scale=animations['animation.'+id+'.idle']['bones']['root'].get('scale',[1])[0]
  height=max(c['origin'][1]+c['size'][1] for b in bones for c in b.get('cubes',[]))*scale/16
  d.update(boss=boss,ash=g,height=round(height,2),health=data.get('health',(60+50*i if boss else 12+7*i)),damage=data.get('damage',3+2*i+2*boss),armor=data.get('armor',2*i),speed=data.get('speed',.24),xp=data.get('xp',(45+45*i if boss else 10+18*i)))
  for k,v in d['clips'].items():
   if v['loop'] or k in ('death','spawn','stagger','heavy_stagger'):continue
   a=animations['animation.'+id+'.'+k]['bones']
   tracks=v['tracks']={}
   for tick in range(v['ticks']+1):
    t=max(0,tick-2)/20
    mats={'':np.eye(4)}
    for b in bones:
     name=b['name'];p=np.array(b['pivot']);ch=a.get(name,{})
     m=np.eye(4);m[:3,:3]=Rotation.from_euler('xyz',sample(ch.get('rotation',[0,0,0]),t)*[-1,1,-1],degrees=True).as_matrix()@np.diag(sample(ch.get('scale',[1,1,1]),t))
     m[:3,3]=p+sample(ch.get('position',[0,0,0]),t)-m[:3,:3]@p
     m=mats[name]=mats[b.get('parent','')]@m
     if name.startswith('socket_') or name.startswith('hand_'):tracks.setdefault(name,[]).append(((m[:3,:3]@p+m[:3,3])/16).round(4).tolist())
  print(id,d['rank'],height)
  roster.append(d)
(out/'roster.json').write_text(json.dumps(roster,separators=(',',':')))
