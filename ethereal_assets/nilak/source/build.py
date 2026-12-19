"""Nilak. Only the joint pivots are inherited."""
import json,sys,uuid,base64
import numpy as np
from pathlib import Path
from PIL import Image,ImageDraw
V=np.array
name=sys.argv[1]
src=Path('petra',name)
out=Path('nilak',name)
for folder in ['textures','models','animations']:(out/folder).mkdir(parents=True,exist_ok=True)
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
# A sheared slab with bevels, a broken crown and a raised median.
def slab(a,b,r,t=1,d=.53,tip=.76):
    a,b=V(a),V(b);axis=b-a;z=axis/np.linalg.norm(axis)
    x=np.cross(z,[0,0,1] if abs(z[2])<.92 else [0,1,0]);x/=np.linalg.norm(x)
    y=np.cross(z,x)
    verts=[a];faces=[]
    for h,w in [(.19,.86),(.56,1),(.88,tip)]:
        for i,(l,m) in enumerate([(1,0),(.68,.69),(-.2,1),(-1,.41),(-.86,-.49),(.14,-1.18),(.87,-.51)]):
            verts.append(a+axis*(h+.067*l)+r*(x*(l*w+.13*h)+y*(m*w*d)))
    verts.append(b-.26*r*x)
    for i in range(1,8):
        j=i%7+1
        faces.extend([[0,j,i],[i+14,j+14,22]])
        for k in [0,7]:faces.extend([[i+k,j+k,j+k+7],[i+k,j+k+7,i+k+7]])
    cur['parts'].append(dict(tile=t,vertices=verts,faces=faces))
def ice(o,delta,r,t=2,d=.57,tip=.25):
    slab(o,o+V(delta)*u,r*u,t,d,tip)
def joint(a,b,r):
    gem(a-(b-a)*.16,b+(b-a)*.14,r*u,0,.91,.91,7)
    # Slate cuff around each distal hinge.
    gem(b+[0,1.14*u,0],b-[0,.94*u,0],.77*r*u,0,.92,.9)
    gem(b+[0,.58*u,0],b-[0,.19*u,0],.8*r*u,1,.94,.88)
    gem(a+[0,u,0],a-[0,u,0],r*u*.85,0,.94)
    slab(a*.81+b*.19-[0,0,.6*r*u],b*.89+a*.11-[0,0,.58*r*u],r*u*.94,1,.6,.52)
    slab(a*.83+b*.17-[0,0,1.06*r*u],b*.6+a*.4-[0,0,1.08*r*u],r*u*.67,2,.29,.47)
base=use('torso');head=at('head');c=at('core')
w=[4.1,4.35,2.94,9.2,2.95][index]
if A or Q:
    slab(at('tail0')+[0,0,2*u],head,w*u,0,.82,.69)
    for j in range(3):
        a=use('tail'+str(j));b=at('tail'+str(j+1)) if j<2 else a+[0,-.16,.5]
        gem(a,b,u*(1.68-.34*j),0,.78)
        for s in [-1,1]:ice(a,[s*(2.2 if A else 1),1.4,6+j],1.16,2 if j!=1 else 1,.44)
    use('torso')
else:
    gem(base-[0,2*u,0],head,w*u*.91,0,1.07,.89,8)
    for j in range(3):
        a=base+[0,(j+.6)*u,-w*u*.63]
        ice(a,[0,1.8,-.65],w*(.58+j*.06),1,.46,.84)
gem(base,base+[0,0,-u],w*u*.82,0,.9,.66)
slab(base, c+[0,1.55*u,u],w*u,0,.92,.81)
use('pelvis')
gem(base-[0,1.86*u,0],base+[0,1.2*u,0],w*u*.87,1,1,.74)
# A split octagonal socket with a nested luminous spindle.
scale=[1,.96,.89,1.84,.72][index]*u
use('core')
gem(c+[0,0,scale*2.65],c+[0,0,-scale*.32],scale*2.52,0,.89,1,8)
for j in range(8):
    a=j*np.pi/4
    def rim(f,r,z):return c+scale*V([r*np.sin(f),r*np.cos(f),z])
    slab(rim(a-.36,2.03,-.21),rim(a+.36,2.03,-.39),scale*.57,2 if j%3==0 else 1,.92,.78)
    gem(rim(a-.31,1.51,-.53),rim(a+.29,1.51,-.53),scale*.17,3,.89)
