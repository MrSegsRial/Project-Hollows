"""Bake pose channels at local tick intervals for the unmodified legacy sampler."""
import math,sys,copy
from score import *
n=sys.argv[1]
idx=names.index(n)
H,Q,R,B,A=[n==k for k in names]
p=Path('nilak',n)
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
def plates(t,a,jaw=0):
    pose=dict(nucleus=[0,0,19*a,0,0,-.065*size*a])
    if Q:pose['jaw']=[-jaw]
    for s,L in [(-1,'L'),(1,'R')]:
        pose['shelf'+L]=[-13*a,8*s*a,s*12*a,s*.094*size*a,.134*size*a,-.044*size*a]
        pose['breast'+L]=[7*a,-17*s*a,6*s*a,s*.062*size*a,.026*size*a,0]
        if R:pose['edge'+L]=[8*a,22*s*a,-s*8*a,s*.086*a,0,-.12*a]
        if B or Q:
            for j in range(5):
                q=a*(.9+.1*sin(t*.56+j))
                pose['ridge'+L+str(j)]=[14*q,0,-s*(9+j)*q,s*.03*q,.22*size*q,0]
        if A:
            for j in range(7):
                wave=sin(t*.42-j*.57)
                pose['plume'+L+str(j)]=[(6+4*a)*wave, s*(j-3)*3*a, s*(5*wave+7*a)]
    return pose
def idle(t):
    u=t/dur['idle']
    breath=(1-math.cos(math.tau*u))*.5
    lock=smooth((u-.31)/.19)-smooth((u-.69)/.21)
    a=.28*breath+.17*lock
    pose=plates(t,a,7*breath)
    pose.update(torso=[-5*a-6*R,3*a,2*lock],head=[4*a+5*R,-16*lock,4*a])
    if H:pose.update(armR=[13*lock],armRJoint=[-11*lock])
    if Q:pose.update(tail0=[-8*a,18*sin(u*math.tau)])
    if A:pose.update(wingL=[0,0,21*a],wingR=[0,0,-16*a])
    return pose
bake('idle',dur['idle'],idle,loop=True)
for k in ['expansion','compression','frost_buildup','recovery','thermal_fracture']:
    def gesture(t):
        u=t/dur[k];a=smooth(u)
        if k=='compression':a=1-1.38*a
        if k=='recovery':a=-.38*(1-a)
        if k=='thermal_fracture':
            a=.7*smooth(u/.4)-1.1*smooth((u-.4)/.075)+.4*smooth((u-.54)/.46)
            shock=sin(33*(u-.42))*math.exp(-8*abs(u-.42))
            pose=plates(t,a+shock,20*abs(shock))
            pose.update(torso=[16*shock,-10*shock],head=[-22*shock,12*shock])
            return pose
        pose=plates(t,a,11*a)
        pose.update(torso=[-9*a],head=[17*a])
        if k=='frost_buildup':
            pose['torso']=[13*a,4*sin(t*.73)*a]
            for s,L in [(-1,'L'),(1,'R')]:
                if not (A or Q):pose['arm'+L]=[37*a,0,-s*13*a]
                if A:pose['wing'+L]=[0,0,s*26*a]
        return pose
    bake(k,dur[k],gesture)
for k,(length,hits) in score(n).items():
    def action(t):
        first,last=hits[0],hits[-1]
        prep=smooth((t-first*.15)/(first*.85-3))*(1-smooth((t-first+3)/3))
        fire=smooth((t-first+3)/3)*smooth((length-t)/(length-last))
        beat=max(math.exp(-((t-h)/(2.64 if B else 1.46))**2) for h in hits)
        pose=plates(t,.83*prep+.35*fire+.4*beat,12*prep+33*fire)
        pose.update(torso=[13*prep-23*fire,16*prep-12*fire],head=[-13*prep+16*fire],
                    pelvis=[0,0,0,0,-size*(.115*prep+.061*beat),-.16*fire])
        if k=='glacial_discharge':
            pose.update(torso=[-17*prep+15*beat],head=[15*prep-14*fire])
        for s,L in [(-1,'L'),(1,'R')]:
            if Q:
                pose['front'+L]=[58*fire-20*prep]
                pose['leg'+L]=[25*prep-38*fire]
                pose['tail0']=[32*prep-29*fire,8*s*beat]
                if k!='glacial_discharge':
                    hop=math.sin(math.pi*smooth((t-first+9)/10))
                    pose['root']=[0,0,0,0,hop*(.72 if k=='ice_pounce' else .22),-.56*fire]
                    pose['torso']=[17*prep-11*fire]
                    pose['jaw']=[-44*prep-29*fire+27*beat]
                    pose['head']=[-8*fire,0,12*beat]
            elif A:
                dive=k=='frost_dive'
                pose['root']=[0,0,0,0,.94*prep+(.16 if dive else .54)*fire,-.58*fire]
                pose['wing'+L]=[0,-s*27*fire,s*(39*prep-36*fire)]
                pose['wing'+L+'Joint']=[0,s*34*fire,s*28*prep]
                pose['leg'+L]=[-51*prep+(76 if dive else 19)*fire]
                if dive:pose['torso']=[-42*prep+7*fire]
                if k=='wing_cut':pose['torso']=[-8*fire,47*fire*sin((t-first)*.52+1.57),-16*fire]
            else:
                x=44*fire-21*prep
                if H and k!='glacial_discharge':x=(94 if s>0 else 14)*fire-25*prep
                if k in ('split_claw','edge_flurry'):
                    swing=sin((t-first)*math.pi/(hits[1]-first)+math.pi/2)
                    x=(52+44*s*swing)*fire-27*prep
                    pose['torso']=[-22*fire,-28*swing*fire]
                if R:
                    pose['root']=[0,0,0,0,0,-.49*fire]
                    if k=='lance_dash':x=(93 if s<0 else -14)*fire-21*prep
                    pose['edge'+L]=[14*prep+24*fire,s*(36*prep-22*fire),s*(14*prep-26*fire),s*.11*prep,0,-.19*prep]
                if k=='shelf_crush':
                    x=123*prep+46*fire
                    pose['torso']=[17*prep-39*fire]
                if k=='fault_slam':
                    x=135*prep+98*fire-65*beat
                    pose['torso']=[16*prep-33*beat,12*s*fire]
                    pose['pelvis'][4]=-.17*prep-.24*beat
                pose['arm'+L]=[x,0,s*(17*prep+11*fire)]
                pose['arm'+L+'Joint']=[24*prep+9*beat]
        return pose
    bake(k,length,action,hits)
