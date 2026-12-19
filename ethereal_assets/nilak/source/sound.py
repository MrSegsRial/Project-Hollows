"""Synthesize gliding ice fractures, wind, pressure and resonant calls."""
import sys,zlib,subprocess
from score import *
import numpy as np
from scipy.signal import butter,sosfilt,resample_poly
n=sys.argv[1];p=Path('nilak',n,'sounds');p.mkdir(parents=True,exist_ok=True)
H,Q,R,B,A=[n==v for v in names]
f0,mass,tract,identity=[
 (92,1,493,'irregular ice creak and hollow call'),
 (68,1.13,384,'snarling bass under splintering plates'),
 (213,.72,891,'rising blade whistle and brittle ring'),
 (45,1.84,248,'glacial pressure and rolling fracture'),
 (318,.79,1054,'crystal cry and long wind reflections')][names.index(n)]
events={};timings=score(n);standard=foundation(n);rate=44100
def render(kind,k,i,seconds):
    rng=np.random.default_rng(zlib.crc32(f'Nilak:{n}:{k}:{i}'.encode()))
    t=np.arange(round(rate*seconds))/rate;u=t/seconds
    sin=np.sin;exp=np.exp
    def wave(f):return sin(np.cumsum(f+0*t)*2*np.pi/rate+rng.uniform(0,6.28))
    def filt(lo,hi,v=None):
        if v is None:v=rng.normal(size=len(t))
        a=sosfilt(butter(3,[lo,hi],fs=rate,btype='bandpass',output='sos'),v)
        return a/(a.std()+1e-7)
    def curve(*a):return np.interp(u,np.linspace(0,1,len(a)),a)
    def bump(a,b):return exp(-((t-a)/b)**2)
    def tap(a,b):
        d=np.maximum(t-a,0)
        return (1-exp(-1800*d))*exp(-d/b)
    # Dispersive waves through a stressed sheet, followed by inharmonic ringing.
    def split(a,scale=1):
        d=np.maximum(t-a,0)
        hz=rng.uniform(290,390)*scale/mass
        return (wave(hz*(.58+4.2*exp(-63*d)))+.53*filt(830,3200))*tap(a,.033*mass)+.35*filt(310,1700)*tap(a+.018,.048)
    def ring(a,root,decay):
        return sum(amp*wave(root*ratio*rng.uniform(.976,1.024))*tap(a,decay/ratio**.52)
                   for ratio,amp in [(1,1),(1.493,.51),(2.71,.27),(3.86,.13)])
    def pressure(a):
        return (wave(43+93*exp(-29*abs(t-a)))+.48*filt(47,161))*tap(a,.093*mass)
    f=f0*rng.uniform(.945,1.055)
    tone=[401,253,752,133,612][names.index(n)]*rng.uniform(.92,1.07)
    gust=filt(190,870)+.37*filt(1270,2890)
    grit=filt(290,1870)*(.53+.29*sin(112*t+6*sin(21*t))+.2*filt(6,57))
    bend={'idle':[.88,1,.68,.77,.54],'detect':[.53,1.56,1.43,1.75,1.19],
        'death':[1.52,1.18,.56,.81,.32],'aggression':[.61,1.48,1.82,1.06,.62],
        'hurt':[1.73,1.26,.78,.54,.72],'recovery':[1,.85,.64,.42,.31]}.get(k,[.72,1,1.22,1.69,1.38])
    pitch=f*curve(*bend)*(1+.028*filt(3,25)+.046*sin(41*t))
    phase=np.cumsum(pitch)*2*np.pi/rate
    lung=np.tanh(2.6*(sin(phase+.66*sin(.51*phase))+.19*filt(65,566)))
    voice=.55*lung+.54*filt(.71*tract,1.27*tract,lung)+.21*wave(pitch*2.02)
    if H:voice=.5*voice+.52*wave(pitch*2.98)+.31*grit*sin(24*t)
    if Q:voice=voice*(.86+.46*sin(67*t))+.6*filt(89,347)
    if R:voice=.36*voice+.47*wave(pitch*2.4)+.29*grit
    if B:voice+=.89*filt(39,129)+.74*wave(49+pitch*.22)+.38*filt(170,368)*sin(64*t)
    if A:voice=.28*voice+.75*wave(pitch*(1+.09*sin(59*t)))+.34*wave(pitch*1.51)
    if kind=='voice':
        x=voice*curve(0,.79,1,.68,.83,.32,0)+.3*gust*curve(0,.6,.31,1,0)
        if k in ('idle','recovery'):x=.45*x+.43*grit*bump(seconds*.43,.13*mass)
        if k in ('charge','aggression'):x+=pressure(.22*seconds)+.7*grit*sin(np.pi*u)
        x+=.41*ring(.13*seconds,tone,.32*mass)
        for a in rng.uniform(.08,.81,4 if B or H else 2):x+=.43*split(a*seconds)
        if k=='death':
            for a in [.32,.51,.54,.64,.68,.7,.78]:x+=.83*split(seconds*a)
            x+=pressure(.69*seconds)+.63*ring(.69*seconds,tone*.75,.33)
    elif kind=='wind':
        x=(.58*gust+.48*voice+.41*wave(tone*(.48+u**(3 if R else 1.5))))*curve(.02,.27,.48,.86,1,.59)
        x+=.44*split(.51*seconds)+.32*ring(.41*seconds,tone,.18)
        if B:x+=.7*filt(39,122)*u
    elif kind=='step':
        x=pressure(0)+.48*split(.007)+.58*grit*tap(.021,.074)+.22*ring(.02,tone,.068)
        if Q or A:x+=.48*split(.06,1.6)
        if B:x+=.77*pressure(.083)+.66*filt(45,190)*tap(.016,.21)+.44*split(.139)
        if k=='charge_step':x+=.8*split(.04)+.6*grit*tap(.09,.19)
    elif kind=='air':
        x=gust*curve(0,.8,1,.22,.42,0)+grit*bump(.28*seconds,.064)
        x+=.33*ring(.28*seconds,tone,.17)
        if A:x+=.85*filt(103,427)*curve(0,1,.24,.92,0)+.27*wave(720-442*u)*sin(np.pi*u)
        if R:x+=.53*wave(1460-1170*u)*bump(.31*seconds,.048)
    elif kind=='shed':
        x=.63*grit*sin(np.pi*u)+.32*wave(90+190*u)*sin(np.pi*u)
        for a in [.08,.21,.38,.42,.68]:x+=.61*split(a*seconds)+.21*ring(a*seconds,tone*(1+a),.19)
        if k=='compression':x=x[::-1]+pressure(.78*seconds)
        if k=='thermal_fracture':x+=pressure(.42*seconds)+split(.44*seconds)+.83*split(.49*seconds)
    else:
        x=pressure(0)+split(.002)+.65*split(.041)+.57*ring(.011,tone,.21*mass)
        x+=.42*voice*tap(.002,seconds*.32)+.57*grit*tap(.017,.088)
        if B:x+=1.13*filt(41,142)*tap(.023,.32)+.76*pressure(.13)+.81*split(.23)
        if R:x+=.45*wave(1240-915*u)*tap(.003,.078)
        if k=='glacial_discharge':x+=gust*tap(.03,.28)+.62*wave(78+493*exp(-7*t))*tap(.021,.27)
    for delay,gain in [(.048,.17),(.107,.12),(.173,.08 if not A else .21)]:
        x+=gain*np.interp(t-delay,t,x,left=0)
    x=filt(34,4900,np.tanh(x*.68))
    x*=np.minimum(1,t/.003)*np.minimum(1,(seconds-t)/.035)
    return x*min(.49/abs(x).max(),.108/x.std())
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
cue('idle','voice',1.21*mass,{'idle':[0]},'Resting call',3,.25)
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
cue('buildup','wind',durations(n)['frost_buildup']/20,{'frost_buildup':[0]},'Pressure rise',2,.39,True)
for event in ['expansion','compression','thermal_fracture']:
    cue(event,'shed',durations(n)[event]/20,{event:[0]},event+' plate movement',2,.35,True)
release={'recovery':[0]}
for k,(length,hits) in timings.items():
    m=markers(n,k,hits,length)
    gap=3 if B else 1
    cue(k+'_wind','wind',(hits[0]-gap)/20,{k:[0]},'Inhale before '+k,2,.42,True)
    tail=min(.83*mass,(length-hits[-1])/20) if len(hits)==1 else (hits[1]-hits[0]-.5)/20
    cue(k,'hit',tail,{k:hits},'Fracture impact',3 if len(hits)>1 else 2,.56,True)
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
cue('recovery','voice',.51*mass,release,'Cold exhale',2,.28)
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
(p/'events.json').write_text(json.dumps(dict(format='Vorbis mono 44100 Hz',source='nilak/source/sound.py',events=events),indent=2)+'\n')
