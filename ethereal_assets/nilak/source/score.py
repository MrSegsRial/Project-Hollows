"""Nilak cue sheet. All times are local ticks at 20 Hz."""
import json
from pathlib import Path
names='humanoid quadruped hunter heavy avian'.split()
def foundation(n):
    return json.loads(Path('petra',n,'animations/motion.json').read_text())
def score(n):
    i=names.index(n)
    t=[19,16,13,33,17][i]
    return dict(glacial_discharge=(t+16,[t]),**[
        dict(rime_rake=(30,[16]),split_claw=(38,[18,24])),
        dict(ice_pounce=(32,[18]),fang_lunge=(24,[12])),
        dict(edge_flurry=(26,[10,15,20]),lance_dash=(20,[10])),
        dict(shelf_crush=(62,[35]),fault_slam=(68,[34,48])),
        dict(frost_dive=(36,[22]),wing_cut=(30,[13,20]))][i])
def durations(n):
    return {k:v[names.index(n)] for k,v in dict(idle=[72,54,48,84,52],
        frost_buildup=[28,24,18,42,21],expansion=[22,19,16,34,18],
        compression=[18,14,12,28,16],thermal_fracture=[26,23,17,39,20],
        recovery=[21,18,13,36,20],death=[46,42,38,65,43]).items()}
def markers(n,k,hits,ticks):
    # v0.0.4.3 counts down the nearest future hit for up to eight ticks.
    warning=[max(0,t-8,hits[i-1] if i else 0) for i,t in enumerate(hits)]
    cues=[max(w,t-3) for w,t in zip(warning,hits)]
    return dict(anticipation=0,warning=warning,blue_cue=cues,impact=hits,recovery=min(ticks-1,hits[-1]+(7 if n=='heavy' else 3)))
