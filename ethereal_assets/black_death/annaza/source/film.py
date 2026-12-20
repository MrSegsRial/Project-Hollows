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
def text(panel,x,y,s,color,sz):
 ImageDraw.Draw(panel).text((x,y),s,color,ImageFont.truetype('DejaVuSans.ttf',sz),anchor='mm')
data=read('animations/combat.json')['clips']
paths=read('animations/blades.json')['samples']
lib=read('effects/crimson/library.json')
sheets={n:Image.open(D/v['path']).convert('RGBA') for n,v in lib['sheets'].items()}
shots=[('advancing_cuts','Sword trails',7,-29),('twin_crimson','Twin Crimson',8,-52),('crimson_crescent_ii','Crimson Crescent',9,-51),
 ('hellfire_dominion','Hellfire Dominion',7,-22),('ashen_dance','Ashen Dance',9,-33),('judgement_of_the_death_judge','Ascension',6,-15),
 ('phase_two_idle','Burning Judgement',5,-19),('final_verdict','Final Verdict',8,-40)]
N=560
ff=['ffmpeg','-y','-loglevel','error']
proc=subprocess.Popen(ff+['-f','rawvideo','-pix_fmt','rgb24','-s','896x560','-r','20','-i','-','-c:v','libx264','-crf','16','-pix_fmt','yuv420p',tmp.name+'/v.mp4'],stdin=subprocess.PIPE)
mix=np.zeros(44100*32);offset=0
@lru_cache(None)
def sound(name):
 e=bank['events'][name]
 return e['volume']*np.frombuffer(subprocess.check_output(ff+['-i',str(D/e['takes'][0]['file']),'-f','f32le','-']),'<f4')
def label(y,msg,size,col='#f1e5df',x=592):
 ImageDraw.Draw(panel).text((x,y),msg,fill=col,font=ImageFont.truetype('DejaVuSans.ttf',size))
