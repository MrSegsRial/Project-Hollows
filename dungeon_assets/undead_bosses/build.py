"""Hollowborn. Ashjaw box UV convention and 2-tick animation blend."""
import json,math,sys,random
from pathlib import Path
from PIL import Image
names='gravekeeper forgotten_executioner dead_commander mage_marrow rotten_warden unyielding_king'.split()
r=sys.argv[1];i=names.index(r)
rank=['F','F+','E','E+','D','D+'][i]
size=128
A=Path('assets/projecthollow')
for folder in ['geo','textures/entity','animations']:(A/folder).mkdir(parents=True,exist_ok=True)
bones={};tiles={}
def bone(n,p,x,y,z):
 bones[n]=dict(name=n,pivot=[x,y,z])
 if p:bones[n]['parent']=p
def box(n,x,y,z,w,h,d,mat,art=''):
 c=dict(origin=[x-w/2,y,z],size=[w,h,d])
 bones[n].setdefault('cubes',[]).append(c)
 tiles.setdefault((w,h,d,mat,art),[]).append(c)
pal=dict(zip('XabcdIJKTBRQGuvwmnS','11131e 625448 958470 c8b993 f0e1b4 212330 373c48 586273 643929 352327 a55a32 e3a44d b0bbc1 291f2a 692d42 b34b47 39e2c6 bbffde 15646b'.split()))
B='body';H='head';W='socket_weapon';L='socket_offhand';E='socket_edge'
actions={};extra={}
def act(k,T,keys,hits=(),events=None):
 actions[k]=(T,[(2,rest),*keys,(T,rest)],hits,events or {})
def frame(width,leg,torso,arm,cloth,skin='bcc',plate='JKI',face=None):
 global Y,X,U,V
 pal.update(zip('uvw',cloth.split()))
 Y=leg+torso;X=(width+arm)/2;U=Y-1;V=U-10
 bone('root',None,0,0,0);bone(B,'root',0,leg,0);bone(H,B,0,Y,-1)
 bone('socket_core',B,0,Y-4,-3);bone('socket_ground','root',0,0,0)
 box(B,0,leg,-2,width-1,4,4,'BT','' )
 box(B,0,leg+3,-3,width,torso-3,6,plate)
 box(B,0,leg+1,-2.6,3,2,1,'RQ','QRQ RQR')
 box(H,0,Y+1,-5,8,7,7,skin,face or 'bcccddcb cdbccacc aabccbaa XXXccXXX XmXaaXmX caaXXaac bcXccXcb')
 box(H,0,Y-.5,-4.8,6,2,4,skin,'cXcXcX abbcca')
 for s,h in [(-1,'r'),(1,'l')]:
  x=s*X;l='leg_'+h;a='arm_'+h;f='hand_'+h
  bone(a,B,x,U,0);bone(f,a,x,U-5,0);bone(l,'root',s*width/4,leg,0)
  box(a,x,U-5,-arm/2,arm,6,arm,plate)
  box(f,x,V-1,-arm/2,arm,6,arm,skin)
  box(f,x,V+2,-arm/2-.2,arm+1,2,arm+1,'BT')
  w=width//2
  box(l,s*width/4,1,-w/2,w,leg-1,w,'uv')
  box(l,s*width/4,0,-w/2-1,w,4,w+1,'TBB')
 bone(W,'hand_r',-X,V,0);bone(L,'hand_l',X,V,0)
def mantle(length):
 bone('mantle',B,0,Y,3)
 for s in [-1,1]:
  for j in range(3):
   d=length-j*2+(1 if s==1 else 0)
   box('mantle',s*(1+j*2),Y-d,3,2,d,1,'uvv' if j<2 else 'wR')
