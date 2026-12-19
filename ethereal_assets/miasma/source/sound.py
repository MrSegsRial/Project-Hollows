"""Synthesize pitched guttural reeds, air turbulence, cracks and paired heart pulses."""
import sys,zlib,subprocess
from score import *
import numpy as np
from scipy.signal import butter,sosfilt,resample_poly
n=sys.argv[1];p=Path('miasma',n,'sounds');p.mkdir(parents=True,exist_ok=True)
H,Q,R,B,A=[n==v for v in names]
f0,mass,tract,identity=[
 (78,1,520,'ragged paired inhalations and skipping heartbeat'),
 (61,1.16,362,'broken bark and wet jaw clack'),
 (182,.74,975,'dry saw hiss and snapping hooks'),
 (41,1.83,258,'subharmonic throat, chest pressure and shell fracture'),
 (383,.71,1280,'falling two-tone shriek and torn wing flutter')][names.index(n)]
events={};timings=score(n);standard=foundation(n);rate=44100
def render(kind,k,i,seconds):
    rng=np.random.default_rng(zlib.crc32(f'Miasma:{n}:{k}:{i}'.encode()))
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
    def crack(a):
        # Narrow wood-like body underneath splintering transients.
        f=rng.uniform(470,890)/mass
        return (wave(f*(1+.6*exp(-120*abs(t-a))))+.74*filt(1020,4100))*tap(a,.014*mass)+.54*filt(1650,4200)*tap(a+.023,.009)
    def thud(a):
        return (wave(49+85*exp(-38*abs(t-a)))+.32*filt(50,156))*tap(a,.084*mass)
    def heart(a):return thud(a)+.63*thud(a+.125*mass)
    def grind():
        return filt(340,2000)*(.56+.4*sin(115*t+4*sin(44*t))) * (.65+.19*filt(12,64))
    f=f0*rng.uniform(.91,1.09)
    contour={'idle':[.6,.8,.71,.91,.55],'detect':[.73,1.7,1.32,1.68,1.28],
        'aggression':[.76,1.67,1.46,1.16,.65],'death':[1.35,1.09,1.4,.72,.31],
        'hurt':[2,1.56,.89,1.04,.58],'charge':[.78,1.13,1.55,1.4,1.71],
        'recovery':[.91,.76,.68,.81,.46]}.get(k,[.65,.83,1.1,1.3,1.84])
    pitch=f*curve(*contour)*(1+.065*filt(2,26)+.056*sin(33*t+sin(16*t)))
    phase=np.cumsum(pitch)*2*np.pi/rate
    reed=np.tanh(3*(sin(phase+.48*sin(.48*phase))+.51*sin(.508*phase)+.23*filt(90,720)))
    voice=.5*reed+.43*filt(tract*.55,tract*1.24,reed)+.24*filt(tract*1.54,tract*2.31,reed)
    breath=filt(250,1340)+.39*filt(1770,3660)
    if Q:voice=voice*(.64+.3*sin(46*t))+.34*filt(77,345)
    if R:voice=voice*.44+.52*grind()+.47*wave(pitch*3.24)
    if B:voice+=.85*wave(pitch*1.03)+.76*filt(37,93)+.4*filt(144,340)*sin(85*t)
    if A:voice=.35*voice+wave(pitch*(1+.12*sin(t*71)))+.37*wave(pitch*1.93)+.18*breath
    if kind=='voice':
        x=voice*curve(0,.88,1,.62,.76,.14,0)*(.68+.17*filt(3,20))
        if H or Q:x*=.25+bump(.21*seconds,.12*seconds)+bump(.59*seconds,.19*seconds)
        if k in ('idle','recovery'):
            x=.48*x+breath*(.36*bump(.24*seconds,.115*seconds)+.21*bump(.65*seconds,.18*seconds))
            x+=.66*heart(.04)+.48*heart(.54*seconds)
        if k in ('aggression','charge'):x+=.55*grind()*bump(.16*seconds,.14*seconds)+.97*thud(.25*seconds)
        if k in ('hurt','death','spawn'):x+=.71*crack(.021)+.49*crack(.12)
        if k=='death':x+=.85*thud(.72*seconds)+.48*grind()*bump(.68*seconds,.18*seconds)
    elif kind=='wind':
        x=(.5*breath+.57*voice+.47*wave(f*1.8*(1+u)))*curve(.04,.34,.61,1,.72)
        x+=.61*heart(.012)+.28*crack(.65*seconds)
    elif kind=='step':
        x=thud(0)+.48*grind()*tap(.012,.085)+.39*crack(.015)
        if Q or A:x+=.31*crack(.052)
        if B:x+=.55*filt(55,230)*tap(.022,.2)+.58*thud(.079)
    elif kind=='air':
        x=breath*bump(.33*seconds,.153*seconds)+.48*grind()*bump(.58*seconds,.21*seconds)
        if R:x+=wave(1370-1010*u)*bump(.32*seconds,.055)
        if A:x+=.6*filt(125,465)*curve(0,1,.15,1,0)
    elif kind=='shed':
        x=.37*grind()*curve(0,1,.39,.85,0)+.6*heart(.04)
        for a in [.07,.18,.43,.75]:x+=.6*crack(a*seconds)
        if k=='contraction':x=x[::-1]
        if k=='convulsion':x+=voice*(.38+.29*sin(52*t))*sin(np.pi*u)
    else:
        x=1.3*thud(.002)+.84*crack(.004)+.47*crack(.064)
        x+=.66*voice*tap(.003,seconds*.45)+.55*grind()*tap(.018,.14)
        if B:x+=.97*filt(38,125)*tap(.03,.36)+.85*thud(.17)+.71*crack(.25)
        if R:x+=.72*filt(1320,3840)*tap(.009,.062)
        if k=='discharge':x+=.68*breath*tap(.036,.31)+.51*wave(99+329*exp(-8*t))*tap(0,.29)
    x+=.13*np.interp(t-.064,t,x,left=0)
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
cue('buildup','wind',durations(n)['ether_buildup']/20,{'ether_buildup':[0]},'Pressure rise',2,.39,True)
for event in ['growth','contraction','convulsion']:
    cue(event,'shed',durations(n)[event]/20,{event:[0]},event+' shell movement',2,.35,True)
release={'recovery':[0]}
for k,(length,hits) in timings.items():
    m=markers(n,k,hits,length)
    gap=3 if B else 1
    cue(k+'_wind','wind',(hits[0]-gap)/20,{k:[0]},'Inhale before '+k,2,.42,True)
    tail=min(.83*mass,(length-hits[-1])/20) if len(hits)==1 else (hits[1]-hits[0]-.5)/20
    cue(k,'hit',tail,{k:hits},'Organic impact',3 if len(hits)>1 else 2,.56,True)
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
cue('recovery','voice',.51*mass,release,'Rasping exhale',2,.28)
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
(p/'events.json').write_text(json.dumps(dict(format='Vorbis mono 44100 Hz',source='miasma/source/sound.py',events=events),indent=2)+'\n')
