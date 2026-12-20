import bpy as b,json,os
from pathlib import Path
os.chdir(Path(__file__).parent)
D=Path('../../ethereal_assets/petra/humanoid')
for n in ['Obsidian','Reserve']:b.data.objects[n].hide_render=True
verts=[];faces=[];uv=[]
for bone in json.load(open(D/'models/rig.json')):
 for p in bone['parts']:
  off=len(verts);tile=p['tile']
  verts.extend((x,z,y) for x,y,z in p['vertices'])
  for f in p['faces']:
   faces.append(tuple(off+i for i in f[::-1]))
   uv.extend([((tile%3*64+u)/192,1-(tile//3*64+v)/128) for u,v in [(2,62),(62,2),(2,2)]])
me=b.data.meshes.new('Petra');me.from_pydata(verts,[],faces);me.update()
s=b.context.scene;s.collection.objects.link(b.data.objects.new('Original',me))
for a,t in zip(me.uv_layers.new().data,uv):a.uv=t
m=b.data.materials.new('Original');me.materials.append(m);m.use_nodes=True
tree=m.node_tree;bs=tree.nodes['Principled BSDF'].inputs
def tex(name):
 n=tree.nodes.new('ShaderNodeTexImage');n.image=b.data.images.load(str((D/'textures'/name).absolute()));return n.outputs
skin=tex('skin.png');tree.links.new(skin[0],bs['Base Color']);tree.links.new(skin[0],bs['Emission Color'])
add=tree.nodes.new('ShaderNodeMath');add.operation='MAXIMUM'
for i,n in enumerate(['light.png','core_emissive.png']):tree.links.new(tex(n)[1],add.inputs[i])
tree.links.new(add.outputs[0],bs['Emission Strength'])
s.render.filepath='baseline.png';b.ops.render.render(write_still=True)
