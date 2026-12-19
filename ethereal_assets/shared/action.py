from preview import *
samples=[('humanoid','attack',7),('quadruped','charge',14),('hunter','lunge',10),('heavy','slam',30),('avian','flight',7)]
sheet=Image.new('RGB',(1500,300))
for i,(name,key,tick) in enumerate(samples):
    sheet.paste(render(name,-52 if i==1 else -32,key,tick,300),(300*i,0))
sheet.save('shared/previews/actions.png')
