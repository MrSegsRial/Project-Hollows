"""Build independent solar armor around the corresponding Petra joint layout."""
import json,sys,uuid,base64
import numpy as np
from pathlib import Path
from PIL import Image,ImageDraw
V=np.array
name=sys.argv[1]
src=Path('petra',name)
out=Path('irradiant',name)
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
def blade(a,b,w,t=1,thick=.36):
    # A swept double-edged lance with a raised center ridge and clipped base.
    a,b=V(a),V(b)
    d=b-a
    u=np.cross(d,[0,0,1] if abs(d[2])<np.linalg.norm(d)*.96 else [0,1,0])
    u=w*u/np.linalg.norm(u)
    v=thick*np.cross(d,u)/np.linalg.norm(d)
    pts=[a,a+.29*d+u,a+.76*d+u*.39,b,a+.76*d-u*.39,a+.29*d-u,a+.39*d+v,a+.39*d-v]
    faces=[]
    for i in range(6):
        j=(i+1)%6
        faces.extend([[6,j,i],[7,i,j]])
    cur['parts'].append(dict(tile=t,vertices=pts,faces=faces))
def ray(a,b,w,t=3):gem(a,b,w,t,.76,.82,5)
def pair(a,b,w):
    blade(a,b,w)
    ray(V(a)+[0,0,-w*.32],V(b)+[0,0,-w*.07],w*.085)
def polar(o,r,i,N,d=0):
    theta=2*np.pi*i/N
    return o+V([np.sin(theta)*r,np.cos(theta)*r,d])
def ring(o,r,N,width,material=3):
    for i in range(N):
        ray(polar(o,r,i-.03,N),polar(o,r,i+1.03,N),width,material)
# The bare endoskeleton is built between joint centers.
unit=dict(humanoid=.073,heavy=.114,hunter=.069,quadruped=.066,avian=.063)[name]
u=unit
pel=use('pelvis')
gem(pel+[0,-3*u,0],pel+[0,3*u,0],3.6*u,0,.88)
tor=use('torso'); core=V(rig['core']['pivot'])
head=V(rig['head']['pivot'])
chest=V([0,core[1]+u,core[2]*.33])
width=(8 if B else 3 if A or R else 4.8)*u
gem(chest+[0,3*u,0],pel-[0,2*u,0],width,0,.52)
for s,L in [(-1,'L'),(1,'R')]:
    root=chest+[s*width*.96,1.7*u,0]
    ray(root,core,1.1*u)
    for i in range(3):
        a=root+[0,-i*1.75*u,-u]
        b=core+[s*u*.58,-(1+i*1.65)*u,u*1.24]
        blade(a,b,width*(.36-.045*i),1 if i!=1 else 2,.63)
    if not (A or Q):
        pair(pel+[s*2*u,u,0],pel+[s*5*u,-6*u,3*u],1.7*u)
        blade(pel+[s*2*u,0,0],pel+[s*5.8*u,-6.5*u,2*u],u,3)
# A hollow gold iris, four porcelain petals and nested faceted light source.
o=use('core')
r=u*(3.25 if B else 1.34 if A else 1.95)
gem(o+[0,0,r*1.6],o+[0,0,-r*.14],r,0,.97)
ring(o-[0,0,.12*r],r*.87,12,r*.21,0)
ring(o-[0,0,.25*r],r*.84,12,r*.092)
for i in range(4):
    blade(polar(o,r*1.33,i-.25,4,.2*r),polar(o,r*.74,i+.18,4,-.56*r),r*.31,1,.65)
    ray(polar(o,r*.76,i,4,-.29*r),polar(o,r*.48,i,4,-.43*r),r*.075)
