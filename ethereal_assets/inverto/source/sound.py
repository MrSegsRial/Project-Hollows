"""Inverto: mirrored glottal bursts, counter-sweeps and fractured room reflections."""
import json,sys,zlib,subprocess
import numpy as np
from scipy.signal import butter,sosfilt,fftconvolve,resample_poly
from pathlib import Path
name=sys.argv[1]
p=Path('inverto',name)
out=p/'sounds';out.mkdir(exist_ok=True)
clips=json.loads((p/'animations/motion.json').read_text())
events=json.loads(Path('petra',name,'sounds/events.json').read_text())['events']
freq,mass,glass,identity={
 'humanoid':(83,1,1140,'offset twin voices'),
 'quadruped':(67,1.12,820,'stuttering predator throat'),
 'hunter':(193,.74,1780,'split spectral scream'),
 'heavy':(43,1.8,440,'reverse choir and bass rupture'),
 'avian':(407,.62,2210,'folding whistle flock')}[name]
rate=44100
for k,desc in dict(spawn='Opening pressure field',fragment='Armor scattering outward',
                   reassemble='Converging shards',disappear='Vacuum extraction',
                   reappear='Pressure snap and falling whine',teleport_attack='Void breach into a cutting impact',
                   distortion_windup='Converging pitch bands').items():
    events[k]=dict(description=desc,cues_ticks={k:[0]},takes=[{},{}],volume=.52)
def synth(k,i,duration):
    rng=np.random.default_rng(zlib.crc32(f'inverto/{name}/{k}/{i}'.encode()))
    t=np.arange(round(duration*rate))/rate;u=t/duration
    sin=np.sin;ex=np.exp;tau=2*np.pi
    def wave(f):return sin(tau*np.cumsum(f+0*t)/rate+rng.uniform(0,tau))
    def band(lo,hi,src=None):
        src=rng.normal(size=t.size) if src is None else src
        y=sosfilt(butter(3,[lo,hi],btype='bandpass',fs=rate,output='sos'),src)
        return y/(y.std()+1e-8)
    def env(at,decay):
        v=np.maximum(0,t-at)
        return (1-ex(-1100*v))*ex(-v/decay)
    def bump(at,w):return ex(-((t-at)/w)**2)
    def drag(x,depth):
        # Vary tape speed, holding endpoints fixed outside the source.
        return np.interp(t+depth*sin(tau*t*3.1)+depth*.22*sin(101*t),t,x)
    f=freq*rng.uniform(.926,1.066)
    g=glass*rng.uniform(.91,1.06)
    def shards(at,tail):
        return sum(wave(g*r*(1+.018*sin(t*71)))*env(at+.011*j,tail/r)/r
                   for j,r in enumerate((1,1.417,1.971,2.39)))
    def pulse(at,weight):
        b=np.maximum(0,t-at)
        return (wave(82/mass*(1+2.6*ex(-b*37)))+.48*band(42,173))*env(at,.113*mass*weight)
    if k in ('walk','run','sprint','charge_step','slam','impact','landing'):
        impact={'walk':.69,'run':.87,'sprint':1.08,'charge_step':1.21,'impact':1.4,'slam':1.9,'landing':.64}[k]
        x=impact*pulse(.002,impact)+.37*shards(.015,.099)
        for j in range(4 if name=='quadruped' else 2):
            x+=.42*band(710,4600)*env(j*rng.uniform(.015,.034),.016)
        x+=.43*drag(band(330,1000),.014)*bump(.085,.055)
        if name=='heavy':
            x+=.47*band(59,277)*env(.036,.19)+.29*shards(.07,.27)
            if k=='slam':x+=pulse(.24,1.7)+.76*band(46,111)*env(.21,.61)+shards(.13,.57)[::-1]*.3
    elif k in ('wing','takeoff','lunge','rapid','brake'):
        x=band(120,1430)*bump(duration*.36,duration*.18)
        x+=.43*shards(.027,.18)[::-1]+.29*wave(g*(1.6-u))*bump(duration*.52,duration*.23)
        if k=='takeoff':x+=.47*band(320,2600)*(1+sin(25*t))*np.sin(np.pi*u)
        if k=='brake':x+=.73*band(70,437)*env(.035,.37)
    elif k in ('fragment','reassemble','disappear','reappear','spawn','distortion_windup','teleport_attack'):
        # Resonant bands fold toward the center of the spectrum.
        b=1-u if k in ('reappear','reassemble') else u
        x=sum(wave(g*.24*2**(2.6*(b-.5)*s))*sin(np.pi*u)**2 for s in [-1,1])*.36
        x+=drag(band(250,2910),.021)*sin(np.pi*u)*.27
        if k in ('fragment','reassemble'):
            for j in range(8):
                g=glass*rng.uniform(.4,1.6)
                x+=.42*shards(duration*(.06+j*.095),.14)
            if k=='reassemble':x=x[::-1]
        elif k=='distortion_windup':x+=band(100,820)*u**2+.4*wave(133+1210*u**3)*u
        else:
            at={'spawn':.66,'reappear':.14,'disappear':.79}.get(k,.5)*duration
            if k=='teleport_attack':at=clips[k]['impact'][0]/20
            x+=pulse(at,1.26)+.46*shards(at,.31)
            x+=.86*band(445,3700)*bump(at,.04)
            x+=.5*wave(g*(.14+1.4*b*b))*bump(at,.12)
            if k=='disappear':x+=.35*shards(.06,.29)[::-1]
    else:
        curve={'idle':[.72,1,.65,.84], 'detect':[.73,1.46,1,1.78],
               'aggression':[.52,1.22,1.66,.79], 'death':[1.65,1.2,.67,.31],
               'hurt':[1.92,.75,1.41,.65], 'attack':[1.58,1.2,.78,.5],
               'heavy_attack':[.63,1.73,1.08,.6], 'charge':[.8,1.54,.91,1.74]}[k]
        hz=f*np.interp(u,[0,.29,.58,1],curve)*(1+.08*sin(37*t)+.08*band(3,19))
        reed=np.tanh(2.4*(wave(hz)+.6*wave(hz*1.52)+.39*band(77,786)))
        throat=.47*reed+.43*band(260/mass,640/mass,reed)+.21*band(940,2170,reed)
        scream=wave(g*.67*(.85+.19*sin(13*t)+.1*band(3,10)))+.48*band(1310,3700)
        if name=='avian':throat=wave(hz*1.7)*(.71+.31*sin(67*t))+.23*scream
        if name=='quadruped':throat*=.55+.55*sin(19*t)
        if name=='hunter':throat=.59*throat+.57*scream+.25*wave(hz*5.41)
        if name=='humanoid':throat+=.41*wave(hz*.49)
        if k in ('death','aggression','charge'):throat+=.34*scream
        x=drag(throat,.0054)*sin(np.pi*u)**.78+.58*throat[::-1]*bump(duration*.23,duration*.16)
        if k=='death':x+=.53*shards(.13,.46)[::-1]+.53*pulse(duration*.73,1)
        if name=='heavy':
            at=duration*(.41 if k=='aggression' else .22)
            rising=(throat+wave(hz*2.04)+.7*wave(hz*3.14))[::-1]
            x=.67*x+.72*rising*bump(at*.86,at*.44)+2.7*pulse(at,1.7)
            x+=np.tanh(2.3*(wave(hz)+.6*band(35,95)))*env(at,.47*duration)
    # Deliberately detuned echoes with a small reverse precursor.
    for delay,gain in [(.083,.24),(.167,.13)]:
        x+=gain*np.interp(t-delay+.008*sin(t*27),t,x,left=0,right=0)
    x+=.15*np.interp(t+.06,t,x[::-1],right=0)
    x=sosfilt(butter(2,32,fs=rate,btype='highpass',output='sos'),x)
    x=np.tanh(.57*x)*np.minimum(t/.004,1)*np.minimum((duration-t)/.046,1)
    return x*min(.51/abs(x).max(),.112/x.std())
