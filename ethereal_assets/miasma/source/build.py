"""Miasma. Only the joint pivots are inherited."""
import json,sys,uuid,base64
import numpy as np
from pathlib import Path
from PIL import Image,ImageDraw
V=np.array
name=sys.argv[1]
src=Path('petra',name)
out=Path('miasma',name)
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
index=names.index(name)
u=[.073,.081,.069,.114,.067][index]
def at(k):return V(rig[k]['pivot'])
def tube(a,m,b,r,t=2,tip=.05,depth=1,k=6):
    """Parallel-transport a faceted cross section along a curved horn or sinew."""
    a,m,b=map(V,(a,m,b))
    pts=[];faces=[];axis=None
    for j,h in enumerate([0,.21,.49,.78,1]):
        c=a*(1-h)**2+2*m*h*(1-h)+b*h*h
        d=(1-h)*(m-a)+h*(b-m); d=d/np.linalg.norm(d)
        if axis is None:axis=np.eye(3)[np.argmin(abs(d))]
        axis=axis-axis.dot(d)*d;axis/=np.linalg.norm(axis)
        y=np.cross(d,axis)
        width=r*[.78,1,.8+.16*tip,.36+.52*tip,tip][j]
        for l in range(k):
            phi=2*np.pi*l/k
            pts.append(c+width*(axis*np.cos(phi)+y*depth*np.sin(phi)))
            if j:
                i=(j-1)*k+l;next_i=(j-1)*k+(l+1)%k
                faces.extend([[i,next_i,i+k],[next_i,next_i+k,i+k]])
    for j in range(1,k-1):faces.extend([[0,j+1,j],[4*k,4*k+j,4*k+j+1]])
    cur['parts'].append(dict(tile=t,vertices=pts,faces=faces))
def muscle(a,b,r,s):
    a,b=V(a),V(b);mid=(a+b)/2
    tube(a,mid+[s*r*.54,0,0],b,r,0,.6)
    tube(a,mid+[s*r,0,-r],b,.58*r,1,.45)
    for j in [-1,1]:
        tube(a,mid+[j*r*.8,0,-r*1.57],b,.125*r,2 if j==s else 3,.39,1,4)
def sac(a,r):
    gem(a+[0,r*1.29,0],a-[0,1.14*r,0],r,3,.87,.94,8)
    for s in [-1,1]:
        tube(a+[0,-1.34*r,0],a+[s*1.65*r,0,-r],a+[s*.31*r,r,.13*r],r*.26,1,.31)
    gem(a+[r*.15,r*.66,-r*.69],a-[0,.35*r,.86*r],.31*r,5,.44,1,5)
def thorn(a,delta,r):
    tube(a,a+V(delta)*[.2,.88,.57],a+delta,r,2,.035,.85)
pel=use('pelvis');o=at('core');head=at('head')
w=u*[5.1,4.82,3.4,9.5,3][index]
c=V([0,o[1],o[2]*.36])
gem(pel+[0,2*u,0],pel-[0,2.7*u,0],w*.76,0,.68)
use('torso')
gem(c+[0,3*u,0],pel-[0,2*u,0],w,0,.48,.93,8)
tube(c,c+[0,3*u,0],head-[0,.71*u,0],2.1*u,0,.79)
for s,L in [(-1,'L'),(1,'R')]:
    a=c+[s*w*.87,2*u,u]
    tube(a,a+[s*w*.23,3*u,-w*.43],o+[s*u,u,.18*w],w*.42,1,.24,.78)
    bone('costal'+L,'torso',a)
    for j in range(3):
        start=a+[0,-j*u*1.68,u]
        mid=start+[s*w*.38,-u,-w*1.65]
        end=o+[s*(1.86-j*.44)*u,-(1.4+j*1.62)*u,1.46*u]
        tube(start,mid,end,u*(1.19 if B else .6),2,.17,.83)
        tube(start,mid-[0,1.35*u,0],end-[0,.8*u,0],.27*u,3,.33,1,4)
    use('torso')
    tube(pel+[s*u,0,0],c+[s*w*.46,-2*u,-w],a,.55*u,1,.4)
if Q or A:
    gem(c,at('tail0'),w,0,.84,1)
    for j in range(3):
        a=use('tail'+str(j))
        b=at('tail'+str(j+1)) if j<2 else a+[0,2*u,7*u]
        tube(a,(a+b)/2+[0,u,0],b,(2.1-j*.61)*u,1,.51)
        thorn(a,[(-1)**j*2*u,3*u,3*u],.73*u)
