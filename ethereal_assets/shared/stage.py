"""Copy a runtime-only selection to a fresh staging directory."""
import json,sys,shutil
from pathlib import Path
root=Path(__file__).resolve().parents[1]
catalog={entry['id']:root/entry['manifest'] for entry in json.loads((root/'asset_index.json').read_text())['species']}
audio_only='--audio-only' in sys.argv
if audio_only:sys.argv.remove('--audio-only')
if len(sys.argv)<2:
    raise SystemExit('Usage: python shared/stage.py [--audio-only] NEW_DIRECTORY [species_id ...]')
dest=Path(sys.argv[1])
ids=sys.argv[2:] or list(catalog)
if not set(ids)<=catalog.keys():
    raise SystemExit('Unknown ID. Available: '+', '.join(catalog))
dest.mkdir(parents=True,exist_ok=False)
def copy(src,dst):
    dst.parent.mkdir(parents=True,exist_ok=True)
    shutil.copyfile(src,dst)
if not audio_only:
    copy(root/'shared/runtime/EtherealMesh.java',dest/'src/main/java/projecthollow/client/ethereal/EtherealMesh.java')
sounds={}
for key in ids:
    path=catalog[key]
    meta=json.loads(path.read_text())
    assert key==meta['id'] and key==meta['variant']+'_'+path.parent.name
    allowed={'models/rig.json','textures/skin.png','textures/light.png','textures/core_emissive.png','animations/motion.json'}
    if key=='black_death_annaza':
        allowed.update({'models/phase_two.json','textures/phase_two_light.png','textures/phase_two_core.png','animations/combat.json','animations/blades.json'})
        allowed.update('effects/'+sprite+'.png' for sprite in 'ash cross ember flare spark sweep trail wind'.split())
        allowed.add('levels.json')
        allowed.update('effects/flow/'+p for p in 'materials.json flow.vert flow.frag distort.vert distort.frag'.split())
        allowed.update('effects/crimson/'+n+'.png' for n in 'burn burst current dissolve echo embers fracture inferno parry pillar ribbon scar shard smoke warning wick'.split())
        allowed.update('effects/crimson/'+n+'.json' for n in 'annulus crescent cross library spire'.split())
    assert set(meta['runtime'].values())==allowed
    for rel in sorted(allowed) if not audio_only else ():
        copy(path.parent/rel,dest/'src/main/resources/assets/projecthollow/ethereal_assets'/path.parent.relative_to(root)/rel)
        if rel in ('effects/flow/flow.vert','effects/flow/flow.frag'):
            copy(path.parent/rel,dest/'src/main/resources/assets/projecthollow/shaders'/Path(rel).name)
    print(key)
    for event,spec in meta.get('audio',{}).get('events',{}).items():
        files=[]
        for take in spec['takes']:
            src=path.parent/take['file']
            assert src.parent==path.parent/'sounds' and src.suffix=='.ogg'
            rel=Path('ethereals',key,src.name)
            copy(src,dest/'src/main/resources/assets/projecthollow/sounds'/rel)
            files.append('projecthollow:'+rel.with_suffix('').as_posix())
        sounds[key+'.'+event]={'category':'hostile','sounds':files}
if sounds:
    (dest/'src/main/resources/assets/projecthollow/sounds.json').write_text(json.dumps(sounds,indent=2)+'\n')
