"""Render the five runtime rigs in a single field guide plate."""
import sys
sys.path.insert(0,'shared')
from preview import render,Image,ImageFont,ImageDraw
from score import names,Path
dest=Path('nilak/previews');dest.mkdir(exist_ok=True)
paper=Image.new('RGB',(2500,716),(11,12,25))
draw=ImageDraw.Draw(paper)
def label(x,y,text,size,color,anchor='lm'):
    draw.text((x,y),text,font=ImageFont.truetype('DejaVuSans.ttf',size),fill=color,anchor=anchor)
label(44,54,'N I L A K',47,'#def7ff')
label(2454,54,'PROJECT HOLLOW     /     ETHEREAL STUDIES     ·     06',24,'#96c6df','rm')
draw.line((44,101,2454,101),'#3f536b',2)
for i,n in enumerate(names):
    pic=render(n,[-22,-49,-9,-24,-14][i],variant='nilak',S=800,elevation=19 if n=='avian' else -11)
    paper.paste(pic.resize((500,500),Image.Resampling.LANCZOS),(i*500,111))
    label(i*500+250,652,n.upper(),27,'#cbf2ff','mm')
    draw.line((i*500+216,694,i*500+284,694),'#8bcbe4',3)
paper.save(dest/'lineup.png')