def strike(k,T,beats,events=None,lead=None):
 keys=dict(lead or []);hits=[]
 for t,style in beats:
  wind,hit={'sweep':((3,-48,-60,-11,-15,0,17,-.9,0),(13,19,-29,14,15,-7,-21,-.7,0)),
  'return':((6,49,-41,14,9,-8,-16,-.7,0),(11,-26,-30,16,-15,-9,18,-.5,0)),
  'thrust':((13,-24,-16,-27,-25,-11,17,-1,0),(19,14,-80,59,25,-8,-27,-.9,0)),
  'slam':((-9,-19,-137,-15,-63,-18,15,-.4,0),(21,9,-19,slam,16,-18,-23,-1.3,0)),
  'left':((12,12,4,-27,-42,19,16,-.8,0),(19,-21,15,-32,-103,15,24,-1,0))}[style]
  start=max(max(keys,default=2)+1,t-12)
  keys[start]=wind;keys[max(start,t-4)]=wind;keys[t]=hit
  follow=list(hit);follow[1]+=(-14 if style=='return' else 15);follow[0]+=3;follow[3]+=6 if style=='sweep' else -3
  keys[t+2]=follow
  hits.append((t,L if style=='left' else E))
 act(k,T,sorted(keys.items()),hits,events)
def adjust(rot,k,t,T):pass
exec(Path(r+'.py').read_text())
# Box UV atlas, front motifs and shared material islands
rng=random.Random(41);atlas=Image.new('RGBA',(size,size));used=set()
for (w,h,d,mat,art),items in sorted(tiles.items(),key=lambda item:-sum(item[0][1:3])):
 width,height=2*(w+d),h+d
 u,v=next((x,y) for y in range(size-height+1) for x in range(size-width+1) if all((x+j,y+k) not in used for j in range(width) for k in range(height)))
 for c in items:c['uv']=[u,v]
 for y in range(height):
  for x in range(width):
   used.add((x+u,y+v));token=rng.choice(mat)
   if art and y>=d and d<=x<d+w:token=art.split()[y-d][x-d]
   elif d>=8 and y>=d:token=mat[(y-d)%len(mat)]
   atlas.putpixel((x+u,y+v),tuple(bytes.fromhex(pal[token])))
atlas.save(A/f'textures/entity/{r}.png')
def write(path,obj):Path(path).write_text(json.dumps(obj,indent=2)+'\n')
desc=dict(identifier='geometry.'+r,texture_width=size,texture_height=size,visible_bounds_width=10,visible_bounds_height=10,visible_bounds_offset=[0,1,0])
write(A/f'geo/{r}.geo.json',{'format_version':'1.12.0','minecraft:geometry':[dict(description=desc,bones=list(bones.values()))]})
def interp(keys,t):
 for (a,l),(b,h) in zip(keys,keys[1:]):
  if a<=t<=b:
   f=(t-a)/(b-a);f=f*f*(3-2*f)
   return [x+(y-x)*f for x,y in zip(l,h)]
 raise ValueError(t)
bank={};clips={}
def clip(k,T,keys=None,hits=(),events=None):
 loop=keys is None;start=0 if loop else 2
 c=clips[k]=dict(ticks=T,loop=loop,physical=sorted(set(a for a,n in hits)),events=events or {})
 if k in actions:
  ts=c['physical']+list((events or {}).values())
  c.update(telegraph=[0,(events or {}).get('release',min(ts))-2 if k in ('shoot','bolt') else min(ts)-2],windows=[dict(ticks=[a,a+2],socket=n) for a,n in hits],recovery=[max(ts)+2,T])
  assert all(n in bones for a,n in hits) and max(ts)+2<T
 tracks={}
 for t in range(start,T+1):
  z=math.tau*t/T;s=math.sin(z);q=math.cos(z)
  x,y,a,b,e,f,g,h,j=rest if loop else interp(keys,t)
  if loop:
   x+=q*(2 if not i else 1);y+=3*s
   if k in ('walk','run'):
    g=[16,21,28,12,19,32][i]*s*(1.4 if k=='run' else 1)
    x+=6 if k=='run' else 0
    a-=g*(.18 if not i else .55);e+=g*.58;h+=.48*abs(s)
    if not i:g+=6*abs(s);x+=5*math.sin(2*z)
   elif k=='idle':a+=10;b+=3*q;e+=9
   else:a-=5*q;e+=6*s
  rot=dict(body=[x,y,0],head=[-x*.65,-y*.65,9 if not i else 0],arm_r=[a,0,6],hand_r=[b,-y*.65 if i in (0,1,2,4,5) else 0,0],arm_l=[e,j,-6],hand_l=[f,0,0],leg_r=[g,0,0],leg_l=[-g,0,0])
  adjust(rot,k,t,T)
  if k=='death':
   angle,h=interp([(2,(0,0)),(8,(-14,0)),(20,(-90,3)),(26,(-90,3))],t)
   rot['root']=[angle,0,0]
  if 'mantle' in bones:rot['mantle']=[-12-x*.46,0,-y*.16]
  key=f'{(t-start)/20:g}'
  for n,v in rot.items():tracks.setdefault(n,{}).setdefault('rotation',{})[key]=[round(p,3) for p in v]
  tracks.setdefault('root',{}).setdefault('position',{})[key]=[0,round(h,3),0]
 for data in tracks.values():
  for channel,v in data.items():
   if all(p==v['0'] for p in v.values()):data[channel]=v['0']
 tracks['root']['scale']=[scale]*3
 bank['animation.'+r+'.'+k]=dict(loop=loop,animation_length=(T-start)/20,bones=tracks)
