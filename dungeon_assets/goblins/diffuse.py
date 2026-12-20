# Dynamic two-light approximation for the animation reel
s.view_settings.view_transform='Standard';s.view_settings.look='None'
for a in s.objects:
 if a.type=='LIGHT':a.hide_render=True
for mat in b.data.objects[d.name].data.materials:
 tr=mat.node_tree;tex=next(n for n in tr.nodes if n.type=='TEX_IMAGE')
 normal=tr.nodes.new('ShaderNodeNewGeometry').outputs['Normal']
 def op(k,a,val):
  n=tr.nodes.new('ShaderNodeMath');n.operation=k;tr.links.new(a,n.inputs[0])
  if isinstance(val,(float,int)):n.inputs[1].default_value=val
  else:tr.links.new(val,n.inputs[1])
  return n.outputs[0]
 lights=[]
 for direction in [(.2,-.7,1),(-.2,.7,1)]:
  n=tr.nodes.new('ShaderNodeVectorMath');n.operation='DOT_PRODUCT';n.inputs[1].default_value=Vector(direction).normalized()
  tr.links.new(normal,n.inputs[0]);lights.append(op('MAXIMUM',n.outputs['Value'],0))
 lum=op('POWER',op('MINIMUM',op('ADD',op('MULTIPLY',op('ADD',*lights),.6),.4),1),2.2)
 shader=tr.nodes.new('ShaderNodeEmission');tr.links.new(tex.outputs[0],shader.inputs[0])
 if mat.name!='Flame':tr.links.new(lum,shader.inputs[1])
 tr.links.new(shader.outputs[0],tr.nodes['Material Output'].inputs[0])
