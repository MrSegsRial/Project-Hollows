"""Petra sound workshop. All voices, resonators and impulses are synthesized."""
import numpy as np
from scipy.signal import butter,sosfilt,fftconvolve
from pathlib import Path
import subprocess,json,sys,zlib
from numpy import sin,exp,pi
rate=44100
species=sys.argv[1]
p=Path('petra',species)
out=p/'sounds'; out.mkdir(exist_ok=True)
clips=json.loads((p/'animations/motion.json').read_text())
base,weight,ring,identity={
 'humanoid':(88,1,1010,'split-throat growl and chipped glass'),
 'quadruped':(68,1.14,755,'double bark and raking claws'),
 'hunter':(282,.72,1950,'rising shriek and pneumatic hiss'),
 'heavy':(42,1.88,445,'subharmonic bellow and grinding iron'),
 'avian':(524,.58,2470,'trilling whistle and chiming pinions')}[species]
B,Q,H,A=[species==x for x in ['heavy','quadruped','hunter','avian']]
events={}
def add(key,seconds,text,at=None,count=2,volume=.55):
    if at is None:at={key:[0]}
    events[key]=dict(description=text+' · '+identity,cues_ticks=at,volume=volume,
                     pitch=[.97,1.03] if B else [.94,1.06],takes=[])
    for i in range(count):synthesize(key,i,seconds)

def synthesize(k,i,seconds):
    rng=np.random.default_rng(zlib.crc32((species+k+str(i)).encode()))
    rand=rng.uniform
    duration=seconds*rand(.94,1.06)
    t=np.arange(round(duration*rate))/rate;u=t/duration
    tau=2*pi
    def band(x,lo,hi):
        z=sosfilt(butter(3,[lo,hi],fs=rate,btype='bandpass',output='sos'),x)
        return z/(z.std()+1e-7)
    def wind(lo,hi):return band(rng.normal(size=len(t)),lo,hi)
    def osc(f):return sin(tau*np.cumsum(f+0*t)/rate)
    def puff(start,length):return exp(-((t-start)/length)**2)
    def tap(start,decay):
        v=np.maximum(0,t-start)
        return (1-exp(-v*1050))*exp(-v/decay)
    def crystal(start,decay):
        return sum(osc(ring*r*rand(.94,1.06))*tap(start+rand(0,.023),decay/r)/r for r in (1,1.477,2.63,3.81))
    f=base*rand(.91,1.09)
    if k in ['walk','run','sprint','charge_step','impact','slam','landing']:
        huge=k in ['impact','slam']
        force=dict(walk=.65,run=.86,sprint=1,charge_step=1.18,slam=1.55,impact=1.23,landing=.65)[k]
        hz=rand(79,96)/weight
        x=force*(1.5*osc(hz*(1+1.95*exp(-t*46)))*tap(0,.071*weight*force)+
                 .63*wind(41,245/weight)*tap(.005,.077*weight*force))
        for j in range(3 if Q else 2):
            s=rand(.002,.015)+j*(.025 if Q else .046)
            x+=.53*wind(680/weight,4900/weight)*tap(s,.021)+.24*crystal(s,.094)
        if B:
            x+=.67*wind(96,426)*tap(.012,.105)+.43*osc(83+26*exp(-t*18))*tap(.037,.23)
            if huge:
                for j in range(15 if k=='slam' else 5):
                    s=rand(.09,duration*.68)
                    x+=(wind(280,3200)*.35+crystal(s,.18))*tap(s,.043)
                if k=='slam':x+=1.28*wind(31,86)*tap(.08,.46)+.34*crystal(.15,.83)
    elif k in ['wing','takeoff','lunge','rapid','brake']:
        x=0
        for j in range(3 if k=='takeoff' else 1):
            s=duration*(.29+.26*j)
            x+=puff(s,duration*.14)*(wind(145,1150)+.45*wind(2200,6200))+.6*crystal(s,.18)
        if k=='brake':x+=wind(63,580)*tap(.018,.36)+.5*wind(710,2040)*puff(.28,.17)
        if H:x+=osc(1780-1300*u)*puff(s,.05)
    else:
        # Jittered glottal pulses excite two throat resonances plus an inharmonic overtone.
        path={'idle':[.66,.96,.74,.81,.53],'detect':[.69,1,1.83,1.58,.97],
              'aggression':[.66,1.57,1.28,1.19,.58],'attack':[1.6,1.48,1.24,.73,.49],
              'heavy_attack':[.61,1.18,1.69,.92,.5],'hurt':[1.94,1.69,.94,.77,.62],
              'death':[1.51,1.33,.84,.59,.34],'charge':[.63,1.18,1.47,1.63,.83]}[k]
        pitch=f*np.interp(u,[0,.16,.39,.76,1],path)*(
            1+.047*sin(tau*rand(4,9)*t)+.026*wind(4,40)+(.11*sin(102*t) if A else 0))
        phase=tau*np.cumsum(pitch)/rate
        source=np.tanh(3.6*(sin(phase)+.48*sin(phase*.498)+.31*wind(60,850)))
        growl=.44*source+.47*band(source,205/weight,550/weight)+.25*band(source,920/weight,1730/weight)
        env=np.interp(u,[0,.09,.23,.6,.82,1],[0,.74,1,.77,.54,0])
        if Q:env*=.33+.85*puff(duration*.19,duration*.12)+.74*puff(duration*.6,duration*.21)
        if H:growl=.43*growl+.52*wind(2390,6400)+.52*sin(phase*2.07+sin(phase*.77))
        if A:growl=sin(phase)+.42*sin(phase*2.013)+.22*wind(1800,5100);env*=.63+.36*sin(36*t)
        if B:
            growl+=.72*osc(46+11*sin(4*t)+.16*pitch)+.5*wind(35,92)+.26*sin(phase*2.48+2*sin(phase*.43))
            growl+=.32*wind(113,344)*(.6+.4*sin(89*t))
        x=growl*env*(1+.18*wind(3,21))+.27*crystal(duration*.18,duration*.38)
        if k in ['attack','heavy_attack','charge']:x+=.6*wind(98,1640)*puff(duration*.29,duration*.135)
        if k=='death':x+=.44*crystal(duration*.61,.43)+.5*wind(60,300)*tap(duration*.55,.23)
    # Short stone reflections. Leave headroom for overlapping positional emitters.
    ir=wind(180,4200)*exp(-t*17);ir[:590]=0
    x+=.19*fftconvolve(x,ir/np.linalg.norm(ir))[:len(x)]
    x=sosfilt(butter(2,31,fs=rate,btype='highpass',output='sos'),x)
    x=np.tanh(.55*x)*np.minimum(1,t/.004)*np.minimum(1,(duration-t)/.047)
    x*=min(.56/abs(x).max(),.126/x.std())
    file=out/f'{k}_{i+1}.ogg'
    cmd=['ffmpeg','-loglevel','error','-y']
    subprocess.run(cmd+['-f','f32le','-ar',str(rate),'-ac','1','-i','-','-c:a','libvorbis','-q:a','5',str(file)],input=x.astype('<f4').tobytes(),check=True)
    y=np.frombuffer(subprocess.check_output(cmd+['-i',str(file),'-f','f32le','-']),dtype='<f4')
    assert .04<abs(y).max()<.89 and y.std()<.15
    events[k]['takes'].append(dict(file='sounds/'+file.name,seconds=round(len(y)/rate,4),peak_dbfs=round(float(20*np.log10(abs(y).max())),2)))

