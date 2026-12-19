"""Bake Petra Heavy locomotion. Angles in degrees, distances in blocks."""
import json
from pathlib import Path
from math import sin,cos,pi,atan2,hypot,acos,degrees,exp

def ease(x):
    x=max(0,min(1,x))
    return x*x*(3-2*x)

def mix(a,b,w):
    result={}
    for k in sorted(a.keys()|b.keys()):
        x=a.get(k,[]); y=b.get(k,[])
        length=max(len(x),len(y))
        result[k]=[u+(v-u)*w for u,v in zip(x+[0]*(length-len(x)),y+[0]*(length-len(y)))]
    return result

def sample(clip,t):
    keys=clip['keys']
    a,b=next((a,b) for a,b in zip(keys,keys[1:]) if b['time']>=t)
    return mix(a['pose'],b['pose'],ease((t-a['time'])/(b['time']-a['time'])))

def leg(pose,side,phase,step,speed,drop):
    # Lock the ankle against travel in stance. Match horizontal velocity at toe-off and touchdown.
    stance=step-3
    swing=2*step-stance
    speed/=20
    z=speed*(phase-stance/2)
    lift=pitch=0
    if phase>stance:
        u=(phase-stance)/swing
        z-=speed*2*step*ease(u)
        lift=.84*sin(pi*u)**2
        pitch=-32*sin(2*pi*u)*sin(pi*u)
    # Two-link IK in the sagittal plane with bind-angle correction.
    a,b=hypot(.83213,.3415),hypot(.87538,.56917)
    down=1.70751+drop-lift
    d=hypot(down,z)
    assert abs(a-b)<d<a+b, (phase,d)
    hip=degrees(atan2(-z,down)+acos((d*d+a*a-b*b)/(2*a*d))-atan2(.3415,.83213))
    knee=degrees(atan2(.3415,.83213)+atan2(.56917,.87538)-acos((d*d-a*a-b*b)/(2*a*b)))
    key='leg'+side
    pose[key]=[hip,0,0,-pose['pelvis'][3]*cos(pi*max(0,phase-stance)/swing)**2]
    pose[key+'Knee']=[knee]
    pose[key+'Foot']=[pitch-hip-knee]

def stride(t,charge=False):
    step,speed=(7,8.4) if charge else (9,6.2)
    t%=step*2
    f=t%step/step
    # Compression peaks just after contact. Hip rises as the rear foot releases.
    compression=(.5+.5*cos(2*pi*(f-.19)))**2
    drop=-.096-.20*compression+(.032 if not charge else 0)*sin(pi*f)**2
    phase=pi*t/step
    turn=cos(phase-.44)
    yaw=13+7*turn if charge else 16*turn
    lean=(40 if charge else 26)+5*compression
    pose=dict(pelvis=[0,0,0,-.095*sin(phase+.65),drop],
              torso=[-lean,yaw,-4*sin(phase+.4)],
              head=[lean*.77,-yaw*.84,3*sin(phase+.2)])
    for side,s in [('L',-1),('R',1)]:
        local=(t+(step if s==1 else 0))%(2*step)
        leg(pose,side,local,step,speed,drop)
        swing=s*cos(phase-.34)
        # Delayed shoulder recoil rocks attached crystal plates. Counter-rotate the forearm.
        age=(local+.6)%(2*step)
        lag=4.2*exp(-age*.36)*sin(1.72*age)
        drive=lean-7+45*swing
        if charge:drive=lean+(12+17*swing if s==1 else -24+33*swing)
        pose['arm'+side]=[drive+lag,-s*(9+6*swing),s*(5+lag),
                          0,-.019*lag,-.12*swing]
        pose['arm'+side+'Joint']=[10+12*swing-lag,0,-s*7]
        pose['hand'+side]=[-13-10*s*cos(phase-.9)]
    return pose

def add_heavy(clips):
    rig={b['name']:b for b in json.loads(Path('petra/heavy/models/rig.json').read_text())}
    def floor(p,side):
        chain=['leg'+side+s for s in ('Foot','Knee','')]
        def height(point):
            _,y,z=point
            for bone in chain:
                _,cy,cz=rig[bone]['pivot']
                angle=p[bone][0]*pi/180
                y,z=cy+(y-cy)*cos(angle)-(z-cz)*sin(angle),cz+(y-cy)*sin(angle)+(z-cz)*cos(angle)
            return y+p['pelvis'][4]
        return min(height(v) for part in rig[chain[0]]['parts'] for v in part['vertices'])
    def bake(name,duration,loop,speeds,contacts,fn):
        keys=[]
        for i in range(2*duration+1):
            t=i/2
            p=fn(t)
            # Correct bind claw penetration, tapering to the original walk and idle endpoints.
            weight=ease(t/3) if name=='walk_to_sprint' else ease((duration-t)/4) if name=='sprint_stop' else 1
            correction=max(.05197,-min(floor(p,s) for s in 'LR'))
            p['pelvis'][4]+=weight*correction
            pose={k:[round(v,6) for v in vs] for k,vs in p.items()}
            keys.append(dict(time=t,pose=pose))
        if loop:assert keys[0]['pose']==keys[-1]['pose']
        clips[name]=dict(ticks=duration,loop=loop,impact=[],speed_bps=speeds,
                         contacts=[dict(tick=t,foot='LR'[i%2]) for i,t in enumerate(contacts)],keys=keys)
    bake('sprint',18,True,[6.2,6.2],[0,9],stride)
    bake('charge',14,True,[8.4,8.4],[0,7],lambda t:stride(t,True))
    def accelerate(t):
        # One cycle. Advance from walk cadence to sprint cadence.
        u=t/24
        phase=u*.75+.25*u**(7/3)
        return mix(sample(clips['walk'],32*phase),stride(18*phase),ease(u))
    def brake(t):
        u=t/24
        phase=1-(1-u)**(4/3)
        p=mix(stride(18*phase),clips['idle']['keys'][0]['pose'],ease(u))
        p['torso'][0]+=18*sin(pi*u)**2
        p['pelvis'][4]-=.13*sin(pi*u)**2
        for side in 'LR':p['arm'+side][0]+=21*sin(pi*u)**2
        return p
    bake('walk_to_sprint',24,False,[2.1,6.2],[0,12],accelerate)
    bake('sprint_stop',24,False,[6.2,0],[0,8,20],brake)
    def ram(t):
        u=t/16
        phase=u*(8/9+u/9)
        return mix(stride(18*phase),stride(14*phase,True),ease(u))
    bake('sprint_to_charge',16,False,[6.2,8.4],[0,8.5],ram)
    def recover(t):
        phase=(t/16)*(8/7-t/112)
        return mix(stride(14*phase,True),stride(18*phase),ease(t/16))
    bake('charge_to_sprint',16,False,[8.4,6.2],[0,7.5],recover)
