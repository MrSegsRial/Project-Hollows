"""Photograph the actual indexed mesh with a procedural eclipse backdrop."""
import sys
from pathlib import Path
sys.path.insert(0,'shared')
from preview import render,Image,ImageFont,ImageDraw,np
D=Path('black_death/annaza/previews')
def sky(x,y,center,scale):
    rng=np.random.default_rng(141)
    r=np.hypot(x-.5,y-.382)
    col=np.array([15.,12.,19.])+np.exp(-5*r*r)[:,:,None]*[62,54,61]
    col+=np.clip((.234-r)*1500,0,1)[:,:,None]*[92,-26,-18]
    col+=np.maximum(0,1-abs(r-.245)*1650)[:,:,None]*[102,62,56]
    horizon=.5+center[1]*scale
    col+=np.exp(-((y-horizon+.062)/.084)**2)[:,:,None]*[33,20,22]
    col*=1-.72*np.exp(-((x-.5)/.224)**2-((y-horizon)/.017)**2)[:,:,None]
    mist=np.sin(x*12+y*64)+.65*np.sin(29*x+y*122)+.29*np.sin(55*x+y*211)
    col+=(3.4*mist+rng.normal(0,2.4,x.shape))[:,:,None]
    return col
def view(key,angle,S):
    maps=('phase_two_light.png','phase_two_core.png') if key=='phase_two_idle' else None
    return render('annaza',angle,key,S=S,variant='black_death',elevation=2,backdrop=sky,maps=maps)
def title(panel,y,label,sz,color):
    ImageDraw.Draw(panel).text((panel.width//2,y),label,anchor='mm',font=ImageFont.truetype('DejaVuSerif.ttf',sz),fill=color)
if __name__=='__main__':
    first=view('idle',-14,1400)
    title(first,72,'A N N A Z A',56,'#ffead8')
    title(first,1310,'T H E   D E A T H   J U D G E',26,'#f8d9c6')
    first.save(D/'annaza.png')
    panel=Image.new('RGB',(2000,1090),'#120f17')
    for j,(k,label) in enumerate([('idle','I    /    BLACK DEATH'),('phase_two_idle','II    /    JUDGEMENT OF THE DEATH JUDGE')]):
        img=first.resize((1000,1000)) if not j else view(k,-19,1200).resize((1000,1000))
        if j:
            title(img,51,'A N N A Z A',40,'#ffead8')
            title(img,936,'T H E   D E A T H   J U D G E',19,'#f8d9c6')
        panel.paste(img,(1000*j,0))
        ImageDraw.Draw(panel).text((500+j*1000,1042),label,anchor='mm',font=ImageFont.truetype('DejaVuSans.ttf',25),fill='#ffdfd2')
    panel.save(D/'phases.png')
