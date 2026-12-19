"""Create stable orthographic shot sequences. Translation is measured in block space."""
import sys,os
sys.path.insert(0,'shared')
from preview import render,Image,ImageFont,ImageDraw
from score import *
from multiprocessing import Pool
from tempfile import TemporaryDirectory
from demo import soundtrack
import subprocess
root=Path('miasma')
views=[-24,-49,-7,-18,-11]
def still(args):
    n,k,t,center,width=args
    return render(n,views[names.index(n)],k,t,356,variant='miasma',framing=(center,width))
def sheet():
    canvas=Image.new('RGB',(2300,516),(11,12,25))
    for i,n in enumerate(names):
        im=Image.open(root/n/'previews/preview.png')
        canvas.paste(im.resize((460,460),Image.Resampling.LANCZOS),(460*i,0))
        ImageDraw.Draw(canvas).text((460*i+230,474),n.upper(),anchor='mm',font=ImageFont.truetype('DejaVuSans.ttf',20),fill='#84ff43')
    canvas.save(root/'previews/lineup.png')
if __name__=='__main__':
    sheet()
    with TemporaryDirectory() as tmp,Pool(2) as pool:
        video=[]
        for i,n in enumerate(names):
            meta=json.loads((root/n/'manifest.json').read_text())
            center=meta['bounds']['center']
            width=[3.88,4.44,4.83,8.3,6.22][i]
            frames=[];times=[]
            for k in programs[n]:
                c=meta['animations'][k]
                ticks=c['duration_ticks']
                start=0
                marks=sorted(set(range(0,ticks,2))|set(c['impact_ticks']))
                durations=[b-a for a,b in zip(marks,marks[1:]+[ticks])]
                for t,img,d in zip(marks,pool.map(still,[(n,k,t,center,width) for t in marks],chunksize=3),durations):
                    frames.append(img)
                    times.append(50*d)
                    panel=Image.new('RGB',(640,400),(11,12,25))
                    panel.paste(img,(260,22))
                    pen=ImageDraw.Draw(panel)
                    for y,text,sz,color in [(65,'MIASMA   /   0'+str(i+1),15,'#8eef65'),(105,n.title(),34,'#f4f9ff'),(191,k.replace('_',' ').title(),18,'#78ee39'),(228,f'Tick  {t:02}  /  {ticks:02}',15,'#b6b9d3')]:
                        pen.text((25,y),text,font=ImageFont.truetype('DejaVuSans.ttf',sz),fill=color)
                    pen.rectangle((25,264,233,267),fill='#394552')
                    pen.rectangle((25,264,25+208*(t+d)/ticks,267),fill='#55e51b')
                    for mark in c.get("markers",{}).get("blue_cue",[]):
                        x=25+208*mark/ticks
                        pen.rectangle((x-2,254,x+2,264),fill="#328dff")
                    for mark in c["impact_ticks"]:
                        x=25+208*mark/ticks
                        pen.rectangle((x-1,260,x+1,271),fill='#fff0e9')
                    f=Path(tmp,f'{len(video)}.png')
                    panel.save(f)
                    video.extend([f]*d)
            frames[0].save(root/n/'previews/performance.gif',save_all=True,append_images=frames[1:],duration=times,loop=0)
            print(n,flush=True)
        for i,f in enumerate(video):os.link(f,Path(tmp,f'frame{i:04}.png'))
        soundtrack(tmp)
        subprocess.run(['ffmpeg','-loglevel','error','-y','-framerate','20','-i',tmp+'/frame%04d.png','-i',tmp+'/mix.wav','-c:v','libx264','-crf','17','-pix_fmt','yuv420p','-c:a','aac','-b:a','160k','-movflags','+faststart',str(root/'previews/performance.mp4')],check=True)
