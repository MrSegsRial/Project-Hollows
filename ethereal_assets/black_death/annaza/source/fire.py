"""Annaza's Ether fire. Procedural RGBA flipbooks, curved sheet meshes and material profiles."""
from pathlib import Path
import numpy as np, json
from PIL import Image
D=Path(__file__).resolve().parents[1]/'effects'/'crimson'
D.mkdir(exist_ok=True)
def save(name,obj):(D/(name+'.json')).write_text(json.dumps(obj,indent=2)+'\n')
def mesh(name,fn,n=48,sections=1):
    pts=[];uv=[];tri=[]
    for j in range(sections):
        for i in range(n+1):
            t=i/n
            for side in [0,1]:
                a=len(pts);pts.append(np.round(fn(j,t,side),6).tolist());uv.append([t,side])
            if i:tri.extend([[a-3,a-2,a],[a-3,a,a-1]])
    save(name,dict(vertices=pts,uv=uv,triangles=tri,double_sided=True))
def polar(r,a):return [np.cos(a)*r,np.sin(a)*r,0]
mesh('crescent',lambda j,t,s:polar(1-(1-s)*(.025+.38*np.sin(t*np.pi)),(t-.5)*2.95))
mesh('cross',lambda j,t,s:[2*t-1,(1-2*j)*(2*t-1)+(s-.5)*(.025+.34*np.sin(t*np.pi)),.12*np.cos(t*np.pi)],sections=2)
mesh('annulus',lambda j,t,s:[(s*.128+.872)*np.cos(t*np.pi*2),0,(s*.128+.872)*np.sin(t*np.pi*2)],80)
mesh('spire',lambda j,t,s:[(s-.5)*np.cos(j*np.pi/3)*(1-.41*t),t,(s-.5)*np.sin(j*np.pi/3)*(1-.41*t)],12,3)
N=128
y,x=np.mgrid[-1:1:complex(N),-1:1:complex(N)]
r=np.hypot(x,y);a=np.arctan2(y,x);v=(1-y)/2
def sat(q):return np.clip(q,0,1)
def ridge(d,w):return sat(1-np.abs(d)/w)
sin=np.sin;pi=np.pi
def frame(key,i):
    q=i/16;f=q*2*pi
    w=x+.077*sin(9*y+2*f+5*x)+.032*sin(19*y+3*f-12*x)
    turbulence=.52*sin(14*w+3*y+f)+.28*sin(28*w+4*f-7*y)+.16*sin(61*w+3*f+16*y)
    tooth=.49+.35*turbulence+.14*sin(8*x+f)
    edge=sat((1-abs(x))*20)*sat((1-abs(y))*20)
    flame=sat((tooth-v)*6+.9)*sat((tooth-v)*1.45+.57)
    ray=sin(a*13+2*f+4*r)*.5+.5
    if key=='wick':z=flame*sat((1-abs(x))*4)
    elif key=='pillar':z=flame*sat((.78-abs(w)-v*.33)*6)+.44*ridge(w,.21)*sat(1.3-v)
    elif key=='smoke':z=sat((1-r+.21*turbulence)*1.28)*(.68+.17*sin(w*10+y*8+f))
    elif key=='shard':z=sat((.78-abs(w*.43+y)-3*abs(x)) * 11)
    elif key=='embers':z=ridge(x+.07*sin(7*y+f),.16)*ridge(y,.93)**.6
    elif key=='scar':z=ridge(y-.09*turbulence,.027)+.44*ridge(y,.225)+flame*.23
    elif key in ('ribbon','inferno'):z=(.79*flame+ridge(y-.74,.11))*(.57+.43*(x+1)/2) if key=='inferno' else ridge(y+.13*turbulence,.61)**2+.46*ridge(y,.077)
    elif key in ('burst','dissolve','parry'):
        spread=.18+.84*q
        z=(ridge(r,spread)**1.7+ridge(r-spread*.68,.24)*.44+ridge(sin((17 if key=='parry' else 9)*a+.49*r+q),.24)*ridge(r-.4*spread,.74*spread))*sat((1-q)*2)
        if key=='dissolve':z*=sat(1.22+1.8*turbulence-q*1.3)
    elif key=='warning':z=ridge(r-.8,.036)+.85*ridge(r-.55-.2*sin(f),.031)+.77*ridge(sin(4*a+f*.5),.11)*ridge(r-.68,.21)
    elif key=='fracture':z=ridge(sin(5*a+.52*sin(r*17+a*6)+.2*sin(54*r+a*9)),.097)*sat((q*1.3-r)*16)+.26*ridge(r-q,.12)
    elif key=='burn':z=sat((np.maximum(abs(x),abs(y))-.77+.17*turbulence)*4)*.82
    elif key=='echo':z=.42+.37*ridge(y+sin(3*x+f)*.11,.13)+.18*turbulence
    elif key=='current':z=ridge(r-.71-.034*turbulence,.13)*(.68+.27*sin(8*a-f))+.47*ray*ridge(r-.8,.17)
    else:raise ValueError(key)
    z=sat(z);alpha=sat(z*1.9)*edge
    rgb=np.stack([68+187*sat(z*2),3+27*z+202*sat((z-.9)*11),13+36*z+179*sat((z-.9)*11)],-1)
    if key in ('shard','smoke'):rgb=np.array([8,5,13])+z[:,:,None]*[25,3,6]
    if key=='parry':rgb[:,:,1]+=103*z
    if key=='echo':alpha=z
    return Image.fromarray(np.clip(np.dstack([rgb,alpha*255]),0,255).astype('uint8'))
