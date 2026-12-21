"""Original procedural Foley and synthetic creature vocals. Python, numpy, scipy, libsndfile."""
import ctypes as C,json,math
from pathlib import Path
import numpy as np
from scipy.signal import butter,sosfilt
root=Path('src/main/resources/assets/projecthollow')
folder=root/'sounds/essence';folder.mkdir(exist_ok=True)
sf=C.CDLL('libsndfile.so.1')
sf.sf_open.restype=C.c_void_p
rate=24000
def ogg(file,data):
 info=(C.c_int*8)(0,0,rate,1,0x200060,0,0,0)
 data=np.ascontiguousarray(data,dtype='f')
 f=C.c_void_p(sf.sf_open(str(file).encode(),0x20,C.byref(info)))
 assert f and sf.sf_write_float(f,C.c_void_p(data.ctypes.data),len(data))==len(data)
 assert not sf.sf_close(f)
def render(kind,voice,duration,seed):
 rng=np.random.default_rng(seed)
 t=np.arange(int(rate*duration))/rate;x=t/duration
 noise=rng.normal(size=len(t))
 def band(a,b):return sosfilt(butter(3,[a,b],fs=rate,btype='band',output='sos'),noise)
 def osc(freq):return np.sin(np.cumsum(freq+0*t)*math.tau/rate)
 def strikes(times,freq,decay):
  y=np.zeros(len(x))
  for start in times:
   dt=np.maximum(0,t-start)
   y+=np.exp(-dt*decay)*(np.sin(dt*math.tau*freq*rng.uniform(.9,1.1))+.5*np.sin(dt*math.tau*freq*1.71)+noise*.18)*(dt>0)
  return y
 f=voice*rng.uniform(.93,1.07)
 if kind in ['idle','detect','attack','hurt','death','cry','mutter','chatter','groan']:
  rise=kind in ['detect','cry']
  freq=f*np.interp(x,[0,.16,.45,.8,1],[.6,1.4 if not rise else .85,1.35 if rise else .93,1.12 if rise else .59,.4])
  freq*=1+.052*osc(24)+.04*osc(9)+.08*band(10,140)
  pulse=osc(freq)
  vocal=np.tanh(3*(pulse+.45*osc(1.51*freq)+.4*band(120,650)))
  y=.5*vocal+2*sosfilt(butter(2,[390,820],fs=rate,btype='band',output='sos'),vocal)+.3*band(1400,3300)
  y*=.65+.35*osc(4 if kind in ['chatter','mutter'] else 1.4)
  if kind in ['cry','death','groan']:y+=.6*osc(freq*.49)
  if kind=='chatter':y=band(300,1100)+.18*y
 elif kind in ['wind','draft','whispers','breath','swing','spectral','blade','release']:
  y=band(120,660)+.4*band(850,3400)
  if kind=='whispers':y=band(900,4200)*(.6+.4*osc(3.2))
  if kind in ['wind','draft']:y=band(60,270)+.09*band(500,940)+.02*osc(f+3*osc(.4))
  if kind in ['swing','spectral','blade','release']:y*=np.exp(-30*(x-.42)**2)
  if kind in ['blade','spectral','release']:y+=.12*osc((1.5-x)*f*4)*np.exp(-4*x)
 elif kind in ['step','impact','stomp','drums','foot']:
  y=strikes([.02,.09] if kind!='drums' else [.4,.9,2.4,2.68,4.7,5.2,6.9],f*.62,10)
  y+=band(50,350)*np.exp(-6*x)+.24*strikes([.07,.135],f*6,24)
 elif kind in ['chains','bones','rattle','draw','pebbles']:
  y=strikes(np.sort(rng.uniform(.015,duration*.88,6 if duration<2 else 19)),f*(10 if kind=='chains' else 5),10 if kind=='chains' else 48)
  if kind=='draw':y+=band(450,860)*x
 else:
  k=1 if kind=='drone' else .65+1.7*x*x
  y=sum(osc(f*r*k+2*osc(.7))*a for r,a in [(1,1),(1.51,.55),(2.01,.29),(3.98,.17)])+band(150,1200)
  if kind in ['phase','signature','crimson']:y+=strikes([duration*.63],56,5)*3
 env=np.sin(np.pi*x)**(.16 if duration<1 else .55)
 y=y*env
 for delay,gain in [(.053,.25),(.131,.18),(.23,.08)]:
  d=int(rate*delay);y[d:]+=gain*y[:-d]
 y*=np.minimum(1,(duration-t)*15)
 return y*.58/np.max(np.abs(y))
events=json.load(open(root/'sounds.json'))
manifest={}
def add(group,kinds,pitch,ambient=False):
 for kind in kinds.split():
  name=group+'_'+kind
  dur=8 if ambient else dict(cry=1.9,phase=3,signature=2.3,death=1.45,cast=1.15,detect=.83,draw=.79,groan=1.7,breath=1.2,idle=1.14,telegraph=1.05,crimson=1.4).get(kind,.46)
  files=[]
  for i in range(2):
   file=name+str(i)
   ogg(folder/(file+'.ogg'),render(kind,pitch,dur,1000+len(manifest)*2+i))
   files.append('projecthollow:essence/'+file)
  events['essence.'+name]={'sounds':files}
  manifest[name]=dict(seconds=dur,files=files,volume=.25 if ambient else .62,cooldown=240 if ambient else 95 if kind in ['idle','groan','breath','mutter'] else 7,distance=16)
add('ashjaw','breath mutter detect attack swing impact hurt death step cast draw release',184)
add('hollowborn','groan rattle detect attack spectral impact hurt death step cast draw release',105)
for i,r in enumerate(json.load(open(root/'roster.json'))):
 if r['boss']:add(r['id'],'cry stomp',125-i*2)
add('unyielding_king','phase signature',73)
add('annaza','blade crimson foot telegraph',107)
add('tribal','drums wind chatter pebbles',126,True)
add('crypt','draft whispers chains drone bones',78,True)
(root/'sounds.json').write_text(json.dumps(events,indent=2)+'\n')
Path('src/main/resources/ascension/audio.json').write_text(json.dumps(manifest,indent=2)+'\n')
