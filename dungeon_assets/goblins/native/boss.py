"""Ashjaw officer equipment and server-tick choreography."""
import json,math
from pathlib import Path
ranks=dict(warrior='F',champion='F+',veteran='E',king='D')
scales=dict(warrior=1.12,champion=1.23,veteran=1.32,king=1.83)
def equip(role,bone,cube,palette,patterns,base):
 i=list(ranks).index(role)
 king=i==3
 palette.update(zip('uvwJKG',[
 '411b16 973420 eb6929 443637 846252 d59f6c',
 '102444 225498 51abc1 29374a 506588 b3ccdf',
 '24151e 762232 cc4334 36363a 746966 b39d85',
 '260c30 681655 bb3574 261b36 533762 a47760'][i].split()))
 palette.update(S='1c8e88',D='66ffda',Y='fff192')
 patterns['coat']=['vPJKJPv','QIKGKIR','JKJQJKJ','IJKJKJI','RQQPQQR','TBBQQBB','BTTQQTB','KIJIJIK']
 patterns['sash']=['vwv','vQv','uPu','uvu']
 def add(parent,origin,dims,mat,rows=None):
  tag='kit'+str(len(base))
  base[tag]=mat
  w,h,d=dims
  patterns[tag]=rows or [''.join(mat[(x+y*3)%len(mat)] for x in range(w)) for y in range(h)]
  cube(parent,tag,origin,dims)
 W='socket_weapon'
 add(W,[-5.5,7,-3],[1,1,7],'BT')
 add(W,[-6,6.5,3],[2,2,2],'RQ' if not king else 'QP')
 add(W,[-6,4.5,-4],[2,6,1],'RJQ' if i<2 else 'QP')
 length=[10,11,13,17][i]
 add(W,[-6,6,-4-length],[2,3,length],'KG' if not king else 'IRI',['HG','JK','HH'] if not king else ['PQ','SD','PQ'])
 add(W,[-6,6,-6-length],[2,2,2],'GH' if not king else 'QP')
 bone('socket_element',W,[-5,7,-6-length])
 bone('socket_edge',W,[-5,7,-4])
 for s,l in [(-1,'r'),(1,'l')]:
  if i!=2:add('leg_'+l,[3*s/2-1.5,1,-2],[3,3,1],'JK',['KGK','JQJ','IJI'])
  add('arm_'+l,[5.5*s-2,12,-2.25],[4,2,1],'JK',['KJGK','RIIR'])
  if i:
   add('arm_'+l,[5.5*s-2.5,14,-2.5],[5,2,5],'JK' if i<3 else 'RQ',['KKGKK','QJJJQ'])
   if i!=2:add('head',[4.5*s-.5,16,-4.8],[1,4,2],'JKR')
  if i>=2:
   add('arm_'+l,[6*s-1,16,-1],[2,2 if king else 1,2],'QP' if king else 'GK')
   add('body',[2.5*s-1,5,-2.4],[2,4,1],'JI',['RQ','KJ','JK','RQ'])
 if i==0:
  add('head',[-4,20,-4.65],[8,2,1],'uv',['vvwwwvvv','uuRQQRuu'])
  add('head',[3,19,1],[2,2,4],'uvw')
  add('head',[3,17,4],[2,3,1],'uv')
 if i==1:
  add('head',[-4.5,20,-5],[9,3,7],'JK',['KKKGGGKKK','JJJKQKJJJ','RQQQPQQQR'])
  add('head',[-1,23,-3],[2,2,6],'vw')
  bone('shield','hand_l',[5,8,-1])
  bone('socket_bash','shield',[5,8,-5])
  add('shield',[1.5,3,-4],[8,11,2],'JK',['KGGGGGGK','JQvvvvQJ','JvvPPvvJ','JvQPPQvJ','JvPwwPvJ','JvvPPvvJ','JvvPPvvJ','JvvPPvvJ','JuvPPvuJ','JQuvvuQJ','IJJKKJJI'])
  add('shield',[4,7,-5],[3,3,1],'GQ',['KQK','QPQ','KQK'])
  add('shield',[2.5,2,-4],[6,1,2],'IJ')
 if i==2:
  patterns['face']=['ccdd2dcc','dcdcc2dc','baaccBaa','xyxa22xx','cbcc2cbc','bxx2xxxb','abb2bbba']
  add('head',[-4,20,-4.7],[8,2,1],'uv',['uuv2v2vv','vvuuv2uu'])
  add('head',[-1,22,-2],[2,3,2],'IJK')
  add('head',[-1,24,-1],[2,2,5],'uvv')
  add('head',[-1,21,3],[2,3,2],'uv')
  add('arm_l',[4,13,-3],[4,3,1],'JK',['KGKK','JBGJ','BJJK'])
  add('hand_l',[4,7,-2],[3,3,1],'KJ',['RKR','KIK','RKR'])
  add(W,[-6,9,-9],[2,1,4],'KJ')
  add(W,[-6,9,-16],[2,1,5],'GK')
  bone('socket_parry','hand_l',[5,8,-2])
 if king:regalia(add,bone,W)

