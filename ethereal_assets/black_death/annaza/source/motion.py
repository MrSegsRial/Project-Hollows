"""Authored dual blade poses. Degrees and blocks. +az aims toward +X."""
import json,math,sys,copy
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
restL=arm(-12,16,25,136,-19,9)
restR=arm(-7,13,29,39,-36,16)
still=pose(restL,restR,-3,-14,.065,-.024,.187,nod=-6)
combat=pose()
block=pose(guard,cross,-9,6,.139,step=.255)
pred=pose(trail,arm(14,18,53,27,-12),-19,-22,.175,.04,.29,nod=6)
def solve(a,t,feet=None,prev=None,local_twist=0):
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
        grip=mat(0,-s*az,0)@mat(el,0,s*twist*(1-local_twist))@mat(0,0,s*twist*local_twist)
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
        planted=feet(t) if feet else None
        # Unweight the rear heel, transfer to the lead foot, then drive off.
        local=t-meta.get('markers',{}).get('backward_step',16)+16
        if k in ('twin_crimson','final_verdict') and 16<=local<=30:
            def lift(start,end):
                return math.sin(math.pi*np.clip((local-start)/(end-start),0,1))**2
            planted={1:(-v[16],0,.165*lift(16,20)+.22*lift(21,26)),
                     -1:(v[16],0,.083*lift(19,22)+.141*lift(23,30))}
        if k in ('sidestep_left','sidestep_right','backstep'):
            lead_side=-1 if k.endswith('left') else 1
            planted={s:(-v[16]*s,0,.152*math.sin(math.pi*np.clip((t-(2 if s==lead_side else 6))/8,0,1))**2) for s in (-1,1)}
        p=solve(v,t,planted,keys[-1]['pose'] if keys else None,local_twist=min(1,t/3,(times[-1]-t)/3) if k in ('parry','phase_two_parry') or meta.get('swordplay') else 0)
        if edit:edit(p,t)
        cycle=math.tau*t/times[-1]
        flare=math.sin(math.pi*min(1,max(0,(t-41)/10))) if k=='judgement_of_the_death_judge' else 0
        wind=1.8 if 'sprint' in k or 'pursuit' in k else 1
        for s,L in [(-1,'L'),(1,'R')]:
            p['mantle'+L]=np.round([-6*wind+6*math.sin(cycle+s),-s*7*wind+4*math.sin(2*cycle),s*(7*math.sin(cycle+1.3*s)+21*flare)],5).tolist()
        p['eclipse']=np.round([0,0,5*math.sin(cycle)+23*flare,0,.048*math.sin(2*cycle),0],5).tolist()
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
        if k=='walk':
            # Settle after contact, then carry the pelvis over the support leg.
            setdown=math.exp(-((t%16-2)/2.8)**2)
            frames.append((t,pose(arm(-10-10*c,16,23,131-6*c,-19,10),arm(-5+9*c,16,27,36+9*c,-34,18),
                -6-2*setdown,-9+9*c,.094+.053*setdown+.019*math.cos(2*a),-.071*math.sin(a),0,nod=-5,roll=2*math.sin(a))))
            continue
        frames.append((t,pose(stride(-1),stride(1),lean,13*c,.125+.05*math.cos(2*a)+.03*span,.049*math.sin(a),0,nod=-lean*.15)))
    clip(k,frames,True,foot,phase=[phase] if phase==2 else [1,2],speed_bps=speed,direction=[-side,-back])
    clips[k].update(contacts=[dict(tick=0,foot='L'),dict(tick=T/2,foot='R')],speed_bps=[speed,speed])
seq('idle',(0,still),(34,still),(49,pose(restL,restR,-2.3,-14,.057,-.024,.187,nod=-4.7)),(72,still),(96,still),loop=True)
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
# Each strike is independent, including those within a continuous chain.
def hit(t,blade,kind='cut',start=0,color='gold',tail=4):
    return dict(anticipation=start,warning=max(start,t-8),bright=t-3,indicator=color,impact=t,
        recovery=t+tail,blades=blade,style=kind,parryable=color!='red',fatal=color=='red',dodgeable=True)
