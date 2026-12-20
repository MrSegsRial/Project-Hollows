from gallery import *
N=320
proc=subprocess.Popen(['ffmpeg','-loglevel','error','-y','-f','rawvideo','-pixel_format','rgb24','-s','960x688','-r','20','-i','-','-pix_fmt','yuv420p','-crf','17','tribe.mp4'],stdin=subprocess.PIPE)
seq=[]
for r in roles:
 c=load(r)['clips']
 keys=['walk','run','run','combat']+list(c)[8:]+['stagger','heavy_stagger','death','spawn','idle']
 seq.append([(k,t) for k in keys for t in range(c[k]['ticks'])])
font=ImageFont.truetype('DejaVuSans.ttf',15)
for i in range(max(map(len,seq))):
 im=Image.new('RGB',(960,688),'#161a23')
 for j,r in enumerate(roles):
  load(r);x=j%3*N;y=j//3*344
  k,t=seq[j][i] if i<len(seq[j]) else ('idle',(i-len(seq[j]))%40)
  im.paste(render(k,t,[37,36,-65,31,-54,42][j],N,-12,56 if j==5 else 37),(x,y))
  ImageDraw.Draw(im).text((x+10,y+322),r.upper()+'   /   '+k.replace('_',' '),font=font,fill='#ecd7ad')
 proc.stdin.write(im.tobytes())
proc.stdin.close()
assert proc.wait()==0
