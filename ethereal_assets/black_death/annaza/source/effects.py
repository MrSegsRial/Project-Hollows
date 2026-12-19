"""Fixed function compatible sprites and two phase overrides."""
import numpy as np
from pathlib import Path
from PIL import Image
D=Path(__file__).resolve().parents[1]
p=D/'textures'
a=Image.open(p/'light.png');b=Image.open(p/'core_emissive.png')
for x in range(192):
 for y in range(128):
    if a.getpixel((x,y))[3]:a.putpixel((x,y),(255,12,19,255))
    if b.getpixel((x,y))[3]:b.putpixel((x,y),(255,5 if x<128 else 48,16,255))
a.save(p/'phase_two_light.png');b.save(p/'phase_two_core.png')
y,x=np.mgrid[-1:1:256j,-1:1:256j]
r=np.hypot(x,y);ang=np.arctan2(y,x);s=np.sin
def fall(x):return np.maximum(0,1-abs(x))
def emit(k,v,c=(248,6,24),hot=(255,162,132)):
    v=np.clip(v,0,1)
    color=np.array(c)+(np.array(hot)-np.array(c))*v[:,:,None]**4
    Image.fromarray(np.dstack([color,255*v]).astype('uint8')).save(D/'effects'/(k+'.png'))
def strip(t):return (fall(t/.19)**3+.37*fall(t/.51)**2+.8*fall(t/.019))*fall(x)**.44
emit('trail',np.power((x+1)*.5,1.63)*(.64*fall(y)**1.7+.71*fall((y+.66)/.19)))
emit('cross',strip(y-x*.81)+strip(y+x*.81)+.61*fall(r/.42))
emit('wind',sum(fall((r-.48-i*.113-.058*s(3*ang+i))/.046)**2*(.49+.48*s(ang*2+i)) for i in range(4)),(113,102,132),(229,222,230))
emit('ember',fall(abs(x)*5+abs(y))**1.5+.31*fall(r/.68))
emit('spark',fall(r)**1.9*(.23+fall(s(ang*5+r)/.19))+fall(r/.19),(230,74,25),(255,244,195))
emit('sweep',fall((r-.72)/.19)**2*(.64+.35*s(ang*2))+.7*fall((r-.794)/.021))
emit('flare',fall(r)**2*(1.9+.47*s(ang*13+r*8))+.61*fall((r-.68)/.052))
emit('ash',fall(r/.93)*(.64+.35*s(6*ang+9*r))*(.73+.27*s(x*39+y*25)),(49,26,44),(216,13,29))
