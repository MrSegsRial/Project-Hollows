import bpy as b,math,json,os,sys
from mathutils import Vector as V,Quaternion
from math import pi,sin,cos
from pathlib import Path
D=Path(__file__).parent
os.chdir(D)
b.ops.wm.read_factory_settings(use_empty=True)
S=b.context.scene
S.world=b.data.worlds.new('Dusk');S.world.color=(.055,.052,.084)
S.render.engine='CYCLES';S.cycles.samples=16;S.cycles.use_denoising=False;S.cycles.max_bounces=2
S.render.resolution_x=S.render.resolution_y=640;S.render.resolution_percentage=100
S.render.fps=20;S.frame_start=1;S.frame_end=81
S.view_settings.look='AgX - Medium High Contrast'
def mat(name,c,r,m,e=0):
 a=b.data.materials.new(name);a.use_nodes=True
 p=a.node_tree.nodes.get('Principled BSDF').inputs
 p['Base Color'].default_value=(*c,1);p['Roughness'].default_value=r;p['Metallic'].default_value=m
 p['Emission Color'].default_value=(*c,1);p['Emission Strength'].default_value=e
 return a
mats=[mat(*x) for x in [('Sinew',(.012,.006,.025),.55,.12),('Onyx',(.024,.021,.049),.29,.56),('Slate',(.085,.072,.138),.31,.69),('Amethyst',(.26,.016,.52),.21,.44),('Flux',(.34,.002,1),.24,.15,1.8),('Ion',(.036,.85,1),.25,.18,4),('Pearl',(.33,.31,.46),.28,.55)]]
bones={}
def bone(n,p,x,y):bones[n]=(p,V(x),V(y));return n
root=bone('root',None,(0,0,0),(0,0,.2))
pel=bone('pelvis',root,(0,0,1.06),(0,0,1.32))
sp=bone('spine',pel,(0,0,1.32),(0,-.02,1.56))
ch=bone('thorax',sp,(0,-.02,1.56),(0,-.08,1.97))
neck=bone('neck',ch,(0,-.08,1.97),(0,-.2,2.14))
head=bone('mask',neck,(0,-.2,2.14),(0,-.23,2.4))
core=bone('socket_core',ch,(0,-.353,1.815),(0,-.48,1.815))
def mesh(name,verts,faces,ids,weights):
 me=b.data.meshes.new(name);me.from_pydata(verts,[],faces);me.update()
 ob=b.data.objects.new(name,me);S.collection.objects.link(ob)
 for a in mats:me.materials.append(a)
 for p,i in zip(me.polygons,ids):p.material_index=i
 for n in set(k for w in weights for k in w):
  g=ob.vertex_groups.new(name=n)
  for i,w in enumerate(weights):
   if n in w:g.add([i],w[n],'REPLACE')
 pieces.append(ob)
