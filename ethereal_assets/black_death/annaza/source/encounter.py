import flow_preview as film
from flow import A,np
shots=[]
for name,k,start,end in [('Twin Crimson','twin_crimson',4,31),('Hellfire Dominion','hellfire_dominion',13,51),('Final Verdict','final_verdict',0,94)]:
    wide=name.startswith('H')
    shots.append((k,np.arange(start,end+.1,.5),[(name+'   /   ½ speed',dict(az=-34,span=23 if wide else 8)),('Ground detail' if wide else 'Frontal   /   release tracking',dict(az=55 if wide else 0,span=12 if wide else 8))]))
film.elev=-16
film.video('encounter',shots)
