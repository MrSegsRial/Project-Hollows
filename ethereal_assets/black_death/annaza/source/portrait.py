"""Render both runtime kits against an offline moonlit landscape."""
import sys
from pathlib import Path
sys.path.insert(0,'shared')
from preview import render,Image,ImageFont,ImageDraw,np
from scipy.ndimage import gaussian_filter
D=Path('black_death/annaza/previews')
def sky(x,y,center,scale):
    rng=np.random.default_rng(141)
    def grain(sy,sx):
        n=gaussian_filter(rng.normal(size=x.shape),(sy,sx))
        return n/(n.std()+1e-8)
    size=len(y)/1000
    r=np.hypot(x-.5,y-.39)
    cloud=grain(16*size,56*size)+.41*grain(4*size,23*size)+.12*grain(1*size,7*size)
    fine=rng.normal(size=x.shape)
    sky=np.array([13.,13.,17.])+np.exp(-5*r*r)[:,:,None]*[62,61,61]
    sky+=(4*cloud+1.8*fine)[:,:,None]
    h=.5+center[1]*scale
    sky+=np.exp(-abs(r-.203)*16)[:,:,None]*[112,1,1]
    sky+=np.clip((.208-r)*165,0,1)[:,:,None]*[117,22,12]
    sky+=(np.clip((.207-r)*100,0,1)*np.clip(1.1-1.5*y+.14*cloud,0,1))[:,:,None]*[30,98,64]
    sky+=np.exp(-((y-h+.105)/.13)**2)[:,:,None]*[28,20,18]
    # Basalt ridges in fog, wet stone and two contact shadows.
    for i in range(3):
        ridge=.43+i*.099+.179*np.sin(3*x+.12*i)+.015*np.sin(18*x+3*i)+cloud*.007+fine*.003
        fog=np.clip((y-ridge)*6,0,1)
        sky=np.where((y>ridge)[:,:,None],sky*(.45+.17*fog[:,:,None])+[10,11,13],sky)
    sky+=(np.exp(-((y-h+.067)/.09)**2)*(1+.14*cloud))[:,:,None]*[58,47,44]
    rock=grain(1*size,5*size)+.53*grain(3*size,14*size)+fine*.46
    ground=np.array([17.,15.,19.])+np.maximum(rock[:,:,None],-.5)*[16,12,11]
    ground+=np.clip(rock-.23,0,1.5)[:,:,None]*np.exp(-((x-.5)/.23)**2-((y-h)/.12)**2)[:,:,None]*[123,11,6]
    ground*=1-.93*np.exp(-((x-.5)/.175)**2-((y-h)/.021)**2)[:,:,None]
    sky=np.where((y>h-.042+rock*.003)[:,:,None],ground,sky)
    sky*=np.clip(1.33-1.31*((x-.5)**2+(y-.46)**2),.33,1)[:,:,None]
    for _ in range(380):
        a,b=rng.integers(3,len(y)-3,size=2)
        sky[a:a+2,b]+=[102,14,5]
    sky*=np.clip((1-y)*8,.27,1)[:,:,None]
    return sky
def view(key,angle,S,span):
    second=key=='phase_two_idle'
    maps=('phase_two_light.png','phase_two_core.png') if second else None
    return render('annaza',angle,key,S=S,variant='black_death',elevation=4,backdrop=sky,maps=maps,
        model='phase_two.json' if second else 'rig.json',framing=([0,1.81,0],span))
def title(panel,y,label,sz,color,font='DejaVuSerif.ttf'):
    ImageDraw.Draw(panel).text((panel.width//2,y),label,anchor='mm',font=ImageFont.truetype(font,sz),fill=color)
if __name__=='__main__':
    panel=Image.new('RGB',(2160,1080),'#120f17')
    for j,(k,label,angle) in enumerate([('idle','I    /    BLACK DEATH',8),('phase_two_idle','II    /    JUDGEMENT OF THE DEATH JUDGE',-3)]):
        img=view(k,angle,1500,4.94)
        title(img,88,'A N N A Z A',54,'#ffead8')
        title(img,1407,label,31,'#efddcb','DejaVuSans.ttf')
        img.save(D/('phase_two.png' if j else 'annaza.png'))
        panel.paste(img.resize((1080,1080),Image.Resampling.LANCZOS),(1080*j,0))
    panel.save(D/'phases.png')
    # Close vertical study of the lowered guard and hat brim.
    hero=render('annaza',25,'idle',S=1670,variant='black_death',elevation=3,backdrop=sky,framing=([0,1.63,0],3.97))
    hero.crop((220,0,1450,1670)).save(D/'guard.png')
