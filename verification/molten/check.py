"""Run after the development capture on a fresh world. Pass the runClient log as argument."""
import re,sys
text=open(sys.argv[1],errors='replace').read()
assert 'epicfight@1.12.2-2.2.8' in text
assert 'MOLTEN FAILED' not in text
assert set(re.findall(r'COMBO (\d+)',text))=={'27140','27141','27142'}
for t in (150,190):
    assert re.findall(fr'CAST {t} (\w+)',text)[:2]==['SUCCESS','FAIL']
state={int(t):(float(hp),int(heat)) for t,hp,heat in re.findall(r'MOLTEN (\d+) ([\d.]+) heat (\d+)',text)}
assert state[180][0]<state[150][0]
assert state[180][1]==100 and state[190][1]==0
assert state[220][0]<state[190][0]
print('Verified combo selection, skill damage, heat spending and duplicate rejection.')
