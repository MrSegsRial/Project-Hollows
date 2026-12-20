import sys,subprocess,json
from pathlib import Path
sys.path.insert(0,'../goblins/native')
import preview as p
from PIL import Image,ImageDraw,ImageFont
import numpy as np
roles='rotwalker skeleton_archer restless_soldier grave_stalker undead_knight bone_mage'.split()
A=Path('assets/projecthollow')
actors=[]
for r in roles:
 m=json.loads(Path(r+'.json').read_text())
 bones=json.loads((A/f'geo/{r}.geo.json').read_text())['minecraft:geometry'][0]['bones']
 tex=np.asarray(Image.open(A/f'textures/entity/{r}.png'))[:,:,:3]
 bank=json.loads((A/f'animations/{r}.animation.json').read_text())['animations']
 seq=[(k,t) for k,c in m['clips'].items() if k=='walk' or 'telegraph' in c for t in range(c['ticks'])]
 actors.append((r,bones,tex,bank,m,seq))
 print(r,m['triangles'],len(bank))
def frame(N,i=None):
 out=Image.new('RGB',(N*3,(N+36)*2),'#11151e')
 for j,(p.actor,p.bones,p.tex,p.clips,m,seq) in enumerate(actors):
  k,t=('idle',7) if i==None else seq[i%len(seq)]
  span=(48 if j==4 else 41) if i==None else [46,56,61,58,83,60][j]
  angle=[24,-55,32,-14,28,-24][j]
  x=j%3*N;y=j//3*(N+36)
  out.paste(p.render(k,t,angle,N,-10,span,.86 if i==None else .73),(x,y))
  label=m['rank']+'  /  '+p.actor.replace('_',' ').title() if i==None else k.upper()+'   '+str(t)
  ImageDraw.Draw(out).text((x+16,y+N+6),label,font=ImageFont.truetype('DejaVuSans.ttf',18),fill='#a4ecde')
 return out
frame(480).save('legion.png')
if 'film' in sys.argv:
 proc=subprocess.Popen(['ffmpeg','-loglevel','error','-y','-f','rawvideo','-s','864x648','-pix_fmt','rgb24','-r','20','-i','-','-pix_fmt','yuv420p','-crf','18','legion.mp4'],stdin=subprocess.PIPE)
 for i in range(max(len(a[-1]) for a in actors)):proc.stdin.write(frame(288,i).tobytes())
 proc.stdin.close();assert proc.wait()==0
