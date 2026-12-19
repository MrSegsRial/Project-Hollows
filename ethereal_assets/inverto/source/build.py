"""Inverto. Only the joint pivots are inherited."""
import json,sys,uuid,base64
import numpy as np
from pathlib import Path
from PIL import Image,ImageDraw
V=np.array
name=sys.argv[1]
src=Path('petra',name)
out=Path('inverto',name)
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
# Beveled trapezoids cut on oblique planes. A thin lit seam follows one bevel.
def slab(a,b,w,t=1,taper=.55,depth=.65,lit=True):
    a,b=V(a),V(b);d=b-a;axis=d/np.linalg.norm(d)
    u=np.cross(axis,[0,0,1] if abs(axis[2])<.93 else [0,1,0]);u/=np.linalg.norm(u)
    v=np.cross(axis,u)
    pts=[]
    for h,r in [(0,.82),(.12,1),(.89,taper), (1,.76*taper)]:
        for x,y in [(1,.54),(.65,1),(-.67,1),(-1,.52),(-1,-.54),(-.56,-1),(.72,-1),(1,-.63)]:
            pts.append(a+d*(h+.105*x)+w*r*(x*u+depth*y*v))
    faces=[]
    for i in range(8):
        j=(i+1)%8
        for k in (0,8,16):
            faces.extend([[k+i,k+j,k+j+8],[k+i,k+j+8,k+i+8]])
    for i in range(1,7):faces.extend([[0,i+1,i],[24,24+i,25+i]])
    cur['parts'].append(dict(tile=t,vertices=pts,faces=faces))
    if lit:
        gem(pts[13],pts[21],w*.079,3,.85,1,4)
        gem(pts[9],pts[17],w*.064,2,.8,1,4)
def split(a,b,w,t=1):
    d=b-a
    slab(a+d*.06,a+d*.43,w,t,.92)
    slab(a+d*.59,a+d*.94,w*.84,0,.47)
    gem(a+d*.44,a+d*.57,w*.28,3,.66,1,4)
def at(k):return V(rig[k]['pivot'])
i=[H,Q,R,B,A].index(True)
u=[.073,.081,.069,.114,.067][i]
o=use('core');r=u*[2.32,1.99,1.84,3.38,1.62][i]
def orbit(j,rad,z):
    angle=np.pi*j/4
    return o+r*V([rad*np.cos(angle),rad*np.sin(angle),z])
for j in range(4):
    slab(orbit(2*j,1.03,0),orbit(2*j+1.65,1.13,-.15),.26*r,0,.63,1)
use('nucleus')
gem(o+[0,0,.72*r],o-[0,0,.75*r],r*.79,0,.88,1,8)
for j in range(8):gem(orbit(j,.715,-.41),orbit(j+1,.715,-.41),r*.122,4,1,1,4)
bone('orbit','core',o)
for j in [0,2.6,5.3]:
    slab(orbit(j,1.28,-.29),orbit(j+.94,1.14,-.48),r*.15,2,.28,.9)
    spike(orbit(j+.2,1.19,-.47),orbit(j+.87,1.09,-.57),r*.11,5)
pel=use('pelvis')
slab(pel+[0,1.8*u,0],pel-[0,1.6*u,0],u*(4.7 if B else 2.86),0,.65,1)
use('torso')
width=u*[5.3,4.6,3.5,9,3.3][i]
c=V([0,o[1],o[2]*.31])
for s in [-1,1]:
    for j in range(3):
        a=c+[s*width*(1.13-.13*j),u*(3-j*2.33+.65*s),u*j]
        b=o+[s*.64*r,u*(1-j*1.7),.76*r]
        slab(a,b,width*(.32 if j==0 else .21),j%2,.42,.87)
    slab(c+[s*width*.74,2*u,2*u],c+[s*width*.32,-4*u,3*u],width*.38,0)
if not (A or Q):
    slab(c-[0,3*u,0],pel+[0,2*u,0],width*.44,0,.51)
head=use('head')
slab(head+[0,3*u,0],head+[0,-1.65*u,-3*u],2.22*u,0,.54,1)
for s in [-1,1]:
    slab(head+[s*1.72*u,(3+s)*u,-u],head+[s*.42*u,-1.82*u,-4*u],1.04*u,1,.37)
gem(head+[-2.1*u,.24*u,-3*u],head+[2.1*u,1.4*u,-3.36*u],u*.29,5,.68,1,4)
if H:
    slab(head+[u,3*u,0],head+[4*u,8*u,2*u],.9*u,2,.21)
    slab(head+[-u,3*u,0],head+[-2*u,5*u,0],.69*u)
