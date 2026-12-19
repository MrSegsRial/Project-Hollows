"""Bake local offsets from desired fragment centers and adapt the foundation clips."""
import json,sys
import numpy as np
from pathlib import Path
from math import sin,cos,pi
name=sys.argv[1]
folder=Path('inverto',name)
bones=json.loads((folder/'models/rig.json').read_text())
clips=json.loads(Path('petra',name,'animations/motion.json').read_text())
idx='humanoid quadruped hunter heavy avian'.split().index(name)
size=[1,.89,.95,1.57,.74][idx]
tempo=[1,.92,.72,1.4,.81][idx]
center=np.array(next(b['pivot'] for b in bones if b['name']=='core'))
def break_pose(amount):
    # Convert global displacement to parent-relative offsets to avoid compounded travel.
    shifts={'':np.zeros(3)}
    pose={}
    for j,b in enumerate(bones):
        k=b['name']
        if k in ('nucleus','orbit','core') or not b['parts']:delta=np.zeros(3)
        else:
            v=np.vstack([part['vertices'] for part in b['parts']])
            radial=(v.min(0)+v.max(0))/2-center
            angle=j*2.4+idx
            scatter=size*np.array([.34*cos(angle),.21*sin(angle),.38*sin(angle)])
            delta=radial*amount+scatter*max(0,amount)
        shifts[k]=delta
        pose[k]=[0,0,0,*(delta-shifts[b['parent']]).round(6).tolist()]
    return pose
def timed(key,poses,impact=(),loop=False):
    frames=[dict(time=t,pose=p) for t,p in poses]
    clips[key]=dict(ticks=frames[-1]['time'],loop=loop,impact=list(impact),keys=frames)
idle=[]
for j in range(9):
    p=j*pi/4
    pose=dict(root=[0,0,0,0,size*(.1-.087*cos(p))],torso=[-4*sin(p),6*sin(p),3*sin(2*p)],
              head=[-7*cos(p),7*sin(p)])
    for s,l in [(-1,'L'),(1,'R')]:
        key=['arm','front','arm','arm','wing'][idx]+l
        pose[key]=[s*10*sin(p),4*cos(p),s*(19 if idx==4 else 6)*cos(p),s*.05*sin(p),s*.08*cos(p),0]
        if idx!=1:pose[key+'Joint']=[11*sin(p+s),0,5*s*cos(p)]
        else:pose['tail0']=[9*sin(p),14*cos(p)]
    idle.append((j*[6,5,4,8,4][idx],pose))
idle[-1]=(idle[-1][0],idle[0][1].copy())
timed('idle',idle,loop=True)
span=round(16*tempo)
spread=break_pose(.64)
fold=break_pose(-1)
timed('fragment',[(0,{}),(span//3,break_pose(-.15)),(span,spread)])
timed('reassemble',[(0,spread),(span-4,break_pose(-.13)),(span,{})])
timed('disappear',[(0,{}),(span//3,break_pose(.22)),(span-2,fold),(span,fold)])
timed('reappear',[(0,fold),(2,fold),(span-4,break_pose(.18)),(span,{})])
death=round(32*tempo)
timed('death',[(0,{}),(death//3,spread),(death-8,break_pose(-.48)),(death-3,fold),(death,fold)])
pre=dict(torso=[13,[-26,9,38,-14,15][idx]],head=[-16],root=[0,0,0,0,.14*size,.21*size])
for s,l in [(-1,'L'),(1,'R')]:
    key=['arm','front','arm','arm','wing'][idx]+l
    pre[key]=[s*32,0,s*21,s*size*.29,.09,0]
timed('distortion_windup',[(0,{}),(span//2,break_pose(.17)),(span,pre)])
attack=clips[['attack','charge','lunge','slam','attack'][idx]]
hit=next(f['pose'] for f in attack['keys'] if abs(f['time']-attack['impact'][0])<.01)
impact=span+6
timed('teleport_attack',[(0,{}),(span//2,pre),(span-2,fold),(span+1,fold),(impact,hit),(impact+span,{})],[impact])
# Counter-rotate the orbit and lag the armor. All loop endpoints are identical.
for key,clip in clips.items():
    for frame in clip['keys']:
        phase=2*pi*frame['time']/clip['ticks']
        pose=frame['pose']
        pose['orbit']=[0,0,round(122*(1-cos(phase)),5)]
        if key not in ('fragment','reassemble','death','teleport_attack','disappear','reappear'):
            if idx==4:
                for side in "LR":
                    for j in range(7):
                        wave=sin(phase+j*.84)
                        pose["quill"+side+str(j)]=[round(wave*12,4),0,0,0,round(.063*wave,4),0]
            if idx==1:
                for segment in range(5):
                    wave=sin(phase+segment*1.31)
                    pose["vertebra"+str(segment)]=[0,0,round(7*wave,5),0,round(.066*wave,5),0]
            for j in range(3):
                wave=sin(phase+j*2.1)
                pose['rift'+str(j)]=[0,round(12*wave,5),round(15*wave,5),0,round(.119*size*wave,5),0]
    if clip['loop']:clip['keys'][-1]['pose']=clip['keys'][0]['pose']
    clip['keys'][0]['pose']['orbit']=[0,0,0]
windows={'disappear':[span-2,span],'reappear':[0,2],'teleport_attack':[span-2,span+1],'death':[death-3,death]}
for key,interval in windows.items():clips[key]['hide_ticks']=interval
(folder/'animations/motion.json').write_text(json.dumps(clips,indent=1)+'\n')
