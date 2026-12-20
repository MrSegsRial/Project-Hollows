import subprocess
mesh=b.data.meshes.new(R);mesh.from_pydata([v*size for v in verts],[],faces);mesh.update()
ob=b.data.objects.new(R,mesh);b.context.scene.collection.objects.link(ob)
def active(o):
 b.ops.object.select_all(action='DESELECT');o.select_set(True);b.context.view_layer.objects.active=o
active(ob)
for n in bones:
 g=ob.vertex_groups.new(name=n)
 for i,w in enumerate(weights):
  if n in w:g.add([i],w[n],'REPLACE')
b.ops.object.mode_set(mode='EDIT');b.ops.mesh.select_all(action='SELECT');b.ops.mesh.normals_make_consistent(inside=False)
b.ops.uv.smart_project(angle_limit=1.2,island_margin=.005,margin_method='FRACTION')
b.ops.object.mode_set(mode='OBJECT')
uv=mesh.uv_layers.active.data
json.dump([palette,[(c,[tuple(uv[j].uv) for j in p.loop_indices]) for p,c in zip(mesh.polygons,colors)]],open('islands.json','w'))
subprocess.run(['python',str(D.parent/'paint.py')],check=True)
os.unlink('islands.json')
img=b.data.images.load(str(D/'hide.png'));img.pack()
for name,r,m,e in [('Hide',.71,0,0),('Hammered',.34,.65,0),('Flame',.38,.05,1.64)]:
 a=b.data.materials.new(name);a.use_nodes=True;mesh.materials.append(a)
 bs=a.node_tree.nodes['Principled BSDF'].inputs
 node=a.node_tree.nodes.new('ShaderNodeTexImage');node.image=img;node.interpolation="Closest"
 a.node_tree.links.new(node.outputs[0],bs['Base Color']);bs['Metallic'].default_value=m;bs['Roughness'].default_value=r
 if e:a.node_tree.links.new(node.outputs[0],bs['Emission Color']);bs['Emission Strength'].default_value=e
for p,c in zip(mesh.polygons,colors):
 p.material_index=1 if c in [6,7,8] else 2 if c in [3,11] else 0
 p.use_smooth=False
S=b.context.scene
rig=b.data.objects.new('Tribe',b.data.armatures.new('Tribe'));S.collection.objects.link(rig);active(rig)
b.ops.object.mode_set(mode='EDIT')
for n,(p,a,z) in bones.items():
 e=rig.data.edit_bones.new(n);e.head=a;e.tail=z
 if p:e.parent=rig.data.edit_bones[p]
b.ops.object.mode_set(mode='OBJECT')
ob.parent=rig;ob.modifiers.new('Skin','ARMATURE').object=rig;rig.data.display_type='STICK'
S.render.fps=20;S.frame_start=1
clips={};at=1
def clip(k,T,func,loop=False,hits=[],events={},recover=None):
 global at
 clips[k]=dict(first=at,ticks=T,loop=loop,physical=hits,events=events)
 if recover:clips[k].update(telegraph=[0,(hits or list(events.values()))[0]-2],recovery=[recover,T])
 S.timeline_markers.new(k,frame=at)
 for t in range(T+1):
  state=func(t)
  for n,p in rig.pose.bones.items():
   x,y,z=state.get(n,(0,0,0))
   r=p.bone.matrix_local.to_quaternion()
   p.rotation_quaternion=r.inverted()@Quaternion((0,0,1),z*pi/180)@Quaternion((0,1,0),y*pi/180)@Quaternion((1,0,0),x*pi/180)@r
   p.keyframe_insert('rotation_quaternion',frame=at+t)
   if n=='socket_string':
    p.location=r.inverted()@(V(state.get('pull',(0,0,0)))*size);p.keyframe_insert('location',frame=at+t)
   if n=='pelvis':
    p.location=r.inverted()@(V(state.get('move',(0,0,0)))*size);p.keyframe_insert('location',frame=at+t)
  if R=="archer" and k=="attack":
   S.frame_set(at+t);b.context.view_layer.update()
   nock=rig.pose.bones["socket_string"];target=rig.pose.bones["socket_weapon_r"].head.copy()
   w=min(1,t/7,max(0,(19-t)))
   transform=nock.matrix.copy();transform.translation=nock.head.lerp(target,w)
   nock.matrix=transform;nock.keyframe_insert("location",frame=at+t)
 at+=T+1
def gait(t,T,speed):
 a=t*pi*2/T;v=sin(a);q=cos(a)
 d={'body':(3+speed*.23+2*q,0,.28*speed*v),'head':(-.18*speed,0,-.21*speed*v),'move':(0,0,.009*q if not speed else -.029*abs(q)),'jaw':(4+3*q,0,0)}
 for side,s in [('_r',1),('_l',-1)]:
  k=max(0,s*q)*speed
  d['thigh'+side]=(s*v*speed-.54*k,0,0);d['shin'+side]=(k*1.38,0,0);d['foot'+side]=(-s*v*speed-.65*k,0,0)
  d['upper'+side]=(s*v*speed*.69+3*q,0,0);d['elbow'+side]=(-.31*speed,0,0)
  d['ear'+side]=(0,s*5*sin(a-.8),0)
 return d