use('nucleus')
gem(c+scale*V([0,-1.67,-.69]),c+scale*V([0,1.67,-.69]),1.04*scale,4,.79,.87,5)
gem(c+scale*V([0,-1,-1.42]),c+scale*V([0,1.13,-1.42]),.39*scale,5,.59)
use('head')
length=[3.8,7.8,5.46,5.6,5.7][index]
ice(head,[0,1.41,-length],2.1 if not B else 3.67,0,.87,.64)
ice(head+[0,1.49*u,0],[0,.77,-length-1],2.24 if not B else 3.9,1,.66,.3)
ice(head+[0,1.74*u,0],[0,1.36,-length-.4],1.08 if not B else 1.9,2,.76,.26)
if R:
    ice(head+V([0,u,-4*u]),[0,5.6,9],1.58,2,.39)
    ice(head+V([0,1.2*u,-5*u]),[0,3.6,8],1.94,1,.54)
if H:
    ice(head+V([0,2.69*u,-2.3*u]),[0,-4.38,-2.94],1.41,2,.48,.21)
if Q:
    bone('jaw','head',head-[0,u,u])
    ice(head-[0,u,0],[0,-.16,-7.97],2.21,1,.41,.56)
for s,L in [(-1,'L'),(1,'R')]:
    def v(x,y,z):return u*V([s*x,y,z])
    use('head')
    h=1.44 if B else 1
    ice(head+v(.22,.98,-length),[s*2.46*h,.66,2.59],.39*h,3,.78,.64)
    ice(head+v(1.33*h,.14,-2.96),[s*2*h,2.79*h,4.9],1.45*h,1,.62,.48)
    ice(head+v(1.34*h,1.68,-2.44),[s*(2.4 if not R else 1.69),[4.63,1.76,.14,2.65,2.48][index],[2,5,9,4,5][index]],1.12*h)
    if Q:
        for j in range(2):ice(head+v(1.42,.86,-6.77+1.53*j),[s*.3,-4.6+1.44*j,-.8],.73)
        for j in range(3):ice(head+v(1.78,.1+j*.95,-4+j),[s*(3+j*.4),1.2,4.2],1.32,1+j%2)
    if A:ice(head+v(.39,1.45,-3),[0,-2.9,-3.45],.96,2,.76)
    a=c+v(1.52*h,-1.99*h,.98)
    bone('breast'+L,'torso',a)
    for j in range(3):
        o=a+v(.08+j*.41,j*1.24*h,0)
        ice(o,[s*(w-1.14+j*.7),2.17*h,(-.36 if B else .52)+j*.67],(1.2+.14*j)*h,1,.89,.69)
        ice(o+v(.45,.44,-.71*h),[s*(w-1.4+j*.67),2*h,j*.61],.46*h,2,.58,.57)
    for leg in (['leg','front'] if Q else ['leg']):
        a=use(leg+L);b=at(leg+L+'Knee');f=at(leg+L+'Foot')
        r=[1.79,1.94,1.52,3.42,1.06][index]
        joint(a,b,r)
        use(leg+L+'Knee');joint(b,f,r*.91)
        ice(b+v(0,-.85,-r*.6),[s*.32,2.73,-1.58],r*.79)
        use(leg+L+'Foot')
        gem(f+[0,.57*u,0],f+[0,-.97*u,-2*u],r*u,0,1,.52)
        for j in [-1,0,1]:
            o=f+v(.62*r*j,-.41,-.45)
            slab(o,V([o[0]+s*.28*u*j,0,f[2]-u*(4.24-abs(j)*.72)]),u*r*.44,2,.54,.19)
    if not (Q or A):
        use('torso')
        # Descending lap joints shield the abdomen below the split socket.
        for j in range(3):
            o=base+v(.13,1.12+j*1.09*h,-w*(1.12+.143*j)-(.94 if R else 0))
            ice(o,[s*(w*.87+j*.42),1.63*h,1.44],1.01*h,1,.66,.57)
            ice(o+v(.13,.68,-.47),[s*(w*.78+j*.32),1.42*h,1.36],.26*h,2,.58,.52)
        use('leg'+L)
        ice(at('leg'+L)+v(.32,1,-.22),[s*1.36,-4.11,-1.29],r*1.12,1,.73,.51)
        a=use('arm'+L);b=at('arm'+L+'Joint');f=at('hand'+L)
        r=3.86 if B else 1.28 if R else 1.68
        joint(a,b,r)
        use('arm'+L+'Joint');joint(b,f,r*1.11)
        for j in range(3 if B else 2):
            ice(b+(f-b)*(.24+j*.24)+v(.44*r,0,-.18*r),[s*.98*r,2.49,1.8],.71*r,1+j%2,.67,.58)
        use('hand'+L)
        gem(f+v(0,1.58,1),f+v(0,-r,-1.11),r*u*1.16,0,.85,.95)
        if B:
            for j in [-1.5,-.5,.5,1.5]:
                ice(f+v(j*2.08,2,-1),[s*.63,-6.25+.4*abs(j),-3],1.82,1,.95,.88)
                ice(f+v(j*2.08,.8,-2.51),[s*.6,-4,-2.7],1.29,2,.72,.82)
            ice(f+v(-2,1,-1),[-s*3,-4,-1.7],2.38,1,.9,.61)
        if H:
            for j in [-1.5,-.5,.5,1.5]:
                o=f+v(.88*j,-.46,-1.05)
                ice(o,[s*j*.37,-3.57,.31],.65,1,.83,.61)
                ice(o+v(j*.31,-2.79,.31),[-s*.62,-3.56+abs(j)*.58,-1.75],.47)
        if R:
            bone('edge'+L,'hand'+L,f)
            for j in range(3):
                o=f+v(0,.63*j,-.23)
                ice(o,[s*(7.48-j*1.43),-4.12+j*1.54,-12.6+j*2.7],1.77-j*.23,2 if j!=1 else 1,.36,.12)
            ice(f+v(.65,.39,-.66),[s*5.74,-2.78,-10],.41,3,.37)
    if A:
        a=use('wing'+L);b=at('wing'+L+'Joint')
        joint(a,b,1.31)
        for j in range(4):
            ice(a+(b-a)*j/4,[s*3.51,-3-j*.34,6.8],1.34,2-j%2,.38)
        use('wing'+L+'Joint')
        ice(b,[s*15.6,3.21,1.2],1.86,1,.74)
        for j in range(7):
            o=b+v(1.39*j,.29*j,.28)
            bone('plume'+L+str(j),'wing'+L+'Joint',o)
            delta=V([s*(3.4+j*1.45),-8.16+j*2.17,12.85-j*1.68])
            ice(o,delta,1.86,2,.32,.16)
            ice(o+v(0,.68,-.32),delta*.71,1.08,1,.38,.36)
            ice(o+v(.14,.92,-.65),delta*.65,.27,3,.35)
    anchor=at('wing'+L if A else 'front'+L if Q else 'arm'+L)
    bone('shelf'+L,'torso',anchor)
    for j in range(4 if B else 3):
        o=anchor+v(.16,-.36*j,.71*j)
        delta=V([s*[3.82,2.79,1.83,6,2][index],2.63+.97*j,2.3+j*1.32])
        if R:delta=V([s*(1.4+j*.91),4.35+j*.32,10-j])
        if B:delta+=V([s*j*.74,1.54,1.31])
        ice(o,delta,1.98*h,1,.79,.67)
        ice(o+v(.79,.51,-1.02*h),delta*1.07,1.26*h,2,.58,.43)
        ice(o+v(1.12,.62,-1.61*h),delta*.72,.26*h,3,.36)
    if B or Q:
        for j in range(5):
            o=(base+v(1.84,1.18,7-j*3.76)) if Q else base+v(3.36+j*.93,6.93,4-j*.24)
            bone('ridge'+L+str(j),'torso',o)
            ice(o,[s*(.68+j*.22),4.86+j*.79+(4 if B else 0),3.6],2.4 if B else 1.48,1,.72,.54)
            ice(o+v(0,1.34,-.87),[s*(.68+j*.22),4.8+j*.79+(4 if B else 0),3.61],1.77 if B else 1.11,2,.58,.35)