bank={}
for key in 'wick pillar smoke shard embers scar ribbon inferno burst dissolve parry warning fracture burn echo current'.split():
    sheet=Image.new('RGBA',(512,512))
    for i in range(16):sheet.paste(frame(key,i),(128*(i%4),128*(i//4)))
    sheet.save(D/(key+'.png'))
    bank[key]=dict(path='effects/crimson/'+key+'.png',size=[512,512],cell=[128,128],frames=16,columns=4,frame_ticks=.5,
        playback='fit_lifetime' if key in ('burst','parry','fracture','dissolve') else 'loop',
        blend='alpha' if key in ('smoke','shard','burn','echo') else 'additive',emissive=0 if key in ('smoke','shard') else 1.0)
assets={}
def effect(k,sprite,life,scale,anchor='world',mesh=None,opacity=(0,1,.68,0),power=1,mode='billboard'):
    assets[k]=dict(sheet=sprite,lifetime_ticks=life,scale=list(scale),opacity=list(opacity),space=anchor,
        intensity=power*bank[sprite]['emissive'],primitive=mode if mesh is None else 'mesh',
        mesh='effects/crimson/'+mesh+'.json' if mesh else None)
for k,width,life in [('razor',.10,2),('wide',.45,4),('rising',.31,3),('descending',.38,3),('crossed',.55,5),('turn',.46,4),('finisher',.76,6),('afterburn',.27,7),('ascended',.52,3)]:
    effect(k,'ribbon' if k=='razor' else 'inferno',life,[1,1,.84,.46],'world_history',power=1.32 if k=='ascended' else 1,mode='swept_strip',opacity=(1,.84,.31,0))
    assets[k].update(width_blocks=[width,width*.84,width*.43,0],samples='base,mid,tip',step_ticks=.5)
for k,sprite,life,sc,where,mode in [
 ('blade_fire','wick',6,[.08,.23,.19,.01],'bone','blade_strip'),('halo_fire','current',9,[.92,1,1,.89],'bone','halo_arc'),
 ('armor_smoke','smoke',13,[.05,.23,.38,.61],'world','billboard'),('vanish','smoke',7,[.6,2.4,2.9,3.1],'world','billboard'),
 ('return','burst',5,[.3,1.73,2.1,2.3],'world','billboard'),('splinter','shard',8,[.16,.14,.09,0],'world','ballistic'),
 ('cinder','embers',12,[.03,.14,.09,0],'world','ballistic'),('clash','parry',4,[.27,1.33,1.52,1.6],'world','billboard'),
 ('scorch','burn',20,[1,1,1,1],'screen','overlay'),('afterimage','echo',4,[1,1,1,1],'world','pose_snapshot'),
 ('speed','scar',4,[.11,.24,.12,0],'world_history','streak'),('impact','burst',5,[.26,1.04,1.49,1.8],'world','billboard'),
 ('eruption','burst',9,[1,3,5,7],'world','billboard'),('dissolve','dissolve',6,[.42,1.8,2.1,2.42],'world','billboard'),
 ('path','wick',10,[.1,.61,.31,0],'world','ground_billboard'),('fractures','fracture',13,[.12,6,10,12],'world','ground'),
 ('telegraph','warning',11,[1.45,1.45,1.45,1.45],'world','ground'),('core_charge','current',15,[.1,.56,.82,.29],'bone','billboard')]:
    effect(k,sprite,life,sc,where,mode=mode)
for k,sprite,life,mesh,sc in [('crescent','inferno',16,'crescent',[1.65]*4),('cross','inferno',13,'cross',[2.4]*4),
 ('blast_ring','inferno',10,'annulus',[.5,4,7,10]),('column','pillar',14,'spire',[.1,6.8,5.4,.2])]:
    effect(k,sprite,life,sc,mesh=mesh,opacity=(.84,1,1,.82) if k in ('cross','crescent') else (.12,1,.81,0))
assets['telegraph']['opacity']=[.85,1,1,1]
assets['column']['width_blocks']=1.48
assets['scorch']['opacity']=[.15,.5,.34,0]
assets['armor_smoke']['opacity']=[.04,.41,.18,0]
assets['afterimage']['opacity']=[.43,.25,.11,0]
save('library',dict(schema='annaza_fire/1',clock='local_ticks',curve_domain=[0,1/3,2/3,1],texture_origin='upper_left',
    uv='row major, inset half texel',cleanup=['end_of_lifetime','despawn','world_unload'],
    reset_history=['reanchor','hide','clip_abort','teleport'],sheets=bank,effects=assets))
