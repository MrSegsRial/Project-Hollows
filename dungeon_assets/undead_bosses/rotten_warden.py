scale=1.91;radius=.74;slam=9
pal.update(a='473632',b='76633b',c='9a934a',d='b1b963')
frame(14,12,13,6,'322121 542529 97332a','abc','abb')
rest=(16,-12,-17,-18,-32,-14,14,-.85,0)
box(B,0,16,-4,15,8,9,'IJR')
box(B,0,11,-4.5,13,6,8,'abb')
box(B,0,21,1,13,7,6,'JK')
box(H,0,Y+6,-5.5,10,3,10,'JIR')
box(H,0,Y,-6,8,4,2,'IJ','RKKJJKJR KXKXXKXK JXJXXJXJ RKJJJJKR')
for s,h in [(-1,'r'),(1,'l')]:
 x=s*X
 box('arm_'+h,x,U-2,-4,8,5,8,'IJR','RKJJJKJR JJIRRIJJ IJRKKRJI JIIJJIIJ RRKJJJRR')
 box('hand_'+h,x,V+1,-3.5,7,4,7,'JR')
 box('leg_'+h,s*3.5,4,-4,7,6,8,'IJ')
 box('leg_'+h,s*3.5,2,-4.3,7,2,1,'JR')
 for j in range(3):
  box('arm_'+h,x+2*j-2,U+3,-1,2,2+j,2,'KG')
  box(B,s*4,17+j*2,-4.4,5,1,1,'G')
  box(B,s*(j+1)*2,7+j,-4,2,5,1,'uv')
  if s>0:box(L,X+j*2-2,V-3,-4,1,4,2,'G')
 for j in range(6):
  box(B,s*(j+1),16+j,-5,1,2,1,'KG')
  box(B,s*(j+1),15+j,-5.3,2,1,1,'IJ')
bone('chain',B,6,14,0)
for j in range(5):
 box('chain',7,12-2*j,-1,1+j%2,2,2-j%2,'JK')
box('chain',7,1,-2,4,3,4,'IJR')
box(W,-X,V-1,-24,2,2,32,'TB')
box(W,-X,V-5,-29,10,10,10,'IJR')
for z in (-29,-25,-21):
 box(W,-X,V-5.5,z,11,11,1,'KR')
 for s in [-1,1]:
  box(W,-X+s*6,V-1,z,2,2,2,'KG')
  box(W,-X,V+s*6-1,z,2,2,2,'KG')
box(W,-X,V-2,-32,4,4,3,'KG')
bone(E,W,-X,V,-25)
strike('smash',50,[(28,'slam')])
strike('sweep',47,[(23,'sweep')])
strike('seize',44,[(17,'left')],dict(release=31))
strike('charge',45,[(25,'thrust')],dict(rush=11,stop=27),[(10,(32,-21,-11,-20,-18,0,31,-2,0))])
strike('rupture',69,[(24,'sweep'),(44,'slam')],dict(wave=47,echo=53))
extra=dict(rings_blocks=[3,5])
def adjust(rot,k,t,T):
 rot['chain']=[17*math.sin(math.tau*t/T),0,rot['body'][1]*.25]
 if k=='charge' and 10<t<26:
  rot['leg_r'][0]=32*math.sin(math.tau*(t-10)/8)
  rot['leg_l'][0]=-rot['leg_r'][0]
