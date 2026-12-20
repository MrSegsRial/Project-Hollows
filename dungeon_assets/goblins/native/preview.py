import numpy as np, json,math,subprocess
from PIL import Image,ImageDraw,ImageFont
from scipy.spatial.transform import Rotation
from pathlib import Path
D=Path(__file__).resolve().parent;A=D/'assets/projecthollow'
bones=json.loads((A/'geo/goblin_fighter.geo.json').read_text())['minecraft:geometry'][0]['bones']
tex=np.asarray(Image.open(A/'textures/entity/goblin_fighter.png'))[:,:,:3]
clips=json.loads((A/'animations/goblin_fighter.animation.json').read_text())['animations']
actor='goblin_fighter'
def sample(d,t):
 if type(d)==list:return np.array(d)
 return np.array([np.interp(t,list(map(float,d)),v) for v in zip(*d.values())])
def render(k,t,angle,N=440,tilt=-15,span=29,baseline=None):
 anim=clips['animation.'+actor+'.'+k]
 t=max(0,t-(0 if anim['loop'] else 2))/20
 cam=Rotation.from_euler('yx',[angle,tilt],degrees=True).as_matrix()
 scale=N/span*anim['bones']['root'].get('scale',[1])[0]
 y,x=np.mgrid[:N,:N]
 bg=np.clip(1-((x/N-.5)**2+(y/N-.36)**2)*1.85,0,1)
 shadow=np.exp(-((x/N-.5)**2*26+(y/N-(baseline if baseline else .868))**2*750))
 img=(np.array([20,23,31])+bg[:,:,None]*[59,64,65]-shadow[:,:,None]*[22,23,23]).astype('uint8')
 depth=np.full((N,N),100.)
 mats={'':np.eye(4)}
 for b in bones:
  p=np.array(b['pivot']);d=anim['bones'].get(b['name'],{})
  rot=sample(d.get('rotation',[0,0,0]),t)
  mat=np.eye(4);mat[:3,:3]=Rotation.from_euler('xyz',rot*[-1,1,-1],degrees=True).as_matrix()
  mat[:3,3]=p+sample(d.get('position',[0,0,0]),t)-mat[:3,:3]@p
  m=mats[b['name']]=mats[b.get('parent','')]@mat
  basis=cam@m[:3,:3];X,Y,Z=np.eye(3)
  for cube in b.get('cubes',[]):
   w,h,l=cube['size'];U,V=cube['uv'];a=np.array(cube['origin']);top=a+h*Y
   for normal,origin,r,s,u,v in [
    (-Z,top,X*w,-Y*h,l,l),(Z,top+X*w+Z*l,-X*w,-Y*h,2*l+w,l),
    (-X,top+Z*l,-Z*l,-Y*h,0,l),(X,top+X*w,Z*l,-Y*h,w+l,l),
    (Y,top+Z*l,X*w,-Z*l,l,0),(-Y,a,X*w,Z*l,l+w,0)]:
    n=basis@normal
    if n[2]>=-1e-6:continue
    r1=basis@r;s1=basis@s
    q=basis@origin+cam@(m[:3,3]-[0,11,0])
    a0,b0=q[:2]*[scale,-scale]+N/2
    if baseline:b0+=baseline*N-N/2-11*scale
    e,f=r1[:2]*[scale,-scale];g,j=s1[:2]*[scale,-scale]
    xx=[a0,a0+e,a0+g,a0+e+g];yy=[b0,b0+f,b0+j,b0+f+j]
    rect=np.s_[max(0,int(min(yy))):max(0,int(max(yy))+1),max(0,int(min(xx))):max(0,int(max(xx))+1)]
    dx=x[rect]-a0+.5;dy=y[rect]-b0+.5
    i=(dx*j-dy*g)/(e*j-g*f);k2=(dy*e-dx*f)/(e*j-g*f)
    z=q[2]+r1[2]*i+s1[2]*k2
    ok=(i>=0)&(k2>=0)&(i<1)&(k2<1)&(z<depth[rect])
    depth[rect][ok]=z[ok]
    rgb=tex[V+v+(k2[ok]*np.linalg.norm(s)).astype(int),U+u+(i[ok]*np.linalg.norm(r)).astype(int)]
    light=.6+.58*max(0,n@[-.42,.68,-.6])+.23*max(0,n@[.89,.39,.25])
    img[rect][ok]=np.clip(rgb*light,0,255)
 return Image.fromarray(img)
if __name__=='__main__':
 render('idle',8,32,920).save(D/'fighter.png')
 sheet=Image.new('RGB',(1320,440))
 for i,a in enumerate([0,-42,145]):sheet.paste(render('idle',8,a),(440*i,0))
 sheet.save(D/'views.png')
 seq=[('idle',40),('walk',24),('run',14),('combat',24),('attack',19),('block',16),('combo',27),('stagger',12)]
 p=subprocess.Popen(['ffmpeg','-loglevel','error','-y','-f','rawvideo','-s','440x440','-pix_fmt','rgb24','-r','20','-i','-','-pix_fmt','yuv420p','-crf','15','-movflags','+faststart',str(D/'fighter.mp4')],stdin=subprocess.PIPE)
 for k,T in seq:
  for t in range(T):
   im=render(k,t,39,span=35)
   ImageDraw.Draw(im).text((14,12),f'{k.upper()}    {t:02}',font=ImageFont.truetype('DejaVuSans.ttf',14),fill='#ebd7aa')
   p.stdin.write(im.tobytes())
 p.stdin.close();assert p.wait()==0
