def equip(role,bone,cube,palette,patterns,base):
 if role=='fighter':return
 colors={
 'scout':'37411e 596b2c 839543 9eae55 c8d870 84401c d67624 f4ae44',
 'archer':'172f26 274d35 447552 639664 88b76b 102e35 146461 329888',
 'assassin':'132624 244038 396052 52846a 7caa85 221930 462758 83509b',
 'shaman':'34351e 54562e 787d3b 98a34e c1cc71 113039 225858 469680',
 'chieftain':'24311a 394e25 53692f 748737 a8ad46 460f1c 891e25 c23d2c'}
 palette.update(zip('abcdeuvw',colors[role].split()))
 palette.update(m='3bd4b1',n='b2ffda',o='1c605d')
 def add(n,t,xyz,size,color,rows=None):
  base[t]=color
  patterns[t]=rows or [''.join(color[(i*3+j*5+i*j)%len(color)] for i in range(size[0])) for j in range(size[1])]
  cube(n,t,xyz,size)
 weapon='socket_weapon'
 def knife(n,x):
  add(n,'handle',[x-.5,7,-2],[1,1,4],'BT')
  add(n,'guard',[x-.5,6,-2.5],[1,3,1],'RQ')
  add(n,'edge',[x-.5,6.5,-6.5],[1,2,4],'KG')
  add(n,'barb',[x-.5,6.5,-8.5],[1,1,2],'H')
 if role in ('scout','assassin'):
  knife(weapon,-5);bone('socket_element',weapon,[-5,7,-8.5])
 if role=='scout':
  add('head','wrap',[-4.5,20,-5],[9,2,7],'vvw',['vvwvvuuvv','uvvvvuvwu'])
  add('head','tie',[3,20,2],[2,2,4],'uwv')
  add('head','tail',[4,21,5],[1,2,3],'wv')
  add('body','bag',[2,6.5,-3],[2,3,2],'TBV',['VV','BQ','TT'])
  patterns['pauldron']=['VRVT','TBBT'];base['pauldron']='TVB'
  patterns['coat'][4]='bbTRTbc'
 if role in ('archer','assassin'):
  add('head','hood',[-4.5,20,-5],[9,3,7],'uvv',['uvvvvvvvu','vvwvvvwvv','uuuvvvuuu'])
  add('head','fold',[-3.5,23,-3],[7,1,5],'vvw')
  for i in [-4.5,3.5]:add('head','flap',[i,15,-4.85],[1,5,2],'uv')
  patterns['pauldron']=['wvuw','uvvu'];base['pauldron']='uvv'
 if role=='assassin':
  knife('hand_l',5);bone('socket_offhand','hand_l',[5,7,-8.5])
  add('head','veil',[-4,15,-5.3],[8,2,2],'uuv',['uvvuuvvu','uIuIIuIu'])
  add('body','scarf',[-3,13,2],[4,1,6],'uvv')
  add('body','rag',[-4,12,6],[3,1,5],'vuw')
  patterns['coat']=['uvvvvvu','BBTvTBB','uuTBTuu','vuuTuvv','uuuIuuu','BBBRBBB','IIuuIII','uuuvuuu']
  palette['y']='88ffce'
 if role=='archer':
  bone('socket_element',weapon,[-5,7,-1])
  add(weapon,'bow',[-5.5,4,-3],[1,7,2],'VBT',['R','T','B','B','B','T','R'])
  for y in [1,11]:add(weapon,'limb',[-5.5,y,-2.5],[1,3,2],'VTV')
  for y in [0,14]:add(weapon,'notch',[-5.5,y,-1.5],[1,1,3],'RQ')
  add('body','quiver',[1,8,2],[4,8,3],'TBV')
  for j in range(2):
   add('body','shaft',[1.5+j*2,16,3],[1,2+j,1],'VR')
   add('body','feather',[1+j*2,18+j,3],[2,3,1],'NO',['OH','NO','TN'])
  bone('nock','hand_l',[5,7,0])
  for end,y in [('top',14.5),('bottom',.5)]:bone('string_'+end,weapon,[-5,y,1])
 if role=='shaman':
  bone('socket_element',weapon,[-5,19,-1])
  add(weapon,'staff',[-5.5,1,-1.8],[1,16,1],'BTV')
  add(weapon,'cup',[-7,16,-2.5],[4,1,3],'QR')
  for x in [-7,-4]:add(weapon,'fork',[x,17,-2],[1,3,1],'NO')
  add(weapon,'stone',[-6,17,-2.3],[2,4,2],'mom',['mm','nn','nm','om'])
  add('body','robe',[-4,4,-2.35],[8,5,5],'uvv',['uvvQQvvu','uvuwwuvu','uvuQQuvu','wvRvvRvw','uQQuuQQu'])
  add('head','skull',[-4,20,-5.1],[8,3,7],'NO',['NNNOONNN','ONBmmBNO','NONmmNON'])
  for x in [-5,3]:add('head','horn',[x,22,-3],[2,2,2],'ON')
  for x in [-6,5]:add('head','prong',[x,23,-3],[1,3,2],'NO')
  patterns['coat']=['OuvvvvO','cOuuuOc','ccOmOcc','bccnccb','uuuQ uuu'.replace(' ',''),'TBBQQBB','BTTQQTB','KIJIJIK']
  palette['y']='63f6c8'
 if role=='chieftain':
  bone('socket_element',weapon,[-5,7,-15])
  add(weapon,'haft',[-6,6.5,-14],[2,2,18],'BTTV')
  add(weapon,'hammer',[-8,4.5,-15],[6,6,5],'IJK',['KGGGGK','GJIIJG','GIQQIG','GIQQIG','GJIIJG','KGGGGK'])
  for y in [3.5,10.5]:add(weapon,'cap',[-8.5,y,-15.5],[7,1,6],'GRG')
  add('head','crown',[-4.5,20,-5],[9,2,7],'RQ',['PQQQwQQQP','RQRwuwRQR'])
  for x in [-4.5,-1,2.5]:add('head','tooth',[x,22,-5],[2,2,2],'QP')
  add('head','spire',[-.5,24,-5],[1,1,2],'P')
  for x in [-6.5,4.5]:add('head','horn',[x,21,-2],[2,2,3],'ON')
  for x in [-7.5,6.5]:add('head','pointed',[x,22,-2],[1,3,2],'NO')
  for x,n in [(-8,'arm_r'),(3,'arm_l')]:
   add(n,'plate',[x,12.8,-2.55],[5,3,5],'IJK',['KGGGK','QJwJQ','RRQRR'])
   for i in [1,3]:add(n,'spike',[x+i,15.8,-1],[1,2,1],'ON')
  add('body','cape',[-4.5,4,2],[9,11,1],'uvv',['uvvwwvvvu']*8+['uvvQQvvvu','wQwvvv wQw'.replace(' ',''),'QuuuuuuuQ'])
  add('body','breast',[-4,9,-2.4],[8,5,5],'IJK',['QQJJJJQQ','JKRKKRKJ','IJKQQKJI','IIJwwJII','RRRRRRRR'])
  add('hand_l','cuff',[3,8,-2],[4,2,4],'RQ')