def attack(k,frames,hits,curve=None,**meta):
    clip(k,frames,**meta)
    c=clips[k];c['impact']=[h['impact'] for h in hits]
    c['markers']={tag:[h[tag] for h in hits] for tag in ['anticipation','warning','bright','impact','recovery']}
    c['markers']['blue_cue']=[h['bright'] for h in hits if h['indicator']=='blue']
    score[k].update(strikes=hits,root_curve=curve or [[0,0,0],[c['ticks'],0,0]],allowed_next=['combat_idle','backstep','rejection'])
    if 'hide_ticks' in meta:c['hide_ticks']=meta['hide_ticks']
# A diagonal draw, a rising answer, an overhead cut and a passing thrust.
loadR=pose(lead,high,-4,-39,.143)
loadL=pose(high,ready,-9,37,.124)
cut=arm(61,6,25,-4,1,-32)
follow=arm(47,-33,24,-77,-19,-67)
slashR=pose(trail,cut,-18,14,.174,step=.29)
slashL=pose(cut,trail,-14,-18,.169,step=-.27)
endR=pose(low,follow,-17,36,.199)
endL=pose(follow,low,-14,-39,.172)
# Signature sequences. Hide ranges follow the inclusive Inverto convention.
crossed=pose(cross,arm(22,-13,62,-44,36,-21),-8,2,.151,step=.185)
retreat=pose(arm(32,-12,56,-43,39),arm(20,-11,61,-47,42),-15,5,.24,step=-.315,offset=.083)
rush=pose(arm(43,-21,38,-61,21),arm(31,-22,57,-62,28),-24,0,.204,step=.08)
xhit=pose(arm(63,8,19,-42,18,-51),arm(55,7,21,-43,24,-49),-21,0,.213,step=.31)
release=pose(arm(14,64,9,103,-19,45),arm(12,67,14,109,-21,49),-16,0,.216,step=.28)
vanish=pose(trail,trail,-28,-21,.28)
behind=pose(lead,arm(94,48,29,105,17,73),-10,-43,.153)
decap=pose(trail,arm(73,17,14,-21,3,87),-12,9,.172)
windup=pose(guard,trail,-17,-46,.194,spin=-33)
def wheel(deg):return pose(wide,arm(23,57,24,104,5,85),-4,0,.138,0,0,deg)
def revolved(a):
    b=a.copy();b[17]+=360;return b
feint=pose(guard,arm(131,17,41,16,84),3,-33,.086)
switch=pose(arm(-17,51,18,91,-23),guard,-16,29,.193)
chase=pose(trail,arm(-31,16,28,149,-13),-28,-16,.18,step=.34)
# Arc notation: each row stores a coiled guard, full extension and exit.
# Cut through the target, then reuse the exit as the following windup.
def sidepose(side,weapon,off,lean,yaw,sink,step=.24,roll=0):
    s=1 if side=='R' else -1
    return pose(*([off,weapon] if s==1 else [weapon,off]),lean,yaw*s,sink,s*.044,s*step,roll=s*roll)
def arc(side,kind):
    def sword(a,b,c,x,y,z=0):return arm(a,b,c,x,y,z)
    # In each strike the attacking shoulder comes forward as the feet exchange load.
    sweep=(sword(39,49,31,101,6,82),sword(86,8,10,1,2,84),sword(54,-34,18,-86,-8,92))
    rise=(sword(-21,34,28,87,-32,26),sword(62,4,20,-3,6,35),sword(112,-24,21,-63,58,47))
    fall=(sword(114,33,37,77,62,-33),sword(91,7,8,3,-9,-36),sword(42,-31,18,-74,-33,-46))
    pierce=(sword(-24,14,78,-16,6),sword(108,0,3,-4,4),sword(77,-8,14,-21,3))
    lowcut=(sword(19,41,37,91,-7,82),sword(62,12,12,4,-19,79),sword(39,-23,21,-64,-27,83))
    crown=(sword(141,12,22,14,85),sword(104,5,3,-8,-14),sword(36,6,18,-8,-32))
    a,b,c=dict(rise=rise,fall=fall,level=sweep,thrust=pierce,low=lowcut,cleave=crown)[kind]
    return [sidepose(side,a,lead,-9 if kind!='cleave' else 8,-33,.158,roll=-7),
            sidepose(side,b,trail,-22 if kind in ('low','thrust') else -13,9,.254 if kind=='low' else .156,.31,7),
            sidepose(side,c,ready,-14,34,.17,.23,6)]