use('nucleus')
gem(o+[0,r*.8,-.14*r],o+[0,-r*.8,-.14*r],.57*r,4,.78,1,5)
gem(o+[0,0,-.15*r],o+[0,0,-.85*r],.39*r,5,.64,1,8)
# Porcelain death mask split along a gold meridian.
use('head')
face=head+[0,0,-2*u]
gem(head+[0,u,u],face-[0,u,2*u],2.28*u,0,.82)
for s in [-1,1]:
    pair(face+[s*1.56*u,2*u,0],face+[s*.32*u,-2*u,-3*u],1.32*u)
    blade(face+[s*1.4*u,u,0],face+[s*3.6*u,5*u,2*u],.79*u,2)
    ray(face+[s*2*u,.48*u,-1.6*u],face+[0,-.35*u,-3.1*u],.26*u,5)
ray(face+[0,-1.3*u,-2.88*u],face+[0,3*u,-1.7*u],.28*u)
def crown(center,radius,n):
    bone('aureole','torso',center)
    ring(center,radius,n*2,.21*u)
    for i in range(n):
        a=polar(center,radius*.92,i,n)
        b=polar(center,radius*(1.46 if not i%2 else 1.21),i,n,-u)
        blade(a,b,u*.63,1 if i%2==0 else 3)
        gem(a-[0,u*.43,0],a+[0,u*.43,0],u*.38,5)
if H:
    crown(head+[0,1.1*u,3*u],6.1*u,12)
for s,L in [(-1,'L'),(1,'R')]:
    for prefix in (['leg','front'] if Q else ['leg']):
        l=prefix+L
        a=use(l);b=V(rig[l+'Knee']['pivot']);d=V(rig[l+'Foot']['pivot'])
        w=u*(3.6 if B else 1.16 if A else 1.9)
        gem(a,b,w,0,.84)
        pair(a+[s*w*.4,0,-w*.36],b+[0,-u,-w*.65],w*.88)
        use(l+'Knee')
        gem(b,d,w*.72,0,.84)
        ray(b+[0,0,-w*.5],d+[0,0,-w*.6],w*.33)
        blade(b+[0,u,-w*.52],d+[0,0,-w*.74],w*.93,1,.62)
        blade(b+[s*w*.55,-u,0],b+[s*2*w,2*u,2*u],w*.53,2)
        use(l+'Foot')
        for i in [-1,1]:spike(d+[i*w*.25,0,0],[d[0]+i*w*.72,0,d[2]-1.84*w],w*.55,2)
    if Q:continue
    l=('wing' if A else 'arm')+L
    a=use(l);b=V(rig[l+'Joint']['pivot'])
    w=(4.5 if B else 1.55 if A or R else 2.35)*u
    gem(a,b,w,0,.74)
    pair(a+[0,2*u,-w*.61],b+[0,0,-w*.57],w)
    if H:
        for j in range(3):
            pair(a+[0,-j*u,0],a+[s*(6+j)*u,(7-j*3)*u,(2+j)*u],(1.7-j*.23)*u)
    use(l+'Joint')
    if A:continue
    d=V(rig['hand'+L]['pivot'])
    gem(b,d,w*.77,0,.94)
    ray(b+[0,0,-u],d+[0,0,-u],w*.55)
    for i in [-1,1]:
        pair(b+[i*w*.29,2*u,-w*.46],d+[i*w*.54,-u,-w*.68],w*.68)
    use('hand'+L)
    gem(d+[0,u,0],d-[0,2*u,u],w*.79,0,.91)
    for i in [-1,0,1]:
        blade(d+[i*w*.46,0,0],d+[i*w*.83,-3*u,-(6-abs(i))*u],w*.33,2,.68)
if Q or A:
    use('torso')
    rear=V(rig['tail0']['pivot'])
    gem(chest,rear,width,0,.83)
    gem(head,chest,2.9*u,0,1)
    for j in range(3):
        loc=use('tail'+str(j))
        tip=V(rig['tail'+str(j+1)]['pivot']) if j<2 else loc+[0,u,8*u]
        ray(loc,tip,u*.76)
        for s in [-1,1]:
            blade(loc,tip+[s*(2+j)*u,2*u,3*u],1.46*u,1,.64)
