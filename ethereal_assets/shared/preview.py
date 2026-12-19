import json, numpy as np
from PIL import Image,ImageDraw,ImageFilter,ImageFont
from scipy.spatial.transform import Rotation
from pathlib import Path
def render(n,angle,clip='idle',tick=0,S=720):
    p=Path('petra',n)
    tex=np.array(Image.open(p/'textures/skin.png'))[:,:,:3]
    glow=np.array(Image.open(p/'textures/light.png'))[:,:,3]
    keys=json.loads((p/'animations/motion.json').read_text())[clip]['keys']
    a,b=next((a,b) for a,b in zip(keys,keys[1:]) if a['time']<=tick<=b['time'])
    t=(tick-a['time'])/(b['time']-a['time']);t=t*t*(3-2*t)
    cam=Rotation.from_euler('yx',[angle,-13 if n=='avian' else -11],degrees=True).as_matrix()
    mats={'':np.eye(4)};tris=[]
    for bone in json.loads((p/'models/rig.json').read_text()):
        k=bone['name'];o=np.array(bone['pivot'])
        u=np.zeros(6)
        for frame,w in [(a,1-t),(b,t)]:
            v=frame['pose'].get(k,[]);u[:len(v)]+=w*np.array(v)
        m=np.eye(4);m[:3,:3]=Rotation.from_euler('xyz',u[:3],degrees=True).as_matrix()
        m[:3,3]=o+u[3:]-m[:3,:3]@o
        m=mats[k]=mats[bone['parent']]@m
        for part in bone['parts']:
            pts=(np.array(part['vertices'])@m[:3,:3].T+m[:3,3])@cam.T
            tris.extend((f,part['tile']) for f in pts[part['faces']])
    pts=np.vstack([f for f,_ in tris])
    middle=(pts.max(0)+pts.min(0))/2
    size=S*.88/max(np.ptp(pts,axis=0)[:2])
    z=np.full((S,S),np.inf);y,x=np.mgrid[:S,:S]
    bg=np.exp(-5*((x/S-.5)**2+(y/S-.46)**2))
    rgb=np.array([11,12,25])+bg[:,:,None]*[65,59,92]
    light=rgb*0
    for f,tile in tris:
        normal=np.cross(f[1]-f[0],f[2]-f[0]);normal/=np.linalg.norm(normal)
        if normal[2]>0:continue
        f=(f-middle)*[size,-size,size]+[S/2,S/2,0]
        l,top=f.min(0)[:2].astype(int);r,bot=f.max(0)[:2].astype(int)
        Y,X=np.mgrid[top:bot+1,l:r+1]
        a,b,c=f;d=b-a;e=c-a
        det=d[0]*e[1]-d[1]*e[0]
        if abs(det)<1e-7:continue
        u=((X-a[0])*e[1]-(Y-a[1])*e[0])/det
        v=((Y-a[1])*d[0]-(X-a[0])*d[1])/det
        Z=a[2]+u*d[2]+v*e[2]
        sel=(u>=0)&(v>=0)&(u+v<=1)&(Z<z[Y,X])
        ix=Y[sel],X[sel];z[ix]=Z[sel]
        uv=tile//3*64+2+(60*v[sel]).astype(int),tile%3*64+2+(60*u[sel]).astype(int)
        color=tex[uv].astype(float)
        rim=max(0,normal@[.78,.36,.47])
        rgb[ix]=color*(.61+max(0,normal@[-.45,.8,-.46]))+rim*np.array([76,102,172])
        light[ix]=color*glow[uv][:,None]/255
    def im(x):return Image.fromarray(np.clip(x,0,255).astype('uint8'))
    return im(rgb+light*.25+np.array(im(light).filter(ImageFilter.GaussianBlur(10)))*.9)
if __name__=='__main__':
    sheet=Image.new('RGB',(1800,360),(11,12,25))
    for i,n in enumerate('humanoid quadruped hunter heavy avian'.split()):
        pic=render(n,-53 if i==1 else -24 if i!=4 else -12)
        pic.save('petra/'+n+'/previews/preview.png');sheet.paste(pic.resize((360,360)),(360*i,0))
    sheet.save('shared/previews/lineup.png')
