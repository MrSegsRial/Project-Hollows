"""Annaza. Bind geometry in blocks. Front is negative Z."""
import json,uuid,base64,math
import numpy as np
from pathlib import Path
from PIL import Image
V=lambda a:np.array(a,dtype=float)
out=Path(__file__).resolve().parents[1]
name='annaza'
bones=[]
def bone(n,p,o):
    global cur
    cur=dict(name=n,parent=p,pivot=V(o).tolist(),parts=[])
    bones.append(cur)
def mesh(t,pts,faces):
    cur['parts'].append(dict(tile=t,vertices=V(pts).round(6).tolist(),faces=faces))
def loft(rings,t):
    k=len(rings[0]);e=k*(len(rings)-1)
    fs=[]
    for i in range(k):
        j=(i+1)%k
        for a in range(0,e,k):fs.extend([[a+i,a+j,a+i+k],[a+j,a+j+k,a+i+k]])
    for i in range(1,k-1):fs.extend([[0,i+1,i],[e,e+i,e+i+1]])
    mesh(t,np.vstack(rings),fs)
def rod(a,b,r,t=0,end=.8,d=1,k=7):
    a,b=V(a),V(b);z=b-a;z/=np.linalg.norm(z)
    x=np.cross(z,[0,0,1] if abs(z[2])<.93 else [0,1,0]);x/=np.linalg.norm(x)
    y=np.cross(z,x)
    loft([[o+w*(x*math.cos(i*math.tau/k)+d*y*math.sin(i*math.tau/k)) for i in range(k)] for o,w in [(a,r),(b,r*end)]],t)
def line(pts,r,t):
    for a,b in zip(pts,pts[1:]):rod(a,b,r,t,1,k=5)
def plate(o,w,h,t,tilt=0,flare=0,cut=0,depth=.034):
    x,y,z=o
    def row(u,a):
        return [[x+tilt*u+a*w*l,y-h*u+cut*l*u,z-flare*u+m*depth] for l,m in [(-.5,-.2),(0,-1),(.5,-.2),(.47,.75),(-.47,.75)]]
    loft([row(0,.89),row(1,1)],t)
def band(y,r,d,t,h=.04,z=0):
    rod([0,y,z],[0,y+h,z],r,t,.96,d,12)
bone('root','',[0,0,0])
bone('pelvis','root',[0,1.48,0]);band(1.32,.274,.69,0,.28)
bone('abdomen','pelvis',[0,1.54,0])
rod([0,1.48,0],[0,2.06,0],.19,0,1.38,.78,9)
for j in range(5):
    band(1.55+.082*j,.211+.014*j,.79,1,.072)
    band(1.55+.082*j,.219+.014*j,.79,0,.017)
band(1.46,.287,.77,0,.135);band(1.51,.29,.78,3,.018)
bone('chest','abdomen',[0,1.91,0])
rod([0,1.9,0],[0,2.43,0],.257,0,1.57,.69,10)
band(2.34,.396,.66,1,.085)
for s in [-1,1]:
    for j in range(4):
        x=s*(.172+.023*j);y=2.078+j*.097;z=-.198-j*.014
        plate((x,y,z),.265,.124,1,s*.018,.013,s*.045)
        plate((x+s*.016,y-.091,z-.019),.26,.022,0,0,0,s*.043,.02)
    line([(s*.31,2.44,-.157),(s*.16,2.36,-.268),(0,2.23,-.301)],.023,2)
    line([(s*.3,2.29,-.291),(s*.222,2.24,-.30),(s*.26,2.19,-.302),(s*.125,2.12,-.296)],.009,3)
    line([(s*.342,2.39,.15),(0,2.06,.225),(-s*.18,1.9,.18)],.034,1)
bone('core','chest',[0,2.177,-.282])
c=V(cur['pivot'])
rod(c+[0,0,.095],c-[0,0,.042],.177,0,1,1,10)
for j in range(10):
    def ring(a,r,z):return c+[r*math.cos(a),r*math.sin(a),z]
    a=j*math.pi/5
    rod(ring(a,.145,-.047),ring(a+.56,.145,-.047),.029,1 if j%3 else 2,.8)
    rod(ring(a,.113,-.065),ring(a+.58,.113,-.065),.009,3,1)
