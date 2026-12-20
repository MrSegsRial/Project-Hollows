import bpy as b, math, os
from pathlib import Path
D=Path(__file__).parent
s=b.context.scene
s.render.resolution_x=s.render.resolution_y=400
s.cycles.samples=5;s.render.use_persistent_data=True
def view(i,name):
 for j,n in enumerate(['Obsidian','Reserve']):
  o=b.data.objects[n];o.hide_render=j!=i;o.hide_set(i!=j)
 for k in range(48):
  a=k*math.pi/24
  s.camera.location=(7*math.sin(a),-7*math.cos(a),2)
  s.camera.rotation_euler=((b.data.objects['Petra'].location.xyz+__import__('mathutils').Vector((0,0,1.26)))-s.camera.location).to_track_quat('-Z','Y').to_euler()
  s.render.filepath='/tmp/'+name+str(k).zfill(3)+'.png'
  b.ops.render.render(write_still=True)
view(0,'high');view(1,'low')
