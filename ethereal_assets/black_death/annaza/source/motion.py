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
        local=t-126 if k=='final_verdict' else t
        if k in ('twin_crimson','final_verdict') and 16<=local<=38:
            def lift(start,end):
                return math.sin(math.pi*np.clip((local-start)/(end-start),0,1))**2
            planted={1:(-v[16],0,.165*lift(16,24)+.22*lift(28,35)),
                     -1:(v[16],0,.083*lift(21,27)+.141*lift(31,38))}
        if k in ('sidestep_left','sidestep_right','backstep'):
            lead_side=-1 if k.endswith('left') else 1
            planted={s:(-v[16]*s,0,.152*math.sin(math.pi*np.clip((t-(2 if s==lead_side else 6))/8,0,1))**2) for s in (-1,1)}
        p=solve(v,t,planted,keys[-1]['pose'] if keys else None,local_twist=min(1,t/3,(times[-1]-t)/3) if k in ('parry','phase_two_parry') else 0)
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
def hit(t,blade,kind='cut',start=0,color='blue',tail=4):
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
attack('right_draw',[(0,combat),(9,loadR),(13,slashR),(17,endR),(27,combat)],[hit(13,'R')])
attack('left_return',[(0,endR),(5,pose(trail,low,-17,32,.163)),(11,pose(arm(57,6,36,-15,13),ready,-14,-5,.15)),(14,pose(arm(96,-17,32,-51,46),low,-6,-34)),(23,combat)],[hit(11,'L','rise')])
attack('overhead',[(0,combat),(12,pose(ready,arm(139,12,31,8,99),6,-11,.055)),(18,pose(guard,arm(73,1,19,-11,2),-21,-5,.214)),(22,pose(low,arm(39,4,25,-17,-31),-23,10,.181)),(34,combat)],[hit(18,'R','cleave',0,'gold')])
attack('needle',[(0,combat),(7,pose(lead,arm(-34,8,93,-12,4),-8,-38,.155)),(12,pose(trail,arm(99,-4,6,-3,2),-21,21,.24,step=.36)),(16,slashR),(25,combat)],[hit(12,'R','thrust')],[[0,0,0],[7,0,0],[12,0,-1.26],[25,0,-1.26]])
for side,s in [('left',-1),('right',1)]:
    key='flank_'+side
    sweep=arm(42,46,34,62,3,84)
    attack(key,[(0,combat),(7,pose(cross,guard,-12,s*21,.18)),(13,pose(sweep if s<0 else lead,sweep if s>0 else lead,-18,-s*33,.19,s*.105)),(17,pose(wide,wide,-9,-s*41,.12)),(27,combat)],[hit(13,'L' if s<0 else 'R','outward')],[[0,0,0],[13,s*.94,-.26],[27,s*.94,-.26]])
attack('low_reap',[(0,combat),(10,pose(ready,wide,-14,-38,.27)),(16,pose(trail,arm(34,2,36,-12,-24,76),-26,14,.315)),(20,pose(lead,follow,-22,41,.28)),(31,combat)],[hit(16,'R','low')])
attack('alternating_pair',[(0,combat),(7,loadL),(11,slashL),(15,pose(follow,high,-7,-39,.118)),(21,slashR),(25,endR),(33,combat)],[hit(11,'L'),hit(21,'R','cut',12)])
# Signature sequences. Hide ranges follow the inclusive Inverto convention.
crossed=pose(cross,arm(22,-13,62,-44,36,-21),-8,2,.151,step=.185)
retreat=pose(arm(32,-12,56,-43,39),arm(20,-11,61,-47,42),-15,5,.24,step=-.315,offset=.083)
rush=pose(arm(43,-21,38,-61,21),arm(31,-22,57,-62,28),-24,0,.204,step=.08)
xhit=pose(arm(63,8,19,-42,18,-51),arm(55,7,21,-43,24,-49),-21,0,.213,step=.31)
release=pose(arm(14,64,9,103,-19,45),arm(12,67,14,109,-21,49),-16,0,.216,step=.28)
attack('twin_crimson',[(0,combat),(11,crossed),(16,crossed),(23,retreat),(28,retreat),(32,rush),(34,xhit),(38,release),(46,release),(58,combat)],
       [hit(34,'LR','cross',0,'red',9)],[[0,0,0],[16,0,0],[24,0,.87],[28,0,.87],[34,0,-2.32],[38,0,-2.61],[58,0,-2.61]],
       markers=dict(cross=11,backward_step=16,plant=24,lunge=28,impact=34,recovery=43))
