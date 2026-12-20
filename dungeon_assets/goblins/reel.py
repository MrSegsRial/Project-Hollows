import bpy as b,json,subprocess
from pathlib import Path
d=Path(b.data.filepath).parent;s=b.context.scene
clips=json.load(open(d/'combat.json'))['clips']
s.render.resolution_x=s.render.resolution_y=272;s.cycles.samples=2;s.render.use_persistent_data=True
s.camera.data.ortho_scale*=1.12
s.camera.location.x=-1.8*s.camera.location.x
from mathutils import Vector
s.camera.rotation_euler=(Vector((0,0,.74))*s.camera.data.ortho_scale/2.072-s.camera.location).to_track_quat('-Z','Y').to_euler()
exec((d.parent/"diffuse.py").read_text())
if d.name in ("chieftain","shaman"):s.camera.data.ortho_scale*=1.29
i=0
for k,c in clips.items():
 if k in ('spawn','stagger','heavy_stagger','death','combat'):continue
 for t in range(0,c['ticks'],2):
  s.frame_set(c['first']+t);s.render.filepath='/tmp/'+d.name+'%03d.png'%i;b.ops.render.render(write_still=True);i+=1
subprocess.run(['ffmpeg','-y','-loglevel','error','-framerate','10','-i','/tmp/'+d.name+'%03d.png','-frames:v',str(i),'-c:v','libx264','-pix_fmt','yuv420p','-crf','15','-movflags','+faststart',str(d/'reel.mp4')],check=True)
