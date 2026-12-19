"""Render original Irradiant voices and Foley using the shared Petra animation cues."""
import json, sys, subprocess, zlib
from pathlib import Path
import numpy as np
from scipy.signal import butter, sosfilt, fftconvolve, resample_poly

rate = 44100
name = sys.argv[1]
folder = Path('irradiant',name,'sounds')
folder.mkdir(exist_ok=True)
# Fundamental, struck partial, relative body size and vocal tract resonances
note, glass, mass, vowels, character = {
    'humanoid':(98,1175,1,(510,1180,2280),'Harmonic snarl and paired crystal bells'),
    'quadruped':(73.42,880,1.12,(380,875,1640),'Double-throated roar and staggered glass claws'),
    'hunter':(246.94,1976,.71,(1060,2380,3870),'Split shriek, hiss and singing blades'),
    'heavy':(49,392,1.8,(295,675,1200),'Low bellow, choral fifths and bronze thunder'),
    'avian':(587.33,2349,.62,(1200,2460,3650),'Breathy glissando and shimmering pinions')
}[name]
heavy,quad,hunter,bird=[name==s for s in ('heavy','quadruped','hunter','avian')]
events=json.loads(Path('petra',name,'sounds/events.json').read_text())['events']
events['radiance']=dict(cues_ticks={'radiance':[0]},description='Halo gathers and blooms on tick 21',volume=.44,takes=[{},{}])
events['spawn']=dict(cues_ticks={'spawn':[4]},description='Ascending emergence chord',volume=.42,takes=[{},{}])

