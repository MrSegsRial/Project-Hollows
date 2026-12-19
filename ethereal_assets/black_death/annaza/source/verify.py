"""Run from ethereal_assets after rebuilding the catalog."""
from catalog import *
import re,sys,tempfile,subprocess
from scipy.signal import resample_poly
from PIL import Image
meta=read('manifest.json');combat=read('animations/combat.json')
data=combat['clips'];tracks=read('animations/blades.json')['samples']
assert set(clips)==set(meta['animations'])==set(data)
assert {k for k,c in clips.items() if c['impact']}==set(tracks)
seen={''};faces=0
for b in rig:
    assert b['parent'] in seen and b['name'] not in seen
    seen.add(b['name'])
    for part in b['parts']:
        v=np.array(part['vertices']);f=np.array(part['faces'])
        assert np.isfinite(v).all() and f.min()>=0 and f.max()<len(v) and 0<=part['tile']<6
        a,b1,c=v[f].transpose(1,0,2)
        assert np.min(np.linalg.norm(np.cross(b1-a,c-a),axis=1))>1.e-10
        faces+=len(f)
second=read(meta['runtime']['phase_model'])
assert combat['phase_two']['model']==meta['runtime']['phase_model']
assert combat['phase_two']['swap_tick']==data['judgement_of_the_death_judge']['markers']['permanent_glow']
assert [(b['name'],b['parent'],b['pivot']) for b in second]==[(b['name'],b['parent'],b['pivot']) for b in rig]
assert len(read(meta['editable']['phase_two'])['elements'])==sum(len(b['parts']) for b in second)
for first,other in zip(rig,second):
    if first['name'] in ('core','nucleus','swordL','swordR','handL','handR','kasa'):assert first==other
    for part in other['parts']:
        tri=np.array(part['vertices'])[part['faces']]
        assert np.isfinite(tri).all() and np.linalg.norm(np.cross(tri[:,1]-tri[:,0],tri[:,2]-tri[:,0]),axis=1).min()>1e-10
print(sum(len(p['faces']) for b in second for p in b['parts']),'phase II triangles')
for s,w in weapons.items():
    b=next(b for b in rig if b['name']==w['bone'])
    assert b==read(w['source']) and b['parent']=='hand'+s and b['pivot']==bones['hand'+s]['pivot']
    for point in np.array(w['blade_local'])+w['pivot']:
        assert np.linalg.norm(np.vstack([p['vertices'] for p in b['parts']])-point,axis=1).min()<.026
for key,c in clips.items():
    m=data[key];T=c['ticks']
    assert [a['time'] for a in c['keys']]==list(range(T+1))
    assert m['duration']==T and m['phase'] in ([1],[2],[1,2])
    for transition in m['allowed_next']:
        label,_,at=transition.partition('@')
        assert label in clips and int(at or 0)<clips[label]['ticks']
    hits=m.get('strikes',[])
    assert c['impact']==[a['impact'] for a in hits]
    for i,h in enumerate(hits):
        t=h['impact']
        assert 0<=h['anticipation']<=h['warning']<=h['bright']==t-3<t<h['recovery']<=T
        assert h['indicator'] in ['red','blue','gold']
        assert h['dodgeable'] and (h['fatal']==(not h['parryable'])==(h['indicator']=='red'))
        assert any(t in ticks for ticks in m['sound_cues'].values())
        if i:assert hits[i-1]['impact']<h['warning']
    for fx in m['effects']:
        assert 0<=fx['start']<=fx['end']<=T
        assert fx['anchor'] in seen|{'blade_intersection'} and fx['sprite'] in combat['effects']
    if 'hide_ticks' in c:
        a,b=c['hide_ticks']
        assert b+1-a==10 and m['markers']['disappear']==a and m['markers']['reappear']==b+1
        assert all(not (a<=t<=b) for t in c['impact'])
        assert next(h for h in hits if h['impact']>b)['warning']>=b+1
        for ev,times in m['sound_cues'].items():
            e=bank['events'][ev]
            tail=20*max(q['seconds'] for q in e['takes'])/min(e['pitch'])
            assert all(t>b or t+tail<=a for t in times),(ev,a,times,tail)
    if key in ('twin_crimson','final_verdict'):
        for t in [m['markers']['cross'],c['impact'][-1]]:
            a=np.array(tracks[key][2*t])
            assert a[0,0,0]<a[1,0,0] and a[0,2,0]>a[1,2,0]
assert len(clips['final_verdict']['impact'])==8
assert clips['false_judgement']['impact'][0]>data['false_judgement']['markers']['real_transition']
assert sum(c['ticks'] for c in clips.values())>0
for p in (D/'textures').glob('*.png'):
    im=Image.open(p);assert im.size==(192,128) and im.mode=='RGBA' and im.getbbox()
for p in combat['effects'].values():
    im=Image.open(D/p);assert im.mode=='RGBA' and im.getbbox()
java=Path('shared/audio/SoundRegistration.java').read_text()
registered=re.search('add\\(event, "black_death_annaza", "([^"]+)"',java)[1].split()
assert len(registered)==len(set(registered)) and set(registered)==set(bank['events'])
peaks=[]
for ev,e in bank['events'].items():
    assert e['cues_ticks']
    for take in e['takes']:
        f=D/take['file'];raw=f.read_bytes();pos=raw.rindex(b'OggS')
        assert int.from_bytes(raw[pos+6:pos+14],'little')==round(take['seconds']*44100)
        wav=np.frombuffer(subprocess.check_output(['ffmpeg','-v','error','-i',str(f),'-f','f32le','-']),dtype='<f4')
        peak=20*np.log10(abs(resample_poly(wav,4,1)).max())
        assert peak< -2 and abs(peak-take['peak_dbtp_4x'])<.011
        peaks.append(peak)
with tempfile.TemporaryDirectory() as tmp:
    pack=Path(tmp)/'stage'
    subprocess.run([sys.executable,'shared/stage.py',str(pack),meta['id']],check=True)
    assets=pack/'src/main/resources/assets/projecthollow'
    assert set(json.loads((assets/'sounds.json').read_text()))=={meta['id']+'.'+k for k in registered}
    files={p.relative_to(assets/'ethereal_assets/black_death/annaza').as_posix() for p in (assets/'ethereal_assets/black_death/annaza').rglob('*') if p.is_file()}
    assert files==set(meta['runtime'].values())
print(f'{faces} triangles, {len(peaks)} takes, loudest {max(peaks):.2f} dBTP (4x estimate)')
