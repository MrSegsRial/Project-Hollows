"""Compile the existing combat sidecars into independent visual cues."""
import json
from pathlib import Path
out={}
for r,color in zip('gravekeeper forgotten_executioner dead_commander mage_marrow rotten_warden unyielding_king'.split(),[0xb7ed58,0xff5425,0x23efcf,0xbb55ff,0xff7924,0x37dcff]):
 m=json.loads(Path('../'+r+'.json').read_text())
 for k,c in m['clips'].items():
  if 'telegraph' not in c:continue
  key=r+'/'+k
  cues=out[key]=[]
  def add(kind,start,end,node,radius=1,rgb=color,lock=-1):
   assert node in m['sockets'] and 0<=start<end<=c['ticks'],(key,node,start,end)
   cues.append(dict(kind=kind,start=start,end=end,node=node,radius=radius,rgb=rgb,lock=lock))
  e=c['events'];T=c['ticks']
  for w in c['windows']:
   t=w['ticks'][0];n=w['socket']
   if n=='socket_edge':
    add('trail',t-6,min(T,t+6),n,.86 if r=='rotten_warden' else .55)
    add('charge',max(1,t-12),t,n,.2)
   add('shards',t,min(t+9,T),n,.86 if r=='rotten_warden' else .55,lock=t)
  for name,rad in [('ring',m.get('ring_radius_blocks',2.8)),('wave',3),('echo',5)]:
   if name in e:add('ring',e[name],min(T,e[name]+14),'socket_edge',rad,lock=c['physical'][-1])
  if 'guard' in e or 'parry' in e:
   add('guard',e.get('guard',e.get('parry')),e['release'],'socket_bash' if k=='guard' else 'socket_weapon',.7,0xffdc7a)
  if 'rush' in e:add('helix',e['rush'],e['stop'],'socket_core',1.25)
  if 'step' in e:add('ring',e['step'],e['step']+10,'socket_ground',1.1,lock=e['step'])
  if r=='mage_marrow':
   t=e['release'];rad=m['spells'][k]['radius_blocks']
   add('charge',e['cast'],t,'socket_projectile',.43)
   add('helix',e['channel'],t,'socket_projectile',.6,0x56ffcd)
   add(k,t,T,m['spells'][k]['origin'],rad,lock=t)
   if k in ['summon','blight']:add('seal',e['cast'],T,'socket_ground',rad,0x58ffd1,e['cast'])
  if k=='phase_transition':
   add('helix',12,46,'socket_core',1.35)
   add('charge',26,T,'socket_rune',.6)
   add('shards',33,46,'socket_crown',1.4,lock=33)
   add('ring',33,51,'socket_ground',4,lock=33)
  if 'flare' in e:add('shards',e['flare'],T,'socket_edge',1.1,0xffffff,e['flare'])
  if r=='unyielding_king' and k in m['phase2']:add('spectral',0,T,'socket_rune',.14)
  assert cues
Path('legion_fx.json').write_text(json.dumps(out,indent=1)+'\n')
print(len(out),sum(map(len,out.values())))
