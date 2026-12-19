"""Validate authored marker relationships, geometry, sound levels and staged Forge IDs."""
import re,sys,subprocess,tempfile,hashlib
import numpy as np
from score import *
java=Path('shared/audio/SoundRegistration.java').read_text()
common=re.search('String common = "(.*?)"',java)[1]
glacial=common+re.search(r'String glacial = common \+ "(.*?)"',java)[1]
registration=[]
for species,suffix in re.findall(r'add\(event, "(nilak_\w+)", glacial \+ "([^"]*)"\);',java):
    registration.extend(species+'.'+key for key in (glacial+suffix).split())
assert len(registration)==len(set(registration))
peaks=[];digests=set()
with tempfile.TemporaryDirectory() as tmp:
    stage=Path(tmp,'subset')
    subprocess.run([sys.executable,'shared/stage.py','--audio-only',stage,*['nilak_'+n for n in names]],check=True)
    assets=stage/'src/main/resources/assets/projecthollow'
    assert set(json.loads((assets/'sounds.json').read_text()))==set(registration)
    assert not (assets/'ethereal_assets').exists()
for n in names:
    folder=Path('nilak',n)
    m=json.loads((folder/'manifest.json').read_text())
    bank=m['audio']['events']
    for e in bank.values():
        for take in e['takes']:
            assert take['peak_dbtp_4x']<-1.9
            peaks.append(take['peak_dbtp_4x'])
            digest=hashlib.sha256((folder/take['file']).read_bytes()).digest()
            assert digest not in digests
            digests.add(digest)
    for b in json.loads((folder/'models/rig.json').read_text()):
        for part in b['parts']:
            f=np.array(part['vertices'])[part['faces']]
            assert np.linalg.norm(np.cross(f[:,1]-f[:,0],f[:,2]-f[:,0]),axis=1).min()>1e-10
    for k,c in json.loads((folder/'animations/motion.json').read_text()).items():
        assert all(a['time']<b['time'] for a,b in zip(c['keys'],c['keys'][1:]))
        if not c['impact']:continue
        marks=c['markers']
        assert marks==m['animations'][k]['markers']
        assert all(0<=a<b for a,b in zip(marks['blue_cue'],c['impact']))
        for tick in range(c['ticks']):
            left=next((h-tick for h in c['impact'] if 0<h-tick<=8),0)
            for tag,limit in [('warning',8),('blue_cue',3)]:
                assert any(start<=tick<h for start,h in zip(marks[tag],c['impact']))==(0<left<=limit)
        assert marks['recovery']>c['impact'][-1]
        assert bank['recovery']['cues_ticks'][k]==[marks['recovery']]
        impact='charge_hit' if k=='charge' else k
        assert bank[impact]['cues_ticks'][k]==c['impact']
        if k=='charge':continue
        pre=bank[k+'_wind']
        assert pre['cues_ticks'][k]==[0]
        for take in pre['takes']:
            gap=c['impact'][0]-take['seconds']*20
            assert abs(gap-(3 if n=='heavy' else 1))<.06,(k,gap)
print(len(registration),'events',len(peaks),'takes, highest estimated dBTP',max(peaks))
