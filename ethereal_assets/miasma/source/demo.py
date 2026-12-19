"""Trigger the actual motion cues, retaining intended silence before each rupture."""
import numpy as np,subprocess
from score import *
from tempfile import TemporaryDirectory
from scipy.io.wavfile import write
rate=44100
def soundtrack(tmp):
    cursor=0
    sources=[]
    for n,keys in programs.items():
        p=Path('miasma',n)
        events=json.loads((p/'sounds/events.json').read_text())['events']
        motion=json.loads((p/'animations/motion.json').read_text())
        print(n,cursor/20,flush=True)
        for k in keys:
            for event in events.values():
                cue = event['cues_ticks'].get(k,[])
                if k=='idle' and 'on_aggression' in event['cues_ticks']:
                    cue=[6 if n=='heavy' else 8]
                for j,t in enumerate(cue):
                    file=p/event['takes'][j%len(event['takes'])]['file']
                    data=subprocess.check_output(['ffmpeg','-loglevel','error','-i',str(file),'-f','f32le','-'])
                    sources.append((round((cursor+t)*rate/20),np.frombuffer(data,dtype='<f4')*event['volume']))
            cursor+=motion[k]['ticks']
    mix=np.zeros(cursor*rate//20)
    for a,signal in sources:
        length=min(len(signal),len(mix)-a)
        mix[a:a+length]+=signal[:length]
    mix*=.55/abs(mix).max()
    write(tmp+'/mix.wav',rate,(32767*mix).astype('<i2'))
    subprocess.run(['ffmpeg','-loglevel','error','-y','-i',tmp+'/mix.wav','-b:a','160k','miasma/previews/miasma.mp3'],check=True)
    print(cursor/20,'seconds')
if __name__=='__main__':
    with TemporaryDirectory() as tmp:soundtrack(tmp)
