"""Choreography in server ticks. Skeleton rotations in degrees, positions in pixels."""
import json,math,numpy as np
from pathlib import Path
from scipy.spatial.transform import Rotation
from math import sin,cos,pi
base=Path('build/vesper')
rig=json.load(open(base/'geo/vesper.geo.json'))['minecraft:geometry'][0]['bones']
piv={b['name']:np.array(b['pivot'],float) for b in rig}
parents={b['name']:b.get('parent') for b in rig}
def mat(v):return Rotation.from_euler('xyz',v,degrees=True).as_matrix()
def frame(r,p):
 out={}
 for n,o in piv.items():
  M=np.eye(4);M[:3,:3]=mat(r.get(n,[0,0,0]));M[:3,3]=o-M[:3,:3]@o+p.get(n,0)
  out[n]=out[parents[n]]@M if parents[n] else M
 return out
# drop, forward, torso pitch/yaw/bank, axe arm lift/splay, elbow, global blade elevation/azimuth/roll, free arm lift/splay
rest=[2,0,-6,7,-3,6,12,28,83,-32,14,0,15]
low=[6,2,-18,19,-8,3,26,50,67,-58,24,51,18]
wind=[8,-3,-5,-54,-14,35,54,31,94,-107,0,70,10]
cut=[6,5,-21,23,10,72,19,24,92,23,0,-25,42]
end=[8,6,-25,62,17,64,13,21,78,85,-12,-41,58]
back=[6,4,-15,-64,-7,33,51,28,93,-94,-20,47,29]
raiseA=[3,-2,12,-17,-9,128,18,34,164,-29,16,98,27]
smash=[10,5,-33,18,11,70,8,20,61,4,6,-21,39]
rebound=[8,4,-22,22,8,79,8,14,74,6,2,-19,32]
ritual=[2,0,9,0,0,40,76,30,146,-78,12,36,76]
clips={
'idle':[(0,rest),(28,[1,0,-3,12,-2,8,14,31,86,-28,17,3,16]),(60,rest)],
'stride':[(0,rest),(10,rest),(20,rest)],
'hunt':[(0,low),(12,low)],
'wake':[(0,[11,4,-34,0,0,43,16,33,62,-18,0,11,28]),(14,[10,3,-29,0,0,45,14,29,62,-18,0,22,18]),(30,ritual),(40,[2,0,12,0,0,42,82,34,155,-88,19,55,80]),(52,low),(64,rest)],
'cleave':[(0,rest),(9,low),(18,wind),(21,[8,-3,-5,-59,-16,33,57,31,101,-113,0,70,10]),(26,cut),(30,end),(36,[7,4,-19,51,9,69,16,25,83,69,-8,-32,50]),(49,rest)],
'knell':[(0,rest),(9,low),(24,raiseA),(30,[4,-3,16,-21,-12,140,18,28,177,-25,8,100,30]),(36,smash),(39,rebound),(45,smash),(54,[7,4,-20,25,9,56,13,34,70,3,15,8,21]),(68,rest)],
'vespers':[(0,rest),(11,wind),(16,cut),(19,end),(22,[7,4,-17,59,18,75,13,19,88,92,6,-13,50]),(28,back),(32,wind),(41,raiseA),(45,[1,-1,16,-18,-13,144,17,30,182,-16,10,87,33]),(51,smash),(54,rebound),(58,smash),(74,rest)],
'eclipse':[(0,rest),(13,low),(26,ritual),(32,[1,0,15,0,0,37,85,29,168,-89,13,62,82]),(40,[9,3,-26,0,0,43,39,15,75,-40,15,43,39]),(50,low),(64,rest)],
'stagger':[(0,rest),(4,[4,-3,18,-22,-13,-31,32,23,94,-50,33,22,53]),(13,low),(23,rest)],
'midnight':[(0,rest),(12,[10,-2,-35,-42,-18,24,46,20,88,-85,12,32,25]),(17,[9,-4,-41,-62,-16,36,55,23,87,-102,8,64,17]),(26,[3,0,-1,18,6,44,60,22,114,-53,6,-20,76]),(32,[4,0,11,28,11,106,29,29,161,-12,4,43,58]),(39,raiseA),(45,smash),(49,rebound),(55,smash),(68,low),(81,rest)],
'fall':[(0,rest),(12,[7,-1,9,12,-13,16,31,22,77,-55,8,1,40]),(19,low),(35,[12,5,-34,18,-22,34,32,12,83,-43,0,45,28]),(54,[15,8,-62,6,-12,43,55,20,90,-62,0,30,31]),(76,[16,8,-71,5,-9,45,54,21,90,-66,0,36,30])]}
def sample(keys,t):
 a=np.array([q[0] for q in keys]);v=np.array([q[1] for q in keys],float)
 i=max(0,min(len(a)-2,np.searchsorted(a,t)-1))
 s=np.clip((t-a[i])/(a[i+1]-a[i]),0,1)
 return v[i]+(v[i+1]-v[i])*s*s*(3-2*s)
