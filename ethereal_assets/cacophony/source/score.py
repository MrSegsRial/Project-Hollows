"""Cacophony timing. All numbers are local ticks, including fractional foot contacts."""
from pathlib import Path
import json
names=['humanoid','quadruped','hunter','heavy','avian']
specials={
 'humanoid':{'rib_chorus':(44,[18,26])},
 'quadruped':{'howl':(48,[20,28]),'pounce':(26,[14])},
 'hunter':{'fork_lunge':(21,[11]),'blade_trill':(28,[10,14,18])},
 'heavy':{'shockwave':(64,[34]),'seismic_chord':(78,[38,52])},
 'avian':{'sonic_scream':(42,[16,24]),'aerial_dive':(32,[19])}}
def score(n):
    i=names.index(n)
    first=[15,17,10,26,13][i]
    attacks=dict(sonic_pulse=(first+15,[first]),
                 sustained=(first+36,[first,first+8,first+16]),
                 resonance_overload=(first+31,[first+9]))
    attacks.update(specials[n])
    return attacks

def foundation(n):
    return json.loads(Path('petra',n,'animations/motion.json').read_text())

def markers(n,key,hits,ticks):
    lead={'humanoid':5,'quadruped':6,'hunter':4,'heavy':8,'avian':5}[n]
    return dict(anticipation=0,blue_cue=[max(0,t-min(lead, (t-hits[i-1])-1 if i else lead))
        for i,t in enumerate(hits)],impact=hits,recovery=min(ticks-1,hits[-1]+(6 if n=='heavy' else 3)))

def durations(n):
    j=names.index(n)
    return dict(resonance_idle=[52,48,32,72,40][j],acoustic_buildup=[22,24,14,36,18][j],
                chamber_expansion=[18,20,12,30,16][j],acoustic_recovery=[20,22,14,34,18][j],
                death=[38,40,28,56,32][j])

programs={n:['resonance_idle',*specials[n]] for n in names}
programs['humanoid'].append('sonic_pulse')
programs['heavy'].insert(1,'sprint')
