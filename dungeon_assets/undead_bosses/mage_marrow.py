scale=1.18;radius=.2
frame(8,12,12,2,'251233 51246b 9745ad',plate='uvv')
mantle(21)
rest=(3,5,-18,18,-43,-32,4,0,0)
box(H,0,Y+6,-5.5,10,3,9,'uv','uwvwwwwvwu RQQQmmQQQR vwwvSSvwwv')
box(B,0,3,-3.4,4,19,1,'uv','QRRQ vQQv QmmQ wSSw uQQu vRRv vwwv vvvv uuuu uvvu vwwv wQQw vRRv uvvu vwwv uvvu uwwu RQQR vwwv')
for s,h in [(-1,'r'),(1,'l')]:
 box(H,4*s,Y+9,-3,2,4,2,'cb')
 box(H,5*s,Y+12,-3,1,3,2,'dc')
 box('arm_'+h,5*s,U-4,-2,5,6,4,'uv')
 box('hand_'+h,5*s,V+1,-2,4,4,4,'vw')
 for j in range(3):
  box(B,s*(j+2),j+2,-3+j,2,13-j,5,'uvv')
  box(B,s*(j+1),Y-j-2,-3.6,1,2,1,'QR')
  box('arm_'+h,s*(5+j),U+2,-2,1,4-j,2,'bc')
 for j in range(3):
  n=h+str(j);bone(n,B,0,Y,0)
  x=s*(10+j)
  box(n,x,17+6*j,-1,1,4,1,'cc')
  for dy in [0,4]:box(n,x,17+6*j+dy,-1,2,1,2,'bd')
box(W,-X,V-10,-2,2,28,2,'BR')
for y in [6,11,24,29]:box(W,-X,y,-2.5,3,2,3,'RQ')
for s in [-1,1]:
 box(W,-X+s*2,29,-2,1,7,2,'bc')
 box(W,-X+s*3,34,-2,1,4,2,'cd')
box(W,-X,31,-2.5,3,4,3,'Sm','SmS mnm mnm SmS')
bone('socket_projectile',W,-X,33,-3)
extra=dict(spells={})
for j,(name,t,rad) in enumerate([('lance',18,.28),('barrier',23,2.8),('blight',34,4),('summon',41,1),('repel',10,2.5)]):
 start=t//3
 hold=(-4,10,-52,52,-85-j*9,-15,9,.4,0)
 release=[(12,19,-54,27,-91,0,-15,-.4,0),(2,0,-60,60,-83,-10,8,0,18),(24,0,-17,17,-18,0,13,-1.8,0),(-16,0,-96,97,-141,-8,5,1,0),(8,-21,-18,18,-106,0,15,-1,0)][j]
 act(name,t+15,[(start+1,hold),(t-3,hold),(t,release),(t+5,release)],events=dict(cast=start,channel=start+2,release=t))
 extra['spells'][name]=dict(radius_blocks=rad,origin=['socket_projectile',L,'socket_ground','socket_ground','socket_core'][j])
def adjust(rot,k,t,T):
 rot['hand_r'][0]=-rot['body'][0]+(-rot['arm_r'][0] if k not in actions else rot['hand_r'][0])
 rot['arm_r'][2]=0
 for s in 'rl':
  for j in range(3):
   a=math.tau*t/T+j
   rot[s+str(j)]=[10*math.sin(a),24*math.cos(a),8*math.sin(a)]
