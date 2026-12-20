import numpy as np,json
from PIL import Image,ImageDraw,ImageFilter
palette,faces=json.load(open('islands.json'))
N=1024
im=Image.new('L',(N,N));d=ImageDraw.Draw(im)
for c,uv in faces:d.polygon([(u*N,(1-v)*N) for u,v in uv],fill=c+1)
ids=np.asarray(im.filter(ImageFilter.MaxFilter(5)))
ids=np.where(np.asarray(im)>0,im,ids)
rgb=np.array([[int(c[j:j+2],16) for j in (0,2,4)] for c in ['241820']+palette])[ids].astype(float)
rng=np.random.default_rng(715)
def noise(n):
 return np.asarray(Image.fromarray(rng.normal(size=(n,n)).astype('f')).resize((N,N),Image.Resampling.BICUBIC))
y,x=np.mgrid[:N,:N]
grain=noise(1024)
w=.065*noise(26)+.038*noise(117)+.032*grain
w+=np.where(np.isin(ids,[5,6,10]),.065*np.sin(x*2.4)*np.sin(y*2.5)+.13*(grain>1.75),0)
w+=np.where(np.isin(ids,[7,8,9]),.08*np.sin(x*.05+y*.1)+.25*(np.sin(x*.24+y*1.1+noise(12))>.983),0)
w+=np.where((ids==1)&(noise(205)>1.44),-.15,0)
wear=noise(34)+.62*noise(163)
w+=np.where(np.isin(ids,[5,6,7,8,9,10]),np.clip(wear*.161,-.35,.28),0)
rgb[(ids==7)&(wear>1.73)]=[108,64,35]
w+=np.where((ids==7)&(np.sin(x*.26+y*.54+noise(16)*.82)>.992),.73,0)
Image.fromarray(np.clip(rgb*(1+w[:,:,None]),0,255).astype('uint8')).save('hide.png')
