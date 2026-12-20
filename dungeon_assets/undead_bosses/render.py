import sys,json,subprocess
from pathlib import Path
sys.path.insert(0,'../goblins/native')
import preview as p
from PIL import Image,ImageDraw,ImageFont
import numpy as np
r=p.actor=sys.argv[1];A=Path('assets/projecthollow')
p.tex=np.asarray(Image.open(A/f'textures/entity/{r}.png'))[:,:,:3]
p.bones=json.loads((A/f'geo/{r}.geo.json').read_text())['minecraft:geometry'][0]['bones']
p.clips=json.loads((A/f'animations/{r}.animation.json').read_text())['animations']
m=json.loads(Path(r+'.json').read_text())
scale=p.clips['animation.'+r+'.idle']['bones']['root']['scale'][0]
angle=-28 if r=='mage_marrow' else 22
p.render('idle',6,angle,620,-10,scale*(60 if r=="unyielding_king" else 52),.85).save(r+'.png')
seq=[(k,t) for k,c in m['clips'].items() if 'telegraph' in c for t in range(0,c['ticks'],2)]
proc=subprocess.Popen(['ffmpeg','-loglevel','error','-y','-f','rawvideo','-s','320x352','-pix_fmt','rgb24','-r','10','-i','-','-pix_fmt','yuv420p','-crf','18',r+'.mp4'],stdin=subprocess.PIPE)
font=ImageFont.truetype('DejaVuSans.ttf',14)
for k,t in seq:
 out=Image.new('RGB',(320,352),'#11141d')
 out.paste(p.render(k,t,angle+10,320,-12,scale*(99 if r=="unyielding_king" else 78),.74))
 ImageDraw.Draw(out).text((9,327),m['rank']+'  '+r.replace('_',' ').title()+'  /  '+k+' '+str(t),font=font,fill='#ecd9ba')
 proc.stdin.write(out.tobytes())
proc.stdin.close();assert proc.wait()==0
