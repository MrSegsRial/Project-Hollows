from paint import *
sheet=Image.new('RGB',(1900,18*157+68),'#111520')
d=ImageDraw.Draw(sheet)
font=lambda n:ImageFont.truetype('DejaVuSans.ttf',n)
d.text((28,14),'ASCENSION    /    ARTIFACTS                                      142   •   RING CATALOG',fill='#ead9af',font=font(28))
ranks=list(dict.fromkeys(e['rank'] for e in entries))
seen=set()
for row,rank in enumerate(ranks):
 y=68+row*157
 d.rectangle((0,y,1900,y+155),fill=['#202638','#1c2030'][row%2])
 d.text((42,y+71),rank,font=font(27),fill='#ffce80',anchor='mm')
 for j,e in enumerate(a for a in entries if a['rank']==rank):
  f=tex/(e['id']+'.png')
  if not f.exists():continue
  im=Image.open(f);assert im.size==(32,32)
  mask=im.getchannel('A').tobytes()
  if mask in seen:print('duplicate',e['name'])
  seen.add(mask)
  x=180+j*180
  big=im.resize((96,96),0);sheet.paste(big,(x-48,y+3),big)
  for k,line in enumerate(textwrap.wrap(e['name'],22)):
   d.text((x,y+111+k*17),line,font=font(14),fill='#ecf4ff',anchor='mm')
print(len(seen))
sheet.save('artifacts/catalog.png')
