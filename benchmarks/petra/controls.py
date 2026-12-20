"""Editor overlays. Run on Petra.blend after export. No extra runtime bones."""
import bpy as b,math
s=b.context.scene
rig=b.data.objects['Petra']
if 'FK ring' not in b.data.objects:
 for name in ['FK ring','FK kite']:
  N=24 if name=='FK ring' else 4
  m=b.data.meshes.new(name)
  m.from_pydata([(math.cos(i*math.tau/N),0,math.sin(i*math.tau/N)) for i in range(N)],[(i,(i+1)%N) for i in range(N)],[])
  shape=b.data.objects.new(name,m)
 for p in rig.pose.bones:
  n=p.name.split('.')[0]
  r=dict(root=.61,pelvis=.27,spine=.22,thorax=.38,mask=.21,neck=.15,upper=.171,forearm=.178,palm=.152,thigh=.163,shin=.14,foot=.132,pauldron=.246,clavicle=.148).get(n,.044)
  p.custom_shape=b.data.objects['FK kite' if n.startswith(('socket','digit','hook','thumb')) else 'FK ring']
  p.use_custom_shape_bone_size=False
  p.custom_shape_scale_xyz=(r,r,r)
  if n.startswith(('digit','hook','thumb')):p.custom_shape_translation.y=p.length*.5
  if n.startswith('socket'):p.bone.use_deform=False
 for side in ['.L','.R']:
  group=rig.data.collections.new('Leg'+side)
  for part in ['thigh','shin','foot']:group.assign(rig.data.bones[part+side])
 rig.animation_data.action.name='Petra | breath - rake - recoil'
 for area in b.context.screen.areas:
  if area.type=='VIEW_3D':
   a=area.spaces.active
   a.shading.color_type='MATERIAL';a.region_3d.view_distance=4.4;a.region_3d.view_location=(0,0,1.24)
   a.region_3d.view_perspective='CAMERA'
 for m in b.data.materials:
  if m.use_nodes:m.diffuse_color=m.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value
 rig.show_in_front=False
 b.ops.wm.save_as_mainfile(filepath=b.data.filepath,compress=True)
