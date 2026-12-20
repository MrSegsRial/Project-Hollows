import bpy as b,json
from pathlib import Path
d=Path(b.data.filepath).parent
m=json.loads((d/'combat.json').read_text())
s=b.context.scene;r=b.data.objects['Tribe']
for name,c in m['clips'].items():
 for t in c['physical']+list(c['events'].values()):
  s.frame_set(t+c['first'])
  print('TEST',d.name,name,t,[(n,tuple(round(x,2) for x in r.pose.bones[n].head)) for n in m['sockets'] if n.startswith('tip') or n=='socket_string'])
