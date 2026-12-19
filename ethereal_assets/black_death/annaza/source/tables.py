from catalog import D,read
data=read('animations/combat.json')['clips']
with (D/'TIMING.md').open('w') as f:
    def row(*values): print('|',' | '.join(map(str,values)),'|',file=f)
    print("""# Annaza · attack and cue sheet

All times are absolute local ticks from clip entry. Strike recovery marks the first release frame of that blow. A later windup can begin during the follow-through. Red signals fatal and dodge-only. Blue and gold both permit a parry or dodge. Gold emphasizes the clash or heavy sweep. The recommendations carry no damage logic.

## Individual strikes
""",file=f)
    row('Clip','Blade','Anticipation','Warning','Bright','Indicator','Impact','Release')
    row(*['---']*8)
    for k,c in data.items():
        for h in c.get('strikes',[]):
            row(k,h['blades'],*[h[v] for v in ['anticipation','warning','bright','indicator','impact','recovery']])
    print("""
## Complete library

The final column uses sound event suffixes and absolute local ticks. The phase column lists availability. Travel and branch details are in [combat.json](animations/combat.json).
""",file=f)
    row('Clip','Ticks','Loop','Phase','Sound cues')
    row(*['---']*5)
    for k,c in data.items():
        sounds=sorted((t,s) for s,ts in c['sound_cues'].items() for t in ts)
        row(k,c['duration'],'yes' if c['loop'] else 'no',', '.join(map(str,c['phase'])),', '.join(f'{s} @ {t:g}' for t,s in sounds) or '—')