# Seed in a split bone socket, held behind the contracting ribs.
use('core');r=u*[1.92,1.81,1.54,3.32,1.34][index]
gem(o+[0,0,r],o-[0,0,.33*r],1.38*r,0,.94)
for s in [-1,1]:
    tube(o+[0,-1.36*r,0],o+[s*2.03*r,-.27*r,-r],o+[s*.43*r,1.38*r,0],.31*r,2,.38)
use('nucleus')
gem(o+[0,1.23*r,-r*.19],o-[0,r*1.08,.31*r],r*.81,4,.72,.92,9)
gem(o+[0,.81*r,-.78*r],o-[0,.54*r,.89*r],.29*r,5,.73,1,5)
use('head')
gem(head+[0,1.9*u,1.3*u],head-[0,u,4*u],2.62*u,0,.52,.84)
for s in [-1,1]:
    tube(head+[s*1.8*u,u,0],head+[s*2.7*u,3*u,-2*u],head+[s*.19*u,-u,-4.3*u],1.24*u,2,.33,.77)
    gem(head+[s*2.28*u,.46*u,-2.1*u],head+[s*.42*u,-.8*u,-4.43*u],.42*u,5,.65)
    thorn(head+[s*1.68*u,1.65*u,0],[s*(2+s)*u,(3+s)*u,3*u],.87*u)
bone('mandible','head',head-[0,u,0])
for s in [-1,1]:
    tube(head+[s*1.42*u,0,0],head+[s*2*u,-3.2*u,-2.8*u],head+[s*.5*u,-1.24*u,-(6 if Q else 4)*u],.66*u,2,.22)
# Anchored growth patches with independent bone pivots.
for s,L in [(-1,'L'),(1,'R')]:
    base=c+[s*w*.77,2.1*u,-u]
    bone('growth'+L,'torso',base)
    radius=u*(2.1 if s==1 else 1.25)*(1.68 if B else .81 if R or A else 1)
    sac(base,radius)
    sac(base+[s*.83*radius,.53*radius,-.37*radius],radius*.52)
    spike(base,base+[s*2*radius,2.3*radius,1.4*radius],radius*.44,3)
    for pre in (['front','leg'] if Q else ['leg']):
        leg=pre+L
        a=use(leg);b=at(leg+'Knee');d=at(leg+'Foot')
        rad=u*(4 if B else 1.3 if A else 2.68 if Q else 1.96)
        muscle(a,b,rad,s)
        use(leg+'Knee')
        muscle(b,d,rad*.74,s)
        gem(b+[0,u,0],b-[0,u,u],rad*.79,1,.51)
        thorn(b,[s*rad*1.28,2*u,3.41*u],rad*.62)
        use(leg+'Foot')
        for j in [-1,0,1]:
            end=V([d[0]+j*rad*.8,0,d[2]-rad*(3.3 if A else 1.86)+abs(j)*.64*u])
            tube(d,(d+end)/2+[0,u,0],end,rad*.45,2,.09)
    if Q:continue
    k=('wing' if A else 'arm')+L
    a=use(k);b=at(k+'Joint')
    rad=u*(4.99 if B else 1.27 if A or R else 2.13+.36*s)
    muscle(a,b,rad,s)
    use(k+'Joint')
    if A:continue
    d=at('hand'+L)
    muscle(b,d,rad*.92,s)
    for j in range(3):
        pos=b+(d-b)*(.12+j*.21)
        thorn(pos,[s*rad*(1.91-.21*j),(4-j)*u,3*u],rad*.53)
    use('hand'+L)
    gem(d+[0,u,0],d-[0,2.4*u,u],rad*.89,0,.92)
    if H:
        bone("finger"+L,"hand"+L,d-[0,u,0])
        for j in range(4):
            a=d+[(j-1.5)*u,-u,0]
            tube(a,a+[s*2*u+(j-1.5)*u,-8*u,0],a+[-s*u+(j-1.5)*.64*u,-(8.8+j%2)*u,-4*u],u*.68,2,.08)
        use(k)
        if s>0:
            gem(at(k)+[u,4*u,u],at(k)+[3*u,-3*u,u],3.89*u,1,.91)
            for j in range(3):
                start=at(k)+[j*u,2*u,j*u]
                thorn(start,[(2+j*2)*u,(8-j*1.6)*u,3*u],u*1.46)
        else:tube(at(k),at(k)+[-5*u,5*u,u],at(k)+[-6*u,-6*u,3*u],u,1,.17)