bone('nucleus','core',c)
for s in [-1,1]:
    rod(c-[0,0,.078],c+[0,s*.125,-.08],.081,4,.06,.83,6)
    rod(c-[0,0,.14],c+[0,s*.086,-.117],.024,5,.09)
bone('neck','chest',[0,2.397,0]);band(2.37,.127,.97,0,.28)
for i in range(4):band(2.406+i*.044,.155-i*.007,1,1,.026)
bone('head','neck',[0,2.55,-.043])
rod([0,2.49,-.116],[0,2.866,-.07],.112,0,1.77,1.16,9)
plate([0,2.788,-.254],.28,.236,0,0,-.04,-.018,.028)
line([(-.098,2.702,-.27),(-.032,2.69,-.281),(-.051,2.643,-.28),(-.009,2.602,-.27)],.006,3)
bone('helmet','head',[0,2.79,-.07])
band(2.787,.247,1.11,1,.122,-.065)
rod([0,2.902,-.067],[0,2.993,-.055],.233,1,.43,1.13,12)
band(2.777,.316,1.18,0,.038,-.084)
band(2.798,.32,1.18,1,.02,-.084)
for s in [-1,1]:
    for j in range(3):
        plate([s*(.211+j*.02),2.813-.081*j,-.053],.107,.117,1,s*.041,-.009,-s*.024,.178)
    # Broken crescent maedate with a scar along its inside bevel.
    chain=[(0,2.838),(.149,2.843),(.284,2.861),(.329,2.853),(.366,2.824)]
    if s==1:chain=chain[:3]+[(.314,2.857)]
    for i,((x,y),(xx,yy)) in enumerate(zip(chain,chain[1:])):
        rod([s*x,y,-.371],[s*xx,yy,-.361],.057-i*.012,2,.12 if i==3 else .77,.52,5)
        rod([s*x,y-.026,-.399],[s*xx,yy-.018,-.384],.012,3,.41)
    for j in range(3):
        plate([s*.126,2.834-.095*j,.157],.27,.137,1,s*.031,-.049,s*.025)
rod([0,2.773,-.39],[0,2.898,-.364],.039,1,.14)
# Low woven kasa over the broken kabuto. Dyed underside, interrupted straw hems.
bone('kasa','helmet',[0,2.96,-.064])
def hat(r,a,offset=0):
    return V([r*math.cos(a),3.214-.614*r+.078*r*r+.15*r*math.sin(a)+offset,-.063+r*math.sin(a)])
N=48
for j in range(N):
    a,b=j*math.tau/N,(j+1)*math.tau/N
    length=.684 if j not in (28,29,40) else .642
    for t,dy in [(0,0),(3,-.019)]:
        pts=[hat(r,q,dy) for r in [.025,length] for q in (a,b)]
        mesh(t,pts,[[0,1,2],[2,1,3]] if t==0 else [[0,2,1],[2,3,1]])
    rod(hat(.035,a),hat(length,a),.0051,1,.86,k=4)
    for r,t,radius in [(.159,1,.006),(.247,1,.004),(.341,1,.005),(.412,1,.004),(.477,1,.004),(.542,1,.005),(.598,3,.009),(.627,3,.004),(length,0,.016)]:
        rod(hat(r,a),hat(r,b),radius,t,1,k=4)
    rod(hat(length,a,-.016),hat(length,b,-.016),.006,3,1,k=4)
band(3.178,.073,.98,1,.031,-.063)
band(3.201,.051,1,3,.013,-.063)
for s in [-1,1]:
    line([(s*.386,2.96,-.148),(s*.321,2.69,-.171),(s*.305,2.531,-.102)],.009,3)
    for j in range(3):rod([s*.305,2.54,-.102],[s*(.314+.012*j),2.399+.03*j,-.032],.009,3,.39)

