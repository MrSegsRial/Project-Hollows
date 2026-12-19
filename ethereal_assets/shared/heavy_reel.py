from preview import render
from PIL import Image
from pathlib import Path
from multiprocessing import Pool
import sys

sequence=[('walk_to_sprint',24),('sprint',18),('sprint',18),('sprint_to_charge',16),
          ('charge',14),('charge',14),('charge_to_sprint',16),('sprint_stop',24)]
def frame(args):
    clip,t,angle,distance,travel,age=args
    return render('heavy',angle,clip,t,480,track=(distance,travel,age)).resize((360,360),Image.Resampling.LANCZOS)

def shots():
    travel=0
    age=0
    for key,length in sequence:
        import json
        v,w=json.loads(Path('petra/heavy/animations/motion.json').read_text())[key]['speed_bps']
        for i in range(length):
            yield key,i,-56,8.7,travel,age
            a=(i+.5)/length
            travel+=(v+(w-v)*a*a*(3-2*a))/20
            age+=1
def approach():
    for i in range(42):
        yield 'charge',i%14,0,23.6-.42*i,0,i
if __name__=='__main__':
    dest=Path('petra/heavy/previews')
    with Pool(2) as pool:
        if 'test' in sys.argv:
            frames=pool.map(frame,[list(shots())[i] for i in [24,29,33,77]]+[list(approach())[i] for i in [34,41]])
            sheet=Image.new('RGB',(1080,720))
            for i,pic in enumerate(frames):sheet.paste(pic,(i%3*360,i//3*360))
            sheet.resize((810,540)).save('../../small.png')
        else:
            for name,frames in [('charge',approach()),('sprint',shots())]:
                images=pool.map(frame,list(frames))
                images[0].save(dest/(name+'.gif'),save_all=True,append_images=images[1:],duration=50,loop=0)
                if name=='sprint':
                    # Use a fixed studio floor for a short loop without a camera cut.
                    loop=pool.map(frame,[('sprint',i,-56,8.7,0,0) for i in range(18)])
                    loop[0].save(dest/'loop.gif',save_all=True,append_images=loop[1:],duration=50,loop=0)
