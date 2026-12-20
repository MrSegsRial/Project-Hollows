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
def scene(k,t,q):
    m=M['burning_judgement']
    power=np.interp(t,*np.array(m['envelope']).T)
    for s in range(2):yield from sword(k,t,s,q,power,m['flash'])