if Q:
    use('torso')
    for j in range(6):
        p=chest+(rear-chest)*j/6
        for s in [-1,1]:
            pair(p+[0,3*u,0],p+[s*5.9*u,-u,5*u],1.73*u)
        blade(p+[0,2*u,0],p+[0,(6+j*.52)*u,7*u],1.24*u,3)
    use('head')
    for s in [-1,1]:
        blade(face+[s*u,0,-u],face+[s*2*u,-5.3*u,-5*u],u,1,.7)
        pair(face+[s*u,u,0],face+[s*8*u,3*u,6*u],1.6*u)
    crown(chest+[0,4*u,2*u],6.7*u,10)

if Q:
    use('head')
    gem(face,face+[0,-u,-5*u],1.86*u,0,.77)
    for s,L in [(-1,'L'),(1,'R')]:
        pair(face+[s*1.4*u,u,-u],face+[s*.7*u,-u,-6*u],1.02*u)
    for l in ['legL','legR','frontL','frontR']:
        a=use(l);s=np.sign(a[0])
        b=V(rig[l+'Knee']['pivot'])
        blade(a+[s*u,3*u,0],b+[s*u,-u,0],2.4*u,1,.95)
        use(l+'Knee')
        blade(b+[s*u,u,0],V(rig[l+'Foot']['pivot'])+[s*u,0,0],1.7*u,2,1)

if R:
    use('torso')
    gem(head,chest,u*2,0,.97)
    for s,L in [(-1,'L'),(1,'R')]:
        a=use('arm'+L)
        for i in range(2):
            pair(a+[0,-i*u,0],a+[s*(5+i)*u,(9-i*4)*u,10*u],1.28*u)
        d=use('hand'+L)
        elbow=V(rig['arm'+L+'Joint']['pivot'])
        # Curved sickle with luminous cutting edge
        arc=[d+[s*x*u,y*u,z*u] for x,y,z in [(0,0,0),(3,-3,-1),(4,-6,-4),(3,-9,-9),(0,-11,-16)]]
        for i,(start,end) in enumerate(zip(arc,arc[1:])):
            gem(start-(end-start)*.19,end+(end-start)*.19,u*(1.67-i*.32),1,.81,.71,4)
            ray(start-[0,0,u],end-[0,0,u*.68],u*.28)
        use('pelvis')
        blade(pel+[s*u,0,0],pel+[s*7*u,-11*u,15*u],1.3*u,1)
    o=head+[0,2*u,3*u]
    bone('aureole','torso',o)
    for s in [-1,1]:
        for j in range(3):
            blade(o+[s*(4-j)*u,0,j*u],o+[s*(1+j)*u,(10-j*2)*u,j*u],.74*u,3 if j==1 else 1)
    gem(o,o+[0,10*u,0],.69*u,5,.56)

if B:
    use('torso')
    gem(pel,chest,6*u,0,1.5)
    for s,L in [(-1,'L'),(1,'R')]:
        use('torso')
        a=V(rig['arm'+L]['pivot'])
        gem(a,chest,4*u,0,1.12)
        for j in range(3):
            pair(a+[s*j*u,3*u,0],core+[s*(2+j)*u,-(j+1)*u,3*u],2.1*u)
        use('arm'+L)
        gem(a+[0,5*u,0],a+[s*4*u,-5*u,0],5.6*u,1,.79,.97,8)
        for j in range(3):
            start=a+[s*(j-1)*2.7*u,0,-u]
            blade(start,start+[s*(j+2)*u,(11-2*j)*u,3*u],2.04*u,1,.68)
            ray(start-[0,0,2*u],start+[s*(j+2)*u,(10-2*j)*u,2*u],.4*u)
        d=use('hand'+L)
        gem(d+[0,4*u,0],d-[0,5*u,u],5*u,2,.84,.92,8)
        for j in [-1,0,1]:
            pair(d+[j*2.6*u,4*u,-2*u],d+[j*3*u,-4*u,-5*u],2*u)
        ray(d+[0,0,-4.4*u],d+[0,-2*u,-5*u],1.66*u)
    crown(head+[0,0,5*u],10*u,16)
    ring(V(cur['pivot']),8.5*u,16,.29*u,2)

