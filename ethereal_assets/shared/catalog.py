"""Refresh Petra metadata from bind vertices, bone pivots and clip data."""
from pathlib import Path
import json
import numpy as np
from animations.parry import add as add_parry

sizes=dict(humanoid=(.95,2.35),quadruped=(1.25,1.4),hunter=(.84,2.45),
           heavy=(2.2,3.55),avian=(.65,.95))
def write(path,data):
    path.write_text(json.dumps(data,indent=2)+'\n')

def bounds(rig,names=None):
    v=np.vstack([m['vertices'] for b in rig if not names or b['name'] in names for m in b['parts']])
    return dict(center=((v.max(0)+v.min(0))/2).round(6).tolist(),
                dimensions=np.ptp(v,axis=0).round(6).tolist())

for variant,name in [(v,n) for v in ('petra','irradiant','inverto','cacophony','miasma','nilak') for n in sizes if Path(v,n,'models/rig.json').exists()]:
    width,height=sizes[name]
    folder=Path(variant,name)
    rig=json.loads((folder/'models/rig.json').read_text())
    motion=json.loads((folder/'animations/motion.json').read_text())
    add_parry(motion,rig,name)
    formatted=variant in ('petra','irradiant','inverto')
    encoded=json.dumps(motion,indent=1) if formatted else json.dumps(motion,separators=(',',':'))
    (folder/'animations/motion.json').write_text(encoded+('\n' if variant=='inverto' else ''))
    pivot=next(b['pivot'] for b in rig if b['name']=='core')
    socket=bounds(rig,['core','nucleus','orbit'])
    target=bounds(rig,['nucleus'])
    clips={k:dict(duration_ticks=v['ticks'],loop=v['loop'],impact_ticks=v['impact'])
           for k,v in motion.items()}
    for key,clip in motion.items():
        if 'parry' in clip:clips[key]['parry']=clip['parry']
        if 'hide_ticks' in clip:clips[key]['hide_ticks']=clip['hide_ticks']
        if "contacts" in clip:
            clips[key].update(foot_contacts=clip["contacts"],speed_bps=clip["speed_bps"])
    species=variant+'_'+name
    meta=dict(id=species,variant=variant,editable=dict(format='Blockbench free 4.10',path=f'models/{name}.bbmodel'),
        runtime=dict(model='models/rig.json',base='textures/skin.png',emissive='textures/light.png',
                     core_emissive='textures/core_emissive.png',motion='animations/motion.json'),
        model_format='EtherealMesh indexed triangles JSON v1',bounds=bounds(rig),
        coordinates=dict(units='blocks',runtime_scale=1,editor_units_per_block=16,order='XYZ',up='+Y',
                         forward='-Z',origin='root at ground',space='absolute bind pose',rotation='XYZ degrees'),
        bones={b['name']:dict(parent=b['parent'] or None,pivot=b['pivot']) for b in rig},
        core=dict(bone='core',center_bone='nucleus',pivot=pivot,pulse_period_ticks=32,**socket),
        suggested_body_hitbox=dict(center=[0,height/2,0],dimensions=[width,height,width]),
        suggested_core_hitbox=dict(bone='nucleus',**target),
        ticks_per_second=20,animations=clips,
        dependencies=['Minecraft Forge 1.12.2 client','Java 8','LWJGL 2 compatibility OpenGL','Gson','shared/runtime/EtherealMesh.java'],
        limitations=['Offline renders only. Forge and Blockbench unverified.',
                     'Rigid joints may clip. No IK or automatic clip transitions.',
                     'Immediate mode requires profiling. Bloom is preview only.'])
    if variant=='inverto':
        meta['core']['orbit_bone']='orbit'
        meta['limitations'].append('Host renderer must honor hide_ticks for complete disappearance. See inverto/README.md.')
    if variant in ('cacophony','miasma','nilak'):
        for cue,clip in motion.items():
            if 'markers' in clip:clips[cue]['markers']=clip['markers']
    if (folder/"sounds/events.json").exists():
        meta["audio"]=dict(catalog="sounds/events.json",event_prefix="projecthollow:"+species+".",**json.loads((folder/"sounds/events.json").read_text()))
    write(folder/'manifest.json',meta)
    pictures='![Nilak roster](../previews/lineup.png)' if variant=='nilak' else '![Bind-style idle view](previews/preview.png)\n![32 tick core pulse](previews/core.gif)'
    (folder/'README.md').write_text(f"""# {species}

{pictures}

Follow the [Forge import guide](../../README.md) using `{species}`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans {meta['bounds']['dimensions']}. Suggested body width and height are {width} and {height}.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | {socket['center']} | {socket['dimensions']} |
| Suggested nucleus target | {target['center']} | {target['dimensions']} |

The torso carries core and its child nucleus. Both pivot at {pivot}. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.
""")
    if variant=='petra' and name=='heavy':
        with (folder/'README.md').open('a') as f:
            f.write("\n[Heavy sprint, charge, transitions and footfall timing](animations/LOCOMOTION.md)\n")
    if variant in ('cacophony','miasma','nilak'):
        def cell(values):
            return ', '.join(map(str,values)) or '—'
        with (folder/'README.md').open('a') as guide:
            media='' if variant=='nilak' else '[Performance GIF](previews/performance.gif) · '
            print(f"""
{media}[{variant.title()} handoff](../README.md) · [Sound definitions](sounds/events.json)

## Local animation ticks

Use 20 ticks per second at normal speed. An em dash means no marker. Cue names map to event suffixes. Contact lists include foot cues. Attack anticipation starts at tick zero. Repeated strikes use the blue cue and impact columns in matching order.

| Clip | Duration | Loop | Blue cue | Impact | Recovery | Audio event and tick |
| --- | ---: | --- | --- | --- | --- | --- |""",file=guide)
            events=meta.get('audio',{}).get('events',{})
            for key,c in clips.items():
                mark=c.get('markers',{})
                cues=sorted((tick,ev) for ev,spec in events.items() for tick in spec['cues_ticks'].get(key,[]))
                print('|',key,'|',c['duration_ticks'],'|','yes' if c['loop'] else 'no','|',cell(mark.get('blue_cue',[])),'|',cell(c['impact_ticks']),'|',mark.get('recovery','—'),'|',cell([ev+' @ '+str(t) for t,ev in cues]),'|',file=guide)
            print('\nDetection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.',file=guide)
entries=[]
for path in sorted(Path('.').glob('*/*/manifest.json')):
    entries.append(dict(id=json.loads(path.read_text())['id'],manifest=path.as_posix()))
    if entries[-1]['id']=='black_death_annaza':
        entries[-1].update(classification='boss',variant='black_death',normal_roster=False)
    if (path.parent/"sounds/events.json").exists():entries[-1]["sounds"]=(path.parent/"sounds/events.json").as_posix()
# Append unique bosses after the established normal roster to keep ordinals stable.
entries.sort(key=lambda e:e.get('classification')=='boss')
assert len(set(e['id'] for e in entries))==len(entries)
write(Path('asset_index.json'),dict(schema_version=1,species=entries))
