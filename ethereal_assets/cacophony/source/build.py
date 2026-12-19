"""Cacophony. Only the joint pivots are inherited."""
import json,sys,uuid,base64
import numpy as np
from pathlib import Path
from PIL import Image,ImageDraw
V=np.array
name=sys.argv[1]
src=Path('petra',name)
out=Path('cacophony',name)
for folder in ['textures','models','animations','previews']:(out/folder).mkdir(parents=True,exist_ok=True)
bones=json.loads((src/'models/rig.json').read_text())
rig={b['name']:b for b in bones}
for b in bones:b['parts']=[]
H,Q,R,B,A=[name==n for n in 'humanoid quadruped hunter heavy avian'.split()]
def use(n):
    global cur
    cur=rig[n]
    return V(cur['pivot'])
def bone(n,p,o):
    global cur
    cur=rig[n]=dict(name=n,parent=p,pivot=list(o),parts=[])
    bones.append(cur)
def gem(a,b,w,t=0,end=.52,depth=1,k=6):
    a,b=V(a),V(b); d=b-a; z=d/np.linalg.norm(d)
    u=np.cross(z,[0,0,1] if abs(z[2])<.9 else [0,1,0]);u/=np.linalg.norm(u)
    v=np.cross(z,u)
    pts=[a]
    for h,r in [(.24,1),(.76,end)]:
        for i in range(k):
            f=(2*i+.5*h)*np.pi/k
            pts.append(a+h*d+w*r*(u*np.cos(f)+depth*v*np.sin(f)))
    pts.append(b)
    faces=[]
    for i in range(k):
        j=(i+1)%k+1;i+=1
        faces.extend([[0,j,i],[i,j,j+k],[i,j+k,i+k],[i+k,j+k,2*k+1]])
    cur['parts'].append(dict(tile=t,vertices=pts,faces=faces))
def spike(a,b,w,t=3):gem(a,b,w,t,.24,1,4)
from score import names
u=[.073,.078,.069,.114,.066][names.index(name)]
def at(n):return V(rig[n]['pivot'])
def flute(a,b,w,aspect=.76):
    """Organic trumpet with turned lip, hollow bore and recessed fluted membrane."""
    a,b=V(a),V(b)
    axis=b-a; n=axis/np.linalg.norm(axis)
    x=np.cross(n,[0,1,0] if abs(n[1])<.96 else [1,0,0])
    x/=np.linalg.norm(x);y=np.cross(n,x)
    rings=[]
    for h,r in [(0,.32),(.54,.61),(.93,1),(1,.95),(.99,.78),(.68,.51),(.51,.27),(.48,.02)]:
        ring=[]
        for j in range(10):
            f=j*np.pi/5
            ring.append(a+axis*(h+.074*h*np.sin(2*f))+w*r*(np.cos(f)*x+aspect*np.sin(f)*y)*(1+.1*np.sin(f*3)))
        rings.append(ring)
    for j,tile in enumerate([0,1,2,1,0,3,0]):
        faces=[]
        for i in range(10):
            k=(i+1)%10
            faces.extend([[i,k,k+10],[i,k+10,i+10]])
        cur['parts'].append(dict(tile=tile,vertices=rings[j]+rings[j+1],faces=faces))
    for j in [1,4,7]:gem(rings[1][j],rings[2][j],w*.062,3,.54)
def tendon(a,b,w):
    gem(a,b,w,0,.79,.85)
    for j in [-1,1]:
        d=V([j*w*.48,0,-w*.49])
        gem(a+d,b+.65*d,w*.51,1,.58,.69,5)
def arch(a,mid,b,w):
    points=[(1-t)**2*a+2*t*(1-t)*mid+t*t*b for t in np.linspace(0,1,5)]
    for j,(start,end) in enumerate(zip(points,points[1:])):
        d=end-start
        gem(start-.22*d,end+.22*d,w*(1-j*.135),1 if j<3 else 2,.87,.94,5)
        gem(start-[0,w*.58,0],end-[0,w*.52,0],w*.159,3,.76,1,4)
