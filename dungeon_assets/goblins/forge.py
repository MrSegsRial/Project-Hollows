"""Blender 4.3.2 -b -t 2 -P forge.py -- fighter"""
import bpy as b, os,sys,json,math,numpy as np
from mathutils import Vector as V,Quaternion
from pathlib import Path
from math import sin,cos,pi
R=sys.argv[sys.argv.index('--')+1]
D=Path(__file__).resolve().parent/R;D.mkdir(exist_ok=True);os.chdir(D)
b.ops.wm.read_factory_settings(use_empty=True)
chief=R=='chieftain'
rank,size,skin,dye=dict(fighter=('F+',1,'586541','732524'),scout=('F',.87,'91a649','c67223'),archer=('F+',.97,'63875c','237371'),assassin=('E',.99,'508071','563468'),shaman=('E+',1.04,'78853c','206466'),chieftain=('D–E+',1.4,'506b37','871b25'))[R]
palette=[skin,'37222a','e0c48c','ef842a','211b23','54392e','383942','b4b6b7','a17648',dye,'986146','45e7d8']
verts=[];faces=[];colors=[];weights=[];bones={}
def bone(n,parent,a,z):
 bones[n]=parent,V(a)*size,V(z)*size
 return n
def push(n,points,w):
 verts.extend(points);weights.extend([w or {n:1}]*len(points))
def tube(n,rows,c,N=8,edge=None,axis=None):
 # ring centers, radii and vertex weights
 if chief:N+=2
 if axis is None:u,v=V((1,0,0)),V((0,1,0))
 else:
  d=axis.normalized();u=d.cross(V((0,1,0)) if abs(d.y)<.94 else V((1,0,0))).normalized();v=d.cross(u)
 start=len(verts)
 for j,(x,y,z,r,h,*w) in enumerate(rows):
  p=V((x,y,z));ix=len(verts)
  push(n,[p+u*r*sin(2*pi*i/N)-v*h*cos(2*pi*i/N) for i in range(N)],w[0] if w else None)
  if j:
   for i in range(N):
    a=ix+i;d=ix+(i+1)%N;faces.append((a-N,d-N,d,a));colors.append(edge if edge!=None and j==len(rows)-1 else c)
 faces.extend([tuple(reversed(range(start,start+N))),tuple(range(ix,ix+N))]);colors.extend([c,c])
def rod(n,a,z,r,c,r2=None,N=5):
 d=V(z)-V(a);r2=r if r2==None else r2
 tube(n,[(*a,r,r),(*z,r2,r2)],c,N,axis=d)
def oval(n,x,y,z,r,d,h,c,N=8):
 tube(n,[(x,y,z+h*t,r*w,d*w) for t,w in [(-1,.29),(-.34,1),(.42,.96),(1,.36)]],c,N)
