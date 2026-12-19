from pathlib import Path
import sys
sys.path.insert(0,'shared')
from preview import render
n=sys.argv[1]
angle=dict(humanoid=-24,quadruped=-54,hunter=-27,heavy=-22,avian=-11)[n]
dest=Path('inverto',n,'previews')
render(n,angle,S=920,variant='inverto').save(dest/'preview.png')
render(n,-12,close=True,S=288,variant='inverto')