def motion(role,p,g,w,h,end):
 if role=='fighter':return
 def cue(name,T,*frames):p[name]=[(2,g),*frames,(T,g)]
 stab=(23,-8,-13,-42,18,28,-2,-24,-.7)
 low=(32,-28,-16,27,-46,-45,16,24,-1)
 if role=='scout':
  cue('attack',13,(4,low),(6,stab),(8,end))
  cue('withdraw',16,(6,(16,32,-10,-46,18,37,-25,41,-.4)),(10,low))
 if role=='assassin':
  left=(15,-25,-9,10,-5,-32,12,18,-.7)
  cue('attack',18,(6,low),(9,stab),(12,end))
  cue('flurry',23,(4,w),(6,h),(9,(6,28,0,15,4,-98,-16,-8,-.6)),(11,left),(14,low),(16,stab),(18,end))
  cue('evade',14,(5,(51,-21,-16,31,-24,17,-31,31,-1.4)),(9,low))
 if role=='archer':
  aim=(3,21,-2,-85,82,-61,41,9,-.25)
  draw=(1,26,-2,-90,89,-34,-51,12,-.31)
  cue('attack',31,(7,aim),(15,draw),(18,draw),(19,(3,22,-3,-86,88,12,-87,14,-.2)),(22,aim))
  cue('reposition',18,(7,(16,27,-9,-29,24,-39,21,34,-.9)),(12,aim))
 if role=='shaman':
  high=(-13,-23,13,-73,86,-106,0,14,-.45)
  cue('attack',32,(13,high),(18,high),(20,(21,23,-13,-46,55,-78,3,-9,-.5)),(24,h))
  cue('ward',40,(10,(22,0,-7,-4,-8,-19,-17,21,-.8)),(22,high),(31,high))
 if role=='chieftain':
  rise=(-14,-27,14,-103,8,-43,20,13,-.67)
  slam=(24,8,-18,-13,3,16,-5,-19,-.75)
  cue('attack',39,(13,rise),(18,rise),(22,slam),(28,slam),(34,end))
  cue('cleave',46,(10,rise),(15,h),(19,end),(25,(2,50,0,-61,27,25,-5,-10,-.6)),(29,(11,-38,-8,-27,14,-33,3,17,-.7)),(36,low))
  cue('command',34,(12,(-16,11,19,-19,6,-146,-12,17,-.5)),(17,(-19,12,26,-26,4,-162,0,16,-.3)),(22,(18,-18,-9,-8,4,-88,12,-13,-.7)))

def adjust(role,k,t,rot):
 if role=='archer':
  if k=='attack':
   weight=max(0,min(1,(t-2)/5,(31-t)/9))
   rot['arm_r'][1]=-18*weight;rot['arm_l'][1]=58*weight;rot['arm_l'][2]=-47*weight
   rot['hand_l'][1]=32
  elif k!='death':rot['hand_r'][0]=-rot['arm_r'][0]
 if role=='assassin':rot['body'][0]+=6
 if role=='shaman' and k in ('walk','run','combat','idle'):rot['hand_r'][0]=-rot['arm_r'][0]
