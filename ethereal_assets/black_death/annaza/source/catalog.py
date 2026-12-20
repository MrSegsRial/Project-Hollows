"""Compile renderer and combat sidecars without changing the common pose format."""
from pathlib import Path
import numpy as np,json
from scipy.spatial.transform import Rotation
D=Path(__file__).resolve().parents[1]
def read(f):return json.loads((D/f).read_text())
def write(f,data,pretty=True):
    (D/f).write_text(json.dumps(data,indent=2 if pretty else None,separators=None if pretty else (',',':'))+'\n')
rig=read('models/rig.json')
clips=read('animations/motion.json')
bank=read('sounds/events.json')
info=read('animations/score.json')
def bounds(names=None):
    v=np.vstack([p['vertices'] for b in rig if names is None or b['name'] in names for p in b['parts']])
    return dict(center=((v.min(0)+v.max(0))/2).round(6).tolist(),dimensions=np.ptp(v,axis=0).round(6).tolist())
def matrix(pose):
    mats={'':np.eye(4)}
    for b in rig:
        n=b['name'];q=np.array(b['pivot']);v=pose.get(n,[])+[0]*6
        m=np.eye(4);m[:3,:3]=Rotation.from_euler('xyz',v[:3],degrees=True).as_matrix()
        m[:3,3]=q+v[3:6]-m[:3,:3]@q
        mats[n]=mats[b['parent']]@m
    return mats
def sample(c,t):
    a,b=c['keys'][min(int(t),c['ticks']-1):][:2]
    d=t-a['time'];w=d*d*(3-2*d)
    return {k:np.add(np.multiply(v,1-w),np.multiply(b['pose'][k],w)).tolist() for k,v in a['pose'].items()}
def vec(a):return np.round(a,6).tolist()
def endpoints(mats,side):
    data=weapons[side];n=data['bone'];m=mats[n]
    o=np.array(data['pivot'])
    return [vec(m[:3,:3]@(o+pt)+m[:3,3]) for pt in data['blade_local']]
bones={b['name']:dict(parent=b['parent'] or None,pivot=b['pivot']) for b in rig}
weapons={}
for side,L in [('L',1.49),('R',1.69)]:
    key='sword'+side
    weapons[side]=dict(bone=key,parent='hand'+side,source='models/'+key+'.json',pivot=bones[key]['pivot'],
        grip_translation=[0,0,0],grip_rotation_xyz=[0,0,0],blade_local=[[0,.131*t*t,-.219-L*t] for t in [0,.5,1]],
        swept_capsule_radius=.061)