def cutset(k,beats,T,phase=1,curve=None,entry=None,finish=None,**kw):
    frames={0:entry if entry is not None else (pred if phase==2 else combat)}
    hits=[];last=0
    for i,(t,hand,kind) in enumerate(beats):
        a,b,c=arc(hand,kind) if hand!='LR' else (pose(wide,wide,-7,0,.19),xhit,release)
        frames[t-2]=a;frames[t]=b;frames[t+2]=c
        if not i and t>=8:frames[t-5]=a*.93+frames[0]*.07
        hits.append(hit(t,hand,kind,last+1 if i else 0,tail=2))
        last=t
    frames[T]=finish if finish is not None else (pred if phase==2 else combat)
    if curve is None:
        curve=[[0,0,0]]
        dz=0
        for t,_,kind in beats:
            curve.extend([[t-2,0,dz],[t,0,dz-(1.94 if kind=='thrust' else .86)]])
            dz=round(curve[-1][2],3)
        curve.append([T,0,dz])
    attack(k,sorted(frames.items()),hits,curve,phase=[phase],swordplay=True,**kw)
for k,t,side,style in [('right_draw',9,'R','fall'),('left_return',8,'L','rise'),('overhead',12,'R','cleave'),('needle',8,'R','thrust'),('low_reap',10,'L','low'),('left_descending',9,'L','fall'),('right_rising',9,'R','rise')]:
    cutset(k,[(t,side,style)],t+(14 if style=='cleave' else 10),finish=loadL if side=='R' else loadR)
for side,s in [('left',-1),('right',1)]:
    cutset('flank_'+side,[(9,side[0].upper(),'level')],20,curve=[[0,0,0],[5,0,0],[9,1.19*s,-1.13],[20,1.19*s,-1.13]])
cutset('alternating_pair',[(9,'L','fall'),(16,'R','rise')],27,finish=loadL)
cutset('advancing_cuts',[(8,'R','level'),(15,'L','rise'),(22,'R','thrust')],33,finish=crossed)
cutset('retreating_cuts',[(10,'L','low'),(18,'R','fall')],29,curve=[[0,0,0],[8,0,1.37],[11,0,1.14],[16,0,2.85],[18,0,2.26],[29,0,2.26]],finish=behind)
cutset('backstep_counter',[(11,'R','thrust'),(18,'L','fall')],28,curve=[[0,0,0],[5,0,1.83],[8,0,1.83],[11,0,-1.53],[18,0,-2.28],[28,0,-2.28]],entry=block)
cutset('paired_finish',[(10,'LR','scissors')],23,entry=loadL,finish=block)
cutset('delayed_edge',[(16,'L','cleave')],28,entry=block,markers=dict(pause=5,resume=11))
cutset('phase_two_rend',[(6,'R','level'),(11,'L','rise'),(16,'R','fall'),(22,'LR','scissors')],29,2)
cutset('phase_two_barrage',[(6,'L','low'),(11,'R','level'),(17,'L','thrust'),(23,'R','rise'),(29,'L','fall'),(36,'R','cleave')],43,2,finish=chase)
cutset('phase_two_finish',[(7,'L','rise'),(12,'R','level'),(17,'L','fall'),(23,'LR','scissors')],29,2,entry=chase)
reverse=pose(arm(16,32,57,157,-11,165),guard,-14,23,.198,step=-.24)
seq('reverse_grip',(0,combat),(3,pose(arm(53,47,32,91,19,83),lead)),(7,reverse),swordplay=True,allowed_next=['reverse_turn'])
attack('reverse_turn',[(0,reverse),(5,pose(arm(55,28,26,132,15,141),cross,-11,26,.157,spin=39)),(10,pose(arm(64,11,12,150,5,152),trail,-12,27,.187,spin=-146)),(13,wheel(-235)),(18,wheel(-360)),(21,pose(lead,high,-13,-24,.157,spin=-360)),(26,pose(spin=-360))],[hit(10,'L','reverse')],swordplay=True,phase=[1],markers=dict(turn=[5,18]))
# Suggested travel lives outside the bind skeleton. Keep ranged events separate.
def projectile(t,shape,origin,reach,speed,roll=0):
    return dict(release=t,shape=shape,origin=origin,range_blocks=reach,speed_blocks_per_tick=speed,roll_deg=roll,
                orientation='locked aim at release',collision='host_sweep',on_impact='impact',on_expire='dissolve',
                fatal=shape=='cross',parryable=False,indicator='red' if shape=='cross' else 'blue',
                radius=.32 if shape=='crescent' else .47,span=3.3 if shape=='crescent' else 4.8)
