"""Bake breath, attack and locomotion channels into Java 8 pose keys."""
import sys,math,copy
from score import *
n=sys.argv[1]
idx=names.index(n)
H,Q,R,B,A=[idx==i for i in range(5)]
p=Path('cacophony',n)
clips=foundation(n)
dur=durations(n)
tau=math.tau
sin=math.sin
scale=[1,1,.83,1.66,.71][idx]

def air(t,pressure,spread=0):
    # Rotate about dorsolateral hinges, moving the ribs off the light source.
    vibrate=sin(2.41*t+.67)*pressure
    pose={'jaw':[-pressure*29+3*vibrate],'throat':[3*vibrate,0,0,0,.019*vibrate,-.075*pressure*scale],
          'membrane':[0,0,0,0,.018*vibrate,-scale*(.061*pressure+.046*vibrate)],
          'nucleus':[0,0,0,0,0,-scale*(.039*pressure+.019*vibrate)]}
    for s,L in [(-1,'L'),(1,'R')]:
        pose['ribs'+L]=[0,-s*spread*31,s*spread*9,s*spread*.08*scale,0,0]
        if B:
            pose['bellow'+L]=[-10*spread,s*spread*17,s*spread*12,s*.21*spread,.16*spread,-.23*spread]
        if R:
            for j in range(2):
                pose['tine'+L+str(j)]=[0,0,(-1)**j*5.7*vibrate]
        if A:
            for j in range(4):
                pose['reed'+L+str(j)]=[sin(t*.79-j)*pressure*16,0,3*vibrate]
    if Q:
        for j in range(5):
            a=pressure*(.5+.5*sin(t*.64-j*1.23))
            pose['pipe'+str(j)]=[-16*a,0,6*a,0,.13*a,0]
    return pose
def tidy(pose):
    return {k:[round(x,5) for x in v] for k,v in pose.items()}
def bake(k,length,fn,hits=(),loop=False):
    keys=[dict(time=t,pose=tidy(fn(t))) for t in range(length+1)]
    if loop:keys[-1]['pose']=copy.deepcopy(keys[0]['pose'])
    clips[k]=dict(ticks=length,loop=loop,impact=list(hits),keys=keys)
def smooth(t):
    t=min(1,max(0,t))
    return t*t*(3-2*t)
def breathing(t):
    phase=t/dur['resonance_idle']
    peaks=[.15,.36,.71] if H else [.22,.68] if B else [.19,.49,.79]
    pulse=sum(math.exp(-((phase-v)/(.082 if not R else .045))**2) for v in peaks)
    a=sin(tau*phase)
    pose=air(t,.16+.52*pulse,.26*pulse)
    pose.update(torso=[-4*pulse,4*a,2*a],head=[10*pulse,-6*a,6*sin(tau*phase*2)],pelvis=[0,0,0,0,-.052*scale*pulse])
    for s,L in [(-1,'L'),(1,'R')]:
        pose[('wing' if A else 'front' if Q else 'arm')+L]=[4*a*s,0,s*(14 if A else 4)*pulse]
    return pose
bake('resonance_idle',dur['resonance_idle'],breathing,loop=True)
clips['idle']=copy.deepcopy(clips['resonance_idle'])
for k in ['acoustic_buildup','chamber_expansion','acoustic_recovery']:
    def gesture(t):
        a=smooth(t/dur[k])
        if k=='acoustic_recovery':a=1-a
        return dict(air(t,a,a if k!='acoustic_buildup' else -.36*a),torso=[-9*a],head=[17*a])
    bake(k,dur[k],gesture)

