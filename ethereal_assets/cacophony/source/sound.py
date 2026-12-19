"""Original vocal tract and struck-mode synthesizer, no sampled input."""
import sys,subprocess,zlib
import numpy as np
from scipy.signal import butter,sosfilt,resample_poly
from score import *
n=sys.argv[1]
p=Path('cacophony',n,'sounds')
p.mkdir(parents=True,exist_ok=True)
index=names.index(n)
H,Q,R,B,A=[i==index for i in range(5)]
# root, resonant metal, tract bands, material damping
root,metal,bands,mass,identity=[
 (97,733,[398,815,1480],1,'three uneven glottal beats and split harmonics'),
 (64,506,[311,658,1140],1.18,'guttural rasp rising into a nasal howl'),
 (216,1436,[625,1360,1910],.68,'beating fork pair and fast friction trill'),
 (46,224,[196,427,760],1.84,'bellows, grinding low reeds and a pressure wave'),
 (356,1102,[730,1420,2240],.69,'swept vowel and feather harmonics')][index]
rate=44100
timings=score(n)
standard=foundation(n)
events={}
def render(kind,key,num,duration):
    rng=np.random.default_rng(zlib.crc32(f'soundscapes/{n}/{key}/{num}'.encode()))
    t=np.arange(round(duration*rate))/rate
    u=t/duration
    exp=np.exp; sin=np.sin; tau=2*np.pi
    def band(lo,hi,x=None):
        if x is None:x=rng.normal(size=len(t))
        y=sosfilt(butter(3,[lo,hi],btype='bandpass',fs=rate,output='sos'),x)
        return y/(y.std()+1e-7)
    def shape(*v):return np.interp(u,np.linspace(0,1,len(v)),v)
    def sine(f):return sin(tau*np.cumsum(f+0*t)/rate+rng.uniform(0,tau))
    def strike(at,release):
        d=np.maximum(t-at,0)
        return (1-exp(-d*1330))*exp(-d/release)
    def peak(at,width):return exp(-((t-at)/width)**2)
    f=root*rng.uniform(.94,1.06)
    g=metal*rng.uniform(.963,1.037)
    def modes(at,length,ratio=1):
        # Inharmonic shell modes with short, damped upper partials.
        return sum(sine(g*ratio*r*(1+.009*sin(47*t)))*strike(at+j*.002,length/r)/r**1.46
                   for j,r in enumerate([1,1.024,1.51,2.361,3.06]))
    def drum(at,power):
        d=np.maximum(t-at,0)
        return (sine((83/mass)*(1+2.45*exp(-46*d)))+.38*band(49,198))*strike(at,.093*mass*power)
    def throat(hz):
        phase=tau*np.cumsum(hz)/rate
        reed=np.tanh(2.3*(sin(phase+.38*sin(.51*phase))+.29*band(50,816)))
        formants=[band(v*.78,v*1.16,reed) for v in bands]
        return .46*reed+.44*formants[0]*shape(.6,1,.34)+.32*formants[1]*shape(.2,1,.85)+.14*formants[2]
    flutter=1+.03*band(6,34)+.041*sin(tau*t*rng.uniform(4,8))
    if kind in ('wind','voice'):
        path={'idle':(.68,.83,.75,1,.59),'detect':(.81,1.12,1.78,1.56,1.15),
              'hurt':(1.92,1.36,1.58,.78,.49),'death':(1.37,.91,1.24,.64,.37),
              'aggression':(.52,1.52,1.14,1.53,.84),'charge':(.7,1.38,1.86,1.52,1.34),
              'recovery':(1.15,.93,.64,.56,.38),'spawn':(.31,.58,1.03,1.47,.86)}
        contour=shape(*path.get(key,(.48,.76,1,1.32,1.94)))
        if Q and key in ('howl_wind','aggression'):contour=shape(.62,.92,1.9,2.4,2.16,1.64)
        hz=f*flutter*contour
        x=throat(hz)
        if H:
            x+=.33*sine(hz*1.47)+.21*sine(hz*2.08)
            x*=.29+sum(peak(a*duration,duration*b) for a,b in [(.16,.084),(.39,.056),(.73,.16)])
        if Q:x+=.55*band(90,490)*shape(1,.79,.19)+.66*sine(hz*2.02)*shape(0,1,.68)
        if R:
            x=.45*x+.51*sine(g*.64*(.68+.61*u))+.45*sine(g*.64*(.684+.68*u))
            x+=.49*band(1200,3300)*(.52+.48*sin(tau*(8*t+19*t*u)))
        if B:
            x+=.76*band(39,113)+.45*sine(hz*1.48)+.38*sine(hz*2.13)
            x+=.42*band(185,612)*(.6+.4*sin(89*t+3*sin(37*t)))
        if A:
            sweep=hz*(1+.086*sin(tau*t*9))
            x=.39*x+.85*sine(sweep)+.29*sine(sweep*1.989)+.22*band(1260,3170)
        x*=shape(0,.89,1,.84,.29,0) if kind=='voice' else shape(.05,.45,.8,1,1)
        if kind=='wind':
            x+=u**1.3*(.49*band(100,550)+.33*sine(g*(.45+.81*u))+.31*sine(g*(.84+.46*u)))
            if B:x+=.6*drum(.06,.85)+.48*drum(duration*.47,.7)
        if key=='death':
            x*=.65+.35*sin(32*t+50*t*u)
            x+=.63*drum(duration*.76,1)+.23*modes(duration*.74,.25)
        if key=='aggression' and B:x+=1.33*drum(duration*.52,1.72)
        if key=='recovery':x=.46*x+.38*band(210,1170)*shape(.25,1,.7,.17,0)
    elif kind=='step':
        scale={'walk':.73,'run':.89,'sprint':1.08,'charge_step':1.27,'landing':.76}.get(key,1)
        x=scale*drum(.002,scale)+.21*modes(.021,.086)
        for j in range(3 if Q else 2):
            x+=.46*band(600,3540)*strike(.003+j*rng.uniform(.014,.034),.015)
        if B:x+=.62*band(74,263)*strike(.028,.17)+.28*modes(.051,.18,.71)
    elif kind=='air':
        x=band(148,1150)*peak(.32*duration,.162*duration)
        x+=.33*sine(g*(1.39-u))*peak(.31*duration,.24*duration)+.29*modes(.29*duration,.146)
        if A:x+=.4*band(1210,3560)*(.56+.44*sin(t*94))*shape(0,1,.45,0)
        if key=='brake':x+=.66*band(86,513)*strike(.02,.26)
    else:
        # A burst starts at the exact marker. End before the next sustained beat.
        ratio={'sonic_pulse':1,'sustained':1.27,'resonance_overload':.63,'shockwave':.79,
               'seismic_chord':.55,'fork_lunge':1.42,'pounce':.73,'slam':.69}.get(key,.94)
        hz=f*flutter*(1.03+1.41*exp(-6*u))*ratio
        x=1.22*drum(.001,1.56)+.45*band(460,2630)*strike(0,.052)
        x+=.54*modes(.006,.24*mass,ratio)+.69*throat(hz)*strike(.004,duration*.39)
        if A or Q:x+=sine(hz*(1+.095*sin(51*t)))*strike(.012,duration*.56)
        if R:x+=.44*modes(.018,.16,.83)*(.65+.35*sin(187*t))
        if H:x+=.41*sine(hz*1.505)*strike(.024,.22)
        if B:
            x+=.93*band(42,143)*strike(.015,.33)+.61*band(164,615)*strike(.068,.19)
            if key in ('shockwave','slam','resonance_overload'):
                x+=.88*drum(.24,1.54)+.45*modes(.36,.58,.73)
    # Staggered cavity reflections and broad bandwidth limit
    x+=.17*np.interp(t-.053-.002*sin(54*t),t,x,left=0)+.1*np.interp(t-.131,t,x,left=0)
    x=band(35,4950,np.tanh(.63*x))
    x*=np.minimum(1,t/.003)*np.minimum(1,(duration-t)/(.014 if kind=='wind' else .045))
    return x*min(.48/abs(x).max(),.103/x.std())