vanish=pose(trail,trail,-28,-21,.28)
behind=pose(lead,arm(94,48,29,105,17,73),-10,-43,.153)
decap=pose(trail,arm(73,17,14,-21,3,87),-12,9,.172)
def stalking(t):
    if t>=32:return {s:(-.146*s,0,0) for s in [-1,1]}
    return {s:(s*.254*math.cos(math.tau*t/32),0,.119*max(0,s*math.sin(math.tau*t/32))**2) for s in [-1,1]}
attack('execution',[(0,combat),(5,pose(low,low,0,0,.025,0,.017,nod=-4)),(14,pose(low,ready,-2,10,.059)),(24,pose(ready,low,-4,-11,.093)),(31,vanish),(37,vanish),(42,behind),(48,behind),(52,decap),(56,endR),(69,combat)],
       [hit(52,'R','execution',42,'red',6)],[[0,0,0],[31,0,-1.47],[41,0,-1.47],[42,0,0],[52,0,-.57],[69,0,-.57]],
       feet=stalking,hide_ticks=[32,41],markers=dict(wind=27,disappear=32,reappear=42,reanchor=42))
# Rejection is a held state chain. The host selects which side is struck.
seq('rejection',(0,combat),(5,pose(lead,guard,-8,-27,.122)),(11,block),allowed_next=['rejection_hold'])
seq('rejection_hold',(0,block),(14,pose(guard,cross,-10,7,.144,step=.255,nod=-4)),(28,block),loop=True,defensive_window=[0,27],allowed_next=['deflect_left','deflect_right','rejection_exit'])
counter=pose(guard,arm(57,43,48,77,32,66),-9,-26,.193)
seq('deflect_left',(0,block),(3,pose(wide,cross,-6,-25,.152,roll=-9)),(7,counter),markers=dict(clash=1),allowed_next=['rejection_counter'])
seq('deflect_right',(0,block),(3,pose(guard,wide,-13,28,.145,roll=11)),(7,counter),markers=dict(clash=1),allowed_next=['rejection_counter'])
attack('rejection_counter',[(0,counter),(4,decap),(8,endR),(18,combat)],[hit(4,'R','riposte',0,'gold')])
seq('rejection_exit',(0,block),(6,pose(low,guard,-4,11,.123)),(14,combat))
windup=pose(guard,trail,-17,-46,.194,spin=-33)
def wheel(deg):return pose(wide,arm(23,57,24,104,5,85),-4,0,.138,0,0,deg)
def revolved(a):
    b=a.copy();b[17]+=360;return b
attack('deaths_embrace',[(0,combat),(13,windup),(18,wheel(0)),(24,wheel(139)),(29,wheel(270)),(34,wheel(360)),(41,revolved(endR)),(51,revolved(combat))],
       [hit(24,'LR','rotation',0,'gold',11)],markers=dict(extension=18,sweep=[18,34]),coverage_degrees=360)
feint=pose(guard,arm(131,17,41,16,84),3,-33,.086)
switch=pose(arm(-17,51,18,91,-23),guard,-16,29,.193)
attack('false_judgement',[(0,combat),(11,feint),(14,feint),(17,switch),(21,switch),(27,slashL),(31,endL),(43,combat)],
       [hit(27,'L','reversal',17)],markers=dict(false_anticipation=0,cancel=14,real_transition=17))