def render(key,i,length):
    rng=np.random.default_rng(zlib.crc32(f'irradiant/{name}/{key}/{i}'.encode()))
    rand=rng.uniform
    t=np.arange(round(rate*length))/rate
    u=t/length
    tau=np.pi*2
    def band(x,low,high):
        y=sosfilt(butter(3,[low,high],fs=rate,btype='bandpass',output='sos'),x)
        return y/(y.std()+1e-9)
    def noise(lo,hi):return band(rng.normal(size=len(t)),lo,hi)
    def wave(freq):return np.sin(tau*np.cumsum(freq+0*t)/rate+rand(0,tau))
    def bell(at,decay):
        v=np.maximum(0,t-at)
        return (1-np.exp(-v*850))*np.exp(-v/decay)
    def puff(at,width):return np.exp(-((t-at)/width)**2)
    def curve(values):return np.interp(u,np.linspace(0,1,len(values)),values)
    def prism(at,pitch,tail):
        return sum(wave(pitch*r*rand(.997,1.003))*bell(at+rand(0,.008),tail/r)/r
                   for r in (1,1.501,2.012,2.77,4.06))
    f=note*rand(.95,1.05)
    g=glass*rand(.967,1.033)
    if key in ('spawn','radiance'):
        apex=1.05 if key=='radiance' else .99
        x=puff(apex-.21,.32)*noise(330,2900)*.22
        for j,r in enumerate((1,1.5,2,2.5)):
            x+=wave(g*r/4*(1-.21*np.exp(-5*t)))*puff(apex-.12,.38)*.28
            x+=prism(apex+.032*j,g*r/2,.35)*.48
        x+=wave(note*2)*bell(apex,.41)
    elif key in ('walk','run','sprint','charge_step','landing','impact','slam'):
        force={'walk':.64,'run':.84,'sprint':1.1,'charge_step':1.26,'landing':.56,'impact':1.38,'slam':1.8}[key]
        body=rand(77,96)/mass
        x=force*(wave(body*(1+2.7*np.exp(-54*t)))*bell(0,.085*mass*force)
                 +.53*noise(44,330/mass)*bell(0,.065*mass))
        for j in range(4 if quad else 2):
            delay=j*rand(.016,.029)
            x+=.44*noise(920,5100)*bell(delay,.013)+.36*prism(delay,g*(1+j*.24),.094)
        if heavy:
            x+=.51*noise(48,155)*bell(.032,.18)+.44*prism(.042,g/2,.26)
            if key in ('impact','slam'):
                x+=.7*noise(147,1490)*bell(.01,.13)+.58*prism(.07,g,.52)
            if key=='slam':
                x+=1.2*noise(32,79)*bell(.094,.51)
                for j in range(11):
                    x+=prism(rand(.12,.73),g*rand(1.1,5),.34)*.2
    elif key in ('wing','takeoff','lunge','rapid','brake'):
        x=0
        for j in range(3 if key=='takeoff' else 1):
            at=length*(.24+.26*j)
            x+=puff(at,length*.148)*(noise(135,1150)+noise(2350,6720)*.27)
            for k in range(4):
                x+=prism(at+k*.019,g*(.5+k*.17),.145)*.26
        if hunter:x+=wave(2760-1990*u)*puff(at,.066)*.74
        if heavy:x+=noise(75,540)*bell(.018,.26)+wave(280-125*u)*puff(.31,.19)
    else:
        contour={'idle':[.73,.92,1,.89,.7,.6], 'detect':[.72,1.14,1.56,1.28,1.3,1],
                 'aggression':[.62,1.46,1.25,1.34,.94,.67],'hurt':[1.94,1.41,1.64,1.1,.87,.5],
                 'death':[1.42,1.24,.78,.87,.56,.38],'charge':[.75,1.2,1.42,1.28,1.62,1.3],
                 'attack':[1.04,1.65,1.24,1,.81,.56],'heavy_attack':[.61,1.14,1.74,1.25,.87,.58]}[key]
        freq=f*curve(contour)*(1+.035*noise(5,26)+.042*np.sin(tau*t*rand(4.2,7)))
        if bird:freq*=1+.09*np.sin(74*t)+.08*np.sin(26*t)
        envelope=curve([0,.9,1,.74,.86,.51,0])*(1+.085*noise(3,13))
        if quad:envelope*=.24+puff(.19*length,.115*length)+.89*puff(.59*length,.22*length)
        if bird:envelope*=.62+.37*np.sin(29*t)
        # A turbulent reed and formant filters give the fundamental a changing vocal tract.
        reed=np.tanh(3*(wave(freq)+.43*wave(freq*.497)+.28*noise(65,1200)))
        x=.46*reed
        for j,hz in enumerate(vowels):
            x+=band(reed,hz*.84,hz*1.16)*(.34/(j+1))*curve([.45,1,.54,1,.4])
        if heavy:
            x+=.74*noise(35,82)+.5*wave(freq*1.012)
            for ratio in (2,3,4,5):
                choir=wave(freq*ratio*.998)+wave(freq*ratio*1.005)
                x+=choir*(.18+.22*puff(.58*length,.3*length))
        elif hunter:
            x+=.66*wave(freq*3.04)+.47*wave(freq*3.16)+.55*noise(2450,6100)
        elif bird:x=x*.31+wave(freq)+.29*wave(freq*2.003)+.2*noise(1410,4700)
        elif quad:x+=.52*noise(120,480)+.48*wave(freq*.76)
        else:x+=.39*wave(freq*1.5)+.23*wave(freq*3.01)
        x=x*envelope+.29*prism(.1*length,g,.33*length)+.21*prism(.38*length,g*1.5,.24*length)
        if key in ('attack','heavy_attack','charge'):x+=.52*noise(170,2050)*puff(.29*length,.125*length)
        if key=='death':
            for j in range(5):x+=.33*prism(length*(.48+j*.07),g*2**(-j/6),.32)
    # Short diffuse reflections leave room for simultaneous entities.
    ir=noise(310,5900)*np.exp(-t*12)
    ir[:830]=0
    x+=.24*fftconvolve(x,ir/np.linalg.norm(ir))[:len(x)]
    x=sosfilt(butter(2,32,fs=rate,btype='highpass',output='sos'),x)
    x=np.tanh(x*.57)*np.minimum(1,t/.003)*np.minimum(1,(length-t)/.048)
    return x*min(.52/abs(x).max(),.113/x.std())

for key,event in events.items():
    event['description']=event['description'].split(' · ')[0]+' · '+character
    event['pitch']=[.98,1.02] if heavy else [.96,1.04]
    for i,old in enumerate(event['takes']):
        seconds={'spawn':1.75,'radiance':1.8}.get(key,old.get('seconds',1)*1.04)
        file=folder/f'{key}_{i+1}.ogg'
        cmd=['ffmpeg','-loglevel','error','-y']
        x=render(key,i,seconds)
        subprocess.run(cmd+['-f','f32le','-ar',str(rate),'-ac','1','-i','-','-c:a','libvorbis','-q:a','5',str(file)],input=x.astype('<f4').tobytes(),check=True)
        y=np.frombuffer(subprocess.check_output(cmd+['-i',str(file),'-f','f32le','-']),dtype='<f4')
        peak=abs(resample_poly(y,4,1)).max()
        assert .03<peak<.8 and .005<y.std()<.145
        event['takes'][i]=dict(file='sounds/'+file.name,seconds=round(len(y)/rate,4),
            peak_dbfs=round(float(20*np.log10(abs(y).max())),2),peak_dbtp_4x=round(float(20*np.log10(peak)),2))
(folder/'events.json').write_text(json.dumps(dict(format='Vorbis mono 44100 Hz',source='shared/audio/irradiant.py',events=events),indent=2)+'\n')
