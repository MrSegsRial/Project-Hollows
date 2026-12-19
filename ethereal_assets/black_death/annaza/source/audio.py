"""Deterministic mono foley. Durations in ticks. No samples."""
from pathlib import Path
import json,zlib,subprocess
import numpy as np
from scipy.signal import butter,sosfilt,resample_poly
D=Path(__file__).resolve().parents[1]
score=json.loads((D/'animations/score.json').read_text())
motion=json.loads((D/'animations/motion.json').read_text())
rate=44100
bank={}
def event(k,length,volume,description,count=2):
    bank[k]=dict(description=description,cues_ticks={},volume=volume,pitch=[1,1] if count==1 else [.976,1.024],takes=[])
    for i in range(count):
        rng=np.random.default_rng(zlib.crc32((k+str(i)).encode()))
        t=np.arange(length*2205)/rate;u=t/t[-1]
        sin=np.sin;exp=np.exp
        def osc(f):return sin(np.cumsum(f+0*t)*2*np.pi/rate+rng.uniform(0,6.28))
        def noise(a,b):
            x=sosfilt(butter(3,[a,b],fs=rate,btype='bandpass',output='sos'),rng.normal(size=t.size))
            return x/(x.std()+1e-7)
        def env(start,tau):
            d=np.maximum(t-start,0)
            return (1-exp(-d*900))*exp(-d/tau)
        def bell(start,f,tail):
            return sum(g*osc(f*r*rng.uniform(.99,1.01))*env(start,tail/r**.48) for r,g in [(1,1),(1.018,.39),(2.36,.48),(3.71,.26),(5.62,.1)])
        def thump(start):
            return (osc(52+98*exp(-42*abs(t-start)))+.44*noise(50,231))*env(start,.086)
        def air(center,width):
            return (noise(148,748)+.51*noise(620,2310)+.24*osc(1070-810*u))*exp(-((u-center)/width)**2)
        def clink(start):
            return (noise(1040,4600)*env(start,.022)+.57*bell(start,rng.uniform(520,850),.061))
        pitch=rng.uniform(.89,1.1)
        if k in ['step','dash','brake','armor','retreat']:
            x=sum(.38*clink(d) for d in rng.uniform(.002,.123,4))
            if k!='armor':x+=thump(.003)+.42*noise(190,890)*env(.021,.082)
            if k=='step':
                x=.64*x+1.19*thump(.017)+.57*noise(66,151)*env(.031,.105)+.32*clink(.142)
            if k=='brake':x+=noise(280,1342)*np.sin(np.pi*u)
            if k=='dash':x+=.55*air(.42,.24)
            if k=='retreat':x+=.81*bell(.048,314,.24)+.56*noise(310,920)*env(.06,.16)
        elif k in ['breath','hurt','fall','awaken','phase_breath']:
            f=71*pitch*np.interp(u,[0,.35,.67,1],[.65,1.21,.86,.42])
            growl=np.tanh(2.7*(osc(f)+.31*osc(f*1.47)+.26*noise(54,378)))
            x=(.59*growl+.4*noise(142,673)+.23*noise(729,1630))*np.sin(np.pi*u)**1.5
            if k=='breath':x=.37*x+.45*air(.59,.2)
            if k=='hurt':x+=.52*thump(0)+.35*clink(.04)
            if k=='fall':x+=thump(.36)+.67*bell(.5,184,.54)+.6*clink(.61)
            if k=='awaken':x+=.57*bell(.25,193,.61)+.48*air(.27,.21)
            if k=='phase_breath':x+=.53*osc(f*1.98)*np.sin(np.pi*u)
        elif k in ['vanish','appear','rush','swing','snap','orbit','feint']:
            center,width=dict(vanish=(.58,.23),appear=(.23,.19),rush=(.66,.38),swing=(.58,.23),snap=(.39,.14),orbit=(.53,.31),feint=(.79,.25))[k]
            x=air(center,width)
            if k=='orbit':x=x*(.86+.52*sin(15*u))+.43*osc(191+82*sin(13*u))*sin(np.pi*u)
            if k=='vanish':x+=.61*air(.77,.15)+.62*osc(60+320*u**3)*sin(np.pi*u)
            if k=='rush':x+=.48*noise(55,167)*u+.33*noise(620,1532)*sin(41*u)*u
            if k=='feint':x+=.4*osc(414+674*u)*u*u
            if k=='appear':x+=.32*bell(.01,615,.089)
        elif k in ['phase','charge','verdict']:
            beats={'phase':4,'charge':1,'verdict':3}[k]
            x=(osc(45+41*u)+.47*osc(106+51*u)+.52*noise(65,421))*(.36+.64*u)
            for j in range(beats):x+=.58*bell(.04+j*.24,183+j*78,.42)+.64*thump(.038+j*.24)
            x+=air(.83,.17)
            if k=='phase':x+=1.7*thump(1.30)+bell(1.30,291,.49)
        else:
            root={'cross':321,'clash':521,'sever':728,'cut_l':490,'cut_r':374,'guard':418,'fracture':207,'pierce':685}[k]
            x=.78*bell(.001,root*pitch,.27)+.83*noise(710,3500)*env(0,.036)+.83*thump(0)
            if k=='cross':x+=bell(.043,472,.46)+1.44*thump(.064)+.66*air(.21,.16)
            if k=='clash':x+=.85*clink(.014)+.71*bell(.017,851,.16)
            if k=='fracture':x+=sum(clink(d) for d in [.056,.132,.253])
            if k=='sever':x+=.9*air(.073,.052)+.64*noise(90,351)*env(.016,.17)
            if k=='guard':x+=.74*bell(.104,561,.23)
        x=sosfilt(butter(3,[38,4600],fs=rate,btype='bandpass',output='sos'),np.tanh(.69*x))
        x*=np.minimum(1,t/.002)*np.minimum(1,(t[-1]-t)/(.006 if k=='feint' else .031))
        x*=min(.47/abs(x).max(),.097/x.std())
        path=D/'sounds'/f'{k}_{i+1}.ogg'
        ff=['ffmpeg','-loglevel','error','-y']
        subprocess.run(ff+['-f','f32le','-ar','44100','-ac','1','-i','-','-c:a','libvorbis','-q:a','5',str(path)],input=x.astype('<f4').tobytes(),check=True)
        y=np.frombuffer(subprocess.check_output(ff+['-i',str(path),'-f','f32le','-']),dtype='<f4')
        peak=abs(resample_poly(y,4,1)).max()
        assert .01<peak<.68
        bank[k]['takes'].append(dict(file='sounds/'+path.name,seconds=length/20,peak_dbfs=round(float(20*np.log10(abs(y).max())),2),peak_dbtp_4x=round(float(20*np.log10(peak)),2)))