for b in bones:
    for part in b['parts']:part['vertices']=V(part['vertices']).round(6).tolist()
(out/'models/rig.json').write_text(json.dumps(bones,separators=(',',':')))
atlas=Image.new('RGBA',(192,128));glow=atlas.copy()
rng=np.random.default_rng(index+581)
for tile,color in enumerate([(24,39,58),(85,116,143),(192,220,237),(115,216,248),(112,221,251),(222,255,255)]):
    cells=rng.normal(0,.043,(16,16))
    # Thin branching faults in the steel blue tile, wind scour on the snow cap.
    for y in range(64):
        crack=18+index+int(y*.24+3*np.sin(.27*y)+2*np.sin(.49*y))
        for x in range(64):
            k=1.1-.0037*y+cells[x//4,y//4]+rng.uniform(-.039,.039)
            if (x+y//3+index)%21<3:k+=.08
            if tile in (1,2) and y<5+x%4:k+=.25
            rgb=V(color)*k
            fault=tile==1 and ((x==crack and y<42) or (x==crack+(y-17)*2 and 17<y<28))
            if fault:rgb=V([148,217,241])
            elif tile==1 and x==crack+1:rgb*=.47
            a=tile%3*64+x;b=tile//3*64+y
            rgb=tuple(np.clip(rgb,0,255).astype(int))
            atlas.putpixel((a,b),rgb)
            if tile>=3 or fault:glow.putpixel((a,b),rgb+(145 if fault else 255,))
pulse=Image.new('RGBA',atlas.size)
pulse.paste(glow.crop((64,64,192,128)),(64,64))
pulse.save(out/'textures/core_emissive.png')
atlas.save(out/'textures/skin.png');glow.save(out/'textures/light.png')
def uid(key):return str(uuid.uuid5(uuid.NAMESPACE_URL,'nilak_'+name+key))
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
