"""Ashjaw shield bearer. Coordinates in sixteenths, front -Z."""
from pathlib import Path
from PIL import Image
import random,json,math
D=Path(__file__).resolve().parent
A=D/'assets/projecthollow'
for p in ('geo','textures/entity','animations'):(A/p).mkdir(parents=True,exist_ok=True)
import sys,kit,boss
role=sys.argv[1] if len(sys.argv)>1 else 'fighter'
name='goblin_'+role
royal=role in boss.ranks
size=128 if royal else 64
if royal:kit=boss
bones={}
tiles={}
def bone(n,p,pivot):
 bones[n]=dict(name=n,pivot=pivot)
 if p:bones[n]['parent']=p
def cube(n,tag,xyz,dims):
 item=dict(origin=xyz,size=dims)
 bones[n].setdefault('cubes',[]).append(item)
 tiles.setdefault((tag,*dims),[]).append(item)
bone('root',None,[0,0,0])
bone('body','root',[0,7,0])
cube('body','coat',[-3.5,7,-2],[7,8,4])
cube('body','sash',[-1.5,5,-2.6],[3,4,1])
bone('socket_core','body',[0,12,-2])
bone('head','body',[0,15,-1])
cube('head','face',[-4,15,-4.5],[8,7,6])
cube('head','nose',[-1,16,-7.5],[2,2,3])
for s,h in [(-1,'r'),(1,'l')]:
 def box(n,t,x,y,z,w,a,d):cube(n,t,[s*x-w/2,y,z],[w,a,d])
 box('head','ear'+h,5.5,17,-2.5,3,3,1)
 box('head','tip'+h,8,19,-2.5,2,2,1)
 box('head','tusk',2,15.1,-5,1,2,1)
 arm='arm_'+h;hand='hand_'+h;leg='leg_'+h
 bone(arm,'body',[5*s,14,0]);box(arm,'arm',5,10,-1.5,3,4,3)
 bone(hand,arm,[5*s,10.5,0]);box(hand,'bracer',5,6.5,-1.5,3,4,3)
 box(arm,'pauldron',5,13,-2,4,2,4)
 bone(leg,'root',[1.6*s,7,0]);box(leg,'boot',1.6,0,-1.5,3,7,3)
bone('socket_weapon','hand_r',[-5,7.5,0])
if role=='fighter':
 cube('socket_weapon','grip',[-5.5,7, -.4],[1,1,4])
 cube('socket_weapon','hilt',[-5.5,5.5,-2.4],[1,4,1])
 cube('socket_weapon','blade',[-5.5,6.5,-10.4],[1,2,8])
 cube('socket_weapon','point',[-5.5,6.5,-12.4],[1,1,2])
 bone('socket_element','socket_weapon',[-5,7,-12.4])
 bone('shield','hand_l',[5,8,-1])
 cube('shield','shield',[2,5,-3.5],[7,7,2])
 cube('shield','boss',[4,7,-4.5],[3,3,1])
 cube('shield','foot',[3,4,-3.5],[5,1,2])
