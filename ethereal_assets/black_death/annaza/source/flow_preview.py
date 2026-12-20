import numpy as np,json,ctypes as ct
from PIL import Image,ImageDraw,ImageFont,ImageFilter
from pathlib import Path
from scipy.spatial.transform import Rotation
from functools import lru_cache
import subprocess,tempfile
from catalog import D,read,bones,matrix,clips,bank
from PIL import ImageChops
tmp=tempfile.TemporaryDirectory()
so=tmp.name+'/r.so'
subprocess.run(['g++','-shared','-O3','-fPIC',str(D/'source/raster.cpp'),'-o',so],check=True)
paint=ct.CDLL(so).paint
paint.argtypes=[ct.c_int,ct.c_int]+[ct.c_void_p]*5
paint.restype=None
@lru_cache(None)
def load(v,n,second):
 d=Path(v,n)
 rig=json.load(open(d/'models'/('phase_two.json' if second else 'rig.json')))
 motion=json.load(open(d/'animations/motion.json'))
 skin=np.array(Image.open(d/'textures/skin.png').convert('RGBA'))
 glow=np.array(Image.open(d/'textures'/('phase_two_light.png' if second else 'light.png')).convert('RGBA'))
 core=np.array(Image.open(d/'textures'/('phase_two_core.png' if second else 'core_emissive.png')).convert('RGBA'))
 skin[:,:,3]=np.maximum(core[:,:,3],glow[:,:,3])
 tris=[];tiles=[]
 for b in rig:
    start=len(tris)
    for p in b['parts']:
        tris.extend(np.array(p['vertices'])[p['faces']])
        tiles.extend([p['tile']]*len(p['faces']))
    b['sl']=slice(start,len(tris))
 return rig,motion,skin,np.array(tris),np.array(tiles,dtype=np.int32)
def frame(v,n,k,t,second,size,az,cy,span):
 rig,motion,skin,bind,tiles=load(v,n,second)
 w=size
 y,x=np.mgrid[:w,:w]/w
 fade=np.exp(-5*((x-.5)**2+(y-.41)**2))
 rgb=(np.array([13,12,20])+fade[:,:,None]*[73,53,53]).astype(np.uint8)
 if daylight:rgb[:]=[143,156,167]
 glow=rgb*0
 keys=motion[k]['keys']
 t=min(t,keys[-1]['time'])
 a,b=next((a,b)for a,b in zip(keys,keys[1:]) if a['time']<=t<=b['time'])
 u=(t-a['time'])/(b['time']-a['time']);u=u*u*(3-2*u)
 mats={'':np.eye(4)};cam=Rotation.from_euler('yx',[az,elev],degrees=True).as_matrix()
 f=np.empty_like(bind)
 for bone in rig:
    o=np.array(bone['pivot']);name=bone['name']
    ch=np.zeros(6)
    for key,r in [(a,1-u),(b,u)]:
        p=key['pose'].get(name,[]);ch[:len(p)]+=r*np.array(p)
    m=np.eye(4);m[:3,:3]=Rotation.from_euler('xyz',ch[:3],degrees=True).as_matrix()
    m[:3,3]=o+ch[3:]-m[:3,:3]@o
    m=mats[name]=mats[bone['parent']]@m
    sl=bone['sl']
    f[sl]=bind[sl]@(cam@m[:3,:3]).T+cam@(m[:3,3]-[0,cy,0])
 f*=np.array([1,-1,1])*w/span;f+=[w/2,w/2,0]
 if not hidden:paint(w,len(f),*[a.ctypes.data for a in (f,tiles,skin,rgb,glow)])
 img=Image.fromarray(np.minimum(255,rgb+.87*np.array(Image.fromarray(glow).filter(ImageFilter.GaussianBlur(8)))).astype(np.uint8))
 return img.resize((size,size),Image.Resampling.LANCZOS)
from flow import scene,sample,A
import moderngl as gl,sys
ctx=gl.create_standalone_context(require=210,backend='egl')
def program(n):
    return ctx.program(*[(D/'effects/flow'/(n+'.'+suffix)).read_text() for suffix in ['vert','frag']])