for num,(k,title,width,az) in enumerate(shots):
 print(k,flush=True)
 m=data[k];T=m['duration'];elev=-24 if num in (3,4) else -8
 cam=Rotation.from_euler('yx',[az,elev],degrees=True).as_matrix()
 prev=[]
 for event,times in m['sound_cues'].items():
    for tick in times:
        a=int((offset+tick)*2205);snd=sound(event);mix[a:a+len(snd)]+=snd
 def root(t):
    z,x,y=np.array(m['root_curve']).T
    return np.array([np.interp(t,z,x),0,np.interp(t,z,y)])
 for t in range(T+1):
    span=width+(16*np.clip((t-13)/15,0,1) if num==3 else 0)
    cy=1.64 if num!=3 else 1.64+1.1*np.clip((t-13)/15,0,1)
    second=m['phase']==[2] or num==5 and t>=42
    hidden=t in range(54,60) and num==7
    bg=frame(str(D),'',k,t,second,N,az,cy,span)
    light=Image.new('RGB',bg.size);draw=ImageDraw.Draw(light)
    def xy(p):
        u,v,_=cam@(np.asarray(p)-[0,cy,0])
        return (round(N*(.5+u/span)),round(N*(.5-v/span)))
    def stamp(n,pos,w,h=None,i=0,strength=.83):
        j=(t*2+i)%16;x=j%4*128;y=j//4*128
        a=sheets[n].crop((x,y,x+128,y+128)).resize((max(1,int(w*N/span)),max(1,int((h or w)*N/span))))
        u,v=xy(pos)
        dest=bg if n=='smoke' else light
        dest.paste(a,(u-a.width//2,v-a.height//2),a.getchannel('A').point(lambda q:q*strength))
    def ring(r,pos,col):
        draw.line([xy(pos+np.array([r*np.cos(a),.02,r*np.sin(a)])) for a in np.linspace(0,np.pi*2,81)],col,3)
    def arc(points):
        ps=list(map(xy,points))
        for w,col in [(14,(163,0,22)),(7,(254,19,41)),(2,(255,193,159))]:draw.line(ps,col,w)
    edge=np.array(paths[k][2*t])
    if second and not hidden:
        mat=matrix(clips[k]['keys'][t]['pose'])['eclipse']
        for a in np.arange(14)*np.pi/7+.08*t:
            p=mat@np.r_[np.array(bones['eclipse']['pivot'])+[.95*np.cos(a),.95*np.sin(a),0],1]
            stamp('current',p[:3],.38,i=int(a*7),strength=.5)
    speed=any(e['effect']=='afterimage' and e['tick']<=t<=e['end'] for e in m['vfx'])
    if speed:
        for j,(old,loc) in enumerate(prev[-3:]):
            u,v=xy(loc-root(t)+[0,cy,0])
            ghost=Image.new('RGB',bg.size)
            ghost.paste(old,(u-N//2,v-N//2))
            light.paste(ImageChops.add(light,ghost))
            stamp('wick',loc-root(t)+[0,.24,0],.53,i=j)
    prev=(prev+[ (Image.fromarray(np.maximum(0,np.asarray(bg,dtype=float)-[90,100,110]).astype(np.uint8)).convert('L').convert('RGB').point([v*.35 for v in range(256)]+[0]*512),root(t)) ])[-3:]
    for s,hand in enumerate('LR'):
        live=second or any(e['effect']=='blade_fire' and e['anchor']=='sword'+hand and e['tick']<=t<=e['end'] for e in m['vfx'])
        if live and not hidden:
            for j in range(8):
                stamp('wick',edge[s,0]+(edge[s,2]-edge[s,0])*j/7+[0,.12,0],.32,.59,i=j,strength=.63)
            draw.line(list(map(xy,edge[s])),(228,28,44),2)
        for e in m['vfx']:
            spec=lib['effects'][e['effect']]
            if spec['primitive']!='swept_strip' or e['anchor']!='sword'+hand or e['effect'] in ('ascended','afterburn'):continue
            life=spec['lifetime_ticks']
            if not e['tick']<=t<e['end']+life:continue
            last=None
            for j in range(max(e['tick']*2,(t-life)*2),min(e['end'],t)*2+1):
                p=np.array(paths[k][j][s])+root(j/2)-root(t)
                pts=list(map(xy,p));q=(1-(t-j/2)/life)**1.6
                if last:
                    for r in range(2):draw.polygon([last[r],pts[r],pts[r+1],last[r+1]],(int(116*q),0,int(22*q)))
                    draw.line([last[2],pts[2]],(int(255*q),int(132*q),int(98*q)),4)
                    stamp('wick',p[2]+[0,.14,0],.31,.51,i=j,strength=.68*q)
                last=pts
    for p in m.get('projectiles',[]):
        dt=t-p['release']
        if dt<0:continue
        origin=np.array(paths[k][p['release']*2])[:,1].mean(0)+root(p['release'])-root(t)-[0,0,dt*p['speed_blocks_per_tick']]
        mesh=read('effects/crimson/'+p['shape']+'.json')
        verts=np.array(mesh['vertices'])
        if p['shape']=='crescent':verts=verts[:,[1,2,0]]*[1,1,-1]+[0,0,.8]
        verts=Rotation.from_euler('z',p['roll_deg'],degrees=True).apply(verts*p['span']/2)+origin
        for tri in mesh['triangles']:draw.polygon(list(map(xy,verts[tri])),(215,4,29))
        for part in np.split(verts,2 if p['shape']=='cross' else 1):
            arc(part[1::2])
            for j,pos in enumerate(part[::6]):stamp('wick',pos+[0,.19,0],.24,.48,i=j,strength=.53)
        stamp('embers',origin,.86)
    for e in m['vfx']:
        d=t-e['tick']
        if e['effect']=='eruption' and 0<=d<6:stamp('burst',[0,1.6,-1],2+d,strength=.5-.08*d)
    if num==3 and t>=15:
        for j in range(12):
            a=2.4*j
            draw.line([xy([r*np.cos(a+.04*np.sin(5*r)),0,r*np.sin(a+.04*np.sin(5*r))]) for r in np.linspace(0,min(10,(t-14)*.5),40)],(180,6,26),2)
        for p in m['pillars']:
            if t<p['warning']:continue
            for a in np.arange(p['columns'])*2*np.pi/p['columns']+np.deg2rad(p['offset_degrees']):
                at=p['radius']*np.array([np.cos(a),0,np.sin(a)])
                age=t-p['eruption']
                if age<0:ring(.72,at,(255,65,65))
                elif age<14:
                    h=6.8*np.sin(np.pi*(age+1)/15)**.6
                    stamp('pillar',at+[0,h/2,0],2.6,h,i=int(a*5))
        if 38<=t<=48:ring(t-38,np.zeros(3),'red')
    if hidden or num==7 and t==60:stamp('smoke',[0,1.5,0],4);stamp('embers',[0,1.5,0],3)
    panel=Image.new('RGB',(896,N),'#100e15')
    panel.paste(ImageChops.add(bg,ImageChops.add(light,light.filter(ImageFilter.GaussianBlur(8)))),(0,0))
    label(45,'PROJECT HOLLOW    /    0'+str(num+1),14,'#fa6866')
    label(124,'ANNAZA',40);label(181,title,25)
    label(249,'PHASE II' if second else 'PHASE I',16,'#deada4')
    label(310,f'{t:02}   /   {T}     LOCAL TICKS',16)
    bar=ImageDraw.Draw(panel)
    bar.line((592,350,850,350),'#684246',3);bar.line((592,350,592+258*t/T,350),'#ff414f',4)
    for h in m.get('strikes',[]):
        x=592+258*h['impact']/T;col='#ff384e' if h['fatal'] else '#ffc473'
        bar.line((x,343,x,357),col,2)
        if h['warning']<=t<=h['impact']:label(381,'DODGE' if h['fatal'] else 'PARRY  /  DODGE',17,col)
    label(496,'OFFLINE ASSET PREVIEW',14,'#ae98a2')
    if t==[16,20,13,40,21,44,13,46][num]:panel.save(tmp.name+'/'+str(num)+'.png')
    proc.stdin.write(panel.tobytes())
 offset+=T+1
proc.stdin.close();assert proc.wait()==0
mix=mix[:offset*2205]
subprocess.run(ff+['-i',tmp.name+'/v.mp4','-f','f32le','-ar','44100','-ac','1','-i','-','-c:v','copy','-c:a','aac','-b:a','160k','-movflags','+faststart',str(D/'previews/ascension.mp4')],input=(mix*.69/abs(mix).max()).astype('<f4').tobytes(),check=True)
out=Image.new('RGB',(1344,1680))
for i in range(8):out.paste(Image.open(tmp.name+'/'+str(i)+'.png').resize((672,420)),(672*(i%2),420*(i//2)))
out.save(D/'previews/ascension.jpg',quality=94)
