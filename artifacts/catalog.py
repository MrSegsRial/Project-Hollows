from pathlib import Path
import json,re
root=Path('src/main/resources')
art=root/'assets/projecthollow'
entries=[]
pools=dict(STR='STR END AGI',END='END VIT STR',INT='INT PER VIT',VIT='VIT END INT',PER='PER AGI INT',AGI='AGI PER STR')
tier=-1
for line in Path('artifacts/designs.txt').read_text().splitlines():
 if '|' not in line:
  tier+=1;rank=line;continue
 name,design=line.split('|')
 id='artifact_'+re.sub('[^a-z0-9]+','_',name.lower().replace("'",''))
 pool=pools[design.split()[1]].split()
 entries.append(dict(id=id,name=name,rank=rank,pool=pool,positive=[1+tier//3,2+tier],negative=[1,1+tier//3],flawless=.05,design=design))
assert len(set(e['id'] for e in entries))==len(entries)==142
if __name__=='__main__':
 (root/'ascension/artifacts.json').write_text(json.dumps([{k:v for k,v in e.items() if k!='design'} for e in entries],indent=1)+'\n')
