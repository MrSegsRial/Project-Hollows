"""Bake pose channels at local tick intervals for the unmodified legacy sampler."""
import math,sys,copy
from score import *
n=sys.argv[1]
idx=names.index(n)
H,Q,R,B,A=[n==k for k in names]
p=Path('miasma',n)
clips=foundation(n)
dur=durations(n)
sin=math.sin
size=[1,.93,.86,1.66,.72][idx]
def smooth(t):
    t=max(0,min(1,t))
    return t*t*(3-2*t)
def bake(k,length,fn,hits=(),loop=False):
    keys=[]
    for t in range(length+1):
        pose={b:[round(x,5) for x in v] for b,v in fn(t).items()}
        keys.append(dict(time=t,pose=pose))
    if loop:keys[-1]['pose']=copy.deepcopy(keys[0]['pose'])
    clips[k]=dict(ticks=length,loop=loop,impact=list(hits),keys=keys)
def tissue(t,a,jaw=0):
    # Slide nested lobes outward, deflect shell edges and expose the seed.
    pulse=a*(.85+.15*sin(1.41*t))
    pose=dict(nucleus=[0,0,7*pulse,0,0,-.052*size*pulse],mandible=[-jaw])
    for s,L in [(-1,'L'),(1,'R')]:
        pose['growth'+L]=[12*a,7*s*a,-s*18*a,s*.071*size*a,.143*size*pulse,-.043*size*a]
        pose['costal'+L]=[0,-s*24*a,s*9*pulse]
        if B:pose['shield'+L]=[6*a,0,s*15*a,s*.075*a,.17*pulse,0]
        if B:pose['mantle'+L]=[0,0,4*pulse,s*.054*a,.147*pulse,0]
        if H:pose['finger'+L]=[-28*a,0,11*s*pulse]
        if R:pose['sickle'+L]=[23*max(0,a)+4*sin(t*1.67)*a,0,13*s*a]
        if A:
            for j in range(4):
                wave=sin(.45*t-j*.86)
                pose['digit'+L+str(j)]=[(9+11*a)*wave,0,s*(7*a+5*wave)]
    if Q:
        for j in range(5):
            pose['cyst'+str(j)]=[0,0,10*sin(t*.37-j)*a,0,a*(.133+.065*sin(.6*t-j)),0]
    return pose
def idle(t):
    u=t/dur['idle']
    pulse=sum(math.exp(-((u-v)/d)**2) for v,d in [(.14,.045),(.23,.026),(.72,.101)])
    inhale=.5-.5*math.cos(math.tau*u)
    a=.48*pulse+.22*inhale
    pose=tissue(t,a,8*a)
    pose.update(torso=[-4*a-10*R,4*a,3*pulse],head=[6*a+9*R,-13*pulse,7*a])
    if H:
        twitch=math.exp(-((u-.79)/.031)**2)
        pose.update(armR=[23*twitch],armRJoint=[-17*twitch],head=[5*a,-28*twitch,7*a])
    if Q:pose.update(tail0=[-6*a,18*sin(u*math.tau)])
    if A:pose.update(wingL=[0,0,21*a],wingR=[0,0,-16*a])
    return pose
bake('idle',dur['idle'],idle,loop=True)
for k in ['growth','contraction','ether_buildup','recovery','convulsion']:
    def gesture(t):
        u=t/dur[k];a=smooth(u)
        if k in ('contraction','recovery'):a=1-a
        if k=='convulsion':
            twitch=sin(u*math.pi)*sin(1.34*t+.04*t*t)
            pose=tissue(t,.62*twitch,26*abs(twitch))
            pose.update(torso=[19*twitch,-12*twitch,13*twitch],head=[-22*twitch,19*twitch])
            for s,L in [(-1,'L'),(1,'R')]:
                pose[('front' if Q else 'wing' if A else 'arm')+L]=[s*33*twitch,0,11*twitch]
            if R:
                for l in "LR":pose["sickle"+l]=[42*abs(twitch)]
            return pose
        pose=tissue(t,a,14*a)
        pose.update(torso=[-9*a],head=[17*a])
        if k=='ether_buildup':pose['torso']=[-18*a,4*sin(t*.73)*a]
        return pose
    bake(k,dur[k],gesture)
