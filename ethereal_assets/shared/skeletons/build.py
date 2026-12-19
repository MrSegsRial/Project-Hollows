import numpy as np, json, sys, base64, uuid
from pathlib import Path
from PIL import Image,ImageDraw
V=np.array
name=sys.argv[1]
out=Path("petra",name);out.mkdir(exist_ok=True)
H,Q,R,B,A=[name==n for n in 'humanoid quadruped hunter heavy avian'.split()]
scale=[2.55,1.85,2.9,4.15,1.25][[H,Q,R,B,A].index(True)]
bones=[]
def bone(n,p,o):
    global cur
    cur=dict(name=n,parent=p,pivot=list(o),parts=[])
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
def shell(a,b,w):gem(a,b,w,1,.75,.86)
y=14 if Q else 10 if A else 22 if R else 17
c=y+(1 if Q else 2 if A else 9)
w=10 if B else 3.3 if R or A else 5
f=-8 if Q else -2 if A else -4 if R else -1
bone('root','',[0,0,0]);bone('pelvis','root',[0,y,0])
gem((0,y-3,1),(0,y+3,0),w*.74,0,.8)
bone('torso','pelvis',[0,y,0])
gem((0,c+4,f),(0,y-3,1),w,0,.59,.8,8)
if Q or A:gem((0,c,f),(0,y,10 if Q else 5),w,0,.9)
front=f-w*.8
for s in [-1,1]:
    for j in range(3):
        shell((s*w*.85,c+2-j*2,f),(s*.6,c-1-j*1.6,front+.6),w*(.36-.045*j))
    for i in range(4 if Q else 3):
        z=f+2+i*(4 if Q else 1.4)
        spike((s*w*.42,c,z),(s*(w+i*.4),c+(10 if B else 6)-i*.9,z+4),w*.27)
# Shield radius, vertical offset, socket projection, guard count
radius,dy,offset,count={
    'humanoid':(2.05,-.6,1.35,4),'hunter':(1.65,-1.45,1.35,3),
    'heavy':(3.25,-.35,2,6),'avian':(1.28,-3.35,2.05,3),
    'quadruped':(1.86,-2.45,2.3,4)}[name]
center=V([0,c+dy,front-offset])
bone('core','torso',center)
def radial(i,r,d):
    angle=i*2*np.pi/count
    return center+radius*V([r*np.cos(angle),r*np.sin(angle),d])
# Recessed socket and overlapping obsidian segments
gem(center+[0,0,radius],center-[0,0,.32*radius],1.16*radius,0,.92,1,10)
for i in range(count*3):
    gem(radial(i/3-.27,.88,-.16),radial(i/3+.27,.88,-.16),radius*.29,0,.95,1.15)
for i in range(count):
    spike(radial(i-.24,1.38,.26),radial(i+.06,.78,-.61),radius*.32,1)
    spike(radial(i-.15,1.1,-.15),radial(i+.04,.79,-.62),radius*.12,3)
bone('nucleus','core',center)
gem(center+[0,0,radius*.49],center-[0,0,radius*.72],radius*.62,4,.84,1,9)
gem(center-[0,0,radius*.34],center-[0,0,radius*.79],radius*.29,5,.64,1,6)
h=c+(1 if Q or A else 3 if R else 5 if B else 4);z=f-(5 if Q or R else 2)
bone('head','torso',[0,h,z])
gem((0,h+2,z+1),(0,h-1,z-6),2.8,0,.68)
for s in [-1,1]:
    shell((s*2,h+2,z),(s*.45,h-1,z-6),1.25)
    spike((s*2,h+1,z),(s*(6 if Q else 3),h+(2 if B else 7 if R else 5),z+3),1.2)
    spike((s*2,h+.7,z-3),(s*.15,h-.3,z-6),.43,5)
    if Q:spike((s*1.6,h,z-4),(s*1.4,h-4,z-6),.7,2)
if A:spike((0,h,z-4),(0,h-3,z-8),1.4,2)
if Q or A:
    for i in range(3):
        p=(0,y+i*(0 if A else 1),7+i*4)
        bone('tail'+str(i),'torso' if not i else 'tail'+str(i-1),p)
        spike(p,(0,y if A else y+i+2,15+i*4),2.4-i*.45,1 if i<2 else 3)
