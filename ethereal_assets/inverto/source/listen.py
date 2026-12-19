"""Inverto audition reel. Uses only the exported Vorbis takes."""
from pathlib import Path
import numpy as np,subprocess
rate=44100
mix=np.zeros(28*rate)
def play(time,name,key,i=1,gain=.72):
    path=Path('inverto',name,'sounds',f'{key}_{i}.ogg')
    data=subprocess.check_output(['ffmpeg','-loglevel','error','-i',str(path),'-f','f32le','-'])
    x=np.frombuffer(data,dtype='<f4')
    a=round(time*rate)
    mix[a:a+len(x)]+=gain*x
for j,(n,k) in enumerate(zip(['humanoid','quadruped','hunter','avian'],['walk','run','lunge','wing'])):
    t=4*j
    play(t,n,k)
    play(t+.38,n,k,2)
    play(t+.92,n,'aggression')
    play(t+2.59,n,['fragment','attack','teleport_attack','takeoff'][j])
play(16,'heavy','aggression')
for i in range(5):play(19+.35*i,'heavy','charge_step',i%4+1,.52+.07*i)
play(19,'heavy','charge',2,.48)
play(21.15,'heavy','slam')
play(23.6,'humanoid','disappear')
play(24.68,'humanoid','reappear')
play(25.78,'humanoid','teleport_attack')
mix*=.57/abs(mix).max()
subprocess.run(['ffmpeg','-loglevel','error','-y','-f','f32le','-ar',str(rate),'-ac','1','-i','-','-b:a','160k','inverto/previews/inverto.mp3'],input=mix.astype('<f4').tobytes(),check=True)