# Three independently drifting islands of masonry.
for j in range(3):
    s=(-1,1,-1)[j]
    base=c+V([s*(width+u*(1+j)),u*(5+j),u*(2+j)])
    bone('rift'+str(j),'torso',base)
    slab(base,base+[s*u*(3+j),u*(5-j),-u],u*(1.24-j*.17),1,.32)
    spike(base+[s*u,0,0],base+[s*3*u,3*u,-u],u*.54,3)
for s,L in [(-1,'L'),(1,'R')]:
    for prefix in (['front','leg'] if Q else ['leg']):
        k=prefix+L
        a=use(k);b=at(k+'Knee');d=at(k+'Foot')
        w=u*(3.6 if B else 1.18 if A else 1.92)
        slab(a+.12*(b-a),a+.81*(b-a),w,1,.56,.93)
        use(k+'Knee')
        gem(b-[0,u*.54,0],b+[0,u*.54,0],w*.47,3,.69,1,4)
        slab(b+.13*(d-b),b+.87*(d-b),w*.89,0,.48,1)
        spike(b+[s*w*.7,-u,0],b+[s*w*1.57,2*u,2*u],.52*w,2)
        use(k+'Foot')
        for j in [-1,1]:spike(d+[j*w*.29,0,0],[d[0]+j*w*.79,0,d[2]-1.72*w],w*.54,1)
    if A or Q:continue
    k='arm'+L
    a=use(k);b=at(k+'Joint');d=at('hand'+L)
    w=u*(4 if B else 1.41 if R else 2.3)*(1+.15*s)
    gap=V([s*u*2,0,0])
    slab(a+.22*(b-a)+gap,a+.73*(b-a)+gap,w,1,.69,.94)
    use(k+'Joint')
    split(b+gap,d+gap,w*1.16)
    use('hand'+L)
    if H:
        slab(d+gap,d+gap-[0,2*u,u],w*.94,0,.85)
        for j in [-1,0,1]:
            spike(d+gap+[j*w*.6,-2.4*u,0],d+gap+[j*w,-(6-abs(j))*u,-4*u],.31*w,2)
        use(k)
        slab(a+gap+[0,2*u,0],a+gap+[s*u*(4+2*s),-u*(3+s),-u],w*1.24,0,.72)
# Additional silhouettes
if A:
    use('head')
    spike(head-[0,u,2*u],head-[0,4*u,7*u],1.45*u,1)
    for s,L in [(-1,'L'),(1,'R')]:
        a=use('wing'+L);b=at('wing'+L+'Joint')
        split(a,b,1.74*u)
        use('wing'+L+'Joint')
        for j in range(3):
            a=b+V([s*(j*5+1)*u,(2-j)*u,0])
            slab(a,a+[s*4*u,-u,0],1.54*u,1,.49)
        for j in range(7):
            a=b+V([s*j*2.11*u,(1-j*.53)*u,u])
            bone('quill'+L+str(j),'wing'+L+'Joint',a)
            end=a+V([s*(4+j*1.18)*u,(-10+j*2.76+s)*u,(6-j*.51)*u])
            slab(a+.13*(end-a),end,1.23*u,1 if j%2 else 0,.09)
            spike(a+[0,-u,0],end-[0,.45*u,0],.32*u,3)
            if j%2==0:
                slab(a+[0,3*u,0],a+[s*4*u,(4+j)*u,0],u*.8,2,.12)
        use('tail2')
        spike(at('tail2'),at('tail2')+[s*6*u,-3*u,10*u],1.24*u,1)
if B:
    use('torso')
    slab(c+[0,3*u,3*u],c+[0,-5*u,2*u],7.8*u,0,.79,.82)
    for s,L in [(-1,'L'),(1,'R')]:
        a=use('arm'+L)
        slab(a+[0,4*u,u],a+[s*5*u,-3*u,0],5.3*u,0,.82,.89)
        for j in range(4):
            v=a+V([s*(j-1)*2*u,3*u,j*u])
            slab(v,v+[s*(3+j)*u,(9-j+s)*u,-2*u],1.74*u,1,.22,.92)
            spike(v-[0,0,u],v+[s*3*u,6*u,-3*u],.52*u,3)
        d=use('hand'+L)+[s*3*u,.28*u,-.7*u]
        slab(d+[0,3*u,0],d-[0,4*u,0],5.46*u,0,.83,.94)
        for j in [-1,0,1]:
            a=d+V([j*3.15*u,1.8*u,-4*u])
            slab(a,a-[0,6*u,u],1.54*u,1,.78,1)
            slab(a+[0,u,0],a+[0,3*u,2*u],1.33*u,2,.86)
            gem(a-[0,0,1.34*u],a-[0,2*u,2*u],.31*u,3)
        slab(d+[s*5*u,0,0],d+[s*7*u,-4*u,-3*u],1.73*u,1,.71)
        for j in range(2):
            a=c+V([s*(8+j*4)*u,5*u,5*u])
            bone('keystone'+L+str(j),'torso',a)
            slab(a,a+[s*5*u,(10-3*j)*u,4*u],2*u,0,.24)
