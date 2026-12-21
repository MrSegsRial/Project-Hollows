from PIL import Image,ImageDraw,ImageFont,ImageColor
from pathlib import Path
import json,math
root=Path('src/main/resources/assets/projecthollow')
lang=root/'lang/en_us.lang'
lines=[s for s in lang.read_text().splitlines() if not s.startswith('item.projecthollow.essence_')]
ranks='F F+ E E+ D D+ C C+ B B+ A A+ S S+ SS SS+ SSS SSS+'.split()
colors='84939e b6c9ce 60c481 abef69 36c8cd 45deff 467aed 948bff ac51ed f064de fb5375 ff792e ffb92d fff479 ff2649 c72a90 87f8ff fff3da'.split()
sheet=Image.new('RGB',(1080,690),'#121923')
ink=ImageDraw.Draw(sheet)
font=ImageFont.truetype('DejaVuSans.ttf',18)
seen=set()
for i,r in enumerate(ranks):
 for b in range(2):
  im=Image.new('RGBA',(32,32));d=ImageDraw.Draw(im)
  n='essence_'+('boss_' if b else '')+r.lower().replace('+','p')
  c=ImageColor.getrgb('#'+colors[i])
  def shade(f):return tuple(int(min(255,t*f+max(0,f-1)*65)) for t in c)
  def gem(x,y,w,h,lean):
   a=(x+lean,y-h);l=(x-w,y-h//2);u=(x+w,y-h//3);t=(x,y);m=(x+lean//2,y-2*h//3)
   d.line([a,l,t,u,a],(14,9,28),4)
   for tri,k in zip([(a,l,m),(l,m,t),(m,u,t),(a,u,m)],[1.4,.8,.45,1.05]):d.polygon(tri,shade(k))
   d.line([l,a,m,t],shade(1.6))
  if b:
   metal=(255,189,72) if i>=6 else (183,189,212)
   for s in [-1,1]:
    for j in range(2+i//6):
     d.polygon([(16,26),(16+s*(15-j),5+4*j),(16+s*11,19+2*j)],metal,outline='#783f38')
   for j in range(i//3):
    a=math.pi*(.13+.74*j/max(1,i//3-1));x=16+int(12*math.cos(a));y=15-int(13*math.sin(a));d.polygon([(x-3,y+6),(x,max(0,y-3)),(x+3,y+6)],metal,outline=shade(.6))
   d.ellipse((6,4,26,27),fill='#201631',outline=metal,width=2)
   gem(16,27,6+i%3,21+i%4,0)
   for j in range(3+i//4):
    a=j*math.tau/(3+i//4)
    d.line((16,16,16+5*math.cos(a+i),16+5*math.sin(a+i)),(255,255,220))
   d.line([(4,15),(16,29),(28,15)],metal,2)
  else:
   for j in range(i//4):gem(13+j*2,27-j%2,3,9+j*2,(-1)**j*9)
   gem(15,27,5+i%4,17+i//2,[-5,4,-2,6,0,3][i%6])
   d.line([(9,18),(14,15+i%5),(17,12+i%3)],shade(.32))
  for j in range(i//3):
   x,y=[(6,7),(26,5),(24,26),(4,22),(11,3)][j]
   d.line((x-1,y,x+1,y),shade(1));d.line((x,y-2,x,y+2),shade(1.6))
  assert im.tobytes() not in seen;seen.add(im.tobytes())
  im.save(root/f'textures/items/{n}.png')
  (root/f'models/item/{n}.json').write_text(json.dumps(dict(parent='item/generated',textures=dict(layer0='projecthollow:items/'+n)))+'\n')
  lines.append('item.projecthollow.'+n+'.name='+r+' '+('Boss' if b else 'Normal')+' Essence Stone')
  x=i%6*180;y=i//6*230+105*b
  tile=im.resize((96,96),0);sheet.paste(tile,(x+42,y),tile)
  if not b:ink.text((x+12,y+15),r,font=font,fill=c)
  else:ink.text((x+124,y+65),'Boss',font=font,fill='#f1cd82')
lang.write_text('\n'.join(lines)+'\n')
sheet.save('essence/Stones.png')
