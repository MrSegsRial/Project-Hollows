"""Authored dual blade poses. Degrees and blocks. +az aims toward +X."""
import json,math,sys
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation as Rot
from scipy.interpolate import PchipInterpolator
D=Path(__file__).resolve().parents[1]
clips={};score={}
def mat(x,y,z):return Rot.from_euler('xyz',[x,y,z],degrees=True).as_matrix()
# Arm channels are shoulder pitch, abduction, elbow, global blade azimuth/elevation and edge twist.
def arm(x,z,e,a,h,r=0):return [x,z,e,a,h,r]
low=arm(-6,12,26,48,-32,14)
ready=arm(6,16,39,59,-19,16)
lead=arm(17,11,46,15,6,9)
high=arm(109,36,48,32,61,8)
cross=arm(32,-9,55,-39,34,-15)
wide=arm(23,57,24,104,5,85)
trail=arm(-39,29,27,139,-24,24)
guard=arm(29,1,77,-35,19,52)
def pose(l=ready,r=lead,lean=-6,yaw=-11,sink=.076,shift=0,step=.146,spin=0,nod=0,roll=0,offset=0):
    return np.array([*l,*r,lean,yaw,sink,shift,step,spin,nod,roll,offset],float)
still=pose(low,low,0,0,.025,0,.017,nod=-4)
combat=pose()
block=pose(guard,cross,-9,6,.139,step=.255)
pred=pose(trail,arm(14,18,53,27,-12),-19,-22,.175,.04,.29,nod=6)
def solve(a,t,feet=None,prev=None):
    l,r=a[:6],a[6:12]
    lean,yaw,sink,shift,step,spin,nod,roll,offset=a[12:]
    p=dict(root=[0,spin,0],pelvis=[0,0,0,shift,-sink,offset],
        abdomen=[lean*.42,yaw*.37,roll*.45],chest=[lean*.58,yaw*.63,roll*.55],
        neck=[-lean*.39,-yaw*.35],head=[nod-lean*.36,-yaw*.49,-roll*.48],
        kasa=[.12*lean,0,-.21*roll],nucleus=[0,0,yaw*.23])
    body=mat(*p['abdomen'])@mat(*p['chest'])
    for s,L,angles in [(-1,'L',l),(1,'R',r)]:
        x,z,e,az,el,twist=angles
        p['shoulder'+L]=[0,0,s*z*.39]
        p['upper'+L]=[x,0,s*z*.61]
        p['lower'+L]=[e,0,0]
        fore=body@mat(*p['shoulder'+L])@mat(*p['upper'+L])@mat(e,0,0)
        grip=mat(0,-s*az,0)@mat(el,0,s*twist)
        wrist=Rot.from_matrix(fore.T@grip).as_euler('xyz',degrees=True)
        if prev:
            old=prev['hand'+L]
            alt=wrist*[1,-1,1]+[180,180,180]
            wrist=min([w+360*np.rint((old-w)/360) for w in (wrist,alt)],key=lambda w:np.linalg.norm(w-old))
        p['hand'+L]=wrist
        # Two-link leg solve. Keep heels on the floor during weight shifts.
        fz,fx,lift=feet[s] if feet else (-step*s,0,0)
        down=1.328-sink-lift
        dx=.078*s+fx-shift
        ab=math.atan2(dx,down)
        zoff=.033+fz-offset
        yoff=math.hypot(down,dx)
        d=math.hypot(yoff,zoff)
        A=math.hypot(.665,.11);B=math.hypot(.663,.143)
        acos=lambda x:math.acos(np.clip(x,-1,1))
        hip=math.degrees(math.atan2(-zoff,yoff)+acos((A*A+d*d-B*B)/(2*A*d))-math.atan2(.11,.665))
        knee=math.degrees(math.atan2(.11,.665)+math.atan2(.143,.663)-acos((d*d-A*A-B*B)/(2*A*B)))
        p['leg'+L]=[hip,0,math.degrees(ab)]
        p['leg'+L+'Knee']=[knee]
        p['leg'+L+'Foot']=Rot.from_matrix((mat(hip,0,math.degrees(ab))@mat(knee,0,0)).T).as_euler('xyz',degrees=True)
        p['waist'+L]=[.72*max(hip,0),0,s*(4+29*sink)]
        p['sash'+L]=[lean*.8-18*sink,-yaw*.65,4*s]
    return {k:np.round(v,5).tolist() for k,v in p.items()}
def clip(k,frames,loop=False,feet=None,edit=None,**meta):
    times,values=zip(*frames)
    fn=PchipInterpolator(times,values,axis=0);keys=[]
    for t in range(times[-1]+1):
        v=fn(t)
        p=solve(v,t,feet(t) if feet else None,keys[-1]['pose'] if keys else None)
        if edit:edit(p,t)
        keys.append(dict(time=t,pose=p))
    if loop:keys[-1]['pose']=keys[0]['pose']
    clips[k]=dict(ticks=times[-1],loop=loop,impact=[],keys=keys)
    score[k]=dict(duration=times[-1],phase=meta.pop('phase',[1,2]),events={},**meta)