for k,T in zip(('idle','walk','run','combat'),(44,[38,32,24,36,42,26][i],[24,21,15,24,22,14][i],26)):clip(k,T)
clip('spawn',22,[(2,(58,0,-18,0,-12,0,28,-5,0)),(15,(-12,12,-18,-24,-12,-4,8,0,0)),(22,rest)])
clip('stagger',14,[(2,rest),(5,(-20,21,18,-8,12,-6,14,-.6,0)),(14,rest)])
clip('death',26,[(2,rest),(8,(-12,18,13,0,24,0,12,-1,0)),(20,(0,)*9),(26,(0,)*9)])
for k,args in actions.items():clip(k,*args)
write(A/f'animations/{r}.animation.json',dict(format_version='1.8.0',animations=bank))
count=sum(map(len,tiles.values()))*12
for k,c in clips.items():
 for hit in c.get('windows',[]):
  if r=='dead_commander' and hit['socket']==L:hit['socket']='socket_bash'
  hit.update(shape='swept_capsule',radius_blocks=.55 if hit['socket']=='socket_bash' else radius,base='hand_l' if hit['socket']in (L,'socket_bash') else W)
write(r+'.json',dict(id=r,rank=rank,fps=20,blend_ticks=2,triangles=count,bones=len(bones),atlas=size,sockets={n:b['pivot'] for n,b in bones.items() if n.startswith('socket')},clips=clips,**extra))
import uuid,base64
def uid(x):return str(uuid.uuid5(uuid.NAMESPACE_URL,r+x))
def mirror(p):return [-p[0],*p[1:]]
groups={};elements=[]
for n,bn in bones.items():
 g=groups[n]=dict(name=n,origin=mirror(bn['pivot']),uuid=uid(n),children=[],rotation=[0,0,0],export=True,visibility=True)
 if 'parent' in bn:groups[bn['parent']]['children'].append(g)
 for c in bn.get('cubes',[]):
  x,y,z=c['origin'];w,h,d=c['size'];u=uid(str(len(elements)))
  elements.append(dict(type='cube',name=n,uuid=u,origin=g['origin'],uv_offset=c['uv'],box_uv=True,export=True,visibility=True,to=[-x,y+h,z+d],faces={f:dict(texture=0,uv=[0,0,1,1]) for f in 'north east south west up down'.split()},**{'from':[-x-w,y,z]}))
  g['children'].append(u)
png=base64.b64encode((A/f'textures/entity/{r}.png').read_bytes()).decode()
write(r+'.bbmodel',dict(meta=dict(format_version='4.10',model_format='bedrock',box_uv=True),name=r,model_identifier=r,resolution=dict(width=size,height=size),elements=elements,outliner=[groups['root']],textures=[dict(name=r+'.png',id='0',uuid=uid('atlas'),mode='bitmap',source='data:image/png;base64,'+png)]))
print(r,count,len(bank))