for row in [
('step',9,.31,'Weighted heel, sole and settling armor',4),('dash',6,.34,'Rapid armor pass',3),('brake',10,.31,'Dragging foot'),('armor',6,.21,'Loose lamellar ties',4),('retreat',10,.46,'Heel and drawn steel warning',1),
('breath',28,.11,'Quiet hollow breath'),('phase_breath',22,.22,'Double pitched exhale'),('hurt',11,.39,'Muffled guttural interruption'),('fall',38,.51,'Sinking armor and a fading blade',1),('awaken',36,.31,'Hollow breath under drawn steel',1),
('vanish',5,.49,'Wind vacuum ending at disappearance',1),('appear',5,.32,'Short return gust',1),('rush',15,.41,'Accelerating pressure',1),('swing',4,.38,'Cutting air',4),('snap',3,.34,'Short counter sweep'),('orbit',16,.5,'Two passes of displaced air',1),('feint',7,.37,'Aborted rising whistle',1),
('phase',39,.51,'Four detuned bells and a low pulse',1),('charge',11,.38,'Crimson pressure crest',1),('verdict',20,.42,'Three rising resonances',1),
('cross',22,.58,'Staggered twin metallic impacts',1),('clash',9,.52,'Deflection and brittle spark',3),('sever',14,.55,'Dry high slash after silence',1),('cut_l',8,.46,'Short blade ring',3),('cut_r',8,.47,'Long blade ring',3),('guard',9,.37,'Guards meet twice',1),('fracture',13,.5,'Armor splits in three'),('pierce',9,.46,'Narrow tip impact')]:event(*row)
def cue(k,t,s):
    bank[s]['cues_ticks'].setdefault(k,[]).append(t)
for k,c in motion.items():
    if 'parry' in c:cue(k,c['parry']['contact'],'clash')
    for foot in c.get('contacts',[]):cue(k,foot['tick'],'step' if c['ticks']>21 else 'dash')
    for strike in score[k].get('strikes',[]):
        t=strike['impact'];style=strike['style']
        cue(k,t-3,'snap' if style in ('riposte','execution','chain') else 'swing')
        cue(k,t,dict(cross='cross',execution='sever',thrust='pierce',rotation='fracture').get(style,'cut_l' if strike['blades']=='L' else 'cut_r'))
for k,entries in dict(idle=[(46,'breath')],combat_idle=[(23,'armor')],spawn=[(12,'awaken')],death=[(9,'hurt'),(39,'fall')],stagger=[(1,'hurt')],heavy_stagger=[(2,'hurt'),(12,'armor')],brake=[(3,'brake')],accelerate=[(5,'dash')],guard_break=[(4,'fracture')],parry_reaction=[(1,'clash')],rejection=[(6,'guard')],deflect_left=[(1,'clash')],deflect_right=[(1,'clash')],twin_crimson=[(11,'guard'),(16,'retreat'),(23,'charge')],execution=[(1,'step'),(17,'step'),(27,'vanish'),(42,'appear')],deaths_embrace=[(18,'orbit')],false_judgement=[(7,'feint'),(15,'armor')],crimson_pursuit=[(3,'rush'),(9,'dash'),(15,'dash'),(21,'dash')],final_verdict=[(0,'verdict'),(4,'rush'),(8,'dash'),(14,'dash'),(19,'dash'),(83,'orbit'),(99,'vanish'),(114,'appear'),(137,'guard'),(142,'retreat'),(148,'charge')],judgement_of_the_death_judge=[(7,'armor'),(16,'phase')],phase_two_idle=[(3,'phase_breath')]).items():
    for t,s in entries:cue(k,t,s)
for k in ['backstep','sidestep_left','sidestep_right','turn_left','turn_right']:cue(k,4,'dash' if 'step' in k else 'step')
(D/'sounds/events.json').write_text(json.dumps(dict(format='Vorbis mono 44100 Hz',source='black_death/annaza/source/audio.py',events=bank),indent=2)+'\n')
