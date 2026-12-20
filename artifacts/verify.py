from paint import entries,root,models,tex,Image,json,paint
defs=json.loads((root/'ascension/artifacts.json').read_text())
assert defs==[{k:v for k,v in e.items() if k!='design'} for e in entries]
masks=set()
for i,e in enumerate(entries):
 n=e['id']
 assert json.loads((models/(n+'.json')).read_text())==dict(parent='item/generated',textures=dict(layer0='projecthollow:items/'+n))
 im=Image.open(tex/(n+'.png'))
 assert im.mode=='RGBA' and im.size==(32,32) and im.tobytes()==paint(i,e).tobytes(),n
 masks.add(im.getchannel('A').tobytes())
assert len(masks)==len(entries)==142
print('142 matching definitions, models, reproducible textures and distinct masks')
