"""Reconstruct 1.12-style item lighting on evaluated vertex normals."""
import bpy as b, numpy as np
from pathlib import Path
from mathutils import Vector as V
d=Path(b.data.filepath).parent;s=b.context.scene
s.view_settings.view_transform='Standard';s.view_settings.look='None'
s.cycles.samples=4
for a in s.objects:
 if a.type=='LIGHT':a.hide_render=True
o=b.data.objects[d.name]
m=o.data
norm=np.array([x.vector[:] for x in m.corner_normals])
dirs=np.array([V((.2,-.7,1)).normalized()[:],V((-.2,.7,1)).normalized()[:]])
shade=np.minimum(1,.4+.6*np.maximum(0,norm@dirs.T).sum(1))
att=m.color_attributes.new(name='lighting',type='FLOAT_COLOR',domain='CORNER')
for mat in m.materials:
 tr=mat.node_tree
 tex=next(n for n in tr.nodes if n.type=='TEX_IMAGE')
 mul=tr.nodes.new('ShaderNodeMixRGB');mul.blend_type='MULTIPLY';mul.inputs[0].default_value=1
 vc=tr.nodes.new('ShaderNodeVertexColor');vc.layer_name='lighting'
 tr.links.new(tex.outputs[0],mul.inputs[1]);tr.links.new(vc.outputs[0],mul.inputs[2])
 emit=tr.nodes.new('ShaderNodeEmission');tr.links.new(tex.outputs[0] if mat.name=='Flame' else mul.outputs[0],emit.inputs[0])
 tr.links.new(emit.outputs[0],tr.nodes.get('Material Output').inputs[0])
for k,rgb in [('sky',[1,1,1]),('torch',[.82,.62,.45])]:
 for i,c in enumerate(att.data):c.color=(*((shade[i]*np.array(rgb))**2.2),1.)
 m.update();s.render.filepath=str(d/(k+'.png'));b.ops.render.render(write_still=True)
