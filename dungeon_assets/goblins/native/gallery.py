from preview import *
import preview as p
roles='scout fighter archer assassin shaman chieftain'.split()
def load(role):
 p.actor=n='goblin_'+role
 p.bones=json.loads((A/f'geo/{n}.geo.json').read_text())['minecraft:geometry'][0]['bones']
 p.tex=np.array(Image.open(A/f'textures/entity/{n}.png'))[:,:,:3]
 p.clips=json.loads((A/f'animations/{n}.animation.json').read_text())['animations']
 return json.loads((D/('timing.json' if role=='fighter' else role+'.json')).read_text())
def board(N,action=False):
 im=Image.new('RGB',(N*3,(N+50)*2),'#161a23')
 for j,r in enumerate(roles):
  m=load(r);x=j%3*N;y=j//3*(N+50)
  pose=('attack',[6,10,16,9,20,22][j]) if action else ('idle',6)
  a=render(*pose,([37,36,-65,31,-54,42] if action else [25,25,-48,25,-50,32])[j],N,-13,(53 if j==5 else 34) if action else (46 if j==5 else 32))
  im.paste(a,(x,y))
  ImageDraw.Draw(im).text((x+19,y+N+10),r.title()+'    /    '+m['rank'],font=ImageFont.truetype('DejaVuSans.ttf',20),fill='#ecd7ad')
 im.save('strikes.png' if action else 'lineup.png')
if __name__=='__main__':board(460);board(460,True)