def wave(t,r):
    return dict(release=t,shape='ring',origin='ground',max_radius=r,duration=10,width=.58,
                collision='host_annulus',parryable=False,indicator='red',fatal=False,warning=t-8)
attack('twin_crimson',[(0,combat),(5,crossed),(8,crossed),(12,retreat),(14,retreat),(16,rush),(18,xhit),(20,release),(24,release),(31,block)],
 [hit(18,'LR','cross',0,'red',5)],[[0,0,0],[8,0,0],[12,0,1.19],[14,0,1.19],[18,0,-4.41],[20,0,-4.84],[31,0,-4.84]],
 markers=dict(cross=5,ignite=6,backward_step=8,plant=12,lunge=14,impact=18,recovery=23),projectiles=[projectile(19,'cross','blade_intersection',20,1.6)])
for ph in [1,2]:
    for direction,bearing,hand,kind in [('rear',180,'R','level'),('left',-90,'L','rise'),('right',90,'R','fall'),('front',0,'L','thrust')]:
        k='execution'+('' if direction=='rear' else '_'+direction)+('_ii' if ph==2 else '')
        out=13 if ph==1 else 8;back=out+(10 if ph==1 else 6);t=back+(9 if ph==1 else 7)
        a,b,c=arc(hand,kind);finish=t+(11 if ph==1 else 7)
        attack(k,[(0,combat if ph==1 else pred),(out-6,still if ph==1 else chase),(out-1,vanish),(out+1,vanish),
                  (back,a),(t-2,a),(t,b),(t+2,c),(finish,block if ph==1 else pred)],
               [hit(t,hand,'execution',back,'red',4)],[[0,0,0],[out-1,0,-1.15],[back-1,0,-1.15],[back,0,0],[t-2,0,0],[t,0,-1.11],[finish,0,-1.11]],
               phase=[ph],hide_ticks=[out,back-1],markers=dict(wind=out-5,disappear=out,reappear=back,reanchor=back),
               landing=dict(direction=direction,bearing_from_target_forward=bearing,distance=2.84,face_target=True,require_clear=True),swordplay=True)
# Rejection receives, traps, and then peels the opponent's edge across the body.
catch=pose(arm(41,-5,58,-31,37,36),arm(38,-5,59,-31,38,-33),-8,2,.18,0,.256,nod=-6)
counter=pose(guard,arm(57,43,48,77,32,66),-9,-26,.193)
seq('rejection',(0,combat),(3,pose(lead,guard,-8,-27,.122)),(7,block),allowed_next=['rejection_hold'])
seq('rejection_hold',(0,block),(10,pose(guard,cross,-10,7,.144,step=.255,nod=-4)),(20,block),loop=True,defensive_window=[0,19],allowed_next=['deflect_left','deflect_right','rejection_exit'])
for side,s in [('left',-1),('right',1)]:
    seq('deflect_'+side,(0,block),(1,catch),(2,catch),(4,pose(wide if s<0 else guard,cross if s<0 else wide,-8,26*s,.16,roll=10*s)),(6,counter),
        markers=dict(clash=1,redirect=4),swordplay=True,allowed_next=['rejection_counter'])
