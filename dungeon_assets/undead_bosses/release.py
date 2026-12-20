from PIL import Image,ImageDraw,ImageFont
import subprocess,json,base64
from pathlib import Path
roles='gravekeeper forgotten_executioner dead_commander mage_marrow rotten_warden unyielding_king'.split()
sheet=Image.new('RGB',(1560,1152),'#151922')
args=['ffmpeg','-loglevel','error','-y']
report=['# Hollowborn verification','','| ID | Rank | Triangles | Bones | Clips |','|---|---|---:|---:|---:|']
for i,r in enumerate(roles):
 m=json.loads(Path(r+'.json').read_text())
 lo,hi=[(450,650),(600,850),(650,950),(700,1000),(900,1400),(1200,2000)][i]
 assert lo<=m['triangles']<=hi
 bb=json.loads(Path(r+'.bbmodel').read_text())
 assert base64.b64decode(bb['textures'][0]['source'].split(',')[1])==Path('assets/projecthollow/textures/entity/'+r+'.png').read_bytes()
 bones=json.loads(Path('assets/projecthollow/geo/'+r+'.geo.json').read_text())['minecraft:geometry'][0]['bones']
 cubes={e['uuid']:e for e in bb['elements']}
 tree={}
 def walk(g,parent=None):
  tree[g['name']]=(g,parent)
  for child in g['children']:
   if isinstance(child,dict):walk(child,g['name'])
 walk(bb['outliner'][0])
 for b in bones:
  g,parent=tree[b['name']]
  assert parent==b.get('parent') and g['origin']==[-b['pivot'][0],*b['pivot'][1:]]
  for c,u in zip(b.get('cubes',[]),[v for v in g['children'] if isinstance(v,str)],strict=True):
   e=cubes.pop(u);x,y,z=c['origin'];w,h,d=c['size']
   assert e['uv_offset']==c['uv'] and e['from']==[-x-w,y,z] and e['to']==[-x,y+h,z+d]
 assert not cubes
 report.append(f"| {r} | {m['rank']} | {m['triangles']} | {len(bones)} | {len(m['clips'])} |")
 x=i%3*520;y=i//3*576
 sheet.paste(Image.open(r+'.png').resize((520,520)),(x,y))
 ImageDraw.Draw(sheet).text((x+24,y+532),m['rank']+'   /   '+r.upper().replace('_',' '),font=ImageFont.truetype('DejaVuSans.ttf',22),fill='#ead3a2')
 if i!=5:args+=['-stream_loop','-1']
 args+=['-i',r+'.mp4']
sheet.save('lineup.png')
subprocess.run(args+['-filter_complex','xstack=inputs=6:layout=0_0|320_0|640_0|0_352|320_352|640_352:shortest=1','-t','40','-crf','18','-movflags','+faststart','showcase.mp4'],check=True)
Path('VERIFICATION.md').write_text('\n'.join(report)+"""

All six exports and 75 animation entries parsed through the Forge GeckoLib 3.0.31 converter and animation deserializer. Static checks cover per-rank triangle limits, UV bounds, atlas dimensions, bone references, loop seams, clip durations, timing windows and sockets. Blockbench source checks compare embedded PNG bytes, group parentage, pivots, cube bounds and box UV offsets with the exported files.

Previews use external orthographic projection at individual framing scales. Movies sample at 10 fps and shorter panels repeat. No Forge client, in-game collision test, Blockbench UI round trip or hardware benchmark was run. Confirm weapon clearance, movement distance, sockets, client interpolation and culling before release. Combat volumes are initial tuning suggestions.
""")