def collapse(t):
    u=t/dur['death'];fall=smooth((u-.32)/.62)
    pain=sin(t*1.29)*sin(math.pi*u)*(1-fall)
    pose=plates(t,.53*pain-.68*fall,27*abs(pain)+8*fall)
    # Rest the body on a supporting face of the folded mesh's convex hull.
    pitch,roll=[(0,-76),(0,-76),(-112.22,25.29),(-111.42,0),(-97.73,11.2)][idx]
    pose.update(root=[pitch*fall,0,roll*fall,0,.36*size*fall,0],head=[14*pain-29*fall],
                torso=[-28*fall+11*pain,-9*pain,6*pain])
    for s,L in [(-1,'L'),(1,'R')]:
        pose[('front' if Q else 'wing' if A else 'arm')+L]=[(0 if A else 38)*fall+18*pain,0,-s*24*fall]
        rupture=smooth((u-.2)/.09)*(1-smooth((u-.46)/.41))
        pose['shelf'+L]=[52*fall,19*s*fall,-s*35*fall,s*.24*size*rupture,-.33*size*fall,.12*fall]
        pose['breast'+L]=[26*fall,44*s*fall,-31*s*fall,s*.14*size*rupture,-.17*size*fall,-.17*fall]
    return pose
bake('death',dur['death'],collapse)

# Keep the lowest point on the floor as the weight rolls onto the flank.
import numpy as np
from scipy.spatial.transform import Rotation
rig=json.loads((p/'models/rig.json').read_text())
def floor_y(pose,only=None):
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
        if only and not name.startswith(only):continue
        for part in bone['parts']:
            low=min(low,(np.asarray(part['vertices'])@row[:3]).min()+row[3])
    return low
for frame in clips['death']['keys']:
    pose=frame['pose']
    pose['root'][4]=round(float(pose['root'][4]-floor_y(pose)),5)
    assert abs(floor_y(pose))<1e-5

if B:
    # Lower the shoulder girdle during the blows. Preserve independent foot channels.
    for k in ['slam','shelf_crush','fault_slam']:
        c=clips[k]
        for frame in c['keys']:
            distance=min(abs(frame['time']-h) for h in c['impact'])
            weight=smooth(1-distance/5)
            if weight:
                pose=frame['pose']
                channel=(pose.get('torso',[])+[0]*6)[:6]
                clearance=floor_y(pose,'hand')
                channel[4]-=round(weight*min(.74,clearance),5)
                pose['torso']=channel
                if distance==0:assert abs(floor_y(pose,'hand'))<.006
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
            pose=plates(t,.42*sin(math.pi*t/c['ticks']))
            for bone in sorted(a['pose'].keys()|b['pose'].keys()):
                start=a['pose'].get(bone,[])+[0]*6;end=b['pose'].get(bone,[])+[0]*6
                pose[bone]=[v+(w-v)*u for v,w in zip(start,end)][:6]
            return pose
        bake(k,c['ticks'],flap,loop=c['loop'])
if B:
    for k in ['walk','pursuit','sprint','charge','sprint_stop','walk_to_sprint','sprint_to_charge','charge_to_sprint']:
        c=clips[k]
        for frame in c['keys']:
            phase=math.tau*frame['time']/c['ticks']
            for s,L in [(-1,'L'),(1,'R')]:
                a=sin(phase-.51)*s
                frame['pose']['shelf'+L]=[4*a,0,3*a,0,.048*a,0]
                if k=='walk':
                    frame['pose']['pelvis'][4]-=.06*math.cos(phase*2)
        if c['loop']:c['keys'][-1]['pose']=copy.deepcopy(c['keys'][0]['pose'])
if A:
    for k,c in clips.items():
        if k in ['death','spawn']:continue
        for frame in c['keys']:
            pose=frame['pose']
            clearance=floor_y(pose,'plume')
            if clearance<0:
                root=(pose.get('root',[])+[0]*6)[:6]
                root[4]+=round(float(.008-clearance),5)
                pose['root']=root
for k,c in clips.items():
    if c['impact']:c['markers']=markers(n,k,c['impact'],c['ticks'])
(p/'animations/motion.json').write_text(json.dumps(clips,separators=(',',':')))