cutset('rejection_counter',[(5,'R','thrust')],15,entry=counter)
seq('rejection_exit',(0,block),(4,pose(low,guard,-4,11,.123)),(9,combat))
slip=pose(trail,guard,-25,23,.29,-.15,.28,roll=16)
seq('rejection_ii',(0,pred),(3,slip),(5,pose(lead,guard,-18,13,.217)),phase=[2],defensive_window=[2,5],allowed_next=['redirection_ii','phase_two_idle'])
seq('redirection_ii',(0,slip),(1,pose(guard,arm(62,17,29,17,29,67),-27,14,.267,-.15,.25)),(3,pose(high,wide,-13,-33,.17,.14,.21)),(4,loadL),
    markers=dict(clash=1,redirect=3),swordplay=True,phase=[2],allowed_next=['rejection_counter_ii'])
cutset('rejection_counter_ii',[(5,'L','fall'),(10,'R','rise'),(15,'L','level'),(21,'LR','scissors')],27,2,entry=loadL)
attack('deaths_embrace',[(0,combat),(7,windup),(10,wheel(0)),(13,wheel(111)),(16,wheel(205)),(19,wheel(322)),(21,wheel(388)),(24,revolved(endR)),(31,revolved(combat))],
       [hit(13,'L','rotation',0),hit(19,'R','rotation',14)],markers=dict(extension=10,sweep=[10,21]),coverage_degrees=388,waves=[wave(21,10)])
attack('false_judgement',[(0,combat),(6,feint),(8,feint),(10,switch),(14,switch),(17,slashL),(19,endL),(28,loadR)],
       [hit(17,'L','reversal',10)],[[0,0,0],[10,-.39,0],[14,-.51,0],[17,.56,-1.69],[28,.56,-1.69]],markers=dict(false_anticipation=0,cancel=8,real_transition=10))
attack('crimson_pursuit',[(0,combat),(4,pred),(6,chase),(9,pose(trail,trail,-24,16,.169,step=-.333)),(12,chase),(14,behind),(17,slashR),(19,endR),(25,loadL)],
       [hit(17,'R','closing',9)],[[0,0,0],[4,0,-.19],[7,0,-4.15],[14,0,-20.64],[17,0,-22.75],[25,0,-22.75]],markers=dict(accelerate=4,close=14,eruption=18),engagement=25)
# Chain without resets. Six ticks between alternating strikes. Four-tick parry inserts.
fv=[(0,pred),(3,chase),(7,pose(trail,trail,-22,15,.166,step=-.3)),(10,behind),(12,slashR)]
beats=[hit(12,'R','closing',4,tail=2)]
for i,(t,side,kind) in enumerate([(18,'L','fall'),(24,'R','rise'),(30,'L','low'),(36,'R','level')]):
    a,b,c=arc(side,kind);fv.extend([(t-2,a),(t,b),(t+2,c)])
    beats.append(hit(t,side,'chain',t-5,tail=2))
fv += [(40,windup),(42,wheel(0)),(46,wheel(169)),(50,wheel(360)),(53,revolved(vanish)),(56,revolved(vanish)),
       (60,revolved(behind)),(65,revolved(behind)),(67,revolved(decap)),(69,revolved(endR)),
       (74,revolved(crossed)),(76,revolved(crossed)),(80,revolved(retreat)),(82,revolved(retreat)),(84,revolved(rush)),
       (86,revolved(xhit)),(88,revolved(release)),(90,revolved(release)),(94,revolved(pred))]
beats.extend([hit(46,'LR','rotation',39,tail=4),hit(67,'R','execution',60,'red',3),hit(86,'LR','cross',70,'red',4)])
edges=[0,15,21,27,33,39,50,70,90,94]
attack('final_verdict',fv,beats,[[0,0,0],[3,0,-.36],[10,0,-8.6],[12,0,-9.17],[36,0,-11.94],[53,0,-11.94],[59,0,-11.94],[60,0,0],[67,0,-.76],[76,0,-.76],[80,0,.47],[82,0,.47],[86,0,-4.3],[94,0,-4.3]],
       phase=[2],hide_ticks=[54,59],markers=dict(accelerate=2,sweep=[42,50],wind=49,disappear=54,reappear=60,reanchor=60,cross=74,ignite=75,backward_step=76,lunge=82),
       landing=dict(direction='rear',bearing_from_target_forward=180,distance=2.7,face_target=True,require_clear=True),
       projectiles=[projectile(87,'cross','blade_intersection',20,1.85)],
       sections={k:[a,b] for k,a,b in zip(['pursuit','left_high','right_rise','left_low','right_level','rotation','execution','twin_crimson','recover'],edges,edges[1:])})