pel=use('pelvis')
gem(pel+[0,2*u,0],pel-[0,2.5*u,0],(5 if B else 3)*u,0,.71)
core=at('core');head=at('head')
c=V([0,core[1],core[2]*.34])
w=u*[4.9,4.3,3.2,9,3.4][names.index(name)]
use('torso')
gem(c+[0,3*u,0],pel-[0,1.5*u,0],w*.81,0,.53,.89,8)
gem(c,head+[0,u,u],w*.5,0,.71)
if Q or A:
    gem(c,at('tail0'),w,0,.82,1)
    for j in range(3):
        a=use('tail'+str(j))
        b=at('tail'+str(j+1)) if j<2 else a+[0,-u,8*u]
        tendon(a,b,(2.26-.46*j)*u)
        spike(a,b+[0,3*u,u],u,2)
# Larynx and translucent-looking pleats nested behind the opening ribs.
throat=head+[0,-1.8*u,-2*u]
bone('throat','torso',throat)
gem(throat+[0,2*u,0],core+[0,1.2*u,1.6*u],1.76*u,3,.77,.66)
for j in range(4):
    a=throat+(core-throat)*j*.18
    gem(a+[-1.48*u,0,0],a+[1.48*u,0,0],.41*u,1,.96)
bone('membrane','torso',c)
for s in [-1,1]:
    gem(c+[s*w*.64,2*u,0],core+[s*u,-3*u,1.7*u],w*.33,3,.84,.46)
for s,L in [(-1,'L'),(1,'R')]:
    a=c+[s*w*.85,1.7*u,u]
    bone('ribs'+L,'torso',a)
    for j in range(4):
        start=a+[0,-j*1.41*u,0]
        end=core+[s*(1.75-j*.27)*u,(2.64-j*2.15)*u,.24*u]
        mid=start+[s*w*.6,-.6*u,-w*1.53]
        arch(start,mid,end,u*(1.33 if B else .78))
    if not Q and not A:flute(a,a+[s*w*.43,3*u,-w*.82],w*.35)
# Bifurcated jaw and blind crest
use('head')
gem(head+[0,3*u,u],head-[0,.61*u,4*u],2.36*u,0,.76)
for s in [-1,1]:
    spike(head+[s*1.24*u,.57*u,0],head+[s*2.91*u,(5+s)*u,3*u],1.21*u,1)
    gem(head+[s*2*u,1.45*u,-u],head+[s*.28*u,-.56*u,-4*u],u,1,.53)
    gem(head+[s*2*u,.85*u,-2*u],head+[0,0,-4.23*u],.32*u,5,.73)
bone('jaw','head',head+[0,-u,0])
for s in [-1,1]:
    spike(head+[s*1.51*u,0,0],head+[s*1.16*u,-2.12*u,-(7 if Q else 4)*u],.9*u,2)
# A resonant double membrane encircled by six hooked vanes.
o=use('core');r=u*(3 if B else 1.43 if A else 1.85)
gem(o+[0,0,r],o-[0,0,r*.37],1.3*r,0,.9,1,9)
def polar(j,radius,z):
    return o+r*V([radius*np.cos(j*np.pi/3),radius*np.sin(j*np.pi/3),z])
for j in range(6):
    spike(polar(j,1.22,0),polar(j+.81,.79,-.67),.32*r,2)
use('nucleus')
gem(o+[0,r,-.31*r],o-[0,r,.31*r],.82*r,4,.8,.63,8)
gem(o+[0,.63*r,-.68*r],o-[0,.63*r,.68*r],.33*r,5,.7,.81)
for s,L in [(-1,'L'),(1,'R')]:
    for prefix in (['leg','front'] if Q else ['leg']):
        k=prefix+L
        a=use(k);b=at(k+'Knee');d=at(k+'Foot')
        radius=(4.1 if B else 1.19 if A else 2.12)*u
        tendon(a,b,radius)
        use(k+'Knee')
        tendon(b,d,radius*.78)
        spike(b+[s*radius*.37,-u,0],b+[s*radius*1.32,2*u,3*u],radius*.53,2)
        for j in range(3):
            pos=b+(d-b)*(.2+j*.18)
            gem(pos+[s*radius*.63,0,0],pos+[s*radius*.32,-u,-radius*.64],.38*u,3,.64)
        use(k+'Foot')
        for j in [-1,0,1]:spike(d+[j*radius*.34,0,0],[d[0]+j*radius*.8,0,d[2]-radius*(1.9-.5*abs(j))],radius*.42,1)
    if Q:continue
    k=('wing' if A else 'arm')+L
    a=use(k);b=at(k+'Joint')
    radius=(4.22 if B else 1.34 if A or R else 2.1)*u
    tendon(a,b,radius)
    if H:
        for j in range(3):
            flute(a+[0,0,j*u],a+[s*(4+j)*u,(7-j*1.7+s)*u,(j*2-2)*u],(2.18-j*.27)*u)
    use(k+'Joint')
    if A:continue
    d=at('hand'+L)
    tendon(b,d,radius*.86)
    for j in range(3):
        loc=b+(d-b)*(.14+j*.22)
        spike(loc,loc+[s*radius*1.43,2*u,3*u],radius*.55,2)
    use('hand'+L)
    if H:
        tendon(d,d-[0,4*u,u],1.82*u)
        for j in [-1,0,1]:
            arch(d+[j*u,-3*u,-u],d+[j*2*u,-8*u,-u],d+[j*1.6*u,-9*u,-5*u],.64*u)