# Rear split sash
for s,L in [(-1,'L'),(1,'R')]:
    bone('sash'+L,'pelvis',[s*.112,1.52,.181])
    for j in range(3):
        plate([s*(.09+j*.085),1.53,.178],.107,.79+.142*((j+int(s>0))%3),0,s*(.12+.07*j),-.29,.095*s,.019)
    bone('waist'+L,'pelvis',[s*.184,1.51,-.037])
    for j in range(5):
        x=s*(.15+j*.026);y=1.49-j*.105;z=-.187-j*.028
        plate([x,y,z],.27,.147 if j<4 else .22,1,s*.032,.037,s*(.023 if j<4 else .159))
        plate([x,y-.086,z-.032],.273,.034,0,s*.018,.012,s*.023,.021)
        for f in [-1,1]:
            rod([x+.088*f,y-.023,z-.046],[x+.088*f,y-.069,z-.062],.009,3 if j%2==0 else 2,1,k=4)
        plate([s*(.263+j*.033),y,.014],.114,.147,1,s*.038,0,-s*.031,.175)
    for j in range(3):plate([s*(.136+j*.085),.994,-.303],.082,.179+.117*((j+int(s<0))%3),0,.063*s,.035,.069*s,.018)
    hip=V([s*.172,1.48,0]);knee=V([s*.217,.815,-.11]);ankle=V([s*.25,.152,.033])
    bone('leg'+L,'pelvis',hip);rod(hip,knee,.152,0,.73)
    bone('leg'+L+'Knee','leg'+L,knee)
    rod(knee+[0,.044,0],ankle,.117,0,.62)
    for j in range(4):
        t=j/4;v=knee*(1-t)+ankle*t
        plate(v-[0,0,.099-.009*j],.187-.017*j,.193,1,.012*s,-.024,.023*s)
        rod(v-[0,.069,0],v-[0,.098,0],.128-.012*j,0,1)
    plate(knee+[0,.081,-.123],.184,.198,1,0,.012,s*.06)
    bone('leg'+L+'Foot','leg'+L+'Knee',ankle)
    rod(ankle+[0,.034,0],ankle-[0,.114,.074],.086,0,1.11)
    rod(ankle+[0,-.085,.056],ankle-[0,.096,.277],.105,0,.9,.51,8)
    plate(ankle+[0,-.002,-.095],.173,.062,1,0,.149)
    sh=V([s*.397,2.343,0]);el=sh-[0,.526,0];hand=el-[0,.51,0]
    bone('shoulder'+L,'chest',sh)
    for j in range(4):
        o=sh+[s*(.034+j*.041),.132-.093*j,-.063]
        plate(o,.282,.128,1,s*.055,0,s*.025,.196)
        plate(o+[0,-.086,-.015],.309,.025,0,s*.046,0,s*.03,.201)
        for f in [-1,1]:rod(o+[f*.078,-.017,-.144],o+[f*.078,-.072,-.172],.012,3,1,k=4)
    bone('upper'+L,'shoulder'+L,sh)
    rod(sh,el,.114,0,.76)
    for j in range(3):rod(sh-[0,.287+j*.072,0],sh-[0,.336+j*.072,0],.105,1,.96)
    bone('lower'+L,'upper'+L,el)
    rod(el,hand,.089,0,.72)
    rod(el-[0,.058,0],hand+[0,.087,0],.112,1,.71)
    for j in range(3):rod(el-[0,.109+j*.137,0],el-[0,.142+j*.137,0],.113-.012*j,0,1)
    bone('hand'+L,'lower'+L,hand)
    rod(hand+[s*.057,0,.099],hand+[s*.057,0,-.087],.06,1,.91)
    for j in range(4):
        q=hand+[0,0,.062-j*.043]
        line([q+[s*.077,.047,0],q+[s*.006,.069,0],q+[-s*.061,.025,0],q+[-s*.048,-.033,0]],.019,2)
    line([hand+[s*.062,-.024,.078],hand+[-s*.018,-.065,.034],hand+[-s*.057,-.022,-.014]],.026,2)
    bone('sword'+L,'hand'+L,hand)
    def P(z,y=0,x=0):return hand+[x,y,-z]
    rod(P(-.287),P(.169),.036,0,1,.96,9)
    for j in range(11):
        z=-.262+.037*j
        rod(P(z),P(z+.014),.039,1 if j%3 else 3,1,.96,8)
    rod(P(-.308),P(-.269),.043,2,1)
    rod(P(.141),P(.172),.128,1,1,.84,8 if s<0 else 6)
    rod(P(.17),P(.182),.112,2,.93,.84,8 if s<0 else 6)
    rod(P(.18),P(.252),.055,1,.81)
    length=1.49 if s<0 else 1.69
    def blade(t,edge=0,x=0):return P(.219+t*length,.131*t*t+edge*(1-.31*t),x)
    for i in range(12):
        a=i/12;b=(i+1)/12
        for lo,hi,t in [(-.049,-.024,2),(-.024,.023,1),(.023,.034,0)]:
            loft([[blade(h,y*(.08 if h==1 else 1),x) for y,x in [(lo,-.012),(lo,.012),(hi,.012),(hi,-.012)]] for h in [a,b]],t)
        if (i+(s>0))%5!=0:
            for f in [-1,1]:rod(blade(a,-.012,f*.014),blade(b,.002 if i%2 else -.016,f*.014),.006,3,.78,k=4)
    (out/'models'/('sword'+L+'.json')).write_text(json.dumps(cur,separators=(',',':')))