add('idle',.99*weight,'Resting breath',count=3,volume=.28)
add('detect',.54*weight,'Alert rise',{'on_detection':[0]})
add('aggression',1.55*weight,'Territorial roar',{'on_aggression':[0]},volume=.69)
for k in ['attack','heavy_attack']:
    add(k,(.48 if k=='attack' else .84)*weight,'Strike windup' if k=='attack' else 'Overhead rush',{k:[clips[k]['impact'][0]-(5 if B else 3)]},3)
add('hurt',.48*weight,'Fracture yelp',count=3)
add('death',1.72*weight,'Descending voice and shattering overtones')
for k in ['walk','run']:
    add(k,.35*weight,'Claw contact '+k,{k:[0,clips[k]['ticks']/2]},4,.32 if k=='walk' else .44)
if Q or B:add('charge',1.3*weight,'Sustained rushing bellow, once on entry',{'charge':[0]},volume=.66)
if B:
    add('sprint',.71,'Pounding sprint contact',{k:[e['tick'] for e in clips[k]['contacts']] for k in ['sprint','walk_to_sprint','sprint_to_charge','charge_to_sprint','sprint_stop']},4,.57)
    add('charge_step',.83,'Ram stride',{'charge':[0,7]},4,.6)
    add('brake',.78,'Sliding armor scrape',{'sprint_stop':[8]})
    add('impact',1.05,'Heavy fist impact',{'heavy_attack':[24]})
    add('slam',2.24,'Ground shock and falling fragments',{'slam':[30]},volume=.7)
if H:
    add('lunge',.47,'Long blade rush',{'lunge':[7]})
    add('rapid',.24,'Short cutting pass',{'rapid':[3,9]},3)
if A:
    add('wing',.49,'Crystal feather downstroke',{'flight':[0]},4,.33)
    add('takeoff',.87,'Three rising wing beats',{'takeoff':[1]})
    add('landing',.39,'Talon landing',{'landing':[16]})
(out/'events.json').write_text(json.dumps(dict(format='Vorbis mono 44100 Hz',source='shared/audio/forge_voice.py',events=events),indent=2)+'\n')
print(species,len(events),sum(len(e['takes']) for e in events.values()))