def cue(k,kind,seconds,cues,desc,count=2,gain=.47,fixed=False):
    e=events[k]=dict(description=desc+' · '+identity,cues_ticks=cues,volume=gain,
          pitch=[1,1] if fixed else [.966,1.034],takes=[])
    if '--reuse' in sys.argv and (p/'events.json').exists():
        cached=json.loads((p/'events.json').read_text())['events'].get(k)
        if cached and all((p.parent/a['file']).exists() for a in cached['takes']):
            e['takes']=cached['takes']
            return
    for i in range(count):
        x=render(kind,k,i,seconds)
        path=p/f'{k}_{i+1}.ogg'
        cmd=['ffmpeg','-loglevel','error','-y']
        subprocess.run(cmd+['-f','f32le','-ar','44100','-ac','1','-i','-','-c:a','libvorbis','-q:a','5',str(path)],input=x.astype('<f4').tobytes(),check=True)
        y=np.frombuffer(subprocess.check_output(cmd+['-i',str(path),'-f','f32le','-']),dtype='<f4')
        peak=abs(resample_poly(y,4,1)).max()
        assert .02<peak<.72 and .004<y.std()<.14
        e['takes'].append(dict(file='sounds/'+path.name,seconds=round(len(y)/rate,5),
            peak_dbfs=round(float(20*np.log10(abs(y).max())),2),peak_dbtp_4x=round(float(20*np.log10(peak)),2)))
