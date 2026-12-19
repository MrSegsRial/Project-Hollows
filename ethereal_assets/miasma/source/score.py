"""Shared local clock for the Miasma poses, calls and performance."""
from pathlib import Path
import json
names='humanoid quadruped hunter heavy avian'.split()
specials={
 'humanoid':{'tendon_snap':(29,[13]),'raking_frenzy':(36,[15,21])},
 'quadruped':{'pounce':(30,[17]),'jaw_lunge':(23,[12])},
 'hunter':{'saw_cross':(24,[9,14]),'hook_thrust':(18,[8])},
 'heavy':{'carapace_crush':(58,[32]),'brood_heave':(61,[27,41])},
 'avian':{'talon_dive':(34,[20]),'wing_shear':(27,[12,18])}}
def score(n):
    t=[18,16,12,29,15][names.index(n)]
    return dict(discharge=(t+17,[t]),**specials[n])
def durations(n):
    i=names.index(n)
    return {k:v[i] for k,v in dict(idle=[57,48,35,64,43],growth=[23,20,14,33,19],
        contraction=[16,16,11,24,13],ether_buildup=[24,21,16,38,22],convulsion=[28,24,19,36,23],
        recovery=[21,18,13,34,20],death=[43,38,32,58,37]).items()}
def foundation(n):
    return json.loads(Path('petra',n,'animations/motion.json').read_text())
def markers(n,k,hits,ticks):
    lead=[5,6,4,9,5][names.index(n)]
    cues=[max(0,t-lead,hits[j-1]+1 if j else 0) for j,t in enumerate(hits)]
    return dict(anticipation=0,blue_cue=cues,impact=hits,recovery=min(ticks-1,hits[-1]+(6 if n=='heavy' else 3)))
programs={n:['idle',*specials[n]] for n in names}
programs['humanoid'].insert(1,'discharge')
programs['heavy'].insert(1,'sprint')
programs['avian'].insert(1,'flight')