for k,(length,hits) in score(n).items():
    def action(t):
        first,last=hits[0],hits[-1]
        prep=smooth((t-first*.15)/(first*.85-3))*(1-smooth((t-first+3)/3))
        fire=smooth((t-first+3)/3)*smooth((length-t)/(length-last))
        beat=max(math.exp(-((t-h)/(2.64 if B else 1.46))**2) for h in hits)
        pose=tissue(t,.83*prep+.35*fire+.4*beat,12*prep+33*fire)
        pose.update(torso=[13*prep-23*fire,16*prep-12*fire],head=[-13*prep+16*fire],
                    pelvis=[0,0,0,0,-size*(.115*prep+.061*beat),-.16*fire])
        if k=='discharge':
            pose.update(torso=[-17*prep+15*beat],head=[15*prep-14*fire])
        for s,L in [(-1,'L'),(1,'R')]:
            if Q:
                pose['front'+L]=[58*fire-20*prep]
                pose['leg'+L]=[25*prep-38*fire]
                pose['tail0']=[32*prep-29*fire,8*s*beat]
                if k!='discharge':
                    hop=math.sin(math.pi*smooth((t-first+9)/10))
                    pose['root']=[0,0,0,0,hop*(.72 if k=='pounce' else .22),-.56*fire]
                    pose['torso']=[17*prep-11*fire]
                    pose['mandible']=[-44*prep-29*fire+27*beat]
                    pose['head']=[-8*fire,0,12*beat]
            elif A:
                dive=k=='talon_dive'
                pose['root']=[0,0,0,0,.94*prep+(.16 if dive else .54)*fire,-.58*fire]
                pose['wing'+L]=[0,-s*27*fire,s*(39*prep-36*fire)]
                pose['wing'+L+'Joint']=[0,s*34*fire,s*28*prep]
                pose['leg'+L]=[-51*prep+(76 if dive else 19)*fire]
                if dive:pose['torso']=[-42*prep+7*fire]
                if k=='wing_shear':pose['torso']=[-8*fire,47*fire*sin((t-first)*.52+1.57),-16*fire]
            else:
                x=44*fire-21*prep
                if H and k!='discharge':x=(94 if s>0 else 14)*fire-25*prep
                if k in ('raking_frenzy','saw_cross'):
                    swing=sin((t-first)*math.pi/(last-first)+math.pi/2)
                    x=(52+44*s*swing)*fire-27*prep
                    pose['torso']=[-22*fire,-28*swing*fire]
                if R:
                    pose['root']=[0,0,0,0,0,-.49*fire]
                    if k=='hook_thrust':x=(93 if s<0 else -14)*fire-21*prep
                    pose['sickle'+L]=[-7*prep+27*fire,0,s*(14*prep-26*fire)]
                if k=='carapace_crush':
                    x=123*prep+46*fire
                    pose['torso']=[17*prep-39*fire]
                if k=='brood_heave':x=44*prep+67*beat
                pose['arm'+L]=[x,0,s*(17*prep+11*fire)]
                pose['arm'+L+'Joint']=[24*prep+9*beat]
        return pose
    bake(k,length,action,hits)
def collapse(t):
    u=t/dur['death'];fall=smooth((u-.32)/.62)
    pain=sin(t*1.29)*sin(math.pi*u)*(1-fall)
    pose=tissue(t,.53*pain-.68*fall,27*abs(pain)+8*fall)
    # Rest the body on a supporting face of the folded mesh's convex hull.
    pitch,roll=[(0,-76),(0,-76),(-112.22,25.29),(-111.42,0),(-97.73,11.2)][idx]
    pose.update(root=[pitch*fall,0,roll*fall,0,.36*size*fall,0],head=[14*pain-29*fall],
                torso=[-28*fall+11*pain,-9*pain,6*pain])
    for s,L in [(-1,'L'),(1,'R')]:
        pose[('front' if Q else 'wing' if A else 'arm')+L]=[(0 if A else 38)*fall+18*pain,0,-s*24*fall]
    return pose
bake('death',dur['death'],collapse)

# Keep the lowest point on the floor as the weight rolls onto the flank.
import numpy as np
from scipy.spatial.transform import Rotation
rig=json.loads((p/'models/rig.json').read_text())
def floor_y(pose):
    matrices={'':np.eye(4)}
    low=math.inf
    for bone in rig:
        name=bone['name']
        pivot=np.array(bone['pivot'])
        a=np.array((pose.get(name,[])+[0]*6)[:6])
        m=np.eye(4)
        m[:3,:3]=Rotation.from_euler('xyz',a[:3],degrees=True).as_matrix()
        m[:3,3]=pivot+a[3:]-m[:3,:3]@pivot
        matrices[name]=matrices[bone['parent']]@m
        row=matrices[name][1]
        for part in bone['parts']:
            low=min(low,(np.asarray(part['vertices'])@row[:3]).min()+row[3])
    return low
for frame in clips['death']['keys']:
    pose=frame['pose']
    pose['root'][4]=round(float(pose['root'][4]-floor_y(pose)),5)
    assert abs(floor_y(pose))<1e-5

if B:
    clips['pursuit']=copy.deepcopy(clips['run'])
    clips['pursuit'].update(contacts=[dict(tick=0,foot='L'),dict(tick=10,foot='R')],speed_bps=[4.1,4.1])
    for k in ['walk','pursuit']:
        for frame in clips[k]['keys']:
            p0=frame['pose'];a=math.tau*frame['time']/clips[k]['ticks']
            p0['pelvis'][3]=round(-.125*sin(a+.8),5)
            p0['torso']=p0['torso'][:2]+[round(5*sin(a+.3),5)]
            if k=='pursuit':
                p0['torso'][0]-=9
                for l in 'LR':p0['arm'+l][0]*=1.31
        clips[k]['keys'][-1]['pose']=copy.deepcopy(clips[k]['keys'][0]['pose'])
if A:
    for k in ['takeoff','flight','landing']:
        c=clips[k]
        def flap(t):
            a,b=next((a,b) for a,b in zip(c['keys'],c['keys'][1:]) if t<=b['time'])
            u=smooth((t-a['time'])/(b['time']-a['time']))
            pose=tissue(t,.42*sin(math.pi*t/c['ticks']))
            for bone in sorted(a['pose'].keys()|b['pose'].keys()):
                start=a['pose'].get(bone,[])+[0]*6;end=b['pose'].get(bone,[])+[0]*6
                pose[bone]=[v+(w-v)*u for v,w in zip(start,end)][:6]
            return pose
        bake(k,c['ticks'],flap,loop=c['loop'])
for k,c in clips.items():
    if c['impact']:c['markers']=markers(n,k,c['impact'],c['ticks'])
(p/'animations/motion.json').write_text(json.dumps(clips,separators=(',',':')))