if __name__=='__main__':
    from fire_cues import decorate,persistent
    tracks={};animations={}
    for k,c in clips.items():
        m=info[k];T=c['ticks'];hits=m.get('strikes',[])
        m.update(id=k,loop=c['loop'],sound_cues={},effects=[],visibility=c.get('hide_ticks',[]))
        m.pop('events',None)
        m.setdefault('allowed_next',['phase_two_idle'] if m['phase']==[2] else ['combat_idle'])
        if k=='death':m['allowed_next']=[]
        if k=='guard_break':m['allowed_next']=['recovery']
        if k=='spawn':m['allowed_next']=['idle']
        for key,v in bank['events'].items():
            if k in v['cues_ticks']:m['sound_cues'][key]=v['cues_ticks'][k]
        def fx(sprite,t,end,bone,count=1,**kw):
            m['effects'].append(dict(sprite=sprite,start=t,end=end,anchor=bone,count=count,**kw))
        if hits:
            m.update(trajectory=k,weapon_set='LR',volume='swept_capsules')
            for h in hits:
                t=h['impact'];style=h['style']
                a,b=m['markers']['sweep'] if style=='rotation' else [t-3,t+3]
                for side in h['blades']:fx('trail',a,b,'sword'+side,lifetime=3)
                if style=='rotation':fx('sweep',a,b,'root',coverage=360,radius=2.86)
                if style=='cross':fx('cross',t,t+5,'blade_intersection',width=2.6)
        # Actual FK samples at half ticks, including guards and end poses.
        pts=[]
        for j in range(T*2+1):
            frame=matrix(sample(c,j/2))
            pts.append([endpoints(frame,side) for side in 'LR'])
        tracks[k]=pts
        if 'hide_ticks' in c:
            start,end=c['hide_ticks']
            fx('wind',start-4,start,'chest',2)
            fx('ember',end+1,end+6,'chest',9)
        if 'parry' in c:
            bind=c['parry']
            t=bind['contact']
            fx('spark',t,t+3,'sword'+bind['blade'],7)
            if bind['role']=='defender':
                fx('trail',t-1,m['markers']['redirect']+1,'sword'+bind['blade'],lifetime=2)
        if k in ('parry_reaction','deflect_left','deflect_right'):fx('spark',1,5,'swordL' if k.endswith('left') else 'swordR',7)
        if k=='judgement_of_the_death_judge':
            fx('flare',16,49,'nucleus');fx('ember',34,51,'chest',22)
        if k=='death':fx('ash',34,78,'chest',34);fx('ember',37,61,'nucleus',12)
        decorate(k,m)
        animations[k]=dict(duration_ticks=T,loop=c['loop'],impact_ticks=c['impact'],**{a:c[a] for a in ['markers','hide_ticks','contacts','speed_bps','parry'] if a in c})
    write('animations/blades.json',dict(step_ticks=.5,space='entity local, no suggested travel',order='clip, sample, L/R, base/mid/tip, XYZ',samples=tracks),False)
    fx={f.stem:'effects/'+f.name for f in sorted((D/'effects').glob('*.png'))}
    phase=dict(persistent=persistent,on_burn='scorch',on_extinguish='dissolve',model='models/phase_two.json',swap_tick=42,shared_pose=True,trigger_health_fraction=.5,defense_multiplier=.6,attack_multiplier=2,speed_multiplier=1.5,
        glow_tick=42,pulse=False,body_map='textures/phase_two_light.png',core_map='textures/phase_two_core.png',
        transition='judgement_of_the_death_judge',reaction='use shorter phase-two clips, preserve authored dodge intervals')
    write('animations/combat.json',dict(schema='annaza/1',revision='crimson_ascension',library='effects/crimson/library.json',ticks_per_second=20,phase_two=phase,weapons=weapons,
        effects=fx,blade_samples='animations/blades.json',clips=info))
    runtime=dict(phase_model=phase['model'],model='models/rig.json',motion='animations/motion.json',base='textures/skin.png',emissive='textures/light.png',
        core_emissive='textures/core_emissive.png',phase_body=phase['body_map'],phase_core=phase['core_map'],combat='animations/combat.json',
        blades='animations/blades.json',**{'fx_'+k:v for k,v in fx.items()})
    runtime.update({'fire_'+p.name:str(p.relative_to(D)) for p in sorted((D/'effects/crimson').iterdir()) if p.suffix in ('.png','.json')})
    runtime['levels']='levels.json'
    runtime.update({'flow_'+p.name:str(p.relative_to(D)) for p in sorted((D/'effects/flow').iterdir()) if p.suffix in ('.vert','.frag','.json')})
    write('manifest.json',dict(id='black_death_annaza',display_name='Annaza, The Death Judge',variant='black_death',classification='boss',
        roster='unique',editable=dict(format='Blockbench free 4.10',path='models/annaza.bbmodel',phase_two='models/annaza_phase_two.bbmodel'),runtime=runtime,
        model_format='EtherealMesh indexed triangles JSON v1',bounds=bounds(),body_bounds=bounds([n for n in bones if not n.startswith('sword')]),
        coordinates=dict(units='blocks',runtime_scale=1,editor_units_per_block=16,order='XYZ',up='+Y',forward='-Z',origin='ground',space='absolute bind pose',rotation='XYZ degrees'),
        bones=bones,weapons=weapons,core=dict(bone='core',center_bone='nucleus',pivot=bones['core']['pivot'],pulse_period_ticks=32,**bounds(['core','nucleus'])),
        suggested_body_hitbox=dict(center=[0,1.54,0],dimensions=[.91,3.08,.91]),suggested_core_hitbox=dict(bone='nucleus',**bounds(['nucleus'])),
        ticks_per_second=20,animations=animations,combat='animations/combat.json',phase_two=phase,
        audio=dict(catalog='sounds/events.json',event_prefix='projecthollow:black_death_annaza.',**bank),
        dependencies=['Forge 1.12.2','Java 8','Gson','LWJGL 2','EtherealMesh or Skeleton'],
        limitations=['Boss sidecars require host support. See README.md.','Suggested travel must be applied externally.','Offline renders only. No Forge or editor round trip.']))
    print(len(bones),len(clips),len(tracks),sum(len(c['impact']) for c in clips.values()),len(bank['events']),sum(len(e['takes']) for e in bank['events'].values()))
