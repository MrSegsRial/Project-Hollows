import sys,json
sys.path.insert(0,'shared')
from preview import render
from PIL import Image,ImageFont,ImageDraw
from pathlib import Path
from multiprocessing import Pool

names='humanoid quadruped hunter heavy avian'.split()
angles=[-24,-54,-6,-22,-11]
widths=[4.6,5.8,6.0,10.1,8.2]
def shot(args):
    i,k,t,hide=args
    if hide:return Image.new('RGB',(304,304),(11,12,25))
    return render(names[i],angles[i],k,t,S=304,variant='inverto',
                  framing=([0,[1.57,1.27,1.59,2.29,.99][i],0],widths[i]))
def sheet():
    canvas=Image.new('RGB',(2100,480),(11,12,25))
    for i,n in enumerate(names):
        im=Image.open(f'inverto/{n}/previews/preview.png')
        canvas.paste(im.resize((420,420),Image.Resampling.LANCZOS),(420*i,0))
        ImageDraw.Draw(canvas).text((420*i+210,438),n.upper(),anchor='mm',font=ImageFont.truetype('DejaVuSans.ttf',19),fill='#6bf7e7')
    canvas.save('inverto/previews/lineup.png')
if __name__=='__main__':
    sheet()
    with Pool(2) as pool:
        for i,n in enumerate(names):
            p=Path('inverto',n)
            clips=json.loads((p/'animations/motion.json').read_text())
            tasks=[];times=[]
            for k in ['idle','fragment','reassemble','disappear','reappear','teleport_attack','death']:
                c=clips[k]
                low,high=c.get('hide_ticks',[-1,-1])
                for t in range(0,c['ticks'],2):
                    tasks.append((i,k,t,low<=t<=high))
                    times.append(50*min(2,c['ticks']-t))
            frames=pool.map(shot,tasks,chunksize=3)
            frames[0].save(p/'previews/spatial.gif',save_all=True,append_images=frames[1:],duration=times,loop=0)
            print(n,flush=True)
