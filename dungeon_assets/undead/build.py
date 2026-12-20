"""Hollowborn. Ashjaw box UV convention and 2-tick animation blend."""
import json,math,sys,random
from pathlib import Path
from PIL import Image
names='rotwalker skeleton_archer restless_soldier grave_stalker undead_knight bone_mage'.split()
r=sys.argv[1];i=names.index(r)
rank=['F','F+','E','E+','D','D+'][i]
size=128 if i in (4,5) else 64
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
pal.update(zip('uvw', ['242130 45344d 745161','362720 74472f a96f3a','341723 882d29 c25432','13192e 253951 406882','270f20 791933 c63939','201433 482662 844ba5'][i].split()))
if not i:pal.update(a='374632',b='596442',c='859055',d='acac6d')
bone('root',None,0,0,0);bone('body','root',0,11,0);bone('head','body',0,21,0)
bone('socket_core','body',0,17,-2.5)
face='bcccbdcb cdbccaac abaaccab XXbaabXX XmXccXmX abbXXcba ccacccbc'
if i==0:face='bbacTcca caccccbb aabbccaa XXacbbXX XmXaaXbX baacXcca cXcXcXaT'
box('head',0,22,-4,8,7,7,'bcccd',face)
box('head',0,20.5,-3.8,6,2,4,'bcb','cXcXcX abbcba')
box('body',0,11,-2,7,4,4,'uvu','TBBQQBT uuvvvvu uvwuvuv vuuuvuu')
if i in (1,5):
 box('body',0,15,-.5,2,6,2,'bc')
 for y in (16,18,20):box('body',0,y,-1.5,7,1,3,'bcc','bcbdcbc')
 box('body',0,16,-2,1,5,1,'cd')
else:
 box('body',0,15,-2,8,6,4,'uvv' if i!=4 else 'IJK',[
 'vvwbcaau uuvXcccc vubcbXaa uuXaabcb vucccXXa vubXbavv','',
 'JKTKKJIR JJRKJRTI IJJRRTJI KJIQRIKT ITKJJJII JIJIKJTI',
 'uwwvvwwu TBuvvuBT JTRmmRTJ IJKSSKJI uvuRRuvu vuvBBvuv',
 'GKKJJKKG KJQRRQJK IJJKKJJI KIJmmJIK JKIRRIKJ IJKJJKJI'][i])
for s,h in [(-1,'r'),(1,'l')]:
 a='arm_'+h;f='hand_'+h;l='leg_'+h;x=5*s
 bone(a,'body',x,20,0);bone(f,a,x,15,0);bone(l,'root',2*s,11,0)
 skinny=i in (1,5) or (i==0 and s==1)
 w=2 if skinny else 3
 box(a,x,15,-w/2,w,6,w,'bcc' if skinny else 'uvv' if i!=4 else 'JK')
 box(f,x,10,-1,w,5,2,'bcc' if skinny or not i else 'JIJ','bc cb ac bc cc' if skinny else 'JKJ TBT bcb cdc bca' if i else 'acb bcc bca acc bba')
 box(l,s*2,1,-w/2,w,10,w,'bbc' if skinny else 'uv' if i!=4 else 'JI')
 box(l,s*2,0,-2.5,3,3,4,'BTB' if i!=4 else 'IJK','TBT BTB BBB' if i!=4 else 'KGK IJI III')
 if i in (2,3,4):box(a,x,19,-2,4,3,4,'JKI','KGGK JKRJ IJII')
bone('socket_weapon','hand_r',-5,11,0)
bone('socket_offhand','hand_l',5,11,0)
W='socket_weapon';L='socket_offhand'
if i==0:
 for x in [-5,5]:
  for dx in (-1,1):box(W if x<0 else L,x+dx,9,-2,1,2,2,'cd')
 for x,y in [(-3,9),(0,8),(3,10)]:box('body',x,y,-2.4,2,12-y,1,'uv')
 box('body',2,16,-2.4,3,1,1,'cd')
 box('body',2,18,-2.4,3,1,1,'cd')
 box('head',-2,28,-3,4,2,4,'aba')