# Specialized anatomy
if A:
    use('head')
    tube(head+[0,0,-u],head+[0,u,-7*u],head+[0,-3*u,-7*u],1.57*u,2,.051)
    for s,L in [(-1,'L'),(1,'R')]:
        a=use('wing'+L+'Joint')
        tip=a+[s*16*u,3*u,0]
        tube(a,a+[s*6*u,7*u,0],tip,1.21*u,2,.12)
        def span(j,t):
            root=a+V([s*j*3.25*u,(2.44*j-.51*j*j)*u,0])
            end=a+V([s*(3+6*j)*u,(-13+3.2*j)*u,(9-j)*u])
            mid=root+V([s*(1.2+j*2)*u,1.5*u,4*u])
            return root*(1-t)**2+mid*2*t*(1-t)+end*t*t
        for j in range(4):
            v=span(j,0)
            bone('digit'+L+str(j),'wing'+L+'Joint',v)
            tube(v,v+[s*(1.2+j*2)*u,1.5*u,4*u],span(j,1),.9*u,2,.04)
            spike(v,v+[s*2*u,3*u,u],.83*u,1)
            verts=[];faces=[]
            for l in range(7):
                x=l/6
                tear=[1,.86,.75,.52 if j%2 else .68,.83,.81,1][l]
                for z in range(5):
                    t=z/4*tear
                    point=(1-x)*span(j,t)+x*span(j+1,t)
                    point[2]+=u*np.sin(x*np.pi)*t*1.2
                    verts.append(point)
                    if l and z and not (z==3 and l==2 and j==2):
                        k=len(verts)-1
                        for face in [[k-6,k-1,k],[k-6,k,k-5]]:
                            faces.extend([face,face[::-1]])
            cur['parts'].append(dict(tile=1 if j%2 else 0,vertices=verts,faces=faces))
            tube(v,span(j,.46)+[s*u,0,-u],span(j,.91),.22*u,3,.12,1,4)
            if j==3:tube(span(4,0),span(4,0)+[s*9*u,2*u,4*u],span(4,1),.89*u,2,.051)
        use('tail2')
        thorn(at('tail2'),[s*6*u,-4*u,11*u],1.67*u)
if B:
    use('torso')
    gem(c+[0,7*u,4*u],pel-[0,u,0],9.61*u,0,.59,.87,9)
    for s,L in [(-1,'L'),(1,'R')]:
        a=at('arm'+L)
        bone('shield'+L,'arm'+L,a)
        gem(a+[0,6*u,u],a+[s*5*u,-6*u,0],5.82*u,1,.73,1,9)
        for j in range(4):
            start=a+[s*(1+j*.68)*u,(4-j)*u,j*u]
            thorn(start,[s*(3+j)*u,(8-j+s)*u,(j+2)*u],1.91*u)
        for j in range(3):
            tube(a+[0,(3-j*2)*u,-u],a+[s*9*u,(6-j*2)*u,-8*u],a+[s*5*u,-(1+j*2)*u,-2*u],u*1.35,2,.13)
        bone('mantle'+L,'shield'+L,a)
        sac(a+[s*u,(6+s)*u,-1.75*u],(2.81+.56*s)*u)
        sac(a+[s*4*u,4*u,-u],1.83*u)
        d=use('hand'+L)
        gem(d+[0,4*u,0],d-[0,5*u,u],5.41*u,0,.87,1,8)
        for j in [-1,0,1]:
            start=d+[j*2.78*u,2*u,-2*u]
            tube(start,start+[0,u,-5*u],start+[0,-6*u,-2*u],1.91*u,1,.54)
            thorn(start-[0,1.33*u,2.36*u],[0,-3*u,-2.16*u],1.26*u)
            gem(start-[0,0,3*u],start-[0,u,3.6*u],.54*u,3)
        tube(d+[s*3*u,0,0],d+[s*7*u,0,-u],d+[s*5*u,-4*u,-3*u],1.82*u,2,.3)