if R:
    for s,L in [(-1,'L'),(1,'R')]:
        a=use('arm'+L)
        if s<0:
            for j in range(3):
                slab(a+[s*2*u,0,j*u],a+[-(12-j*3)*u,(6+j*2)*u,7*u],1.28*u,1,.13)
        else:
            slab(a+[2*u,u,0],a+[6*u,-2*u,0],2.1*u,0)
        d=use('hand'+L)+[2*s*u,0,0]
        gem(d+[0,u,0],d-[0,2*u,0],1.63*u,0)
        for j in range(2 if s<0 else 1):
            a=d+V([s*(2+j)*u,-2*u,j*3*u])
            end=a+V([s*(9-j*3)*u,-(8+j)*u,-(14+6*s-j*3)*u])
            slab(a,a+.47*(end-a),1.49*u,1,.92)
            slab(a+.54*(end-a),end,1.38*u,0,.04)
            spike(a+[0,-1.61*u,0],end+[0,-.4*u,0],.53*u,3)
    use('head')
    slab(head+[u,3*u,0],head+[5*u,7*u,7*u],1.28*u,1,.16)
    use('pelvis')
    for j in range(2):
        slab(pel+[u,0,0],pel+[(7-j*3)*u,-(8+j)*u,13*u],1.22*u,1,.28)
if Q or A:
    for j in range(3):
        a=use('tail'+str(j))
        b=at('tail'+str(j+1)) if j<2 else a+[0,3*u,7*u]
        slab(a+.08*(b-a),a+.85*(b-a),(1.86-.35*j)*u,1,.63,.86)
        spike(a+[0,u,0],b+[(-1)**j*2*u,2*u,0],u*.6,3)
if Q:
    for j in range(5):
        a=c+V([(-1)**j*.53*u,u*(1+j*.25),0])+(at('tail0')-c)*j/5
        bone('vertebra'+str(j),'torso',a)
        slab(a-[0,0,u],a+[0,0,u],u*(4-j*.26),0,.89,.78)
        s=(-1)**j
        slab(a+[s*u,2*u,0],a+[s*3*u,(6+j*.44)*u,5*u],1.45*u,1,.14)
        gem(a+[0,2*u,u],a+[0,2*u,2*u],.42*u,3)
    use('head')
    for s in [-1,1]:
        slab(head+[s*u,0,-2*u],head+[s*1.4*u,-u,-6*u],1.1*u,0,.77)
        spike(head+[s*1.62*u,0,-5*u],head+[s*u,-4.5*u,-7*u],.81*u,2)
        spike(head+[s*2*u,u,0],head+[s*(6+s)*u,3*u,4*u],1.19*u,1)
for b in bones:
    for m in b['parts']:m['vertices']=V(m['vertices']).round(6).tolist()
(out/'models/rig.json').write_text(json.dumps(bones,separators=(',',':')))
rng=np.random.default_rng(140+i)
atlas=Image.new('RGBA',(192,128));glow=atlas.copy()
for tile,color in enumerate([(21,24,37),(53,60,78),(86,116,154),(6,205,189),(24,255,229),(115,243,255)]):
    for x in range(32):
        for y in range(32):
            edge=min(x,y,abs(x+y-31))
            rgb=V(color)*(1.18-.36*y/32+rng.uniform(-.06,.06))
            if tile in (1,2) and x==1:rgb=V([58+2*y,144-y,174+y])
            if tile==2 and (2*x+y+i)%29==0 and x<10:rgb=V([38,174,176])
            px=tile%3*64+2*x;py=tile//3*64+2*y
            box=(px,py,px+1,py+1)
            rgb=tuple(np.clip(rgb,0,255).astype(int))
            ImageDraw.Draw(atlas).rectangle(box,rgb)
            if tile>=3:ImageDraw.Draw(glow).rectangle(box,rgb)
pulse=Image.new('RGBA',atlas.size)
pulse.paste(glow.crop((64,64,192,128)),(64,64))
pulse.save(out/'textures/core_emissive.png')
atlas.save(out/'textures/skin.png');glow.save(out/'textures/light.png')
def uid(key):return str(uuid.uuid5(uuid.NAMESPACE_URL,'inverto_'+name+key))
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
