jab=pose(21,-23,-69,24,51,.069)
if R=='scout':
 action('attack',13,[(0,rest),(4,pose(24,32,27,-31,19,.086)),(6,jab),(8,cut),(13,rest)],[6],{},8)
 action('withdraw',16,[(0,rest),(6,pose(11,38,31,-24,12,.113,-.164)),(16,rest)],[],{'step':6},9)
if R=='assassin':
 action('attack',18,[(0,rest),(6,pose(36,38,46,-20,0,.15)),(9,jab),(12,cut),(18,rest)],[9],{'dash':6},12)
 mirror=pose(23,31,14,-76,39,.079);mirror['hand_l']=(66,0,0)
 action('flurry',23,[(0,rest),(4,load),(6,cut),(11,mirror),(16,jab),(23,rest)],[6,11,16],{},18)
 action('evade',14,[(0,rest),(5,pose(54,34,6,23,0,.135,.164)),(9,pose(25,-23,35,21,22,.081,.092)),(14,rest)],[],{'sidestep':5},9)
if R=='archer':
 def draw(d):
  p=pose(0,0,-36+34*d,-71,0,.03)
  p.update(upper_l=(-71,-14,27),elbow_l=(12,0,0),hand_l=(59,14,0),upper_r=(-54+41*d,34,-21),elbow_r=(-6-34*d,0,-43),pull=d)
  return p
 def arch(d):
  a=draw(d);a['pull']=(0,.312*d,0);return a
 action('attack',31,[(0,rest),(7,arch(0)),(15,arch(1)),(18,arch(1)),(19,arch(0)),(23,arch(0)),(31,rest)],[],{'aim':7,'draw':15,'release':19},22)
 action('reposition',18,[(0,rest),(7,pose(13,-19,19,-34,0,.089,.164)),(13,pose(3,0,22,-29,0,.04,.063)),(18,rest)],[],{'step':7},12)
if R=='shaman':
 high=pose(-8,27,-63,-99,78,.018)
 cast=pose(23,-15,-27,-62,58,.062)
 action('attack',32,[(0,rest),(13,high),(18,high),(20,cast),(32,rest)],[],{'projectile':20},23)
 action('ward',40,[(0,rest),(11,pose(29,0,5,-4,-15,.103)),(22,high),(32,high),(40,rest)],[],{'support':22},32)
if chief:
 high=pose(-15,22,-125,-61,96,.04);slam=pose(32,-13,-5,-31,85,.099)
 action('attack',39,[(0,rest),(14,high),(18,high),(22,slam),(27,slam),(39,rest)],[22],{'ground':22},27)
 action('cleave',46,[(0,rest),(10,high),(15,cut),(23,pose(5,-32,-42,31,97)),(29,pose(16,34,-24,0,85)),(46,rest)],[15,29],{},33)
 action('command',34,[(0,rest),(12,pose(-12,18,8,-156,9)),(17,pose(-13,19,-3,-146,11)),(21,pose(19,-16,11,-85,7)),(34,rest)],[],{'rally':17},23)
