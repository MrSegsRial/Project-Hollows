"""Render the five ceremonial flares with fixed framing."""
from multiprocessing import Pool
from solar_preview import render,Image,names

def panel(args):
    i,t=args
    distance=[5.3,6.7,5.9,9.2,7.6][i]
    return render(names[i],[-24,-54,-23,-24,-12][i],'radiance',t,S=256,
                  track=(distance,0,t),variant='irradiant')
if __name__=='__main__':
    frames=[]
    with Pool(2) as pool:
        for t in range(0,36,2):
            frame=Image.new('RGB',(1280,256))
            for i,img in enumerate(pool.map(panel,[(i,t) for i in range(5)])):
                frame.paste(img,(256*i,0))
            frames.append(frame)
    frames[0].save('shared/previews/radiance.gif',save_all=True,append_images=frames[1:],duration=100,loop=0)
