import json,sys
from pathlib import Path
n=sys.argv[1]
q,a,h,r=[n==s for s in ('quadruped','avian','heavy','hunter')]
clips={}
def clip(key,t,poses,hits=[],loop=False):
    clips[key]=dict(ticks=t,loop=loop,impact=hits,keys=[dict(time=round(t*f,3),pose=p) for f,p in poses])
def cycle(key,t,poses):
    clip(key,t,[(i/len(poses),p) for i,p in enumerate(poses+[poses[0]])],loop=True)
def wings(u):
    return {'wingL':[0,0,-u],'wingR':[0,0,u],'wingLJoint':[0,0,-u*.55],'wingRJoint':[0,0,u*.55]} if a else {}
def stance(u):
    p=wings(u)
    if q:p.update(head=[-u*.45],tail0=[u*.35])
    elif not a:
        for l in 'LR':p['arm'+l]=[u];p['arm'+l+'Joint']=[u*.23]
    return p
cycle('idle',66 if h else 44,[dict(stance(i*4),torso=[i*2,0,0,0,i*.022],head=[-i*3,i*4]) for i in (1,-1)])
for run in (0,1):
    frames=[]
    for i in range(4):
        v=[1,0,-1,0][i];u=v*(36 if run else 19)*(0.72 if h else 1)
        p=dict(wings(12*v),torso=[-8*run,u*.23],pelvis=[0,0,0,0,.045*(i%2)-.04*abs(v)])
        for l,s in zip('LR',[1,-1]):
            for prefix,k in [('leg',s)]+([('front',-s)] if q else []):
                b=prefix+l;lift=(i==(3 if k==1 else 1))
                p[b]=[k*u+12*lift];p[b+'Knee']=[-(35+12*run)*lift];p[b+'Foot']=[18*lift-k*u*.5]
            if not q and not a:p['arm'+l]=[-s*u*.78];p['arm'+l+'Joint']=[12+8*s*v]
        if q:p['tail0']=[5,u*.55]
        frames.append(p)
    cycle(['walk','run'][run],([32,20] if h else [16,10] if r or a else [22,14])[run],frames)
for key,t,hit in [('attack',26 if h else 14,14 if h else 7),('heavy_attack',40 if h else 26,24 if h else 16)]+([('slam',50,30)] if h else [('lunge',18,10),('rapid',16,5)] if r else [('charge',24,14)] if q else []):
    big=key in ['slam','heavy_attack']
    wind=dict(stance(132 if big else -29),torso=[16,23],head=[12])
    strike=dict(stance(55 if big else 83),torso=[-46 if key=='slam' else -26,-18],head=[-24 if q else 13],pelvis=[0,0,0,0,-.16 if big else -.06,-.49 if key in ['charge','lunge'] else -.1])
    if q:
        strike.update(torso=[-9 if key=='charge' else -13,-6],head=[-8])
        strike.update(frontL=[47],frontR=[47],tail0=[-25])
        if key=='charge':wind.update(legL=[38],legR=[38],torso=[-13])
    if key=='slam': strike.update(torso=[-40],armL=[47],armR=[47],pelvis=[0,0,0,0,-.25,-.14])
    if a: strike.update(wingL=[0,46,-22],wingR=[0,-46,22])
    if not (q or a or big or key=='lunge'):strike['armL']=[-22]
    hits=[hit];poses=[(0,{}),((hit-4)/t,wind),(hit/t,strike)]
    if key=='rapid':
        poses.extend([(8/t,wind),(11/t,dict(strike,armL=[87],armR=[-20],torso=[-20,22]))]);hits.append(11)
    clip(key,t,poses+[(1,{})],hits)
clip('hurt',12,[(0,{}),(.25,dict(stance(-20),torso=[19,0,9],head=[22])),(1,{})])
fallen=dict(stance(-23),root=[0,0,83,0,.48 if h else .29],head=[-32])
clip('death',38 if h else 24,[(0,{}),(.32,dict(torso=[-27],head=[-23])),(.86,fallen),(1,fallen)])
clip('spawn',34,[(0,dict(root=[0,0,0,0,-4.4],torso=[-36])),(.72,dict(stance(42),torso=[12],head=[15])),(1,{})])
if a:
    air=dict(wings(40),legL=[-58],legR=[-58],root=[0,0,0,0,.42])
    cycle('flight',14,[air,dict(air,**wings(-36),torso=[-7],root=[0,0,0,0,.55])])
    steps=[(0,{}),(.32,dict(wings(55),torso=[-18])),(.65,dict(air,**wings(-30))),(1,air)]
    clip('takeoff',18,steps);clip('landing',22,[(1-f,p) for f,p in reversed(steps)])
if h:
    from heavy import add_heavy
    add_heavy(clips)
Path('petra',n,'animations','motion.json').write_text(json.dumps(clips,indent=1))