shader=program('flow')
post=program('distort')
G=ct.CDLL('libGL.so.1')
N=480
fb=ctx.simple_framebuffer((N,N))
fb.use()
ctx.enable(gl.BLEND)
ctx.blend_func=gl.SRC_ALPHA,gl.ONE
G.glUseProgram(shader.glo)
G.glEnableClientState(32884)
G.glEnableClientState(32886)
elev=-8
hidden=False
def render(k,t,q=1,az=-25,span=6,bright=False,close=False,legacy=False):
    global hidden,daylight
    daylight=bright
    hidden=k=='final_verdict' and 54<=t<60
    cy=2.4 if k=="hellfire_dominion" else 1.55
    cam=Rotation.from_euler('yx',[az,elev],degrees=True).as_matrix()
    center=sample(k,t,1)[1] if close else np.array([0,cy,0])
    if az==0 and k in ("final_verdict","twin_crimson"):
        p=A[k]["projectiles"][0];center[2]-=max(0,t-p["release"])*p["speed_blocks_per_tick"]
    if close:bg=Image.new('RGB',(N,N),(19,13,23))
    else:bg=frame(str(D),'',k,t,A[k]['phase']==[2],N,az,cy,span)
    mat=np.eye(4)
    mat[:3,:3]=cam*np.array([2/span,2/span,.02])[:,None]
    mat[:3,3]=-mat[:3,:3]@center
    if legacy:
        im=Image.open(D/'effects/crimson/wick.png')
        for side in range(2):
            a,b,c=sample(k,t,side)
            for j in range(8):
                i=(int(2*t)+j)%16;x=i%4*128;y=i//4*128
                tile=im.crop((x,y,x+128,y+128)).resize((int(.32*N/span),int(.59*N/span)))
                u,v,z=cam@(a+(c-a)*j/7+[0,.12,0]-center)*N/span
                bg.paste(tile,(int(N/2+u-tile.width/2),int(N/2-v-tile.height/2)),tile)
        return bg
    fb.clear()
    G.glLoadMatrixd(mat.T.copy().ctypes.data_as(ct.c_void_p))
    for name,x in dict(clock=t,gain=1.,erosion=0.,quality=q).items():shader[name].value=x
    if not hidden:
        for strip in scene(k,t,q):
            v=np.ascontiguousarray(strip,dtype='f4')
            G.glVertexPointer(3,5126,28,ct.c_void_p(v.ctypes.data))
            G.glColorPointer(4,5126,28,ct.c_void_p(v.ctypes.data+12))
            G.glDrawArrays(5,0,len(v)*2)
    assert G.glGetError()==0
    fire=Image.frombytes('RGB',(N,N),fb.read(components=3)).transpose(Image.Transpose.FLIP_TOP_BOTTOM)
    return ImageChops.add(bg,fire)
def pair(k,t,views):
    out=Image.new('RGB',(960,536),'#10101a')
    for i,(label,args) in enumerate(views):
        out.paste(render(k,t,**args),(480*i,0))
        ImageDraw.Draw(out).text((16+480*i,494),label,'#ffe8db',ImageFont.truetype('DejaVuSans.ttf',18))
    return out
def video(name,shots):
    proc=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','rawvideo','-pix_fmt','rgb24','-s','960x536','-r','20','-i','-','-pix_fmt','yuv420p','-crf','15','-movflags','+faststart',str(D/'previews'/(name+'.mp4'))],stdin=subprocess.PIPE)
    for j,(k,times,views) in enumerate(shots):
        for t in times:
            img=pair(k,t,views)
            proc.stdin.write(img.tobytes())
            if t==times[len(times)//2]:img.save(D/'previews'/(name+str(j)+'.jpg'),quality=95)
    proc.stdin.close();assert proc.wait()==0
if __name__=='__main__':
    k='burning_judgement'
    video('ignition',[(k,np.arange(11),[('Wick sprites   /   reconstructed',dict(legacy=True,span=7)),('Procedural   /   1×',dict(span=7))]),
    (k,np.arange(0,10.01,.125),[('High   /   ⅛ speed',dict(az=23,span=7)),('Long blade   /   detail',dict(close=True,span=2.4))]),
    (k,np.arange(0,10.01,.25),[('Low   /   daylight',dict(q=0,bright=True,az=-53)),('Ultra   /   daylight',dict(q=2,bright=True,az=-53))])])