palette=dict(zip('abcdexyuvwIJKBTVRQPGHNOFZULM12345',
'283622 425334 617545 809452 a4b965 171711 f4c854 50242a 922f2e c74c34 232434 424552 636776 372326 59362b 805037 a56e3c da983e f9cf70 a6a4a0 d7d6bf 75634c a59565 e3d7a4 122028 27303c 96a2a6 a6b2ba 50382f 95584b 533b33 31242a 1c1721'.split()))
patterns={
'face':['ccddedcc','dcdcccdc','baaccaaa','xyxaaxyx','cbccccbc','bxxxxxxb','abbbbbba'],
'nose':['dd','bc'],'tusk':['O','N'],
'earl':['cdd','b22','bc4'],'tipl':['de','3c'],
'coat':['uuuvvvw','bRTuuub','cbRTbbc','bccRTcb','JIKJRRT','TBBQQBB','BTTQQTB','KIJIJIK'],
'sash':['uvu','wvv','vuv','uvu'],'arm':['JJJ','abb','ccb','bcd'],
'pauldron':['KHGK','JIIJ'],'bracer':['III','JKJ','TBT','bcb'],
'boot':['BTB','TTB','bcc','abb','TRT','BTB','BBB'],
'shield':['JKKKKKJ','KQTBTQJ','JTvTvBJ','JBTvTBJ','JTBTvBJ','KQTBTQJ','IJJIJJI'],
'boss':['KGK','GQJ','KJI'],'foot':['IJJJI'],'hilt':['P','R','R','P'],'blade':['G','H'],'point':['H'],'grip':['T']}
for k in ('ear','tip'):patterns[k+'r']=[row[::-1] for row in patterns[k+'l']]
base=dict(face='cccdcb',coat='bbccTB',nose='bccd',arm='bccc',pauldron='JKJK',bracer='JIK',boot='BTB',hilt='RQ',blade='KG',shield='JIK',sash='vuv',tusk='ON',point='HG',grip='TB',boss='GJK',foot='JI')
kit.equip(role,bone,cube,palette,patterns,base)
rng=random.Random(39)
atlas=Image.new('RGBA',(size,size));used=set()
for (k,w,h,d),items in sorted(tiles.items(),key=lambda pair:-sum(pair[0][2:])):
 W,H=2*(w+d),h+d
 u,v=next((x,y) for y in range(size+1-H) for x in range(size+1-W) if all((x+i,y+j) not in used for i in range(W) for j in range(H)))
 for item in items:item['uv']=[u,v]
 for j in range(H):
  for i in range(W):
   used.add((u+i,v+j))
   token=rng.choice(base.get(k,'bccd'))
   if j>=d and d<=i<d+w:token=patterns[k][j-d][i-d]
   elif k=='face' and j<d:token=rng.choice('dddecd')
   elif royal and d>=10 and h==3 and j>=d:
    token=('GJH'[j-d] if role!='king' else 'QIP'[j-d])
    if j==d+1 and i%5==2:token='D' if role=='king' else 'K'
   elif k=='blade':token='H' if j==d+1 else 'K' if j==d else 'G'
   elif k=='coat' and j>=d:token=rng.choice(['uvv','uuv','bcc','bcb','JIK','BTB','BTB','JIJ'][j-d])
   elif k=='boot' and j>=d:token=rng.choice(patterns[k][j-d])
   elif k=='bracer' and j>=d:token=rng.choice(patterns[k][j-d])
   atlas.putpixel((u+i,v+j),tuple(bytes.fromhex(palette[token])))
atlas.save(A/f'textures/entity/{name}.png')
def write(p,x):p.write_text(json.dumps(x,indent=2)+'\n')
desc=dict(identifier='geometry.'+name,texture_width=size,texture_height=size,visible_bounds_width=4,visible_bounds_height=4,visible_bounds_offset=[0,1,0])
if royal:desc.update(visible_bounds_width=8,visible_bounds_height=8,visible_bounds_offset=[0,1.5,0])
write(A/f'geo/{name}.geo.json',{'format_version':'1.12.0','minecraft:geometry':[dict(description=desc,bones=list(bones.values()))]})
print(len(bones),sum(map(len,tiles.values())),len(used))
meta=boss.metadata(role) if royal else json.loads((D.parent/role/'combat.json').read_text())
if role=='chieftain':meta['rank']='E+'
clips=meta['clips']
bank={}
# body pitch, twist, head pitch, right shoulder, wrist, guard, shield, stride, drop
guard=(8,-14,-4,-14,-21,-22,-16,9,-.25)
down=(0,0,0,0,-12,0,-8,0,0)
wind=(4,-34,-11,-102,-16,-12,-13,13,-.52)
hit=(15,22,-9,-27,17,16,-4,-17,-.42)
end=(20,32,-13,9,22,19,-3,-10,-.66)
poses=dict(attack=[(2,guard),(6,wind),(8,wind),(10,hit),(12,end),(15,end),(19,guard)],
 combo=[(2,guard),(6,wind),(8,hit),(10,end),(13,(9,39,-8,-48,19,-22,-8,-12,-.6)),(16,(13,-25,-7,-25,12,-16,-6,14,-.34)),(20,(6,-37,-2,-7,-6,-28,-18,10,-.38)),(27,guard)],
 block=[(2,guard),(4,(10,-24,-6,-4,-23,-46,34,14,-.45)),(6,(1,-18,3,16,-24,-40,29,11,-.67)),(10,(10,-22,-5,0,-14,-45,33,13,-.39)),(16,guard)],
 stagger=[(2,guard),(4,(-16,-23,14,16,-12,-18,4,12,-.43)),(12,guard)],
 heavy_stagger=[(2,guard),(6,(-37,22,22,27,3,30,8,19,-.7)),(13,(31,8,16,-9,0,0,3,12,-.8)),(22,guard)],
 spawn=[(2,(52,0,15,-16,-17,-13,-14,26,-2)),(13,(-9,12,-3,-12,-20,-22,0,9,0)),(20,guard)],
 death=[(2,guard),(6,(-19,16,18,23,0,26,0,8,-.46)),(16,down),(26,down)])