for key,e in events.items():
    e['description']=e['description'].split(' · ')[0]+' · '+identity
    e['pitch']=[1,1] if key in ('disappear','reappear','teleport_attack','death') else [.965,1.035]
    for i,take in enumerate(e['takes']):
        duration=take.get('seconds') or clips[key]['ticks']/20
        if key=='death':duration=clips[key]['ticks']/20
        x=synth(key,i,duration)
        file=out/f'{key}_{i+1}.ogg'
        cmd=['ffmpeg','-loglevel','error','-y']
        subprocess.run(cmd+['-f','f32le','-ar',str(rate),'-ac','1','-i','-','-c:a','libvorbis','-q:a','5',str(file)],input=x.astype('<f4').tobytes(),check=True)
        y=np.frombuffer(subprocess.check_output(cmd+['-i',str(file),'-f','f32le','-']),dtype='<f4')
        peak=abs(resample_poly(y,4,1)).max()
        assert .025<peak<.8 and .004<y.std()<.15
        e['takes'][i]=dict(file='sounds/'+file.name,seconds=round(len(y)/rate,4),peak_dbfs=round(float(20*np.log10(abs(y).max())),2),peak_dbtp_4x=round(float(20*np.log10(peak)),2))
(out/'events.json').write_text(json.dumps(dict(format='Vorbis mono 44100 Hz',source='inverto/source/sound.py',events=events),indent=2)+'\n')
