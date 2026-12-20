import subprocess,io
from PIL import Image
out=Image.new('RGB',(972,712))
for j,t in enumerate([37,41,45,62,102,39]):
 a=Image.open(io.BytesIO(subprocess.check_output(['ffmpeg','-v','error','-ss',str(t/20),'-i','showcase.mp4','-frames:v','1','-f','image2pipe','-vcodec','ppm','-'])))
 x=j%3*324;y=j//3*356
 out.paste(a.crop((x,y,x+324,y+356)),(x,y))
out.save('contact.jpg',quality=95)
