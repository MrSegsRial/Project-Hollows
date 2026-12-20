from catalog import *
from PIL import Image,ImageDraw,ImageFont,ImageColor
import math,sys,textwrap
colors=dict(zip('copper tin rust bone iron gray rock hide reed bronze steel silver jade coal ruby indigo gold'.split(),'ca693b adb1b9 a54526 e5c898 798297 928f90 736560 914c30 b99f40 d29347 829ec1 c4dced 27ab85 484462 b72249 6452ab eba234'.split()))
shapes=dict(round='5383b4d6d9bc8d5c392644',square='44b4d6dbbd4d2b2644',oval='6383b5c7cbad6e4d392837',angular='5482b4d8bb8e5d2946',broad='4483b4c6cc9d6d3b3745',twist='5383c4b7d9ac7d5c282645')
# Pixel glyph coordinates for stone inlays and reliefs
glyphs=dict(heart='052537557511',moon='451323426051',wave='0322456436',bolt='511432256033',arrow='0560150363',gate='06214566',flame='164332406556',eye='0330633603',cross='033363/3036',blade='056012/1345',shield='01306155361501',feather='053152605324',fang='10615436',seal='1161661611',lamp='306335160330',ruby='3014633630',blue='116152361611',violet='0330633603',pebble='124252451512',knot='032154610325',nail='0560/3243',wire='0621335062',stud='0330633603',crack='0422321461')
def coords(code):return [(int(x,16),int(y,16)) for x,y in zip(code[::2],code[1::2])]
def pal(h):
 c=ImageColor.getrgb('#'+h)
 return [(24,16,35)]+[tuple(round(x*f+y*(1-f)) for x,y in zip(c,target)) for f,target in [(.35,(16,8,29)),(.67,(19,9,29)),(1,c),(.6,(255,239,202)),(.24,(255,255,237))]]