def loft(n,rows,c=1,N=10,rim=None):
 # z, x, y, half breadth, depth, optional two-bone transition
 N=max(4,N//2) if low else N
 vs=[];fs=[];ids=[];ws=[]
 for j,(z,x,y,w,d,*blend) in enumerate(rows):
  for i in range(N):
   a=2*pi*i/N
   vs.append((x+w*sin(a),y-d*cos(a),z))
   ws.append({n:1} if not blend else {n:1-blend[1],blend[0]:blend[1]})
   if j:
    k=(j-1)*N+i;l=(j-1)*N+(i+1)%N
    fs.append((k,l,l+N,k+N));ids.append(rim if rim!=None and j==len(rows)-1 else c)
 fs.extend([tuple(reversed(range(N))),tuple(range(len(vs)-N,len(vs)))]);ids.extend([c,c])
 mesh(n,vs,fs,ids,ws)
def blade(n,a,z,r,c=1,d=.68,edge=2,curve=0):
 a=V(a);v=V(z)-a;u=v.normalized()
 x=u.cross(V((0,1,0)) if abs(u.y)<.92 else V((1,0,0))).normalized();y=u.cross(x)
 vs=[];fs=[];ids=[]
 rings=[(0,.44),(.34,1),(.99,.023)] if low else [(0,.48),(.20,.93),(.39,1),(.8,.42),(1,.018)]
 N=4 if low else 6
 for j,(t,h) in enumerate(rings):
  for i in range(N):
   ang=i*2*pi/N
   vs.append(a+v*t+y*curve*sin(t*pi)+r*h*(x*cos(ang)+y*d*sin(ang)))
   if j:
    k=(j-1)*N+i;l=(j-1)*N+(i+1)%N
    fs.append((k,l,l+N,k+N));ids.append(edge if i==0 else c)
 fs.extend([tuple(reversed(range(N))),tuple(range(len(vs)-N,len(vs)))]);ids.extend([c,c])
 mesh(n,vs,fs,ids,[{n:1}]*len(vs))
def ring(n,o,r,t,c):
 vs=[];fs=[];N=16 if low else 40
 for i in range(N):
  for j in range(6):
   a=i*2*pi/N;h=j*pi/3
   vs.append(V(o)+V(((r+t*cos(h))*cos(a),-t*sin(h),(r+t*cos(h))*sin(a))))
   k=i*6+j;l=i*6+(j+1)%6
   fs.append((k,(k+6)%(6*N),(l+6)%(6*N),l))
 mesh(n,vs,fs,[c]*len(fs),[{n:1}]*len(vs))
def build():
 loft(sp,[(1.01,0,0,.12,.11,pel,.98),(1.18,0,0,.238,.175,pel,.86),(1.32,0,.01,.156,.118,pel,.28),(1.44,0,0,.185,.14),(1.58,0,-.024,.259,.185,ch,.54),(1.78,0,-.057,.377,.24,ch,.98),(1.95,0,-.058,.398,.212,ch,.99),(2.058,0,-.038,.16,.135,ch,.99)],0,20)
 loft(neck,[(1.94,0,-.06,.124,.105),(2.1,0,-.16,.116,.116),(2.23,0,-.22,.109,.11,head,.85)],0,14)
 loft(head,[(2.044,0,-.342,.023,.037),(2.147,0,-.27,.123,.156),(2.257,0,-.247,.157,.172),(2.344,0,-.19,.118,.122),(2.39,0,-.142,.04,.04)],1,10,2)
 blade(head,(0,-.408,2.114),(0,-.389,2.36),.042,2,.55,1)
 blade(ch,(0,.128,1.43),(0,.29,2.28),.113,1,.96)
 for j in range(5):
  z=1.24+j*.092
  loft(pel if j==0 else sp if j<3 else ch,[(z-.059,0,-.105,.04,.032),(z,0,-.117,.139+j*.014,.061+j*.01),(z+.052,0,-.083,.112,.063)],1,8,2)
 for r,t,c in [(.158,.035,2),(.129,.009,4),(.109,.017,1),(.076,.006,5)]:ring(core,(0,-.332,1.815),r,t,c)
 loft(core,[(1.714,0,-.355,.005,.005),(1.79,0,-.365,.067,.072),(1.85,0,-.365,.063,.067),(1.925,0,-.355,.004,.005)],4,8)
 blade(core,(0,-.436,1.775),(0,-.435,1.873),.021,5,1,5)
 for s,L in [(-1,'.L'),(1,'.R')]:
  def P(x,y,z):return (s*x,y,z)
  def B(n,a,z,*args):blade(n,P(*a),P(*z),*args)
  def H(n,rows,*args):loft(n,[(z,s*x,y,w,d,*rest) for z,x,y,w,d,*rest in rows],*args)
  def J(k,p,a,z):return bone(k+L,p,P(*a),P(*z))
  B(head,(.018,-.425,2.19),(.151,-.357,2.248),.014,5,.68,5)
  B(head,(.023,-.416,2.22),(.21,-.191,2.362),.046,1,.85,2)
  B(head,(.099,-.30,2.246),(.187,.046,2.53),.072,1,1,3)
  B(head,(.113,-.314,2.167),(.181,-.13,2.27),.038,2)
  for j in range(3):
   z=1.44+j*.117
   B(ch if j else sp,(.046,-.215-j*.036,z-.066),(.256+j*.056,-.024,z+.148),.077,1,.85,2,.034)
  B(ch,(.102,-.341,1.915),(.47,-.139,2.033),.11,1,.88,2,.034)
  B(ch,(.145,-.36,1.859),(.408,-.243,1.953),.015,4,.72,4)
  B(ch,(.12,-.275,1.675),(.303,-.219,1.804),.019,4,.48,3)
  B(ch,(.085,-.237,1.557),(.259,-.189,1.683),.012,3,.6,4)
  B(ch,(.127,.098,1.69),(.393,.24,2.198),.135,1,.8,2)
  B(pel,(.176,0,1.271),(.354,.052,.91),.104,1,1.35,2)
  cl=J('clavicle',ch,(.084,-.062,1.95),(.428,-.05,1.924))
  ar=J('upper',cl,(.428,-.05,1.924),(.67,.067,1.43))
  el=J('forearm',ar,(.67,.067,1.43),(.795,-.23,.922))
  hand=J('palm',el,(.795,-.23,.922),(.805,-.287,.757))
  cap=J('pauldron',cl,(.41,-.038,1.96),(.55,.05,2.11))
  H(ar,[(1.328,.677,.035,.067,.072,el,.79),(1.43,.67,.067,.1,.102,el,.47),(1.56,.61,.02,.121,.143),(1.72,.534,-.028,.151,.144),(1.94,.435,-.047,.171,.154),(2.038,.41,-.045,.09,.08,cl,.55)],0,14)
  B(ar,(.484,-.122,1.874),(.678,-.075,1.491),.09,1,.88,2)
  B(ar,(.48,.06,1.884),(.742,.11,1.475),.097,2)
  H(cap,[(1.78,.495,-.05,.109,.13),(1.897,.5,-.046,.237,.239),(2.035,.476,-.016,.225,.224),(2.139,.464,.019,.134,.158),(2.182,.456,.048,.046,.086)],1,10,2)
  for j in range(3):
   B(cap,(.34+j*.107,-.171,1.935-j*.034),(.61+j*.122,.133,2.33-j*.138),.104,1,.93,2)
  for j in range(3 if s<0 else 2):
   x=.465+j*.094
   tip=(x+.224,.186+j*.08,2.51-.143*j-(.18 if s>0 else 0))
   B(cap,(x,-.036,2.012),tip,.086,3,.74,4 if j==0 else 1)
  B(cap,(.349,-.232,1.96),(.662,-.18,2.061),.022,5,.6,5)
  H(el,[(.85,.8,-.25,.064,.07,hand,.62),(.99,.79,-.176,.104,.109),(1.22,.765,-.048,.148,.143),(1.39,.68,.048,.111,.119),(1.467,.67,.062,.066,.066,ar,.45)],0,12)
  for j in range(3):
   z=1.02+.128*j;x=.793-.034*j;y=-.17+.08*j
   H(el,[(z-.076,x,y-.064,.087,.087),(z+.062,x,y,.146,.164),(z+.102,x,y+.022,.135,.149)],1,10,2)
  B(el,(.843,-.21,.97),(1.032,.177,1.694),.11,1,.8,3)
  B(el,(.898,-.207,1.13),(1.015,.069,1.56),.035,4,.65,3)
  H(hand,[(.704,.799,-.32,.09,.071),(.806,.801,-.287,.137,.091),(.943,.794,-.217,.075,.079)],1,12,2)
  for j in range(4):
   x=.704+j*.066;z=.61+.026*abs(j-1)
   f=J('digit'+str(j),hand,(x,-.31,.759),(x,-.352,z))
   g=J('hook'+str(j),f,(x,-.352,z),(x,-.281,z-.119))
   B(f,(x,-.311,.782),(x,-.355,z-.036),.036,2,1)
   B(g,(x,-.351,z+.026),(x-.015,-.255,z-.126),.029,6,.88,2,.032)
  thumb=J('thumb',hand,(.71,-.253,.83),(.602,-.29,.69))
  B(thumb,(.728,-.25,.827),(.59,-.294,.658),.051,2,1)
  B(thumb,(.625,-.302,.72),(.63,-.403,.621),.029,6)
  y=.081*s
  thigh=J('thigh',pel,(.157,0,1.14),(.285,y-.163,.662))
  shin=J('shin',thigh,(.285,y-.163,.662),(.343,y+.105,.203))
  foot=J('foot',shin,(.343,y+.105,.203),(.384,y-.154,.073))
  H(thigh,[(.58,.298,y-.123,.071,.074,shin,.8),(.682,.28,y-.156,.112,.12,shin,.36),(.846,.241,y-.082,.152,.163),(1.041,.178,0,.171,.151),(1.201,.15,0,.096,.117,pel,.68)],0,14)
  B(thigh,(.173,-.105,1.089),(.289,y-.225,.699),.116,1,.67,2)
  B(thigh,(.31,0,1.063),(.352,y-.115,.73),.064,2,1)
  B(shin,(.285,y-.24,.806),(.303,y-.216,.521),.106,1,.88,2,.068)
  B(shin,(.288,y-.326,.714),(.296,y-.305,.626),.022,4,.75,4)
  H(shin,[(.102,.347,y+.061,.069,.084,foot,.81),(.233,.343,y+.094,.078,.085),(.472,.328,y+.036,.125,.134),(.6,.303,y-.084,.119,.114),(.695,.285,y-.164,.083,.094,thigh,.5)],1,12)
  B(shin,(.324,y-.186,.611),(.36,y+.018,.154),.092,2,.87,1)
  B(shin,(.366,y+.021,.32),(.445,y+.212,.693),.072,1,.82,3)
  H(foot,[(0,.358,y-.017,.119,.173),(.072,.36,y-.041,.13,.192),(.137,.35,y+.032,.106,.113),(.211,.34,y+.082,.073,.082)],1,10,2)
  for j in range(3):
   x=.281+.081*j
   B(foot,(x,y-.072,.094),(x+.027,y-.302+.027*abs(j-1),.016),.049,2,.88,6)
def select(ob):
 b.ops.object.select_all(action='DESELECT');ob.select_set(True);b.context.view_layer.objects.active=ob
models=[]
for low in (False,True):
 pieces=[];build()
 select(pieces[0])
 for ob in pieces:ob.select_set(True)
 b.ops.object.join()
 ob=b.context.object;ob.name='Reserve' if low else 'Obsidian'
 b.ops.object.mode_set(mode='EDIT');b.ops.mesh.select_all(action='SELECT')
 b.ops.mesh.normals_make_consistent(inside=False)
 b.ops.uv.smart_project(angle_limit=1.19,island_margin=.002,margin_method='FRACTION')
 b.ops.object.mode_set(mode='OBJECT')
 models.append(ob)
 print(ob.name,len(ob.data.vertices),sum(len(p.vertices)-2 for p in ob.data.polygons),flush=True)
for s,L in [(-1,".L"),(1,".R")]:
 bone("socket_weapon"+L,"palm"+L,(s*.81,-.303,.759),(s*.81,-.405,.759))
 bone("socket_element"+L,"forearm"+L,(s*1.032,.177,1.694),(s*1.032,.177,1.794))
rig=b.data.objects.new('Petra',b.data.armatures.new('Carapace'));S.collection.objects.link(rig);select(rig)
b.ops.object.mode_set(mode='EDIT')
for n,(p,a,z) in bones.items():
 e=rig.data.edit_bones.new(n);e.head=a;e.tail=z
 if p:e.parent=rig.data.edit_bones[p]
b.ops.object.mode_set(mode='OBJECT')
rig.show_in_front=True;rig.data.display_type='STICK'
for ob in models:
 ob.parent=rig;ob.modifiers.new('Deform','ARMATURE').object=rig
for n,p in rig.pose.bones.items():
 group='Hand' if n.startswith(('digit','thumb','hook')) else 'Shell' if n.startswith(('pauldron','socket')) else 'Body'
 col=rig.data.collections.get(group) or rig.data.collections.new(group);col.assign(p.bone)
 p.bone.color.palette={'Hand':'THEME04','Shell':'THEME09','Body':'THEME03'}[group]
for t,h,tw,wind,strike,hurt in [(1,0,0,0,0,0),(21,1,0,0,0,0),(41,0,0,0,0,0),(48,0,32,1,0,0),(52,0,-17,0,1,0),(56,0,-26,0,.83,0),(61,0,0,0,0,0),(65,0,19,0,0,1),(71,0,9,0,0,.46),(81,0,0,0,0,0)]:
 for n,p in rig.pose.bones.items():
  s=1 if n.endswith('.R') else -1
  x,y,z=0,0,0
  if n=='thorax':x=2*h+7*wind+13*strike-22*hurt;z=tw
  if n=='spine':x=3+4*strike-8*hurt;y=12*hurt
  if n=='mask':x=3*h-8*strike+22*hurt;z=-tw*.57
  if n.startswith('upper'):x=2*h+(-82*strike+42*wind if s>0 else 26*strike-36*wind)+23*hurt;y=-s*(27*wind+16*hurt)
  if n.startswith('forearm'):x=-21*wind-7*h-16*hurt
  if n.startswith('pauldron'):y=-s*(9*wind+4*h+11*hurt)
  if n.startswith(('hook','digit')):x=17*wind+7*h-13*strike
  if n=='socket_core':y=40*h+108*strike
  r=p.bone.matrix_local.to_quaternion()
  p.rotation_quaternion=r.inverted()@Quaternion((0,0,1),z*pi/180)@Quaternion((1,0,0),x*pi/180)@Quaternion((0,1,0),y*pi/180)@r
  p.keyframe_insert('rotation_quaternion',frame=t)
for i,n in [(1,'Idle'),(41,'Attack'),(52,'Reach'),(61,'Stagger'),(81,'Recover')]:S.timeline_markers.new(n,frame=i)
S.frame_set(1)
def aim(o,x):o.rotation_euler=(V((0,0,1.26))-V(x)).to_track_quat('-Z','Y').to_euler();o.location=x
def light(x,p,c,size):
 b.ops.object.light_add(type='AREA',location=x);a=b.context.object;a.data.energy=p;a.data.color=c;a.data.shape='DISK';a.data.size=size*.38;a.data.use_shadow=False;aim(a,x)
light((-3,-4,5),490,(.88,.91,1),3)
light((3,1,3),630,(.31,.64,1),2)
light((-2,2,3),520,(.64,.23,1),2)
light((2,-4,1),285,(.76,.56,1),2)
b.ops.object.camera_add();cam=S.camera=b.context.object;cam.data.type='ORTHO';cam.data.ortho_scale=3
aim(cam,(2,-7,2))
models[1].hide_render=True;models[1].hide_set(True)
select(rig)
b.ops.wm.save_as_mainfile(filepath=str(D/'Petra.blend'),compress=True)
def shot(path):
 S.render.filepath=path+'.png';b.ops.render.render(write_still=True)
shot('idle')
for t,name in [(52,'attack'),(65,'stagger')]:S.frame_set(t);shot(name)
S.frame_set(1)
for i,ob in enumerate(models):
 for o in models:o.hide_set(o!=ob);o.hide_render=o!=ob
 select(rig);ob.select_set(True)
 b.ops.export_scene.gltf(filepath=str(D/(ob.name+'.glb')),use_selection=True,export_format='GLB',export_animation_mode='SCENE',export_force_sampling=True)
 print('STATS',ob.name,len(rig.data.bones),ob.dimensions[:],flush=True)
 if i:shot('reserve')
