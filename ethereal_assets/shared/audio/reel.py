"""Short mix for auditioning isolated voices, movements and the Heavy charge."""
from pathlib import Path
import numpy as np, subprocess, sys
variant=sys.argv[1] if len(sys.argv)>1 else "petra"
assert variant in ("petra","irradiant")
rate=44100
track=np.zeros((22 if variant=="irradiant" else 20)*rate)
def place(when,n,k,i=1,gain=.7):
    p=Path(variant,n,'sounds',f'{k}_{i}.ogg')
    y=np.frombuffer(subprocess.check_output(['ffmpeg','-loglevel','error','-i',str(p),'-f','f32le','-']),dtype='<f4')
    j=round(when*rate)
    track[j:j+len(y)]+=gain*y
for j,(n,k) in enumerate(zip(['humanoid','quadruped','hunter','avian'],['walk','run','lunge','wing'])):
    t=j*3
    place(t,n,k)
    place(t+.34,n,k,2)
    place(t+.74,n,'aggression')
    place(t+2.22,n,'attack',2)
place(12,'heavy','aggression')
for i in range(6):place(14.8+.35*i,'heavy','charge_step',i%4+1,.45+.06*i)
place(14.89,'heavy','charge',2,.54)
place(17.32,'heavy','slam')
if variant=='irradiant':place(20,'humanoid','radiance')
track*=.64/abs(track).max()
subprocess.run(['ffmpeg','-loglevel','error','-y','-f','f32le','-ar',str(rate),'-ac','1','-i','-','-b:a','160k',f'shared/previews/{variant}.mp3'],input=track.astype('<f4').tobytes(),check=True)