def spike(n,a,z,r,c):rod(n,a,z,r,c,.001)
root=bone('root',None,(0,0,0),(0,0,.1))
hip=bone('pelvis',root,(0,0,.46),(0,0,.61))
body=bone('body',hip,(0,0,.61),(0,-.03,.92))
head=bone('head',body,(0,-.04,.92),(0,-.1,1.25))
jaw=bone('jaw',head,(0,-.161,1.048),(0,-.307,.997))
bone('socket_core',body,(0,-.19,.84),(0,-.25,.84))
tube(body,[(0,0,.435,.13,.094,{hip:1}),(0,0,.57,.19,.126,{hip:.8,body:.2}),(0,0,.68,.146,.11,{hip:.31,body:.69}),(0,-.022,.821,.22,.143),(0,-.025,.902,.235,.117),(0,-.046,.98,.11,.09),(0,-.077,1.08,.107,.1,{head:.76,body:.24})],0,12)
tube(hip,[(0,0,.386,.23,.173),(0,0,.514,.201,.152),(0,0,.613,.17,.138)],5,10)
tube(hip,[(0,0,.542,.207,.16),(0,0,.608,.197,.149),(0,0,.622,.187,.147)],4,12,8)
oval(hip,0,-.166,.579,.055,.021,.044,8,6)
tube(hip,[(0,-.173,.29,.017,.018),(0,-.159,.363,.098,.03),(0,-.132,.547,.092,.042)],9,6)
tube(head,[(0,-.159,.969,.09,.102),(0,-.156,1.056,.153,.168),(0,-.129,1.153,.203,.169),(0,-.109,1.264,.199,.169),(0,-.084,1.356,.13,.126),(0,-.078,1.385,.071,.073)],0,14)
oval(jaw,0,-.236,1.014,.136,.124,.067,0)
oval(head,0,-.317,1.061,.13,.053,.021,1)
tube(head,[(0,-.33,1.084,.036,.044),(0,-.353,1.118,.064,.078),(0,-.274,1.23,.024,.035)],0,7)
for s,L in [(1,'_r'),(-1,'_l')]:
 def P(x,y,z):return (s*x,y,z)
 def J(n,p,a,z):return bone(n+L,p,P(*a),P(*z))
 def T(n,rows,*args):tube(n,[(s*x,y,z,*a) for x,y,z,*a in rows],*args)
 def line(n,a,z,*args):rod(n,P(*a),P(*z),*args)
 def ball(n,x,*args):oval(n,s*x,*args)
 ear=J('ear',head,(.158,-.108,1.16),(.419,.002,1.335))
 T(ear,[(.147,-.078,1.089,.033,.036),(.214,-.077,1.18,.083,.046),(.301,-.044,1.262,.088,.033),(.431,.042,1.294,.002,.002)],0,7)
 T(ear,[(.216,-.116,1.145,.009,.01),(.276,-.093,1.219,.043,.017),(.379,-.024,1.273,.003,.003)],10,5)
 ball(ear,.245,-.11,1.151,.015,.014,.024,8,5)
 ball(head,.088,-.278,1.164,.063,.034,.029,4)
 ball(head,.086,-.299,1.162,.037,.023,.015,3)
 ball(head,.077,-.322,1.163,.005,.004,.012,4,5)
 line(head,(.013,-.331,1.164),(.192,-.236,1.24),.029,0,.038,7)
 line(head,(.04,-.316,1.135),(.193,-.218,1.135),.013,0,.039)
 line(head,(.171,-.241,1.128),(.108,-.307,1.044),.032,0,.009)
 line(jaw,(.055,-.334,1.046),(.071,-.36,1.079),.011,2,.001)
 ball(head,.041,-.385,1.11,.013,.008,.008,1,5)
 line(jaw,(.087,-.326,1.025),(.131,-.364,1.128),.022,2,.002)
 line(head,(.044,-.343,1.082),(.045,-.355,1.046),.011,2,.001)
 thigh=J('thigh',hip,(.116,0,.493),(.203,-.078,.283))
 leg=J('shin',thigh,(.203,-.078,.283),(.219,.034,.102))
 foot=J('foot',leg,(.219,.034,.102),(.232,-.153,.045))
 T(thigh,[(.208,-.061,.235,.071,.063,{leg:.84,thigh:.16}),(.205,-.077,.285,.078,.081,{leg:.48,thigh:.52}),(.175,-.042,.381,.102,.094),(.115,0,.505,.107,.115,{hip:.43,thigh:.57})],0)
 T(leg,[(.218,.021,.056,.064,.079),(.216,.013,.173,.074,.07),(.204,-.035,.25,.088,.092),(.201,-.057,.279,.086,.083)],5,8,10)
 T(foot,[(.226,-.048,.005,.092,.155),(.226,-.058,.028,.096,.161),(.224,-.074,.074,.093,.147),(.22,.001,.134,.063,.083)],4,8)
 arm=J('upper',body,(.207,-.028,.871),(.347,.009,.653))
 fore=J('elbow',arm,(.347,.009,.653),(.391,-.201,.552))
 hand=J('hand',fore,(.391,-.201,.552),(.399,-.286,.523))
 J('socket_weapon',hand,(.4,-.26,.54),(.4,-.33,.605))
 T(arm,[(.35,-.034,.615,.067,.076,{fore:.81,arm:.19}),(.343,.009,.662,.076,.077,{fore:.4,arm:.6}),(.293,-.004,.78,.087,.097),(.228,-.022,.892,.104,.097),(.202,-.026,.949,.063,.079,{body:.46,arm:.54})],0,8)
 line(fore,(.34,.018,.66),(.392,-.222,.541),.077,0,.053,8)
 line(fore,(.364,-.066,.621),(.391,-.197,.55),.086,5,.062,8)
 line(fore,(.383,-.158,.572),(.39,-.188,.555),.075,8,.07,8)
 ball(hand,.4,-.257,.533,.068,.081,.073,0,7)
 for j in range(3):line(hand,(.437,-.279,.49+.033*j),(.392,-.337,.495+.033*j),.019,0,.016)
 ball(hand,.353,-.293,.552,.029,.04,.029,0,5)
# kit
rod(body,(-.18,-.109,.9),(.142,-.122,.615),.044,5,.035,6)
oval(body,-.028,-.172,.765,.037,.018,.043,8,6)
tube(body,[(0,-.043,.87,.202,.156),(0,-.047,.937,.172,.139),(0,-.062,.975,.148,.123)],9,10)
def sword(L,length):
 s=1 if L=='_r' else -1;n='hand'+L
 a=V((s*.402,-.26,.538));d=V((s*.31,-.57,.76)).normalized();w=V((.93*s,.12,-.29)).normalized()
 rod(n,a-d*.166,a+d*.147,.024,5)
 rod(n,a-d*.163,a-d*.134,.039,8)
 h=a+d*.117
 rod(n,h-w*.114,h+w*.114,.021,8)
 tube(n,[(*h,.029,.018),(*(h+d*length*.68),.067,.021),(*(h+d*length),.002,.002)],7,4,7,d)
 colors[-4]=6;colors[-8]=6
 bone('tip'+L,n,h+d*length,h+d*(length+.04))
def crest():
 for j in range(4):
  spike(head,(0,-.225+j*.072,1.329),(0,-.155+j*.111,1.51-.028*j),.066,9)
def pad(s):
 tube('upper'+s,[(.25 if s=='_r' else -.25,-.03,.796,.133,.132),(.241 if s=='_r' else -.241,-.02,.832,.141,.141),(.22 if s=='_r' else -.22,-.02,.951,.101,.111),(.22 if s=='_r' else -.22,-.02,.979,.06,.061)],6,9,8)
if R=='fighter':
 sword('_r',.68);pad('_l')
 for r,y,c in [(.23,-.378,5),(.234,-.412,6),(.211,-.429,5),(.083,-.445,6),(.061,-.465,7)]:
  rod('hand_l',(-.407,y+.039,.594),(-.407,y,.594),r,c,r,9)
 rod('hand_l',(-.407,-.266,.594),(-.407,-.36,.594),.036,4)
exec((D.parent/"kits.py").read_text())
exec((D.parent/"feral.py").read_text())
exec((D.parent/"rig.py").read_text())