if R:
    use('torso')
    for s,L in [(-1,'L'),(1,'R')]:
        a=use('arm'+L)
        tube(a,a+[s*4*u,6*u,3*u],a+[s*7*u,7*u,9*u],1.42*u,1,.06)
        spike(a,a+[s*4*u,7*u,7*u],.77*u,3)
        d=at('hand'+L)
        bone('sickle'+L,'hand'+L,d)
        mid=d+[s*14*u,-u,-(5+s)*u]
        end=d+[s*11*u,-6*u,-(11+s*2)*u]
        tube(d,mid,end,2.1*u,1,.022,.49,7)
        tube(d-[0,u,0],mid-[0,2*u,0],end,1.21*u,2,.024,.38,5)
        tube(d-[0,u,0],mid-[0,3*u,0],end,.38*u,3,.04,1,4)
        for j in range(7):
            f=.16+j*.101
            a=d*(1-f)**2+2*mid*f*(1-f)+end*f*f
            spike(a,a+[-s*(2.57-f)*u,-(3.74-1.73*f)*u,-u],u*(.82-f*.41),2)
    use('head')
    tube(head+[0,u,u],head+[0,6*u,0],head+[u,7*u,10*u],1.37*u,1,.04)
    use('pelvis')
    tube(pel,pel+[0,-8*u,10*u],pel+[-7*u,-4*u,17*u],.71*u,1,.11)
if Q:
    use('torso')
    rear=at('tail0')
    for j in range(5):
        a=c+(rear-c)*j/5+[0,2*u,0]
        gem(a-[0,0,3*u],a+[0,0,4*u],(5.1-.39*j)*u,1,.56,.71,8)
        offset=(-1)**j
        thorn(a+[offset*2*u,0,0],[offset*3*u,4.25*u,5*u],1.13*u)
        bone('cyst'+str(j),'torso',a)
        sac(a+[offset*u,2.41*u,u],(2.14-.16*j)*u)
    use('head')
    gem(head+[0,u,0],head-[0,1.1*u,8*u],2.71*u,1,.67,.88,8)
    for s in [-1,1]:
        tube(head+[s*u,0,0],head+[s*3.7*u,2*u,-4*u],head+[s*1.34*u,-u,-7.8*u],u,2,.3)
        for j in range(4):
            a=head+[s*(2.26-j*.23)*u,-u,-(3.6+j*1.12)*u]
            thorn(a,[0,-(1.6+.67*j)*u,-u],.51*u)
        thorn(head+[s*1.7*u,u,0],[s*6*u,u,5*u],1.4*u)
    use('mandible')
    gem(head-[0,1.52*u,0],head-[0,2.44*u,8*u],1.84*u,0,.69,.72)
    gem(head-[0,u,u],head-[0,1.8*u,7*u],1.39*u,3,.71,.42)
for b in bones:
    for part in b['parts']:part['vertices']=V(part['vertices']).round(6).tolist()
(out/'models/rig.json').write_text(json.dumps(bones,separators=(',',':')))
atlas=Image.new('RGBA',(192,128));glow=atlas.copy()
rng=np.random.default_rng(index+817)
for tile,color in enumerate([(13,16,14),(31,40,33),(77,92,74),(26,229,9),(67,255,6),(179,255,89)]):
    cells=rng.normal(0,.065,(8,8))
    for x in range(32):
        for y in range(32):
            grain=.051*np.sin(x*1.57+y*.36)+cells[x//4,y//4]
            k=1.16-y*.013+grain+rng.uniform(-.063,.063)
            rgb=V(color)*k
            if tile in (0,1) and (x+int(2.6*np.sin(y*.41))+index)%17==2:rgb*=1.54
            if tile==3 and (x+2*y)%19<2:rgb*=.65
            if tile==2 and y<15 and (x+int(2*np.sin(y*.31)))%29==5:rgb=V([38,169,16])
            a=tile%3*64+x*2;b=tile//3*64+y*2
            rgb=tuple(np.clip(rgb,0,255).astype(int))
            box=(a,b,a+1,b+1)
            ImageDraw.Draw(atlas).rectangle(box,rgb)
            if tile>=3 or rgb==(38,169,16):ImageDraw.Draw(glow).rectangle(box,rgb)
pulse=Image.new('RGBA',atlas.size)
pulse.paste(glow.crop((64,64,192,128)),(64,64))
pulse.save(out/'textures/core_emissive.png')
atlas.save(out/'textures/skin.png');glow.save(out/'textures/light.png')
def uid(key):return str(uuid.uuid5(uuid.NAMESPACE_URL,'miasma_'+name+key))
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