def seq(k,*frames,**kw):clip(k,frames,**kw)
def export():
    def save(path,obj): (D/path).write_text(json.dumps(obj,separators=(',',':'))+'\n')
    save('animations/motion.json',clips);save('animations/score.json',score)
def gait(k,T,speed,lean,span,up,side=0,back=1,phase=1):
    def foot(t):
        def f(s):
            u=(t/T+(s==1)*.5)%1
            v=max(0,(u-.5)*2)
            z=span*(4*u-1-4*v*v*(3-2*v))
            return (z*back,z*side,up*math.sin(v*math.pi)**2)
        return {s:f(s) for s in [-1,1]}
    frames=[]
    for t in range(T+1):
        a=math.tau*t/T;c=math.cos(a)
        def stride(s):
            q=s*c
            return arm(8+lean*.92+q*(12+span*28),17+span*9,31-q*8,64-lean*1.95-q*13,-26+q*8,14)
        frames.append((t,pose(stride(-1),stride(1),lean,13*c,.125+.05*math.cos(2*a)+.03*span,.049*math.sin(a),0,nod=-lean*.15)))
    clip(k,frames,True,foot,phase=[phase] if phase==2 else [1,2],speed_bps=speed,direction=[-side,-back])
    clips[k].update(contacts=[dict(tick=0,foot='L'),dict(tick=T/2,foot='R')],speed_bps=[speed,speed])
seq('idle',(0,still),(34,still),(49,pose(low,low,.6,0,.019,0,.017,nod=-2.7)),(72,still),(96,still),loop=True)
seq('combat_idle',(0,combat),(23,pose(ready,lead,-8,-15,.09,.018,.146)),(52,combat),loop=True)
for args in [('walk',32,1.55,-3,.32,.102),('pursuit',20,3.9,-14,.42,.185),('sprint',14,6.6,-26,.46,.276),('strafe_left',24,2.5,-9,.233,.13,1,0),('strafe_right',24,2.5,-9,.233,.13,-1,0),('walk_back',28,1.9,-5,.32,.14,0,-1)]:gait(*args)
for s,L in [(-1,'left'),(1,'right')]:
    seq('sidestep_'+L,(0,combat),(4,pose(guard,ready,-15,16*s,.22,-.09*s)),(8,pose(ready,trail,-19,-25*s,.13,.19*s,roll=13*s)),(15,combat),root_curve=[[0,0,0],[4,0,0],[11,1.42*s,0],[15,1.65*s,0]])
    seq('turn_'+L,(0,combat),(5,pose(lead,ready,-9,-32*s,.147,spin=-17*s)),(12,pose(ready,lead,-8,8*s,.09,spin=-83*s)),(17,pose(spin=-90*s)),root_yaw=-90*s)
seq('backstep',(0,combat),(5,pose(guard,lead,-18,4,.19,offset=-.11)),(9,pose(ready,ready,-4,0,.034,offset=.18)),(15,pose(ready,lead,-11,-8,.17)),(21,combat),root_curve=[[0,0,0],[5,0,0],[13,0,1.72],[21,0,1.8]])
seq('accelerate',(0,still),(6,pose(guard,low,-18,-23,.23)),(11,pose(trail,trail,-29,8,.129,offset=-.17)),(15,pred))
seq('brake',(0,pred),(4,pose(trail,ready,9,-28,.24,-.07,.34)),(10,pose(low,lead,-12,12,.154)),(21,combat))
seq('stagger',(0,combat),(3,pose(low,guard,14,19,.1,nod=11)),(8,pose(low,ready,5,14,.15)),(16,combat))
broken=pose(low,trail,-29,21,.355,.11,.29,nod=-18,roll=-11)
seq('heavy_stagger',(0,combat),(5,pose(wide,low,22,-27,.203,nod=19)),(14,broken),(23,broken),(34,combat))
seq('defensive_stance',(0,block),(18,pose(guard,cross,-11,8,.152,step=.255)),(40,block),loop=True)
seq('parry_reaction',(0,block),(3,pose(high,guard,4,-22,.163)),(10,pose(ready,cross,-11,3,.13)),(17,combat))
seq('guard_break',(0,block),(5,pose(wide,high,19,30,.186,nod=14)),(15,broken),(27,broken))
seq('recovery',(0,broken),(9,pose(low,ready,-14,5,.19,nod=-8)),(22,combat))
kneel=pose(arm(12,26,44,63,-9),arm(18,11,51,22,-8),-24,0,.74,step=.08,nod=-29)
seq('spawn',(0,kneel),(19,kneel),(28,pose(low,ready,-9,0,.46,nod=-12)),(45,still),(58,still))
seq('death',(0,pred),(8,pose(wide,ready,11,-18,.28,nod=12)),(24,kneel),(37,kneel),(59,pose(arm(13,48,21,87,1),arm(14,48,18,77,2),-67,-7,.92,nod=-29)),(78,pose(arm(15,51,22,88,2),arm(16,49,18,78,3),-71,-7,.94,nod=-30)))
export()
