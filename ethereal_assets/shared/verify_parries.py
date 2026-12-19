"""Run from ethereal_assets. Validate both participants and authored branch seams."""
from pathlib import Path
import json
def read(path):return json.loads(Path(path).read_text())
normal=0
for entry in read('asset_index.json')['species']:
    path=Path(entry['manifest'])
    meta=read(path)
    clips=read(path.parent/meta['runtime']['motion'])
    boss=entry['id']=='black_death_annaza'
    reactions={k for k,c in clips.items() if 'parry' in c}
    assert {'parry','parried'}<=reactions
    if not boss:
        normal+=1
        assert reactions=={'parry','parried'}
        idle=clips['idle']['keys'][0]['pose']
        assert clips['parry']['keys'][0]['pose']==idle
        assert clips['parried']['ticks']==7
        assert all(clips[k]['keys'][-1]['pose']==idle for k in reactions)
    else:
        assert len(reactions)==10
        data=read(path.parent/meta['runtime']['combat'])['clips']
        assert {data[k]['parry']['start'] for k in reactions if k.startswith('verdict_bind_')}=={35,46,57,68}
    for k in reactions:
        c=clips[k];p=c['parry'];frames=c['keys']
        assert p==meta['animations'][k]['parry'] and not c['impact'] and not c['loop']
        assert 0<=p['contact']<c['ticks']
        assert all(a['time']<b['time'] for a,b in zip(frames,frames[1:]))
        assert all(set(f['pose'])<=meta['bones'].keys() for f in frames)
        if not boss:continue
        assert data[k]['sound_cues']['clash']==[p['contact']]
        assert data[k]['parry']==p
        assert any(fx['sprite']=='spark' and fx['anchor']=='sword'+p['blade'] and fx['start']==p['contact'] for fx in data[k]['effects'])
        if p['role']=='chain':
            base=clips[p['source']]['keys']
            strike=next(h for h in data[p['source']]['strikes'] if h['impact']==p['start'])
            assert strike['parryable'] and strike['blades']==p['blade'] and not strike['fatal']
            assert frames[0]['pose']==base[p['start']]['pose']
            assert frames[-1]['pose']==base[p['rejoin']]['pose']
            assert frames[2]['pose']!=base[p['start']+2]['pose']
            assert p['rejoin']-p['start']==c['ticks']
assert normal==30
print('30 normal guard/rebound pairs and 10 Annaza clips passed')
