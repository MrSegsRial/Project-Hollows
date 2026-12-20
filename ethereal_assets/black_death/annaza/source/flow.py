"""Reference DynamicStrip stations. Each yield is [station, pair, xyz + rgba]."""
import numpy as np
from catalog import read
M=read('effects/flow/materials.json')
A=read('animations/combat.json')['clips']
B={k:np.array(v) for k,v in read('animations/blades.json')['samples'].items()}
sin,cos=np.sin,np.cos
up=np.array([0,1,0])
def unit(d):return d/max(1.e-6,np.linalg.norm(d))
def strip(a,b,heat,flex,seed,alpha):
    p=np.stack((a,b),axis=1)
    return np.concatenate([p,np.stack(np.broadcast_arrays(heat,flex,seed,alpha,p[:,:,0])[:4],axis=2)],axis=2)
def sample(k,t,s):
    f=np.clip(2*t,0,len(B[k])-1)
    i=int(f)
    return B[k][i,s]+(B[k][min(i+1,len(B[k])-1),s]-B[k][i,s])*(f-i)
def curve(points,u):
    a,b,c=points
    return a+(c-a)*u+4*u*(1-u)*(b-(a+c)*.5)
def burst(p,d,count,scale=1):
    if not 0<=d<4:return
    for j in range(count):
        v=np.array([cos(j*2.4),sin(j*2.4),.47*sin(j*7)])*scale*(.21+.16*sin(j*19)**2)
        a=p+np.array([max(0,d-.45),d+.22])[:,None]*v
        yield strip(a,a+np.array([[-v[1],v[0],0],[0,0,0]])*.14,1,0,.3,.93*(1-d/4))
def sword(k,t,s,q,power,flash,history=3):
    n,f,count,rows=list(M['quality_station_flank_spark_trailRows'].values())[q]
    e=sample(k,t,s)
    u=np.linspace(0,1,n+1)[:,None]
    p=curve(e,u)
    delta=p-curve(sample(k,t-.5,s),u)
    speed=np.linalg.norm(delta,axis=1,keepdims=True)
    drag=-delta/(.34+speed)
    axis=unit(e[2]-e[0])
    lateral=unit(np.cross(axis,up if abs(axis[1])<.94 else [1,0,0]))
    vertical=np.cross(lateral,axis)
    taper=np.maximum(0,sin(np.pi*u))**.38
    seed=.21+.45*s
    cfg=M['blade_fire']
    for j in range(f):
        a=j*np.pi*2/f
        side=lateral*cos(a)+vertical*sin(a)
        phase=31*u-1.14*t+j*1.9
        tongue=(.53+.25*sin(phase+1.5*sin(phase*.41+t))+.14*sin(phase*2.45-t)+.08*sin(phase*5))
        ridge=p+side*cfg['radius']*taper
        outer=ridge+power*taper*(side*.09+up*cfg['lift']*tongue+axis*(.07+.14*tongue)+drag*cfg['drag']*(.35+tongue))
        yield strip(p,ridge,[1,.79],[0,.06],seed,taper*.55*power)
        yield strip(ridge,outer,[.71,.21],taper*[.02,.82],seed,taper*[.67,.045]*power)
    # Resample history at substeps without accumulating render-frame deltas.
    end=min(t,history)
    for j in range(rows):
        ages=end*np.array([j,j+1])/rows
        ab=[]
        for age in ages:
            h=sample(k,t-age,s)
            w=1-.33*(age/history)**2
            ab.append(curve(h,.5+(u-.5)*w))
        v=np.clip(np.linalg.norm(ab[1]-ab[0],axis=1,keepdims=True)*rows*.56,0,1)
        edge=np.exp(-((u-.93)*12)**2)
        yield strip(*ab,.28+.44*edge,.19*edge,seed,(1-ages/history)**1.6*taper*v*(.73+.7*edge)*power)
    yield from burst(e[1],t-flash,count)
def scene(k,t,q,second=None):
    if k!="burning_judgement":
        yield from combat(k,t,q,second)
        return
    m=M['burning_judgement']
    power=np.interp(t,*np.array(m['envelope']).T)
    for s in range(2):yield from sword(k,t,s,q,power,m['flash'])

def tube(path,radius,q,seed,energy=1,flex=.8):
    # Star of section planes, each split into a hot spine and eroding edges.
    axis=np.gradient(path,axis=0)
    axis/=np.maximum(1e-6,np.linalg.norm(axis,axis=1,keepdims=True))
    ref=np.eye(3)[np.argmin(np.max(abs(axis),axis=0))]
    a=np.cross(axis,ref)
    a/=np.maximum(1e-6,np.linalg.norm(a,axis=1,keepdims=True))
    b=np.cross(axis,a)
    sides=4+2*q
    for j in range(sides):
        angle=j*2*np.pi/sides
        d=radius*(a*cos(angle)+b*sin(angle))
        yield strip(path,path+d,[.94,.08],[.01,flex],seed,np.asarray(energy)*np.array([.56,.005])*4/sides)