chase=pose(trail,arm(-31,16,28,149,-13),-28,-16,.18,step=.34)
attack('crimson_pursuit',[(0,combat),(5,pred),(9,chase),(14,pose(trail,trail,-24,16,.169,step=-.333)),(19,chase),(23,behind),(28,slashR),(32,endR),(41,combat)],
       [hit(28,'R','closing',19)],[[0,0,0],[5,0,-.25],[12,0,-2.37],[23,0,-6.41],[28,0,-7.13],[41,0,-7.13]],markers=dict(accelerate=1,close=23))
score['crimson_pursuit']['allowed_next']+=['left_return','deaths_embrace']
# One curve across every cut. Section boundaries are shared poses, not idle resets.
fv=[(0,pred),(6,chase),(11,pose(trail,trail,-23,16,.17,step=-.33)),(16,chase),(19,behind),(24,slashR),
    (28,pose(high,follow,-12,27,.179)),(31,loadL),(35,slashL),(39,pose(follow,high,-9,-31,.196)),(42,loadR),(46,slashR),
    (50,pose(trail,follow,-22,38,.203)),(53,switch),(57,slashL),(61,pose(follow,wide,-12,-31,.17)),(64,behind),(68,decap),
    (72,endR),(78,windup),(83,wheel(0)),(90,wheel(164)),(98,wheel(360)),(103,revolved(vanish)),
    (109,revolved(vanish)),(114,revolved(behind)),(120,revolved(behind)),(125,revolved(decap)),(129,revolved(endR)),
    (137,revolved(crossed)),(142,revolved(crossed)),(149,revolved(retreat)),(153,revolved(retreat)),
    (157,revolved(rush)),(159,revolved(xhit)),(163,revolved(release)),(170,revolved(release)),(179,revolved(pred))]
beats=[hit(24,'R','closing',14)]+[hit(t,side,'chain',t-8,'blue',3) for t,side in zip([35,46,57,68],'LRLR')]
beats.extend([hit(90,'LR','rotation',73,'gold',8),hit(125,'R','execution',114,'red',4),hit(159,'LR','cross',130,'red',7)])
attack('final_verdict',fv,beats,[[0,0,0],[5,0,-.47],[19,0,-5.93],[24,0,-6.36],[68,0,-7.68],[103,0,-7.68],[113,0,-7.68],[114,0,0],[125,0,-.53],[142,0,-.53],[149,0,.37],[153,0,.37],[159,0,-2.77],[179,0,-2.77]],
       phase=[2],hide_ticks=[104,113],markers=dict(sweep=[83,98],wind=99,disappear=104,reappear=114,reanchor=114,cross=137,backward_step=142,lunge=153),
       sections={key:[a,b] for key,a,b in zip(['pursuit','left_high','right_high','left_low','right_level','rotation','execution','twin_crimson','recover'],[0,27,38,49,60,72,98,129,166],[27,38,49,60,72,98,129,166,179])})
score['final_verdict']['allowed_next']=['phase_two_idle','phase_two_advance']
def shiver(p,t):
    amp=math.sin(math.pi*max(0,min(1,(t-15)/31)))**2
    p['chest'][2]+=round(3.2*amp*math.sin(t*2.1),4)
    p['head'][0]+=round(4.1*amp*math.cos(t*1.74),4)
    for s,L in [(-1,'L'),(1,'R')]:
        p['shoulder'+L][2]+=round(s*5*amp*math.sin(t*1.66),4)
seq('judgement_of_the_death_judge',(0,combat),(13,still),(21,pose(low,low,-4,0,.116,nod=-18)),(34,pose(low,low,-13,0,.22,nod=-21)),(42,pose(wide,wide,11,0,.124,nod=18)),(49,pred),(55,pred),
    edit=shiver,phase=[1],markers=dict(lower=13,tremble=16,flare=34,permanent_glow=42,resume=55),allowed_next=['phase_two_idle','phase_two_advance','final_verdict'])
