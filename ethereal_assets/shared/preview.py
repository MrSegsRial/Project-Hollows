import json, numpy as np
from PIL import Image,ImageDraw,ImageFilter,ImageFont
from scipy.spatial.transform import Rotation
from pathlib import Path
def render(n,angle,clip='idle',tick=0,S=720,close=False,track=None,variant='petra',framing=None,elevation=None,backdrop=None,maps=None,model='rig.json'):
    p=Path(variant,n)
    light_map,core_map=maps or ('light.png','core_emissive.png')
    tex=np.array(Image.open(p/'textures/skin.png'))[:,:,:3]
    glow=np.array(Image.open(p/'textures'/light_map))[:,:,3]
    emission=np.array(Image.open(p/'textures'/core_map))
    keys=json.loads((p/'animations/motion.json').read_text())[clip]['keys']
    a,b=next((a,b) for a,b in zip(keys,keys[1:]) if a['time']<=tick<=b['time'])
    t=(tick-a['time'])/(b['time']-a['time']);t=t*t*(3-2*t)
    cam=Rotation.from_euler('yx',[angle,elevation if elevation is not None else (-13 if n=='avian' else -11)],degrees=True).as_matrix()
    mats={'':np.eye(4)};tris=[]
    for bone in json.loads((p/'models'/model).read_text()):
        k=bone['name'];o=np.array(bone['pivot'])
        u=np.zeros(6)
        for frame,w in [(a,1-t),(b,t)]:
            v=frame['pose'].get(k,[]);u[:len(v)]+=w*np.array(v)
        m=np.eye(4);m[:3,:3]=Rotation.from_euler('xyz',u[:3],degrees=True).as_matrix()
        m[:3,3]=o+u[3:]-m[:3,:3]@o
        m=mats[k]=mats[bone['parent']]@m
        if k=='core':
            target=(m[:3,:3]@o+m[:3,3])@cam.T
            diameter=np.ptp(np.vstack([part['vertices'] for part in bone['parts']])[:,0])
        for part in bone['parts']:
            pts=(np.array(part['vertices'])@m[:3,:3].T+m[:3,3])@cam.T
            tris.extend((f,part['tile'],k=='nucleus') for f in pts[part['faces']])
    pts=np.vstack([f for f,_,_ in tris])
    middle=(pts.max(0)+pts.min(0))/2
    size=S*.88/max(np.ptp(pts,axis=0)[:2])
    if close:middle=target;size=S*.48/diameter
    if framing:middle,size=np.asarray(framing[0])@cam.T,S/framing[1]
    if track:
        distance,travel,age=track
        middle=(np.array([0,1.85,-.36]) if variant=="petra" else np.array([0,dict(humanoid=1.48,quadruped=1.1,hunter=1.56,heavy=2.6,avian=.93)[n],0]))@cam.T
        size=S*1.23/distance
    z=np.full((S,S),np.inf);y,x=np.mgrid[:S,:S]
    bg=np.exp(-5*((x/S-.5)**2+(y/S-.46)**2))
    rgb=np.array([11,12,25])+bg[:,:,None]*[65,59,92]
    if track:
        # Ground plane at world Y=0. Perspective camera looks down the local Z axis.
        ray=np.stack([(x-S/2)/(S*1.23),(S/2-y)/(S*1.23),np.ones_like(x)],axis=-1)@cam
        eye=(middle-[0,0,distance])@cam
        depth=-eye[1]/np.minimum(ray[:,:,1],-.001)
        X=eye[0]+depth*ray[:,:,0]
        Z=eye[2]+depth*ray[:,:,2]
        floor=np.exp(-.028*(X*X+Z*Z))
        grid=((abs(X-np.rint(X))<.012)|(abs(Z-travel-np.rint(Z-travel))<.012))
        shadow=np.exp(-.36*(X*X+Z*Z))
        rgb+=((.19+.35*grid)*floor-.74*shadow)[:,:,None]*[61,56,90]
    if backdrop is not None:rgb=backdrop(x/S,y/S,middle,size/S)
    light=rgb*0
    core=rgb*0
    for f,tile,is_core in tris:
        normal=np.cross(f[1]-f[0],f[2]-f[0]);normal/=np.linalg.norm(normal)
        if track:
            local=f-middle
            local[:,2]+=distance
            if normal@local[0]>0 or local[:,2].min()<=0:continue
            local[:,:2]*=distance/local[:,2,None]
            f=local+middle
        elif normal[2]>0:continue
        f=(f-middle)*[size,-size,size]+[S/2,S/2,0]
        l,top=f.min(0)[:2].astype(int);r,bot=f.max(0)[:2].astype(int)
        l=max(l,0);top=max(top,0);r=min(r,S-1);bot=min(bot,S-1)
        if l>r or top>bot:continue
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
        if variant=='black_death':
            rgb[ix]=color*(.64+.92*max(0,normal@[-.42,.79,-.47]))+rim*np.array([131,36,41])
        if variant=='irradiant':rgb[ix]=color*(.45+.65*max(0,normal@[-.45,.8,-.46]))+rim*np.array([92,86,63])
        light[ix]=0 if is_core else color*glow[uv][:,None]/255
        if is_core:rgb[ix]*=.66
        core[ix]=emission[uv][:,:3] if is_core else 0
    def im(x):return Image.fromarray(np.clip(x,0,255).astype('uint8'))
    base=rgb+light*.25+np.array(im(light).filter(ImageFilter.GaussianBlur(10)))*.9
    pulse=core*.26+np.array(im(core).filter(ImageFilter.GaussianBlur(S*.04)))*1.3
    if close:
        frames=[im(base+pulse*(.6+.4*np.cos(t*np.pi/16))) for t in range(0,32,2)]
        frames[0].save(p/'previews/core.gif',save_all=True,append_images=frames[1:],duration=100,loop=0)
    return im(base+pulse*(.6+.4*np.cos(age*np.pi/16) if track else 1))
if __name__=='__main__':
    sheet=Image.new('RGB',(1800,360),(11,12,25))
    for i,n in enumerate('humanoid quadruped hunter heavy avian'.split()):
        render(n,-12,S=320,close=True)
        pic=render(n,-53 if i==1 else -24 if i!=4 else -12)
        pic.save('petra/'+n+'/previews/preview.png');sheet.paste(pic.resize((360,360)),(360*i,0))
    sheet.save('shared/previews/lineup.png')