for s,L in [(-1,'L'),(1,'R')]:
    for fore in ([False,True] if Q else [False]):
        l=('front' if fore else 'leg')+L
        x=s*(4 if Q else 5 if B else 2 if A else 3)
        a=(x,y,-7 if fore else 7 if Q else 0)
        b=(x*1.4,y*.57,a[2]+(2 if fore else -3))
        d=(x*1.38,2,a[2]+(2 if not fore else -1))
        r=4 if B else 1.25 if A else 2.25
        bone(l,'torso' if fore else 'pelvis',a)
        gem(a,b,r,0,.76);shell((x*1.18,y,a[2]),b,r*.92)
        bone(l+'Knee',l,b)
        gem(b,d,r*.74);shell((b[0],b[1]+.6,b[2]-1),d,r*.78)
        spike(b,(x*1.8,b[1]+2,b[2]-2),r*.58)
        bone(l+'Foot',l+'Knee',d)
        for j in [-1,0,1]:spike(d,(d[0]+j*r*.83,0,d[2]-r*1.6+abs(j)),r*.52,2)
    if Q:continue
    a=(s*w,c+1,f)
    b=(s*(w+(8 if A or B else 5)),c+(4 if A else -10 if R else -7),f+2)
    d=(s*(23 if A else w+7),c+(2 if A else -18 if R else -15),f-5)
    l=('wing' if A else 'arm')+L
    bone(l,'torso',a)
    r=5 if B else 1.65 if R or A else 2.7
    gem(a,b,r);shell((a[0],c+3,f),b,r*1.19)
    if R:
        spike(a,(s*4,c+11,f+8),1.7)
    if not A:
        for i in range(4 if B else 2):
            spike((a[0],c,f+i),(s*(w+5+i),c+(10 if B else 6)-i*1.7+(s if H else 0),f+i*2),r*.58,3 if i%2==0 else 1)
    bone(l+'Joint',l,b)
    gem(b,d,r);shell((b[0],b[1]+1,b[2]-1),d,r*1.16)
    if A:
        for i in range(8):
            p=V(b)+(V(d)-b)*i/8
            spike(p,p+[s*(4+i*.85),-13+i*1.35,5-i*.25],1.86,3 if i%3==0 else 1)
    else:
        spike(b,(s*(w+11),b[1]+4,b[2]+3),r*.64)
        bone('hand'+L,l+'Joint',d)
        gem(V(d)+[0,2,0],V(d)+[0,-3,-1],r*.85,1)
        if R:
            spike(d,(s*16,6,-7),1.65,3)
            spike((s*15,8,-7),(s*10,3,-17),1.1,2)
        if B: shell(V(d)+[0,4,0],V(d)+[0,-5,-2],5.1)
        for j in [-1,0,1]:
            spike(V(d)+[j*r*.43,0,0],V(d)+[j*r*.89,-4+abs(j),-11+abs(j)*3 if R else -4],r*.42,3 if R else 2)
pts=np.vstack([m['vertices'] for b in bones for m in b['parts']])
factor=scale/np.ptp(pts[:,1])
for b in bones:
    for m in b['parts']:m['vertices']=(V(m['vertices'])*factor).round(5).tolist()
    b['pivot']=(V(b['pivot'])*factor).round(5).tolist()
(out/'models/rig.json').write_text(json.dumps(bones,separators=(',',':')))
print(name,np.ptp(pts,axis=0)*factor)
rng=np.random.default_rng(sum(map(ord,name)))
atlas=Image.new('RGBA',(192,128)); glow=atlas.copy()
for t,col in enumerate([(29,25,49),(63,60,97),(131,132,166),(124,48,214),(213,84,255),(102,252,255)]):
    x=t%3*64;y=t//3*64
    for i in range(32):
        for j in range(32):
            k=1.27-j*.019+rng.uniform(-.07,.07)+(.24 if i<4 or j<4 else 0)
            rgb=tuple(np.clip(V(col)*k,0,255).astype(int))
            if t in [1,3] and (i+j//2+int(2*np.sin(j*.4)))%23==5 and j<19:
                rgb=(161,103,255)
            box=(x+i*2,y+j*2,x+i*2+1,y+j*2+1)
            ImageDraw.Draw(atlas).rectangle(box,rgb)
            if t>=4 or rgb==(161,103,255):ImageDraw.Draw(glow).rectangle(box,rgb)
pulse=Image.new("RGBA",atlas.size)
pulse.paste(glow.crop((64,64,192,128)),(64,64))
pulse.save(out/'textures/core_emissive.png')
atlas.save(out/'textures/skin.png');glow.save(out/'textures/light.png')
def uid(key):return str(uuid.uuid5(uuid.NAMESPACE_URL,name+key))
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