# Special anatomy
if A:
    use('head')
    spike(head+[0,0,-2*u],head-[0,2*u,8*u],1.49*u,2)
    for s,L in [(-1,'L'),(1,'R')]:
        use('throat')
        arch(head+[s*u,0,0],head+[s*3*u,-3*u,-5*u],core+[s*u,0,0],.59*u)
        a=use('wing'+L+'Joint')
        tip=a+[s*14*u,3*u,0]
        tendon(a,tip,1.49*u)
        for j in range(4):
            v=a+(tip-a)*j/4
            bone('reed'+L+str(j),'wing'+L+'Joint',v)
            flute(v,v+[s*(4+j)*u,(4+j)*u,2*u],1.41*u)
            for l in range(2):
                start=v+[s*l*1.54*u,0,0]
                end=start+[s*(6+j*2)*u,(-13+3*j+l)*u,(6-j)*u]
                spike(start,end,1.64*u,1 if l else 2)
                arch(start,start+[s*3*u,-6*u,0],end,.52*u)
        use('tail2')
        spike(at('tail2'),at('tail2')+[s*7*u,-4*u,16*u],1.42*u,2)
if B:
    use('torso')
    gem(c+[0,2*u,0],pel,7.41*u,0,.77)
    for s,L in [(-1,'L'),(1,'R')]:
        a=use('arm'+L)
        gem(a+[0,4*u,0],a+[s*4*u,-5*u,0],5.28*u,0,.78,1)
        bone('bellow'+L,'arm'+L,a)
        mouth=a+[s*5*u,(4+s)*u,-4.5*u]
        flute(a-[0,u,0],mouth,4.96*u,.9)
        for j in range(3):
            b=a+[s*(j-1)*3*u,0,2*u]
            flute(b,b+[s*(j+2)*u,(12-2*j+s)*u,(j-1)*u],(2.76-j*.31)*u,.81)
        for j in range(3):
            b=a+[s*u,(-j+2)*u,-2*u]
            arch(b,b+[s*11*u,-2*u,0],b+[s*7*u,-4*u,3*u],1.06*u)
        d=use('hand'+L)
        gem(d+[0,4*u,0],d-[0,5*u,u],5.16*u,0,.92,1,8)
        for j in [-1,0,1]:
            b=d+[j*2.7*u,2.25*u,-4*u]
            gem(b,b-[0,6*u,1.36*u],1.93*u,1,.78,.86,6)
            for l in range(2):
                pos=b+[0,-(1.66+1.45*l)*u,-(1.83+l*.32)*u]
                gem(pos-[u,0,0],pos+[u,0,0],.27*u,3,.87)
        spike(d+[s*3*u,u,0],d+[s*6*u,-3*u,0],1.91*u,2)
if R:
    for s,L in [(-1,'L'),(1,'R')]:
        a=use('arm'+L)
        for j in [0,1]:
            spike(a+[s*u,-u,0],a+[s*(5+j*2)*u,(8-j*3)*u,8*u],1.45*u,2)
        d=use('hand'+L)
        junction=d+[s*u,-2*u,-2*u]
        gem(d+[0,u,0],junction,1.82*u,0,.91)
        for j,sign in enumerate([-1,1]):
            v=junction+[sign*1.54*u,-u,0]
            arch(d,junction+[sign*2*u,0,0],v,u*.96)
            bone('tine'+L+str(j),'hand'+L,v)
            end=v+[s*9*u,-(6+sign)*u,-(14+3*s)*u]
            gem(v,end,1.04*u,1,.49,.69,4)
            spike(v+[0,-.72*u,0],end-[0,.25*u,0],.35*u,3)
            gem(v+.73*(end-v),end+[s*u,-u,-u],.67*u,2,.12,.65,4)
    use('head')
    for s in [-1,1]:
        flute(head+[s*u,0,0],head+[s*2*u,5*u,6*u],1.55*u)
    use('torso')
    for s in [-1,1]:
        spike(c+[s*u,0,0],c+[s*4*u,-6*u,9*u],1.31*u,1)