cue('idle','voice',1.21*mass,{'idle':[0],'resonance_idle':[0]},'Resting call',3,.25)
for k,d,g in [('detect',.56,.44),('aggression',1.49,.55),('hurt',.48,.41),('spawn',.91,.44)]:
    cue(k,'voice',d*mass,{('on_'+k if k in ('detect','aggression') else k):[0]},k.title(),3 if k=='hurt' else 2,g)
cue('death','voice',durations(n)['death']/20,{'death':[0]},'Unstable collapse',2,.49,True)
for k in ['walk','run']:
    cue(k,'step',.33*mass,{k:[0,standard[k]['ticks']/2]},k.title()+' contact',4,.31 if k=='walk' else .39)
for k in ['attack','heavy_attack','rapid','lunge','slam']:
    if k in standard:
        cue(k,'air' if k in ['rapid','lunge'] else 'hit',dict(rapid=.21,lunge=.38,slam=1.6).get(k,(.47 if k=='attack' else .71)*mass),{k:standard[k]['impact']},'Contact accent',3,.52)
if B or Q:cue('charge','voice',1.3*mass,{'charge':[0]},'Charge entry',2,.53)
if B:
    cue('sprint','step',.68,{k:[c['tick'] for c in v['contacts']] for k,v in standard.items() if 'contacts' in v and k!='charge'},'Pursuit stride',4,.45)
    cue('charge_step','step',.71,{'charge':[0,7]},'Ram contact',4,.49)
    cue('brake','air',.68,{'sprint_stop':[8]},'Heel drag')
if A:
    cue('wing','air',.44,{'flight':[0]},'Flight beat',4,.34)
    cue('takeoff','air',.84,{'takeoff':[1]},'Wing flare')
    cue('landing','step',.38,{'landing':[16]},'Talon contact')
cue('buildup','wind',durations(n)['acoustic_buildup']/20,{'acoustic_buildup':[0]},'Pressure rise',2,.39,True)
cue('expand','air',durations(n)['chamber_expansion']/20,{'chamber_expansion':[0]},'Chamber opening',2,.35)
release={'acoustic_recovery':[0]}
for k,(length,hits) in timings.items():
    m=markers(n,k,hits,length)
    gap=3 if B else 1
    cue(k+'_wind','wind',(hits[0]-gap)/20,{k:[0]},'Inhale before '+k,2,.42,True)
    tail=min(.83*mass,(length-hits[-1])/20) if len(hits)==1 else (hits[1]-hits[0]-.5)/20
    cue(k,'hit',tail,{k:hits},'Resonant discharge',3 if len(hits)>1 else 2,.56,True)
    release[k]=[m['recovery']]
for k,c in standard.items():
    if not c['impact']:continue
    hit=c['impact'][0]
    mark=markers(n,k,c['impact'],c['ticks'])
    if k=='charge':
        cue('charge_hit','hit',.42,{'charge':[hit]},'Jaw and chest contact',2,.46,True)
    else:
        cue(k+'_wind','wind',(hit-(3 if B else 1))/20,{k:[0]},'Short vocal intake before '+k,2,.36,True)
    release[k]=[mark['recovery']]
if B:events['run']['cues_ticks']['pursuit']=[0,10]
cue('recovery','voice',.51*mass,release,'Vented breath',2,.28)
# End-of-stream granule is the authoritative Vorbis sample count.
# Decoders may include part of the final transform block after this point.
for event in events.values():
    for item in event['takes']:
        raw=(p.parent/item['file']).read_bytes()
        pos=raw.rindex(b'OggS')
        assert raw[pos+5]&4
        frames=int.from_bytes(raw[pos+6:pos+14],'little')
        item.setdefault('decoded_seconds',item['seconds'])
        item['seconds']=round(frames/rate,5)
(p/'events.json').write_text(json.dumps(dict(format='Vorbis mono 44100 Hz',source='cacophony/source/sound.py',events=events),indent=2)+'\n')
