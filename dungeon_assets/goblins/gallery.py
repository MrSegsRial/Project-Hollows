import subprocess,json
data=json.load(open('index.json'))
def board(view,out):
 args=['ffmpeg','-y','-loglevel','error']
 for c in data:args+=['-i',c['role']+'/'+view]
 labels=[]
 for i,c in enumerate(data):
  text=c['role'].title()+'    /    '+c['rank']
  labels.append(f"[{i}:v]scale=420:420,pad=420:476:0:0:color=0x15151e,drawtext=fontfile=/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf:text='{text}':x=24:y=432:fontsize=23:fontcolor=0xf4dcb0[p{i}]")
 chain=';'.join(labels)+';'+''.join('[p%d]'%i for i in range(6))+'xstack=inputs=6:layout=0_0|420_0|840_0|0_476|420_476|840_476'
 subprocess.run(args+['-filter_complex',chain]+(['-frames:v','1'] if out.endswith('png') else ['-pix_fmt','yuv420p','-crf','17','-movflags','+faststart'])+[out],check=True)
board('sky.png','tribe.png')
board('reel.mp4','motions.mp4')
