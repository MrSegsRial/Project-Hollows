"""Validate the catalog and a clean staged import from ethereal_assets."""
import json,subprocess,sys,tempfile,struct
from pathlib import Path
def read(path):return json.loads(path.read_text())
index=read(Path('asset_index.json'))['species']
with tempfile.TemporaryDirectory() as tmp:
    dest=Path(tmp,'pack')
    subprocess.run([sys.executable,'shared/stage.py',str(dest)],check=True)
    assets=dest/'src/main/resources/assets/projecthollow'
    soundmap=read(assets/'sounds.json')
    count=0
    for entry in index:
        path=Path(entry['manifest'])
        folder=path.parent
        m=read(path)
        assert entry['id']==m['id']
        for f in m['runtime'].values():
            assert (folder/f).read_bytes()==(assets/'ethereal_assets'/folder/f).read_bytes()
        motion=read(folder/m['runtime']['motion'])
        assert motion.keys()==m['animations'].keys()
        model=read(folder/m['runtime']['model'])
        editor=read(folder/m['editable']['path'])
        assert sum(len(b['parts']) for b in model)==len(editor['elements'])
        assert set(m['bones'])=={b['name'] for b in model}
        for k,c in motion.items():
            assert c['ticks']==m['animations'][k]['duration_ticks']
            assert c['keys'][0]['time']==0 and c['keys'][-1]['time']==c['ticks']
            if c['loop']:assert c['keys'][0]['pose']==c['keys'][-1]['pose']
        if 'audio' not in m:continue
        events=m['audio']['events']
        assert events==read(Path(entry['sounds']))['events']
        for key,spec in events.items():
            for k,times in spec['cues_ticks'].items():
                if not k.startswith('on_'):assert all(0<=x<motion[k]['ticks'] for x in times)
            files=soundmap.pop(m['id']+'.'+key)['sounds']
            assert len(files)==len(spec['takes'])
            for f,take in zip(files,spec['takes']):
                data=(assets/'sounds'/(f.split(':')[1]+'.ogg')).read_bytes()
                assert data==(folder/take['file']).read_bytes()
                pos=data.index(b'\x01vorbis')
                assert struct.unpack_from('<BI',data,pos+11)==(1,44100)
                assert take['peak_dbfs']<0
                count+=1
    assert not soundmap
    assert not any(p.suffix in ['.gif','.bbmodel','.mp3','.py'] for p in dest.rglob('*'))
    print(len(index),'species,',count,'mono Vorbis assets')