for key,(length,hits) in score(n).items():
    def action(t):
        first,last=hits[0],hits[-1]
        load=smooth(t/(first-3))*(1-smooth((t-first+3)/3))
        relax=smooth((length-t)/(length-last))
        fire=smooth((t-first+3)/3)*relax
        beat=max(math.exp(-((t-h)/2.3)**2) for h in hits)
        pressure=load*.74+fire*(.62+.37*beat)
        pose=air(t,pressure,fire*(.68+.32*beat)-.44*load)
        lean=[-21,-16,-31,-29,-17][idx]
        pose.update(torso=[12*load+lean*fire,(-22*load+16*fire) if R else 0],
                    head=[-13*load+(27 if Q or A else 17)*fire],
                    pelvis=[0,0,0,0,-scale*(.14*load+.083*beat),-.13*fire])
        for s,L in [(-1,'L'),(1,'R')]:
            if Q:
                pose['front'+L]=[41*fire if key=='pounce' else 8*fire]
                pose['tail0']=[-29*fire,sin(t*.35)*17*pressure]
                if key=='howl':pose.update(head=[-11*load+48*fire],torso=[14*fire])
                if key=='pounce':pose['root']=[0,0,0,0,.53*math.sin(math.pi*smooth((t-first+9)/10)),-.51*fire]
            elif A:
                pose['wing'+L]=[0,-s*31*fire,s*(46*load-36*fire)]
                pose['wing'+L+'Joint']=[0,s*17*fire,s*21*load]
                pose['root']=[0,0,0,0,.55*load+(.12 if key=='aerial_dive' else .39)*fire,-.38*fire]
                if key=='aerial_dive':pose['torso']=[-43*fire]
            else:
                spread=38 if H else 24 if B else 12
                pose['arm'+L]=[-14*load+(78 if R else 53 if B else 26)*fire,0,s*(spread*fire-9*load)]
                pose['arm'+L+'Joint']=[31*load+12*beat]
                if B and key=='shockwave':pose['arm'+L]=[106*load+43*fire,0,s*11*fire]
                if R:
                    pose['root']=[0,0,0,0,0,-.49*fire]
                    if key=='blade_trill':pose['arm'+L][0]+=s*24*sin(t*.78)*fire
        return pose
    bake(key,length,action,hits)

def collapse(t):
    f=t/dur['death']
    fall=smooth((f-.32)/.63)
    shake=(1-fall)*sin(t*(.62+f*1.46))
    pose=air(t,.63*(1-fall),.42*shake-.79*fall)
    pose.update(torso=[13*shake-37*fall,0,6*shake],head=[17*shake-24*fall],
                root=[0,0,73*fall,0,scale*.34*fall,0])
    for s,L in [(-1,'L'),(1,'R')]:
        pose[('front' if Q else 'wing' if A else 'arm')+L]=[19*shake+42*fall,0,-s*24*fall]
    return pose
bake('death',dur['death'],collapse)
if B:
    clips['pursuit']=copy.deepcopy(clips['run'])
    clips['pursuit']['contacts']=[dict(foot='L',tick=0),dict(foot='R',tick=10)]
    clips['pursuit']['speed_bps']=[4.1,4.1]
    for frame in clips['pursuit']['keys']:
        frame['pose']['torso'][0]-=9
        for l in 'LR':frame['pose']['arm'+l][0]*=1.36
    for gait in ["pursuit","walk"]:
        for frame in clips[gait]["keys"]:
            phase=tau*frame["time"]/clips[gait]["ticks"]
            frame["pose"].update(air(frame["time"],.21,.09))
            frame["pose"]["torso"]=frame["pose"]["torso"][:2]+[round(4.6*sin(phase+.8),4)]
            frame["pose"]["pelvis"][3]=round(-.11*sin(phase+.5),4)
            if gait=="pursuit":frame["pose"]["pelvis"][4]-=.055
        clips[gait]["keys"][-1]["pose"]=copy.deepcopy(clips[gait]["keys"][0]["pose"])
    # Existing Heavy sprint, charge, stop and transition keyframes remain untouched.
if R:
    # Re-sample the inherited lunge and cut poses before layering the tine oscillation.
    for k in ['attack','heavy_attack','lunge','rapid','run']:
        c=clips[k]
        def overlay(t):
            a,b=next((a,b) for a,b in zip(c['keys'],c['keys'][1:]) if t<=b['time'])
            w=smooth((t-a['time'])/(b['time']-a['time']))
            result={}
            for bone in sorted(a['pose'].keys()|b['pose'].keys()):
                x=a['pose'].get(bone,[])+[0]*6;y=b['pose'].get(bone,[])+[0]*6
                result[bone]=[v*(1-w)+z*w for v,z in zip(x,y)][:6]
            result.update(air(t,.78 if any(0<h-t<10 for h in c['impact']) else .12))
            if k=='run':result['torso'][2]+=sin(t*1.26)*9
            return result
        bake(k,c['ticks'],overlay,c['impact'],c['loop'])
for k,c in clips.items():
    if c['impact']:c['markers']=markers(n,k,c['impact'],c['ticks'])
(p/'animations/motion.json').write_text(json.dumps(clips,separators=(',',':')))
