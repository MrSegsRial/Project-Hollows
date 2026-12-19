from preview import render,Image,Path,ImageDraw,ImageFont
import sys
names='humanoid quadruped hunter heavy avian'.split()
def panel(paths,titles,path,w):
    canvas=Image.new('RGB',(len(paths)*w,w+52),(11,12,25))
    draw=ImageDraw.Draw(canvas)
    font=ImageFont.truetype('DejaVuSans.ttf',18)
    for i,(p,title) in enumerate(zip(paths,titles)):
        canvas.paste(Image.open(p).resize((w,w),Image.Resampling.LANCZOS),(i*w,0))
        draw.text(((i+.5)*w,w+13),title,anchor='mm',font=font,fill='#efd293')
    canvas.save(path)
if __name__=='__main__':
    n=sys.argv[1]
    folder=Path('irradiant',n,'previews')
    render(n,[-24,-54,-23,-24,-12][names.index(n)],S=860,variant='irradiant').save(folder/'preview.png')
    render(n,-10,close=True,S=288,variant='irradiant')
    if n=='humanoid':
        panel(['petra/humanoid/previews/preview.png',folder/'preview.png'],['PETRA   /   HUMANOID','IRRADIANT   /   HUMANOID'],'shared/previews/phenomena.png',520)
    if all(Path('irradiant',s,'previews/preview.png').exists() for s in names):
        panel([Path('irradiant',s,'previews/preview.png') for s in names],[s.upper() for s in names],'shared/previews/irradiant.png',416)