for k,T,s in [('idle',40,0),('walk',24,27),('run',14,48)]:clip(k,T,lambda t:gait(t,T,s),True)
def pose(lean=0,yaw=0,right=0,left=0,wrist=0,drop=0,shift=0):
 return {'body':(lean,0,yaw),'head':(-lean*.44,0,-yaw*.59),'upper_r':(right,-12,0),'upper_l':(left,12,0),'hand_r':(wrist,0,0),'jaw':(abs(lean)*.6,0,0),'move':(shift,0,-drop),'thigh_l':(-drop*190,0,0),'thigh_r':(-drop*190,0,0),'shin_r':(drop*385,0,0),'shin_l':(drop*385,0,0),'foot_l':(-drop*195,0,0),'foot_r':(-drop*195,0,0)}
rest=pose(6,12,-11,-22,12,.026)
def action(k,T,frames,hits=[],events={},release=None):
 def sample(t):
  for (a,f),(z,g) in zip(frames,frames[1:]):
   if t<=z:
    u=(t-a)/(z-a);u=u*u*(3-2*u)
    return {n:tuple((1-u)*x+u*y for x,y in zip(f.get(n,(0,0,0)),g.get(n,(0,0,0)))) for n in f.keys()|g.keys()}
 clip(k,T,sample,False,hits,events,release)
clip('combat',24,lambda t:pose(7+2*sin(t*pi/12),12,-12,-24,14,.035),True)
for k,T,p in [('stagger',12,pose(-19,-18,20,8,0,.05)),('heavy_stagger',22,pose(-36,23,35,24,24,.114))]:
 action(k,T,[(0,rest),(3,p),(T//2,pose(26,14,8,4,0,.087)),(T,rest)])
fallen={'pelvis':(-87,0,0),'move':(0,0,-.313),'upper_l':(-25,36,0),'upper_r':(-25,-36,0)}
action('death',26,[(0,rest),(5,pose(-18,8,23,26)),(17,fallen),(26,fallen)])
action('spawn',20,[(0,pose(68,0,4,4,20,.165)),(14,pose(-9,-8,-12,-10)),(20,rest)])
load=pose(3,27,-109,-6,-24,.06);cut=pose(22,-19,-43,8,64,.038)
if R=='fighter':
 action('attack',19,[(0,rest),(7,load),(10,cut),(13,pose(16,-33,-12,7,63)),(19,rest)],[10],{},13)
 action('block',16,[(0,rest),(4,pose(7,24,1,-53,5,.048)),(10,pose(-4,17,5,-41)),(16,rest)],[],{'guard':4},10)
 action('combo',27,[(0,rest),(5,load),(8,cut),(12,pose(12,-32,-66,-12,45)),(16,pose(12,26,-64,13,52)),(20,pose(9,31,-24,0)),(27,rest)],[8,16],{},20)
exec((D.parent/'moves.py').read_text())
S.frame_end=at-1;S.frame_set(1)
tri=sum(len(p.vertices)-2 for p in mesh.polygons)
print('COUNT',tri,len(bones),flush=True)
meta=dict(id='goblin_'+R,rank=rank,scale=size,triangles=tri,bones=len(bones),fps=20,clips=clips,sockets=[k for k in bones if k.startswith(('tip','socket'))])
json.dump(meta,open('combat.json','w'),indent=2)
S.render.engine='CYCLES';S.cycles.samples=10;S.cycles.use_denoising=False;S.cycles.max_bounces=1
S.render.resolution_x=S.render.resolution_y=480;S.render.resolution_percentage=100
S.world=b.data.worlds.new('Ash');S.world.color=(.042,.033,.055)
S.view_settings.look='AgX - Medium High Contrast'
def aim(o,loc):
 o.location=V(loc)*size;o.rotation_euler=(V((0,-.06,.743))*size-o.location).to_track_quat('-Z','Y').to_euler()
for p,c,w in [((-2,-4,4),(1,.76,.55),310),((3,-2,2),(.53,.74,1),160),((1,2,3),(1,.52,.24),440)]:
 b.ops.object.light_add(type='AREA');a=b.context.object;a.data.energy=w*size**2;a.data.color=c;a.data.size=1.1*size;aim(a,p)
b.ops.object.camera_add();cam=S.camera=b.context.object;cam.data.type='ORTHO';cam.data.ortho_scale=1.85*size
aim(cam,(1,-5,1.55));active(rig);ob.select_set(True)
b.context.preferences.filepaths.save_version=0
b.ops.wm.save_as_mainfile(filepath=str(D/'master.blend'),compress=True)
b.ops.export_scene.gltf(filepath=str(D/'model.glb'),use_selection=True,export_format='GLB',export_animation_mode='SCENE',export_force_sampling=True)
for j,a in enumerate([.22,-1.35,2.82]):
 aim(cam,(5*sin(a),-5*cos(a),1.5));S.render.filepath=str(D/f'view{j}.png');b.ops.render.render(write_still=True)