(out/'models/rig.json').write_text(json.dumps(bones,separators=(',',':')))
atlas=Image.new('RGBA',(192,128));glow=atlas.copy();pulse=atlas.copy()
rng=np.random.default_rng(3301)
for i,color in enumerate([(15,13,21),(56,54,64),(189,175,148),(206,10,27),(249,9,21),(255,133,102)]):
    for y in range(64):
        for x in range(64):
            k=.89+.16*math.cos((x+y*.47)*.19)+rng.uniform(-.063,.063)
            if i==1:
                if y<3 or x<2:k+=.38
                if (x+2*y)%37<2:k-=.19
                if (x*5+y*7)%79<2:k+=.22
            xy=(x+i%3*64,y+i//3*64)
            rgb=tuple(np.clip(V(color)*k,0,255).astype(int))
            atlas.putpixel(xy,rgb)
            if i==3:glow.putpixel(xy,rgb)
            if i>3:pulse.putpixel(xy,rgb)
pulse.save(out/'textures/core_emissive.png')
atlas.save(out/'textures/skin.png');glow.save(out/'textures/light.png')
def uid(key):return str(uuid.uuid5(uuid.NAMESPACE_URL,'black_death_'+name+key))
groups={};elements=[]
for b in bones:
    n=b['name'];o=V(b['pivot'])*16
    g=groups[n]=dict(name=n,origin=o.tolist(),uuid=uid(n),children=[])
    if b['parent']:groups[b['parent']]['children'].append(g)
    for i,m in enumerate(b['parts']):
        t=m['tile'];x=t%3*64;y=t//3*64
        key=n+'_'+str(i);g['children'].append(uid(key))
        faces={}
        for j,tri in enumerate(m['faces']):
            keys=list(map(str,tri))
            faces[str(j)]=dict(vertices=keys,texture=0,uv=dict(zip(keys,[[x+2,y+2],[x+62,y+2],[x+2,y+62]])))
        elements.append(dict(type='mesh',name=key,uuid=uid(key),origin=o.tolist(),vertices={str(j):(V(p)*16-o).tolist() for j,p in enumerate(m['vertices'])},faces=faces))
bb=dict(meta=dict(format_version='4.10',model_format='free',box_uv=False),resolution=dict(width=192,height=128),elements=elements,outliner=[groups['root']],textures=[dict(name='skin.png',uuid=uid('skin'),id='0',mode='bitmap',source='data:image/png;base64,'+base64.b64encode((out/'textures/skin.png').read_bytes()).decode())])
(out/'models'/(name+'.bbmodel')).write_text(json.dumps(bb,separators=(',',':')))