# Pose channels: torso pitch/yaw, arms and forearms, stride, drop, left yaw.
rest=[(20,-8,-52,-21,-38,-13,8,-.6,0),(6,15,-8,8,-14,-18,6,0,0),(8,-16,-16,-19,-28,18,8,-.3,0),(24,9,14,-34,-27,-15,20,-1,0),(5,-13,-6,-19,-13,-12,9,-.25,0),(2,6,-13,13,-21,-22,0,0,0)][i]
actions={}
def act(k,T,keys,hits=(),events=None):
 actions[k]=(T,[(2,rest),*keys,(T,rest)],hits,events or {})
if not i:
 act('claw',29,[(10,(8,-42,-117,-24,-19,-10,14,-.8,0)),(15,(26,21,-95,-6,-5,0,-21,-1,0)),(19,(32,32,-41,-5,-11,-3,-15,-1,0))],[(15,W)])
 act('grab',42,[(13,(7,0,-47,-68,-47,-68,11,-1,0)),(19,(28,0,-114,-4,-114,-4,21,-1.4,0)),(25,(24,0,-109,-3,-109,-3,19,-1,0)),(31,(9,0,-43,-58,-43,-58,14,-.6,0))],[(19,W),(19,L)],dict(release=31))
else:exec(Path(r+'.py').read_text())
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
desc=dict(identifier='geometry.'+r,texture_width=size,texture_height=size,visible_bounds_width=6,visible_bounds_height=6,visible_bounds_offset=[0,1,0])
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
    g=[16,29,25,36,24,12][i]*s*(1.4 if k=='run' else 1)
    x+=6 if k=='run' else 0
    a-=g*(.18 if not i else .55);e+=g*.58;h+=.48*abs(s)
    if not i:g+=6*abs(s);x+=5*math.sin(2*z)
   elif k=='idle':a+=10;b+=3*q;e+=9
   else:a-=5*q;e+=6*s
  rot=dict(body=[x,y,0],head=[-x*.65,-y*.65,9 if not i else 0],arm_r=[a,0,6],hand_r=[b,-y*.65 if i in (2,3,4) else 0,0],arm_l=[e,j,-6],hand_l=[f,0,0],leg_r=[g,0,0],leg_l=[-g,0,0])
  if i in (1,5):
   rot['hand_r'][0]=-x-a if loop else -x+b
   rot['arm_r'][2]=0
  if i==4 and k in ('parry','counter'):
   rot['hand_r'][1]-=56*min(1,(t-2)/4,max(0,(13-t)/3))
  if i==3 and loop:
   rot['hand_l'][1]=-24;rot['hand_r'][1]=19
  if i in (2,4) and k=='idle':rot['hand_r'][0]-=9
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
 tracks['root']['scale']=[[.97,.96,1,.92,1.13,1][i]]*3
 bank['animation.'+r+'.'+k]=dict(loop=loop,animation_length=(T-start)/20,bones=tracks)
for k,T in zip(('idle','walk','run','combat'),(44,[38,24,26,17,30,32][i],[24,15,16,11,20,22][i],26)):clip(k,T)
clip('spawn',22,[(2,(58,0,-18,0,-12,0,28,-5,0)),(15,(-12,12,-18,-24,-12,-4,8,0,0)),(22,rest)])
clip('stagger',14,[(2,rest),(5,(-20,21,18,-8,12,-6,14,-.6,0)),(14,rest)])
clip('death',26,[(2,rest),(8,(-12,18,13,0,24,0,12,-1,0)),(20,(0,)*9),(26,(0,)*9)])
for k,args in actions.items():clip(k,*args)
write(A/f'animations/{r}.animation.json',dict(format_version='1.8.0',animations=bank))
count=sum(map(len,tiles.values()))*12
write(r+'.json',dict(id=r,rank=rank,fps=20,blend_ticks=2,triangles=count,bones=len(bones),atlas=size,sockets=[n for n in bones if n.startswith('socket')],clips=clips))
print(r,count,len(bank))