if Q:
    use('head')
    gem(head+[0,u,-u],head-[0,.28*u,7.1*u],1.86*u,0,.73)
    for s in [-1,1]:
        flute(head+[s*u,u,0],head+[s*4*u,3.6*u,3*u],1.36*u)
        spike(head+[s*1.25*u,0,-5*u],head+[s*1.41*u,-3.1*u,-6.4*u],u*.74,2)
    use('jaw')
    gem(head-[0,u,u],head-[0,1.4*u,7*u],1.45*u,0,.78,.64)
    gem(head-[0,.62*u,2*u],head-[0,.93*u,6.74*u],1.03*u,4,.67,.46)
    for j in range(5):
        a=c+(at('tail0')-c)*j/5+[0,u,0]
        bone('pipe'+str(j),'torso',a)
        s=(-1)**j
        flute(a,a+[s*(2.5+j*.39)*u,(6-j*.43)*u,(2+j*.88)*u],(2.4-.16*j)*u,.85)
        arch(a+[0,u,0],a+[-s*6*u,4*u,0],a+[-s*4*u,-u,2*u],u*.79)
for b in bones:
    for part in b['parts']:part['vertices']=V(part['vertices']).round(6).tolist()
(out/'models/rig.json').write_text(json.dumps(bones,separators=(',',':')))
atlas=Image.new('RGBA',(192,128));glow=atlas.copy()
rng=np.random.default_rng(101+names.index(name))
for tile,color in enumerate([(27,22,37),(67,59,80),(140,87,174),(183,32,224),(255,53,156),(255,175,225)]):
    for i in range(32):
        for j in range(32):
            stripe=np.cos(.87*j+.41*i+np.sin(.32*i))
            v=V(color)*(1.17-.39*j/32+rng.uniform(-.046,.046)+stripe*(.21 if tile>=3 else .062))
            if i==1 and tile in [1,2]:v+=V([39,39,52])
            if tile==3 and j%7==1:v+=V([64,3,-20])
            rgb=tuple(np.clip(v,0,255).astype(int))
            x=tile%3*64+2*i;y=tile//3*64+2*j
            box=(x,y,x+1,y+1)
            ImageDraw.Draw(atlas).rectangle(box,rgb)
            if tile>=3:ImageDraw.Draw(glow).rectangle(box,rgb)
pulse=Image.new('RGBA',atlas.size)
pulse.paste(glow.crop((64,64,192,128)),(64,64))
pulse.save(out/'textures/core_emissive.png')
atlas.save(out/'textures/skin.png');glow.save(out/'textures/light.png')
def uid(key):return str(uuid.uuid5(uuid.NAMESPACE_URL,'cacophony_'+name+key))
groups={};elements=[]
for b in bones:
    n=b['name'];o=V(b['pivot'])*16
    g=groups[n]=dict(name=n,origin=o.tolist(),uuid=uid(n),children=[])
    if b['parent']:groups[b['parent']]['children'].append(g)
    for i,m in enumerate(b['parts']):
        t=m['tile'];x=t%3*64;y=t//3*64
        key=n+'_'+str(i);g['children'].append(uid(key))
        faces={}
        for j,tri in enumerate(m['faces']):
            keys=list(map(str,tri))
            faces[str(j)]=dict(vertices=keys,texture=0,uv=dict(zip(keys,[[x+2,y+2],[x+62,y+2],[x+2,y+62]])))
        elements.append(dict(type='mesh',name=key,uuid=uid(key),origin=o.tolist(),vertices={str(j):(V(p)*16-o).tolist() for j,p in enumerate(m['vertices'])},faces=faces))
bb=dict(meta=dict(format_version='4.10',model_format='free',box_uv=False),resolution=dict(width=192,height=128),elements=elements,outliner=[groups['root']],textures=[dict(name='skin.png',uuid=uid('skin'),id='0',mode='bitmap',source='data:image/png;base64,'+base64.b64encode((out/'textures/skin.png').read_bytes()).decode())])
(out/'models'/(name+'.bbmodel')).write_text(json.dumps(bb,separators=(',',':')))