# Each beat is a contact tick and pose. Non-contact cues are declared separately.
moves={
 'warrior':{'attack':(25,[(13,'cut')]),'combo':(35,[(12,'cut'),(23,'back')]),'overhead':(36,[(21,'slam')]),'block':(20,[])},
 'champion':{'attack':(27,[(14,'cut')]),'bash':(24,[(11,'bash')]),'counter':(31,[(18,'back')]),'combo':(49,[(11,'bash'),(22,'cut'),(35,'slam')]),'block':(23,[])},
 'veteran':{'attack':(22,[(10,'thrust')]),'feint':(34,[(22,'back')]),'parry':(17,[]),'riposte':(24,[(13,'thrust')]),'chain':(49,[(10,'cut'),(18,'back'),(26,'thrust'),(37,'slam')])},
 'king':{'attack':(34,[(18,'cut')]),'edict':(56,[(15,'cut'),(28,'back'),(41,'slam')]),'bulwark':(28,[]),'quake':(46,[(26,'slam')]),'phase_transition':(50,[]),'onslaught':(62,[(11,'thrust'),(20,'cut'),(29,'back'),(38,'cut'),(49,'slam')]),'reversal':(32,[(17,'back')]),'execution':(86,[(18,'cut'),(30,'back'),(43,'thrust'),(66,'slam')])}}
events={'block':dict(guard=5,release=13),'parry':dict(parry=5,release=8),'counter':dict(guard=5,release=10),'riposte':dict(parry=4,release=7),'feint':dict(false_start=9,cancel=12),'bulwark':dict(guard=7,release=19),'quake':dict(ground=26,ring=30),'phase_transition':dict(crown=16,roar=28,phase_two=46),'reversal':dict(guard=5,release=10),'execution':dict(mark=9,lift=51,ground=66,ring=70,outer_ring=76)}
def metadata(role):
 clips=json.loads(Path(__file__).with_name('timing.json').read_text())['clips']
 for k in ['attack','combo','block']:del clips[k]
 for k,(T,beats) in moves[role].items():
  ticks=[a for a,b in beats]
  e=events.get(k,{})
  clips[k]=dict(ticks=T,loop=False,physical=ticks,events=e,telegraph=[0,ticks[0]-2 if ticks else min(e.values())-1],recovery=[ticks[-1]+4 if ticks else e.get('release',46),T],contacts=[dict(tick=a,pose=b,socket='socket_bash' if b=='bash' else 'socket_element') for a,b in beats])
 return dict(rank=ranks[role],clips=clips)
# pitch, yaw, gaze, sword shoulder and elbow, off arm and elbow, stride, height
poses={
 'cut':(13,17,-8,-31,18,11,-6,-17,-.48),
 'back':(9,-24,-7,-26,14,-19,6,16,-.32),
 'thrust':(19,26,-13,-76,57,32,-6,-24,-.72),
 'bash':(17,-28,-10,12,-35,-83,62,22,-.68),
 'slam':(23,13,-14,-21,13,16,-12,-20,-.86),
 'raise':(-13,-23,8,-135,-21,-45,-3,15,.16),
 'coil':(1,-47,-7,-62,-10,-12,2,14,-.65),
 'cross':(7,48,-9,-52,17,-26,3,-14,-.58),
 'brace':(12,-26,-6,-8,-56,-51,39,16,-.7),
 'catch':(3,21,-8,-53,-13,-41,18,-11,-.3),
 'lure':(7,-5,1,-31,9,-11,2,6,-.16)}
def motion(role,out,guard,*unused):
 for k,(T,beats) in moves[role].items():
  keys={2:guard,T:guard}
  if k in ('block','counter','bulwark','parry','riposte','reversal'):
   e=events[k];a=e.get('guard',e.get('parry'))
   keys[a]=poses['catch' if 'parry' in e or role=='warrior' else 'brace']
   keys[e['release']]=keys[a]
  if k=='feint':keys.update({6:poses['coil'],9:poses['lure'],12:guard})
  if k=='phase_transition':
   keys.update({10:(39,0,25,0,0,0,0,16,-2),16:(31,0,-12,-15,0,0,0,15,-1.7),28:(-15,0,-23,-115,-20,-134,-10,12,.4),36:poses['raise'],46:poses['coil']})
  if k=='execution':keys.update({51:poses['raise'],57:(-11,-8,-14,-149,-9,-125,5,18,2.4)})
  for a,b in beats:
   wind=poses[dict(cut='coil',back='cross',thrust='coil',slam='raise',bash='brace')[b]]
   start=max(max(x for x in keys if x<a)+1,a-(10 if b=='slam' else 7))
   keys[start]=wind
   keys[a-(4 if b=='slam' else 3)]=wind
   keys[a]=list(poses[b])
   if b=='slam' and role=='king':keys[a][4]=-6
   p=list(keys[a]);p[1]+=(-15 if b in ('back','bash') else 13);p[0]+=3;p[-1]-=.1
   if b=='slam':p[4]-=4
   keys[a+2]=p
   if a==beats[-1][0]:keys[a+4]=p
  out[k]=sorted(keys.items())