def wave(origin,r,q,t,strength):
    u=np.linspace(0,2*np.pi,[49,121,193][q])[:,None]
    v=np.hstack([cos(u),0*u,sin(u)])
    for i in range(2+q):
        p=origin+v*(r-.12*i+.055*sin(14*u-t+i))
        yield strip(p,p+v*.17+up*(.12+.21*sin(11*u+t+i)**2),[.86,.18],[0,.6],.37,strength*np.array([.68,0]))

def projectile(p,t,q,origin,scale=1):
    age=t-p['release']
    if not 0<=age<p['expire_after_ticks']:return
    u=np.linspace(-1,1,[25,57,97][q])[:,None]
    fall=min(1,(p['expire_after_ticks']-age)/2)
    r=np.deg2rad(p['roll_deg'])
    for sign in ([-1,1] if p['shape']=='cross' else [0]):
        line=np.hstack([u,sign*u,.32*u*u])*p['span']/2
        line[:,:2]=line[:,:2]@np.array([[cos(r),sin(r)],[-sin(r),cos(r)]])
        line+=origin-[0,0,p['speed_blocks_per_tick']*age]
        taper=(1-u*u)**.65
        for i in range(2+q):
            phase=10*u+age*1.4+i*2.1
            spiral=np.hstack([sin(phase),cos(phase),.4*sin(phase*3)+i*1.55])
            yield from tube(line+spiral*.16*taper*scale,(.49 if sign else .29)*scale*taper,q,.33+i*.13,fall*(1 if not i else .42))
    if p['shape']=='cross':
        yield from burst(origin-[0,0,p['speed_blocks_per_tick']*age],age%4,[4,12,24][q],scale*2)

def pillar(at,d,q,j):
    if not 0<=d<14:return
    u=np.linspace(0,1,[13,29,49][q])[:,None]
    pulse=min(1,(d+.4)/2.3)*min(1,(14-d)/7)
    for i in range(2+q):
        a=j*3.1+i*2.4+u*5.-d*.53
        jet=np.hstack([cos(a),0*u,sin(a)])*(.09+.24*i)*u**1.2
        p=at+jet+up*u*(6.8-.66*i)*pulse*(.89+.11*sin(j+d+i))
        rad=(.81-.13*i)*(1-u**1.6)*(.84+.16*sin(18*u-d*1.6+j))
        yield from tube(p,rad,q,(j*.17+i*.2)%1,pulse*(1-u*.58)*(.74 if not i else .39),1.)
    yield from burst(at+up*.2,d,[2,4,6][q],1.4)

def combat(k,t,q,second):
    m=A[k]
    if m['visibility'] and m['visibility'][0]<=t<m['visibility'][1]+1:return
    hits=m.get('strikes',[])
    for s,side in enumerate('LR'):
        power=.55 if (m["phase"]==[2] if second is None else second) else (.16 if hits or m.get("pillars") else 0.)
        flash=-9
        for j,h in enumerate(hits):
            if side not in h['blades']:continue
            d=t-h['impact']
            peak=M['verdict'][j] if k=='final_verdict' else M['peaks'].get(h['style'],.88)
            power=max(power,peak*np.interp(d,[-6,-2,0,1,5],[0,.54,1,.92,0]))
            if 0<=d<4:flash=h['impact']
        if 'ignite' in m.get('markers',{}) and t>=m['markers']['ignite']:power=max(power,.7)
        if "parry" in m:
            flash=m["parry"]["contact"] if m["parry"]["blade"]==side else -9
            power=max(power,.5)
        if not power:continue
        yield from sword(k,t,s,q,power,flash,4 if power>1 else 3)
    for p in m.get('projectiles',[]):
        hand=0 if p['origin']=='swordL' else 1
        edge=B[k][2*p['release']]
        origin=edge[:,1].mean(0) if p['shape']=='cross' else edge[hand,1]
        yield from projectile(p,t,q,origin,1.32 if k=='final_verdict' else 1)
    for ring in m.get('pillars',[]):
        for j in range(ring['columns']):
            a=np.deg2rad(ring['offset_degrees'])+j*np.pi*2/ring['columns']
            at=ring['radius']*np.array([cos(a),0,sin(a)])
            if ring['warning']<=t<ring['eruption']:yield from wave(at,.72,0,t,.61)
            yield from pillar(at,t-ring['eruption'],q,j)
    for w in m.get('waves',[]):
        u=(t-w['release'])/w['duration']
        if 0<=u<1:yield from wave(np.zeros(3),w['max_radius']*u,q,t,1-u**4)
    if k=='final_verdict' and 86<=t<94:yield from wave(np.zeros(3),(t-86)*.94,q,t,(94-t)/8)
