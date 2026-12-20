import sys,ctypes as ct,os,inspect,io,json,subprocess
sys.path.insert(0,'../../goblins/native')
import preview as p
from preview import *
# Retain the original preview's software depth buffer for testing the mesh stream.
exec(inspect.getsource(p.render).replace('return Image.fromarray(img)','return img,depth'),vars(p))
draw=ct.CDLL('/tmp/fx/raster.so').draw
draw.argtypes=[ct.c_int,ct.c_void_p,ct.c_int,ct.c_void_p,ct.c_void_p]
draw.restype=None
roles='gravekeeper forgotten_executioner dead_commander mage_marrow rotten_warden unyielding_king'.split()
actions=['burial sweep thrust','sentence reap','guard march riposte','lance barrier blight summon repel','charge rupture','phase_transition pursuit last_oath']
A=Path('../assets/projecthollow');data=[];lines=[]
N=324
for j,r in enumerate(roles):
 bones=json.loads((A/f'geo/{r}.geo.json').read_text())['minecraft:geometry'][0]['bones']
 tex=np.asarray(Image.open(A/f'textures/entity/{r}.png'))[:,:,:3]
 clips=json.loads((A/f'animations/{r}.animation.json').read_text())['animations']
 m=json.loads(Path('../'+r+'.json').read_text())
 seq=[]
 for k in actions[j].split():
  anim=clips['animation.'+r+'.'+k]['bones'];scale=anim['root']['scale'][0]
  ticks=m['clips'][k]['ticks'];paths={n:[] for n in m['sockets']}
  for t in range(4*ticks+1):
   time=max(0,t/4-2)/20
   mats={'':np.eye(4)}
   for b in bones:
    n=b['name'];pivot=np.array(b['pivot']);d=anim.get(n,{})
    mat=np.eye(4);mat[:3,:3]=Rotation.from_euler('xyz',sample(d.get('rotation',[0,0,0]),time)*[-1,1,-1],degrees=True).as_matrix()
    mat[:3,3]=pivot+sample(d.get('position',[0,0,0]),time)-mat[:3,:3]@pivot
    mats[n]=mats[b.get('parent','')]@mat
    if n in paths:
     v=(mats[n]@np.r_[pivot,1])[:3]*scale/16
     paths[n].append(dict(zip('xyz',v)))
  lines.extend([json.dumps(dict(paths=paths)),r+'/'+k,str(ticks)])
  seq.extend([(k,t) for t in range(ticks)])
 data.append((r,bones,tex,clips,seq,scale))
stream=io.BytesIO(subprocess.check_output(['java','-cp','/tmp/fx:'+os.environ['GSON'],'Probe'],input=('\n'.join(lines)+'\n').encode()))
def read():
 buf=bytearray()
 while True:
  x=stream.read(4)
  if x==b'\x7f\xc0\x00\x00':break
  assert x
  buf+=x+stream.read(16)
 return np.frombuffer(buf,dtype='>f4').reshape(-1,5)
frames=[[read() for _ in d[4]] for d in data]
font=ImageFont.truetype('DejaVuSans.ttf',14)
movie=subprocess.Popen(['ffmpeg','-loglevel','error','-y','-f','rawvideo','-s','972x712','-pix_fmt','rgb24','-r','20','-i','-','-pix_fmt','yuv420p','-crf','16','showcase.mp4'],stdin=subprocess.PIPE)
sheet=Image.new('RGB',(972,712),'#151922')
for i in range(max(map(len,frames))):
 out=Image.new('RGB',sheet.size,'#151922')
 for j,(p.actor,p.bones,p.tex,p.clips,seq,scale) in enumerate(data):
  idx=i%len(seq);k,t=seq[idx];f=frames[j][idx]
  angle=[24,21,30,-30,22,20][j];span=[5.3,6.6,5.7,8.9,10.6,8.5][j];baseline=.69
  img,depth=p.render(k,t,angle,N,-19,span*16,baseline)
  glow=np.zeros_like(img,dtype=float)
  if len(f):
   cam=Rotation.from_euler('yx',[angle,-19],degrees=True).as_matrix()
   v=f[:,:3]@cam.T;v[:,:2]*=[N/span,-N/span];v[:,:2]+=[N/2,baseline*N];v[:,2]=v[:,2]*16/scale-11*cam[2,1]
   rgb=((f[:,3].view('>u4')[:,None]>>[16,8,0])&255)*f[:,4,None]
   a=np.ascontiguousarray(np.c_[v,rgb]);draw(N,a.ctypes.data,len(f),depth.ctypes.data,glow.ctypes.data)
  tile=Image.fromarray(np.minimum(255,img+glow).astype('uint8'))
  x=j%3*N;y=j//3*356
  for target in ([out,sheet] if i==[38,42,47,52,95,86][j] else [out]):
   target.paste(tile,(x,y))
   ImageDraw.Draw(target).text((x+9,y+330),p.actor.replace('_',' ').title()+'   /   '+k+'  '+str(t),font=font,fill='#ecd3a8')
 movie.stdin.write(out.tobytes())
movie.stdin.close();assert movie.wait()==0
sheet.save('contact.jpg',quality=95)
