"""Vesper. Model units = 1/16 m. Front -Z. Run in project root."""
import math,json,random
from pathlib import Path
from PIL import Image
from math import sin,cos,pi
base=Path('build/vesper')
for folder in ("geo","textures/entity","animations"):(base/folder).mkdir(parents=True,exist_ok=True)
bones={}
def bone(n,p,o):
 global active
 active=n
 bones[n]=dict(name=n,pivot=list(o),cubes=[])
 if p:bones[n]['parent']=p
 return n
# hand indexed metal, enamel, velvet and luminous inlay ramps
ramps=dict(iron='0a101e 131d31 212f49 364969 586b87 899baf',steel='131928 2d3c53 475b76 71859b a4b5c0 e3efe6',brass='28161a 582828 95502d c77f38 ecc165 fff0ae',ivory='4d2722 875536 bf9360 e0c399 f3e2bc fff9df',wine='210f20 3d1126 68162d 9b2436 c04442 ed7b55',silk='070d19 15132a 25233e 433556 655375 987497',void='030713 080b13 0d1121 171e2c 2b3647 37455d',fire='04707a 039398 13dcdf 68fff1 abfff3 e9ffff',sun='ad3012 f66819 ffab25 fdd65c fff198 ffffe3')
N=1024;tex=Image.new('RGBA',(N,N));glow=Image.new('RGBA',(N,N))
rng=random.Random(18)
u=v=h=1
def face(w,l,m):
 global u,v,h
 w=max(2,round(w*2));l=max(2,round(l*2))
 if u+w+2>=N:u=1;v+=h+2;h=0
 h=max(h,l);assert v+l<N
 c=[tuple(bytes.fromhex(q)) for q in ramps[m].split()]
 for y in range(l):
  for x in range(w):
   edge=min(x,y,w-1-x,l-1-y)
   a=2+int(y<l*.32)+int(x<w*.25)-int(y>l*.78)
   if m in ('wine','silk'):a+=int(1.4*sin(x*.65+y*.09))
   if edge==1 and min(w,l)>7:a-=1
   if edge==0:a=4 if y==0 or x==0 else 1
   if (x+y*2)%23==0:a+=1
   if rng.random()<.17:a+=rng.choice([-1,1])
   if m in ('fire','sun'):a=3+int(y<l*.5)+int(x==w//2)-int(edge==0)*2
   col=c[min(5,max(0,a))]
   tex.putpixel((u+x,v+y),col)
   if m in ('fire','sun'):glow.putpixel((u+x,v+y),col)
 r=dict(uv=[u,v],uv_size=[w,l]);u+=w+2
 return r
def box(m,x,y,z,w,l,d,r=0,p=None):
 c=dict(origin=[x-w/2,y-l/2,z-d/2],size=[w,l,d],uv={k:face(*s,m) for k,s in zip(['north','east','south','west','up','down'],[(w,l),(d,l),(w,l),(d,l),(w,d),(w,d)])})
 if r:c.update(rotation=[0,0,r] if isinstance(r,(float,int)) else list(r),pivot=p or [x,y,z])
 bones[active]['cubes'].append(c)
def jewel(x,y,z,s,m='fire'):
 box('brass',x,y,z,s,s,.85,45);box('void',x,y,z-.42,s*.78,s*.78,.6,45);box(m,x,y,z-.78,s*.5,s*.5,.42,45)
bone('root',None,(0,0,0));bone('hips','root',(0,23,0))
box('void',0,23,0,12,7,8);box('wine',0,25,0,14,4,9)
for y in [23.4,26.4]:box('brass',0,y,0,14.4,.7,9.4)
jewel(0,25,-4.9,3)
for a in [-1,1]:
 side='r' if a==1 else 'l';x=4.5*a
 bone('thigh'+side,'hips',(x,23,0))
 box('silk',x,17.9,0,5.8,11,6)
 for i in range(3):
  box('iron',x+a*2.4,20-2*i,0,2.5,3.3,7,a*10)
  box('brass',x+a*2.4,18.7-2*i,0,2.6,.5,7.1,a*10)
 bone('shin'+side,active,(x,12.5,0))
 box('void',x,7.6,0,5,11,5)
 box('steel',x,7.4,-1,5.8,8.5,5.5,(-6,0,0))
 box('iron',x,7,-3.8,4,8,1,(-6,0,0))
 box('brass',x,7,-4.3,.65,8,1,(-6,0,0))
 box('iron',x,12,-3.1,5,5,3,45);jewel(x,12,-4.7,2.2)
 bone('foot'+side,active,(x,2.4,0))
 box('void',x,1.5,-1.7,6,3,10)
 for i in range(3):box('iron',x,3-i*.6,-1-2.2*i,6.3,2,3,(14,0,0))
 box('brass',x,1.2,-6.5,6.35,.75,1)
 bone('skirt'+side,'hips',(a*6,24,0))
 for i in range(4):
  X=a*(7.1+i*.65)
  box('iron',X,21-i*3,0,2.6,4.3,10-i*.7,12*a)
  box('brass' if i in (0,3) else 'steel',X,19.3-i*3,0,2.8,.65,10.2-i*.7,12*a)
 bone('sash'+side,'hips',(a*2,24,-5))
 for i in range(2):
  if i:bone('hem'+side,active,(a*2.8,16,-6))
  X=a*(2.2+i*.6)
  box('wine',X,20-8*i,-5.6-.6*i,4,8.4,1,5*a)
  box('brass',X+a*1.45,20-8*i,-6.2-.6*i,.45,8,.32,5*a)
  if i:jewel(X,14,-7,1.8,'sun')
bone('spine','hips',(0,25,0))
box('void',0,31,0,11,12,7)
for i in range(3):
 for a in [-1,1]:
  box('steel',a*3,28+i*2.35,-1,6.8+i,2.9,8,a*13)
  box('iron',a*3,28.6+i*2.35,-1,7+i,2.5,8.3,a*13)
bone('chest','spine',(0,32,0))
box('iron',0,36,0,17,8,10)
for a in [-1,1]:
 for i in range(3):
  box(['brass','steel','iron'][i],a*(5+i*.34),34.5+i*1.6,-4.8,10,2.4,3.5,a*24)
 box('brass',a*7,37.5,-6.7,7,.65,.6,a*24)
box('void',0,36,-6.8,5.3,5.3,2,45);jewel(0,36,-8,4.6)
for i in range(8):
 t=i*pi/4;box('sun',3.6*sin(t),36+3.6*cos(t),-8.6,.45,1.1,.5,-45*i)
box('wine',0,40,0,14,3,11);box('brass',0,41,0,13,.75,10)
bone('helm','chest',(0,40,0))
box('void',0,45,-1,8.4,9,8)
box('iron',0,48,-1,9,4,9)
for a in [-1,1]:
 box('brass',a*2.45,47,-5.9,5.7,1,.9,a*19)
 box('fire',a*2,45.8,-5.35,3.9,.7,.65,a*17)
 box('steel',a*3.8,44,-4,2,6,3,-a*14)
 box('iron',a*2,43,-5.3,3.3,4,1,-a*18)
 for i in range(2):box('brass',a*(1+i),43,-6,.35,3-i*.5,.6)
 for x,y,w,l,r in [(5,48,2.5,6,-39),(7.5,51,1.7,5,-26),(8.65,55,1,5,-7)]:
  box('ivory',a*x,y,-1,w,l,2,a*r)
box('brass',0,48,-6,1,9,1.6);jewel(0,49,-7,2,'sun')
box('brass',0,51,-1,2,4,6);box('sun',0,53,-1,1,4,3)
bone('halo','chest',(0,44,7))
for i in range(36):
 if i in (7,8,15,21,28,29):continue
 t=math.radians(i*10)
 def orbit(m,r,w,l,d):box(m,sin(t)*r,44+cos(t)*r,7,w,l,d,-10*i)
 orbit('brass',16,2.76,1.05,1.1);orbit('sun',15,2.63,.32,.6)
 if i%3==0:
  orbit('brass',18,1.2,4 if i%9==0 else 2,1);orbit('fire',20 if i%9==0 else 19,.8,1,.8)
bone('dial','chest',(0,44,8))
for i in range(4):
 box('brass',0,52,8,.9,25,1,90*i,[0,44,8]);box('sun',0,64,8,2,2,1,45+90*i,[0,44,8])
for a,side in [(1,'r'),(-1,'l')]:
 X=12*a
 bone('arm'+side,'chest',(10*a,37,0))
 box('void',X,32,0,6,12,6)
 for i in range(3):
  box('iron',X,34-i*2,0,6.6,2.6,6.3)
  box('brass',X,33-i*2,0,6.8,.5,6.4)
 bone('mantle'+side,active,(10*a,38,0))
 for i in range(3):
  w=9+i*.65 if a==1 else 10+i
  box('brass',X+a*i,39-i*2.6,0,w,2,10.5,a*-14)
  box('iron',X+a*i,40-i*2.6,0,w+.3,2.4,10.8,a*-14)
 box('steel',X,41,0,7,2.7,8,-14*a)
 jewel(X,38,-5.8,3.6,'sun' if a==1 else 'fire')
 if a<0:
  for j in range(3):
   box('brass',-15-j,42-j*.8,3-j*3,2,5+j,2,25+j*9)
   box('ivory',-16-j*1.4,44-j*.65,3-j*3,1,4,1.2,24+j*9)
 bone('elbow'+side,'arm'+side,(X,27,0))
 box('void',X,23,0,5,10,6)
 for i in range(3):
  box('steel' if i==0 else 'iron',X,25-i*2.3,0,7.4-i*.6,2.8,7.4-i*.5)
  box('brass',X,24-i*2.3,0,7.5-i*.6,.55,7.6-i*.5)
 box('brass',X,23,-3.65,1.45,6,.6)
 box('fire',X,23,-4,.6,5,.4)
 bone('grip'+side,active,(X,19,0))
 box('void',X,17,0,5,5,5)
 for j in range(3):
  bone('claw'+side+str(j),'grip'+side,(X,17,-2+j*2))
  box('steel',X,16.5,-2+j*2,5.6,3,1.65)
  box('iron',X-a*2.1,15,-2+j*2,1.6,3.2,1.65,-a*28)
 for j in range(4):
  bone('cape'+side+str(j),'chest' if j==0 else active,(a*5,40-j*8,5+j*2))
  box('wine',a*(5+j*.4),36-j*8,6+j*2,10+j*.5,9,1,(-14,0,0))
  box('brass',a*(9+j*.6),36-j*8,5.9+j*2,.75,9,1.4,(-14,0,0))
  if j==3:
   for k in range(3):box('wine',a*(2.6+k*4),7-k,14,3.3,5+k*1.6,1,(-16,0,a*4))
# long-handled bearded execution axe, shaft initially down
bone('haft','gripr',(12,17,0))
box('void',12,10,0,2,50,2)
for i in range(11):box('brass' if i%4==0 else 'wine',12,31-i*3,0,2.4,1.1,2.4)
for y in [-4,33,-16]:
 box('brass',12,y,0,3.8,2,3.8);box('sun',12,y,.0,4,.6,4)
box('brass',12,-11,0,5,9,6)
for a in [-1,1]:
 for j in range(5):
  # axe planes lie in XY
  X=12+a*(6+(2-j)*.8)
  Y=-4.6-j*3.2
  w=9 if a==1 else 6
  box('iron',X,Y,0,w,3.7,2.6,-a*14)
  box('brass',X+a*(w/2-.7),Y,0,2,3.85,2.8,-a*14)
  box('fire',X+a*(w/2+.55),Y,0,.8,3.9,2.85,-a*14)
  box('steel',X+a*(w/2+1.9),Y,0,1.9,3.95,2.1,-a*14)
 box('ivory',12+a*(13 if a==1 else 11),-1.8,0,1.75,7,1,-a*32)
 box('steel',12+a*6,-20,0,2,7,2,a*-25)
box('iron',12,-10,0,9,9,4,45)
jewel(12,-10,-2.1,6.9);box('brass',12,-10,2.4,7,7,1,45)
box('sun',12,-10,3,4,4,1,45)
bone('blade','haft',(12,-10,0))
for j in range(4):
 bone('chain'+str(j),'gripl' if j==0 else active,(-12,15-j*2.5,0))
 box('brass',-12,13.75-j*2.5,0,1.8 if j%2 else .85,3,1 if j%2 else 1.9)
box('brass',-12,4,0,4,4,4,45);jewel(-12,4,-2.2,3,'sun')
for n in bones.values():
 for c in n['cubes']:
  if 'rotation' in c:
   x,y,z=c['rotation'];c['rotation']=[-x,y,-z]
  c['origin']=[round(x,4) for x in c['origin']]
geo={'format_version':'1.12.0','minecraft:geometry':[{'description':dict(identifier='geometry.vesper',texture_width=N,texture_height=N,visible_bounds_width=14,visible_bounds_height=12,visible_bounds_offset=[0,2,0]),'bones':list(bones.values())}]}
(base/'geo/vesper.geo.json').write_text(json.dumps(geo,separators=(',',':')))
tex.save(base/'textures/entity/vesper.png');glow.save(base/'textures/entity/vesper_glowmask.png')
print(len(bones),sum(len(b['cubes']) for b in bones.values()),v+h)