# The release is always a separate event, even when it coincides with blade contact.
for i,(hand,style,roll) in enumerate([('R','level',0),('L','level',0),('R','fall',-42),('L','rise',42)]):
    name=['crimson_crescent','crimson_crescent_left','crimson_crescent_diagonal','crimson_crescent_rising'][i]
    t=9+i%3
    cutset(name,[(t,hand,style)],t+11,finish=loadL if hand=='R' else loadR,
           projectiles=[projectile(t, 'crescent','sword'+hand,24,1.5,roll)])
cres=[(6,'L','rise'),(12,'R','level'),(18,'L','fall'),(24,'R','level')]
cutset('crimson_crescent_ii',cres,31,2,projectiles=[projectile(t,'crescent','sword'+hand,27,1.8,deg) for (t,hand,_),deg in zip(cres,[41,0,-46,0])])
# Embed both tips at the same floor height, compensating for unequal blade lengths.
raise_pair=pose(arm(98,14,45,8,-48),arm(102,14,47,10,-53),4,0,.095)
plant=pose(arm(24,15,72,7,-62),arm(28,15,72,9,-55),-19,0,.167,step=.19)
def floor_lock(p,t):
    if not 13<=t<=40:
        for side in "LR":p["shoulder"+side].extend([0,0,0])
        return
    # Rotate each arm into its exact ground contact during the last three ticks.
    from catalog import matrix,endpoints
    w=min(1,(t-12)/3,(41-t)/3)
    for side in 'LR':
        dy=endpoints(matrix(p),side)[-1][1]
        torso=mat(*p['abdomen'])@mat(*p['chest'])
        p['shoulder'+side].extend(np.round(torso.T@[0,(-.05-dy)*w,0],5).tolist())
rings=[]
for j,(radius,count,warn,burst) in enumerate([(2.8,6,16,28),(5.9,9,21,33),(9.2,12,26,38)]):
    rings.append(dict(warning=warn,eruption=burst,active_until=burst+3,radius=radius,columns=count,
        offset_degrees=17*j,footprint_radius=.72,height=6.8,indicator='red',parryable=False,fatal=False,placement='project to safe ground, retain gaps'))
seq('hellfire_dominion',(0,combat),(8,raise_pair),(12,raise_pair),(15,plant),(27,plant),(38,plant),(43,pose(guard,guard,-11,0,.24)),(51,block),
    swordplay=True,edit=floor_lock,markers=dict(ignite=7,ground_stab=15,fracture=16,release=38,recovery=41),
    pillars=rings,waves=[wave(38,10)],allowed_next=['backstep','crimson_crescent','phase_two_idle'])
# Pivot and cut whilst crossing the target's flanks. No hidden frames.
dance=[(7,'R','thrust'),(14,'L','rise'),(21,'R','fall'),(28,'L','level'),(35,'R','thrust'),(42,'LR','scissors')]
path=[[0,0,0],[4,0,-.35],[7,0,-4.1],[10,-.35,-4.3],[14,-2.1,-6.25],[17,0,-7.99],[21,2.17,-6.25],[25,1.1,-4.5],[28,0,-4.08],[32,0,-1.38],[35,0,-4.23],[40,0,-4.36],[42,0,-5.02],[49,0,-5.02]]
turns=[0,-90,-270,-360,-360,-360]
frames=[(0,pred),(3,chase)]
for (t,side,style),yaw in zip(dance,turns):
    moves=arc(side,style) if side!='LR' else (crossed,xhit,release)
    for delta,m in zip([-2,0,2],moves):
        angle=yaw+(-15 if delta==-2 and t in (14,21,28) else 0)
        q=m.copy();q[17]=angle;frames.append((t+delta,q))