def paint(i,e):
 mat,attr,*form=e['design'].split()
 base=pal(colors[mat]);elite=i>=70;high=i>=102
 if elite:g,path,deco,*script=form
 else:
  kind,g=form;path=shapes[kind];deco=''
 accent=dict(STR='ff4e31',END='56b9ff',PER='ffbd34',AGI='51f7be',INT='c260ff',VIT='ff285b')[attr]
 if g in ['flame','lamp']:accent='ff8525'
 if g=='moon':accent='ffd789' if mat!='ruby' else 'ff2750'
 if g=='fang':accent='ffdeaf'
 if g=='eye' and mat=='coal':accent='ff2047'
 if e['rank'].startswith('SSS'):accent=['c979ff','fff450','ff5232','7ffcff','ffb61f','9354ff','59ceff','ff3221','71faff','afff69','ff5988'][i-131]
 gem=pal(accent) if i>=10 or g=='pebble' else base
 im=Image.new('RGBA',(32,32));d=ImageDraw.Draw(im)
 def stroke(ps,w,p=base):
  for width,col,dy in [(w+2,0,1),(w,1,1),(w,2,0),(max(1,w-2),3,-1)]:
   d.line([(x,y+dy) for x,y in ps],p[col],width,joint='curve')
  for j,((x,y),(a,b)) in enumerate(zip(ps,ps[1:])):
   if y+a%2<16 or j%4==0:d.line((x,y-w//2,a,b-w//2),p[4],1)
 def star(x,y,p):
  d.line((x-1,y,x+1,y),p[3]);d.line((x,y-2,x,y+2),p[4]);d.point((x,y),p[5])
 def stone(x,y,r,p):
  for rad,col in [(r+2,0),(r+1,4),(r,1),(r-1,3)]:
   d.polygon([(x,y-rad),(x+rad,y),(x,y+rad),(x-rad,y)],(base if col==4 else p)[col])
  d.line((x-r+2,y,x,y-r+2),p[5]);d.point((x+1,y+1),p[4])
 ps=[(2*x,2*y) for x,y in coords(path)]
 if not elite:
  ps=[(x+(i+j*7+i//3*(j%3))%3-1,y+(i*7+j*5+i//9*(j%4))%3-1) for j,(x,y) in enumerate(ps)]
 if i==38:ps[3]=(26,12);ps[4]=(23,20)
 ps.append(ps[0])
 w=4 if elite else dict(broad=6,twist=3,oval=4,angular=4,round=4,square=5)[kind]
 stroke(ps,w)
 if not elite and kind=='twist':stroke([(x+2,y+1) for x,y in ps],1,pal(colors['bronze']))
 for j,(x,y) in enumerate(ps[:-1]):
  if j%3==1:d.line((x-1,y-1,x+1,y+1),base[1],1)
  if (i>=28 or g=='stud') and j%3==0:d.rectangle((x-1,y-1,x,y),base[5])
  if i>=46 and j%3==2:stone(x,y,1,gem)
 if elite:
  for s in (-1,1):
   def rel(code):return [(16+s*x*2,2*y) for x,y in coords(code)]
   if deco in ('wing','flag','veil'):
    for j in range(3):stroke([(16+s*5,9+j*3),(16+s*10,8+j*3),(16+s*(15-j),4+j*4)],2,base if j!=1 else gem)
   elif deco in ('tusk','blade','spike'):stroke(rel('24714635'),3,pal('efd5aa') if deco=='tusk' else base)
   elif deco in ('chain','echo','stud'):
    for j in range(3):stone(16+s*(9+j%2*2),11+5*j,2,base if j%2 else gem)
   elif deco in ('wall','crown'):stroke(rel('0521325165'),3)
   elif deco in ('pulse','fire','crack'):stroke(rel('0846536572'),2,gem)
   else:
    for j in range(3):stroke([(16+s*4,9),(16+s*(8+3*j),1+4*j)],1,gem)
 if high:
  for j,code in enumerate(script[0].split('/')):
   stroke([(2*x,2*y) for x,y in coords(code)],2 if j==0 else 1,gem if j%2==0 else base)
 x,y=(16,12 if high else 7) if elite else ps[0]
 if g in ('crack','chip') and not elite:
  d.line((x-2,y-4,x,y,x-2,y+3),base[0],2)
  d.rectangle((x-2,y-4,x+1,y-2),(0,0,0,0))
 elif high and i in (102,108,112,125,136,140):
  for r,c in [(9,0),(8,4),(7,1),(6,3)]:
   h=r-3 if i in (102,108,125) else r
   d.ellipse((x-r,y-h,x+r,y+h),gem[c])
  if i in (112,136):
   d.ellipse((x-4,y-5,x+6,y+5),base[0])
   star(x+2,y-1,gem)
  else:
   d.polygon([(x,y-5),(x+2,y),(x,y+5),(x-2,y)],base[0])
   d.point((x-1,y-2),gem[5])
 elif high and i in (109,111,127,133,138):
  for r,c in [(8,0),(7,3),(5,4),(3,5)]:
   d.polygon([(x-r,y+2),(x-r,y-5),(x-r//2,y-1),(x+1,y-r-2),(x+2,y-2),(x+r,y-6),(x+r-1,y+3),(x,y+r)],gem[c])
 elif high and i in (103,119,120,124,128,137,139):
  for r,c in [(10,0),(9,3),(7,5)]:
   d.polygon([(x,y-r),(x+2,y-2),(x+r-2,y),(x+2,y+2),(x,y+r+2),(x-2,y+2),(x-r+2,y),(x-2,y-2)],gem[c])
  stone(x,y,2,base)
 elif high and i in (105,114,117,123,130,134):
  stroke([(6,21),(18,10),(26,2)],4,gem)
  stroke([(8,13),(16,21)],2,pal('e5a546'))
  d.line((13,15,25,3),gem[5],1)
 elif high and i in (104,118,129,141):
  for r,c in [(8,0),(7,4),(6,1),(5,3)]:
   d.polygon([(x-r,y-3),(x-r+3,y-r),(x+r-3,y-r),(x+r,y-3),(x,y+r+2)],(base if c==4 else gem)[c])
  d.line((x-4,y-3,x,y+5,x+4,y-3,x-4,y-3),gem[4])
  star(x-3,y-3,gem)
 elif g!='plain':
  if i>=10:stone(x,y,6 if high else 5 if elite else 4,gem)
  for code in glyphs[g].split('/'):
   pts=[(x+a-3,y+b-3) for a,b in coords(code)]
   if len(pts)>1:
    d.line(pts,base[0],3);d.line(pts,gem[5] if elite else gem[4],1)
  if g=='eye':d.line((x,y-1,x,y+1),gem[3])
 if elite:star(6+i%4,5+i%6,gem)
 if high:
  star(22+i%7,19+i%9,gem)
  if i>=117:
   star(3+i%6,22+i%7,gem);star(21+i%8,3,base)
   stone(16,26,2,gem)
 return im
tex=art/'textures/items';models=art/'models/item'
for p in (tex,models):p.mkdir(parents=True,exist_ok=True)
if __name__=='__main__':
 for i in range(int(sys.argv[1]),int(sys.argv[2])):
  e=entries[i];n=e['id'];im=paint(i,e)
  im.save(tex/(n+'.png'))
  (models/(n+'.json')).write_text(json.dumps(dict(parent='item/generated',textures=dict(layer0='projecthollow:items/'+n)))+'\n')