if A:
    use('head')
    blade(face,face+[0,-2.65*u,-4.6*u],1.1*u,3,.72)
    for s,L in [(-1,'L'),(1,'R')]:
        use('wing'+L)
        root=V(rig['wing'+L+'Joint']['pivot'])
        for j in range(4):
            a=root-[s*j*2*u,j*u,0]
            blade(a,a+[s*5*u,6*u,4*u],1.35*u,1)
        use('wing'+L+'Joint')
        tip=root+[s*13*u,4*u,0]
        gem(root,tip,1.36*u,0,.44)
        ray(root+[0,u,0],tip,.56*u)
        for j in range(9):
            a=root+(tip-root)*j/9
            b=a+[s*(6+j*.71)*u,(-11+j*2.26)*u,(9-j*.61)*u]
            pair(a,b,1.5*u)
            blade(a-[0,u,0],a+.68*(b-a)-[0,2*u,u],1.12*u,2 if j%3 else 3)
        use('tail2')
        a=V(cur['pivot'])
        pair(a,a+[s*8*u,4*u,16*u],1.62*u)
    crown(head+[0,2*u,2*u],4.7*u,8)

for b in bones:
    for m in b['parts']:m['vertices']=V(m['vertices']).round(6).tolist()
(out/'models/rig.json').write_text(json.dumps(bones,separators=(',',':')))
# Pearl striations, recessed inlay and lit gold trace.
rng=np.random.default_rng(sum(map(ord,name)))
atlas=Image.new('RGBA',(192,128));glow=atlas.copy()
for t,color in enumerate([(24,20,34),(243,236,208),(173,164,140),(255,163,19),(255,191,43),(255,250,216)]):
    for i in range(32):
        for j in range(32):
            edge=min(i,j,abs(i+j-31))
            k=1.05-.18*j/32+rng.uniform(-.033,.033)+.03*np.sin((i+j)*.71)
            rgb=tuple(np.clip(V(color)*k,0,255).astype(int))
            if t in (1,2) and edge==1:rgb=(185,135,57)
            if t==0 and (i+2*j)%21==4:rgb=(128,77,24)
            x=t%3*64+i*2;y=t//3*64+j*2
            box=(x,y,x+1,y+1)
            ImageDraw.Draw(atlas).rectangle(box,rgb)
            if t>=3:ImageDraw.Draw(glow).rectangle(box,rgb)
pulse=Image.new('RGBA',atlas.size)
pulse.paste(glow.crop((64,64,192,128)),(64,64))
pulse.save(out/'textures/core_emissive.png')
atlas.save(out/'textures/skin.png');glow.save(out/'textures/light.png')
def uid(key):return str(uuid.uuid5(uuid.NAMESPACE_URL,'irradiant_'+name+key))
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
clips=json.loads((src/'animations/motion.json').read_text())
for key,clip in clips.items():
    for frame in clip['keys']:
        phase=frame['time']/clip['ticks']*np.pi*2
        frame['pose']['aureole']=[0,0,round(10*np.sin(phase),4),0,round(.058*(1-np.cos(phase)),4)]
clips['radiance']=dict(ticks=36,loop=False,impact=[],keys=[
    dict(time=0,pose={}),dict(time=12,pose=dict(head=[-19],torso=[-8],aureole=[0,0,-24,0,-.12])),
    dict(time=21,pose=dict(head=[18],torso=[11],aureole=[0,0,30,0,.24])),dict(time=36,pose={})])
(out/'animations/motion.json').write_text(json.dumps(clips,indent=1))