frames.extend([(32,retreat.copy()),(49,pred.copy())])
for t,m in frames:
    if t in (32,49):m[17]=-360
bounds=[0,10,17,24,30,33,38,49]
attack('ashen_dance',sorted(frames,key=lambda f:f[0]),[hit(t,h,k,max(0,t-6),tail=2) for t,h,k in dance],
       path,phase=[2],swordplay=True,markers=dict(dash=[3,11,18,25,33,40],retreat=30,reengage=33,finish=42),
       sections={k:[a,b] for k,a,b in zip(['forward','left','right','turn','withdraw','reengage','finish'],bounds,bounds[1:])})
seq('burning_judgement',(0,pred),(3,pose(guard,lead,-16,18,.18)),(6,pose(wide,wide,-13,0,.22)),(10,pred),
    phase=[2],markers=dict(ignite=3,sustain=6),allowed_next=['phase_two_rend','ashen_dance','phase_two_idle'])
def shiver(p,t):
    amp=math.sin(math.pi*max(0,min(1,(t-15)/31)))**2
    p['chest'][2]+=round(3.2*amp*math.sin(t*2.1),4)
    p['head'][0]+=round(4.1*amp*math.cos(t*1.74),4)
    for s,L in [(-1,'L'),(1,'R')]:
        p['shoulder'+L][2]+=round(s*5*amp*math.sin(t*1.66),4)
seq('judgement_of_the_death_judge',(0,combat),(8,still),(12,pose(low,low,-6,0,.116,nod=-18)),
    (23,pose(low,low,-13,0,.21,nod=-22)),(28,pose(low,low,-16,0,.24,nod=-23)),
    (36,pose(guard,guard,-14,-8,.196,nod=-12)),(40,crossed),(42,pose(wide,wide,11,0,.124,nod=18)),
    (46,pose(wide,wide,4,-8,.105,nod=9)),(52,pred),(55,pred),
    edit=shiver,phase=[1],markers=dict(lower=8,core_charge=12,tremble=16,fracture=21,ignite=28,flare=36,
    permanent_glow=42,halo=42,eruption=42,mantle=46,resume=55),allowed_next=['phase_two_idle','phase_two_advance','final_verdict'])
seq('phase_two_idle',(0,pred),(13,pose(trail,lead,-21,-28,.207,.07,.314,nod=9)),(31,pred),loop=True,phase=[2])
gait('phase_two_advance',16,5.85,-23,.43,.216,phase=2)
gait('phase_two_sprint',12,9.9,-32,.513,.304,phase=2)
seq('phase_two_entry',(0,pred),(4,pose(trail,high,-16,-32,.184)),(9,loadR),phase=[2],allowed_next=['phase_two_rend','phase_two_finish'])
seq('phase_two_reset',(0,endL),(5,pose(guard,trail,-19,19,.219)),(12,pred),phase=[2])
# Each phase has a successful blade catch and a different answer to losing a bind.
# The defender has no hit frames here. Any counter is a separate warned strike.
def defend(k,phase,frames,side,t,turn):
    clip(k,frames,phase=[phase],markers=dict(contact=t,redirect=turn,recovery=turn+2),
         parry=dict(role='defender',blade=side,contact=t),allowed_next=['combat_idle' if phase==1 else 'phase_two_idle','rejection_counter' if phase==1 else 'rejection_counter_ii'])
    clips[k]['parry']=score[k]['parry']
    clips[k]['markers']=score[k]['markers']

# Phase I: receive on the short blade, brace with the long blade, peel out to the left.
receive=pose(arm(48,-7,55,-27,49,61),arm(18,6,46,18,-11,9),-11,19,.135,-.055,.226)
lock=pose(arm(41,-5,58,-31,37,36),arm(38,-5,59,-31,38,-33),-8,2,.18,0,.256,nod=-6)
peel=pose(arm(71,21,40,47,29,92),arm(47,3,52,-52,17,-72),-13,-34,.151,.079,.292,roll=-6)
defend('parry',1,[(0,combat),(3,receive),(5,lock),(6,lock),(9,peel),(12,pose(ready,guard,-7,-19,.128)),(17,combat)],'L',5,9)

