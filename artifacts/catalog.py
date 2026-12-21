from pathlib import Path
import json,re
root=Path('src/main/resources')
art=root/'assets/projecthollow'
entries=[]
pools=dict(STR='STR END AGI',END='END VIT STR',INT='INT PER VIT',VIT='VIT END INT',PER='PER AGI INT',AGI='AGI PER STR')
ranges=[(1,3,1,2),(3,5,1,3),(5,8,2,4),(8,12,3,6),(12,18,4,9),(18,25,6,12),(25,35,8,17),(35,50,12,25),(50,70,17,35),(70,95,23,45),(95,125,30,60),(125,165,40,80),(165,210,50,100),(210,270,65,135),(270,340,85,170),(340,420,100,210),(400,600,125,300),(600,1000,180,500)]
tier=-1
for line in Path('artifacts/designs.txt').read_text().splitlines():
 if '|' not in line:
  tier+=1;rank=line;continue
 name,design=line.split('|')
 id='artifact_'+re.sub('[^a-z0-9]+','_',name.lower().replace("'",''))
 pool=pools[design.split()[1]].split()
 entries.append(dict(id=id,name=name,rank=rank,pool=pool,positive=list(ranges[tier][:2]),negative=list(ranges[tier][2:]),flawless=.05,design=design))
assert len(set(e['id'] for e in entries))==len(entries)==142
if __name__=='__main__':
 (root/'ascension/artifacts.json').write_text(json.dumps([{k:v for k,v in e.items() if k!='design'} for e in entries],indent=1)+'\n')