def pose(name,t):
 keys=clips[name];u=t/keys[-1][0];phase=2*pi*u
 drop,forward,pitch,yaw,bank,arm,spread,el,hx,hy,hz,off,wide=sample(keys,t)
 walk=name in ('stride','hunt');fast=name=='hunt'
 if walk:
  amp=1.55 if fast else 1
  drop=3+fast*3+amp*cos(2*phase);bank+=4*sin(phase);yaw+=13*cos(phase)
  arm+=15*cos(phase);off-=28*amp*cos(phase);hx+=8*sin(phase);hy+=10*cos(phase)
 follow=sample(keys,t-3)
 lag=follow[1]-forward;twist=follow[3]-yaw
 r={};p={'hips':np.array([0,-drop,-forward])}
 jump=0;spin=0
 if name=='midnight':
  jump=max(0,1-((t-30)/14)**2)*28
  spin=360*(1-cos(pi*np.clip((t-16)/23,0,1)))/2
  p['root']=np.array([0,jump,0]);r['root']=[0,spin,0]
  p['hips'][1]-=min(6,jump*.25)
 r['spine']=[pitch*.54,yaw*.42,bank*.55];r['chest']=[pitch*.46,yaw*.58,bank*.45]
 r['helm']=[-pitch*.65+3*sin(phase),-yaw*.72+twist*.12,-bank*.5]
 turns=2 if name=='eclipse' else 1
 r['halo']=[0,0,360*turns*u if name not in ('stride','hunt') else 9*sin(phase)]
 r['dial']=[0,0,-360*turns*u if not walk else -10*sin(phase)]
 if name in ('eclipse','wake','fall'):
  b=sin(pi*u)**2 if name!='fall' else u*u
  r['halo'][0]=26*b;r['dial'][1]=31*b
  p['halo']=np.array([0,6*b,4*b]);p['dial']=p['halo']
 for a,s in [(1,'r'),(-1,'l')]:
  # planted ankle targets in root space, alternating toe clearance on the return stroke
  stride=(10 if fast else 7)*a*cos(phase) if walk else -2*a
  lift=max(0,-a*sin(phase))*(7 if fast else 4) if walk else 0
  if jump>0:stride+=a*min(9,jump*.6);lift+=min(7,jump*.4)*(1 if a==1 else .6)
  if not walk and name not in ('idle','midnight'):
   step=min(1,abs(yaw)/40)
   stride-=a*step*4
   lift+=max(0,1-abs(step-.5)*2)*2 if a==1 else 0
  dy=max(4,20.6-drop-lift);dz=forward+stride
  knee=np.arccos(np.clip((dy**2+dz**2-10.5**2-10.1**2)/(2*10.5*10.1),-1,1))
  angle=np.arctan2(-dz,dy)+np.arctan2(10.1*sin(knee),10.5+10.1*cos(knee))
  hip=math.degrees(angle);knee=math.degrees(knee)
  r['thigh'+s]=[hip,0,0];r['shin'+s]=[-knee,0,0];r['foot'+s]=[knee-hip-lift*2,0,0]
  r['skirt'+s]=[hip*.25,0,a*(6+drop)]
  r['sash'+s]=[max(0,hip)*.79+6+lag,0,a*7+twist*.1]
  r['hem'+s]=[6*sin(phase+a)-lag,0,a*4]
  r['arm'+s]=[arm if a==1 else off,0,spread if a==1 else -wide]
  r['mantle'+s]=[-r['arm'+s][0]*.62,0,0]
  r['elbow'+s]=[el if a==1 else 24+8*sin(phase),0,0]
  for j in range(4):
   r['cape'+s+str(j)]=[(-pitch-16-fast*29-lag*1.8 if j==0 else -4)+5*sin(phase*2-.62*j+a),twist*.075,a*4+3*cos(phase-j)]
   r['chain'+str(j)]=[(-pitch-off-24 if j==0 else 0)+6*sin(phase*2-.6*j)+lag*2,0,(wide-bank if j==0 else 0)+twist*.1]
  for j in range(3):r['claw'+s+str(j)]=[0,0,0 if a==1 else 14+9*sin(phase+j*.3)]
 M=frame(r,p)['gripr']
 # Tilt the cutting edge upright during rests and drive it flat across the target.
 roll=61
 if name in ('cleave','vespers'):
  roll*=1-min(1,abs(yaw)/24+max(0,arm-10)/24)
 if name in ('knell','vespers','midnight'):roll+=23*min(1,arm/85)
 if name=='wake':roll*=min(1,t/18)
 if name=='fall':roll*=1-u
 R=mat([0,spin,0])@mat([hx,hy,hz])@mat([0,roll,0])
 # Keep blade points above the planted floor; pole length does not change.
 hand=(M@np.array([12,17,0,1]))[:3]
 for _ in range(4):
  bottom=min(hand[1]+R[1]@q for q in [(8,-40,0),(-8,-40,0),(-14,-23,0),(16,-23,0),(0,17,0)])
  if bottom>=.1:break
  hx+=min(22,(.1-bottom)*1.7)
  R=mat([0,spin,0])@mat([hx,hy,hz])@mat([0,roll,0])
 r['haft']=Rotation.from_matrix(M[:3,:3].T@R).as_euler('xyz',degrees=True)
 return r,p
if __name__=='__main__':
 anims={};points={}
 for name,keys in clips.items():
  n=keys[-1][0];loop=name in ('idle','stride','hunt');data={}
  poses=[pose(name,i/2) for i in range(n*2+1)]
  for b in piv:
   for j,k in enumerate(['rotation','position']):
    values=np.array([q[j].get(b,[0.,0.,0.]) for q in poses])
    if not values.any():continue
    if not j:values=np.unwrap(values,period=360,axis=0)*[-1,1,-1]
    data.setdefault(b,{})[k]={str(i/40):list(v.round(3)) for i,v in enumerate(values)}
  anims[name]=dict(loop=loop,animation_length=n/20,bones=data)
  points[name]=[((frame(*q)['haft']@np.array([[12,1,0,1],[12,-20,0,1]]).T)[:3].T/16).round(4).tolist() for q in poses]
 (base/'animations/vesper.animation.json').write_text(json.dumps(dict(format_version='1.8.0',animations=anims),separators=(',',':')))
 (base/'path.json').write_text(json.dumps(points,separators=(',',':')))