kit.motion(role,poses,guard,wind,hit,end)
def interpolate(keys,t):
 for (a,l),(b,r) in zip(keys,keys[1:]):
  if a<=t<=b:
   u=(t-a)/(b-a);u=u*u*(3-2*u)
   return [x+(y-x)*u for x,y in zip(l,r)]
def values(k,t,T):
 a=math.tau*t/T;c=math.cos(a);s=math.sin(a)
 if k in ('walk','run'):
  m=42 if k=='run' else 27
  p=(m*.32,7*s,-6,-m*.7*s,-14-6*c,m*.64*s,-13,m*s,-.3+.42*abs(s))
 elif k=='idle':p=(4+c,3*s,-2-2*c,-3+2*c,-11,2*c,-13,0,0)
 elif k=='combat':p=(8+2*c,-14+3*s,-4,-14+4*c,-21,-22,-16,9,-.25)
 else:p=interpolate(poses[k],t)
 x,y,h,r,w,l,f,g,d=p
 rot=dict(body=[x,y,0],head=[h,-y*.62,0],arm_r=[r,0,7],hand_r=[w,0,0],arm_l=[l,0,-6],hand_l=[f,0,0],leg_r=[g,0,0],leg_l=[-g,0,0])
 if k=='death':
  angle,drop=interpolate([(2,(0,0)),(7,(-12,0)),(16,(-87,3.1)),(19,(-90,3)),(26,(-90,3))],t)
  rot['root']=[angle,0,0];d=drop
 kit.adjust(role,k,t,rot)
 return rot,d
for k,c in clips.items():
 tracks={};T=c['ticks'];start=0 if c['loop'] else 2
 for t in range(start,T+1):
  key=f'{(t-start)/20:g}'
  rot,d=values(k,t,T)
  if role=='king' and k=='phase_transition':tracks.setdefault('crown',{}).setdefault('position',{})[key]=[0,round(5*math.sin(math.pi*(t-2)/48)**2,4),0]
  for n,v in rot.items():tracks.setdefault(n,{}).setdefault('rotation',{})[key]=[round(x,3) for x in v]
  tracks.setdefault('root',{}).setdefault('position',{})[key]=[0,round(d,4),0]
 for n in tracks:
  for channel,keys in tracks[n].items():
   if all(v==keys['0'] for v in keys.values()):tracks[n][channel]=keys['0']
 if royal:tracks['root']['scale']=[boss.scales[role]]*3
 if role=='chieftain':tracks['root']['scale']=[1.46]*3
 bank[k]=dict(loop=c['loop'],animation_length=(T-start)/20,bones=tracks)
bank['move']=bank['walk'];bank.setdefault('phase_transition',bank['spawn'])
write(A/f'animations/{name}.animation.json',dict(format_version='1.8.0',animations={'animation.'+name+'.'+k:v for k,v in bank.items()}))
write(D/('timing.json' if role=='fighter' else role+'.json'),dict(id=name,rank=meta['rank'],fps=20,blend_ticks=2,clips={k:{a:v for a,v in c.items() if a!='first'} for k,c in clips.items()}))
