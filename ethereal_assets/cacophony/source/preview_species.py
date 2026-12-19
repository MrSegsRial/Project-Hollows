from pathlib import Path
import sys
sys.path.insert(0,'shared')
from preview import render
n=sys.argv[1]
angle=dict(humanoid=-24,quadruped=-54,hunter=-19,heavy=-22,avian=-11)[n]
dest=Path('cacophony',n,'previews')
render(n,angle,S=920,variant='cacophony').save(dest/'preview.png')
render(n,-12,close=True,S=288,variant='cacophony')