def adjust(role,k,t,rot):
 x,y,_=rot['body']
 if k in moves[role]:
  rot['hand_r'][1]=round(-.80*y-9*min(1,(t-2)/4,(moves[role][k][0]-t)/4),2)
  if k in ('parry','riposte','block') and role!='champion':
   rot['hand_r'][1]+=min(1,max(0,(t-2)/2),max(0,(events[k]['release']+3-t)/3))*-56
  if role=='champion':rot['shield']=[0,0,0]
 if role=='king':
  rot['mantle']=[-14-x*.55,0,-y*.14]
  rot['crown']=[0,0,0]
  if k=='phase_transition':
   lift=math.sin(math.pi*(t-2)/48)**2
   rot['crown']=[-12*lift,360*(t-2)/48,0]
   rot['arm_l'][2]=-6-55*lift
  if k in ('execution','onslaught','reversal'):
   rot['mantle'][0]-=14*math.sin(math.pi*(t-2)/(moves[role][k][0]-2))

def regalia(add,bone,W):
 bone('mantle','body',[0,15,2])
 bone('crown','head',[0,22,-1.5])
 bone('socket_crown','crown',[0,27,-5])
 bone('socket_ring','root',[0,0,0])
 add('mantle',[-5,3,2],[10,12,1],'uvv',['RQQQQQQQQR','QvvvvvvvvQ','RuvvwwvvuR','RuvQvvQvuR','RuvQvvQvuR','RuvvQQvvuR','RuvvQQvvuR','RuvQvvQvuR','RuvvQQvvuR','QuvvvvvvuQ','uQvvvvvvQu','uuQQQQQQuu'])
 add('crown',[-5,20,-5.5],[10,3,8],'RQPPQ',['QPPPPPPPPQ','RQRQSSQRQR','QPPPPPPPPQ'])
 add('crown',[-1,21,-6],[2,3,1],'SD',['SS','DD','SS'])
 add('crown',[-1,23,-5.5],[2,5,2],'PQ',['YY','PP','QP','SQ','QQ'])
 add('body',[-2,10,-3],[4,5,1],'KJ',['QPPQ','QSSQ','SDDS','QSSQ','RQQR'])
 add('body',[-2,4,-3.1],[4,6,1],'uv',['QPPQ','RvvR','uQQu','uQQu','vwwv','uPPu'])
 for s,l in [(-1,'r'),(1,'l')]:
  add('crown',[4*s-1,23,-5.5],[2,4,2],'QP')
  add('crown',[4*s-1,23,.5],[2,3,2],'RQ')
  add('crown',[5.5*s-.5,23,-4.5],[1,3,1],'PY')
  add('head',[2*s-.5,16,-5.4],[1,2,1],'FY')
  add('arm_'+l,[6*s-3,13,-3],[6,3,6],'KJR',['RQPPQR','JKSSKJ','QRRRRQ'])
  add('arm_'+l,[8*s-1,16,-1.5],[2,3,2],'QP')
  add('hand_'+l,[5*s-2,7,-2],[4,3,4],'JRQ',['QPPQ','JSSJ','RQQR'])
  add('leg_'+l,[1.65*s-1.5,0,-2.5],[3,2,4],'IJQ',['RQR','III'])
  add('mantle',[4*s-1,2,2.1],[2,7,1],'RQ')
  add(W,[-6,7+s*3-1,-21],[2,3,6],'KGQ',['QKKKJQ','RJKJKR','QKKKJQ'])
  add(W,[-6.5,7+s*5-1,-22],[3,2,8],'RQ',['QPPPPPPQ','RQQQQQQR'])
  add(W,[-6,7+s*6,-21],[2,1,6],'GH')
 add(W,[-6.5,5.5,-19],[3,4,4],'QS',['QPQ','SDS','SDS','QPQ'])
 add(W,[-7,6,-20],[4,3,3],'SD',['QPQQ','SDDS','QPQQ'])
 for z in [-8,-12]:
  add(W,[-6.5,5.5,z],[3,4,1],'PQ')
