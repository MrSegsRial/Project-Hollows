from gallery import *
order='warrior champion veteran chieftain king'.split()
def plate():
 out=Image.new('RGB',(1800,640),'#151823')
 for i,r in enumerate(order):
  m=load(r)
  n=620
  a=render('idle',6,[22,22,18,22,16][i],n,-10,67,.84)
  x=i*330
  # Align feet to a shared baseline
  off=0
  w=480 if i==4 else 330
  out.paste(a.crop(((n-w)//2-35,0,(n+w)//2-35,570-off)),(x,off))
  ImageDraw.Draw(out).text((x+25,586),m['rank']+'   /   '+r.upper(),font=ImageFont.truetype('DejaVuSans.ttf',24),fill='#f2ce8f')
 out.save('court.png')
if __name__=='__main__':plate()

def movie():
 N=360
 proc=subprocess.Popen(['ffmpeg','-loglevel','error','-y','-f','rawvideo','-pixel_format','rgb24','-s','1080x784','-r','20','-i','-','-pix_fmt','yuv420p','-crf','16','court.mp4'],stdin=subprocess.PIPE)
 scenes=[]
 for j,r in enumerate(order+['king']):
  m=load(r)['clips']
  actions=list(m)[8:]
  if j==4:actions=actions[:5]
  if j==5:actions=actions[5:]
  seq=[(k,t,t in m[k]['physical']) for k in actions for t in range(m[k]['ticks'])]
  scenes.append((p.actor,p.bones,p.tex,p.clips,seq))
 font=ImageFont.truetype('DejaVuSans.ttf',16)
 for i in range(max(len(s[-1]) for s in scenes)):
  im=Image.new('RGB',(1080,784),'#161a23')
  for j,(p.actor,p.bones,p.tex,p.clips,seq) in enumerate(scenes):
   k,t,hit=seq[i%len(seq)]
   x=j%3*N;y=j//3*392
   a=render(k,t,[-27,32,-32,36,25,-29][j],N,-12,[55,61,68,69,108,108][j],.765)
   im.paste(a,(x,y))
   title=(order+['king'])[j].upper()+['','','','',' I',' II'][j]
   ImageDraw.Draw(im).text((x+10,y+365),title+'   /   '+k.replace('_',' ')+f'   {t:02}',font=font,fill='#ff7957' if hit else '#ecd7ad')
  proc.stdin.write(im.tobytes())
 proc.stdin.close()
 assert proc.wait()==0
if __name__=='__main__':movie()