seq('phase_two_idle',(0,pred),(13,pose(trail,lead,-21,-28,.207,.07,.314,nod=9)),(31,pred),loop=True,phase=[2])
gait('phase_two_advance',16,5.85,-23,.43,.216,phase=2)
gait('phase_two_sprint',12,9.9,-32,.513,.304,phase=2)
seq('phase_two_entry',(0,pred),(4,pose(trail,high,-16,-32,.184)),(9,loadR),phase=[2],allowed_next=['right_draw@9','alternating_pair@15'])
seq('phase_two_reset',(0,endL),(5,pose(guard,trail,-19,19,.219)),(12,pred),phase=[2])
attack('phase_two_rend',[(0,pred),(5,behind),(9,decap),(12,pose(high,follow,-12,29,.175)),(17,slashL),(20,endL),(26,pred)],
       [hit(9,'R','cut',0),hit(17,'L','cut',10)],phase=[2])
# Each phase has a successful blade catch and a different answer to losing a bind.
# The defender has no hit frames here. Any counter is a separate warned strike.
def defend(k,phase,frames,side,t,turn):
    clip(k,frames,phase=[phase],markers=dict(contact=t,redirect=turn,recovery=turn+2),
         parry=dict(role='defender',blade=side,contact=t),allowed_next=['combat_idle' if phase==1 else 'phase_two_idle','rejection_counter'])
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
rebound('parried',1,'R',[(0,slashR),(2,pose(ready,arm(97,39,49,86,64,49),5,-31,.185,-.089,.24,nod=9)),
    (4,pose(guard,arm(43,43,55,112,31),-9,12,.191)),(6,combat)])
rebound('parried_left',1,'L',[(0,slashL),(2,pose(arm(81,46,25,97,48,-45),lead,1,34,.193,.091,-.137,roll=11)),
    (4,pose(arm(16,33,44,71,-7),cross,-13,13,.159)),(6,combat)])
rebound('phase_two_parried',2,'R',[(0,decap),(2,pose(guard,arm(31,53,33,101,-24,54),-29,-26,.274,.12,.2,roll=14)),
    (4,pose(lead,trail,-21,-29,.234,.096,.27)),(6,pred)])
rebound('phase_two_parried_left',2,'L',[(0,slashL),(2,pose(arm(112,18,21,59,73,-49),ready,-18,32,.221,-.121,-.139,roll=-14)),
    (4,pose(arm(32,39,61,88,19),lead,-24,9,.214,.01,.164)),(6,pred)])

# Final Verdict keeps its original age. Replace just the visual poses of a
# successfully parried beat, with exactly matching entry and exit frames.
for j,(start,side,dx,dy,twist) in enumerate([(35,'L',27,-36,42),(46,'R',-22,43,-38),
                                             (57,'L',-31,-18,51),(68,'R',33,31,-47)],1):
    k='verdict_bind_'+str(j)
    keys=copy.deepcopy(clips['final_verdict']['keys'][start:start+7])
    s=-1 if side=='L' else 1
    other='R' if side=='L' else 'L'
    for tick,key in enumerate(keys):
        key['time']=tick
        if tick in (0,6):continue
        p=key['pose']
        impulse=[0,.74,1,.66,.32,.09,0][tick]
        follow=[0,.08,.44,1,.72,.31,0][tick]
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
    parry=dict(role='chain',contact=0,blade=side,source='final_verdict',start=start,rejoin=start+6)
    marks=dict(contact=0,recoil=2,recovery=4)
    clips[k]=dict(ticks=6,loop=False,impact=[],keys=keys,parry=parry,markers=marks)
    score[k]=dict(duration=6,phase=[2],markers=marks,parry=parry,allowed_next=['final_verdict@'+str(start+6)])
export()