# Phase II: slip underneath, beat the attack out with the long sword,
# then rotate the second guard up under its line as the mantle catches up.
beat=pose(arm(-21,28,41,126,-16),arm(59,15,38,18,21,71),-24,26,.25,-.132,.29,roll=14)
lift=pose(arm(45,5,36,-21,42,33),arm(84,29,34,71,42,107),-11,-21,.175,.089,.245,roll=-12)
defend('phase_two_parry',2,[(0,pred),(2,pose(ready,guard,-25,15,.228,-.116,.27)),(3,beat),(5,lift),
    (8,pose(lead,trail,-17,-31,.192,.053,.28)),(12,pred)],'R',3,5)

def rebound(k,phase,blade,frames):
    clip(k,frames,phase=[phase],markers=dict(contact=0,recoil=2,recovery=4),
         parry=dict(role='attacker',blade=blade,contact=0),
         allowed_next=['combat_idle' if phase==1 else 'phase_two_idle'])
    clips[k]['parry']=score[k]['parry']
    clips[k]['markers']=score[k]['markers']

# Give the player a clear win. The struck arm breaks line while the free
# blade protects the opening. No hidden damage markers or automatic riposte.
rebound('parried',1,'R',[(0,arc('R','fall')[1]),(2,pose(ready,arm(97,39,49,86,64,49),5,-31,.185,-.089,.24,nod=9)),
    (4,pose(guard,arm(43,43,55,112,31),-9,12,.191)),(6,combat)])
rebound('parried_left',1,'L',[(0,arc('L','rise')[1]),(2,pose(arm(81,46,25,97,48,-45),lead,1,34,.193,.091,-.137,roll=11)),
    (4,pose(arm(16,33,44,71,-7),cross,-13,13,.159)),(6,combat)])
rebound('phase_two_parried',2,'R',[(0,arc('R','level')[1]),(2,pose(guard,arm(31,53,33,101,-24,54),-29,-26,.274,.12,.2,roll=14)),
    (4,pose(lead,trail,-21,-29,.234,.096,.27)),(6,pred)])
rebound('phase_two_parried_left',2,'L',[(0,arc('L','rise')[1]),(2,pose(arm(112,18,21,59,73,-49),ready,-18,32,.221,-.121,-.139,roll=-14)),
    (4,pose(arm(32,39,61,88,19),lead,-24,9,.214,.01,.164)),(6,pred)])

# Final Verdict keeps its original age. Replace just the visual poses of a
# successfully parried beat, with exactly matching entry and exit frames.
for j,(start,side,dx,dy,twist) in enumerate([(18,'L',27,-36,42),(24,'R',-22,43,-38),
                                             (30,'L',-31,-18,51),(36,'R',33,31,-47)],1):
    k='verdict_bind_'+str(j)
    keys=copy.deepcopy(clips['final_verdict']['keys'][start:start+5])
    s=-1 if side=='L' else 1
    other='R' if side=='L' else 'L'
    for tick,key in enumerate(keys):
        key['time']=tick
        if tick in (0,4):continue
        p=key['pose']
        impulse=[0,.8,1,.38,0][tick]
        follow=[0,.23,.85,.61,0][tick]
        def bend(id,angles,scale=impulse):
            out=p[id]
            for i,v in enumerate(angles):out[i]=round(out[i]+v*scale,5)
        bend('upper'+side,[dx,dy,s*19])
        bend('lower'+side,[22,0,0])
        bend('hand'+side,[dx*.46,dy*.29,twist])
        bend('upper'+other,[12,-s*16,0],follow)
        bend('chest',[6,-s*11,4*s],follow)
        bend('kasa',[-5,0,-6*s],follow)
        bend('mantle'+side,[12,7*s,9*s],follow)
    parry=dict(role='chain',contact=0,blade=side,source='final_verdict',start=start,rejoin=start+4)
    marks=dict(contact=0,recoil=2,recovery=4)
    clips[k]=dict(ticks=4,loop=False,impact=[],keys=keys,parry=parry,markers=marks)
    score[k]=dict(duration=4,phase=[2],markers=marks,parry=parry,allowed_next=['final_verdict@'+str(start+4)])
export()
