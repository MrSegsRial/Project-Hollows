"""Annaza. Bind geometry in blocks. Front is negative Z."""
import json,uuid,base64,math,sys,subprocess
phase2="--phase-two" in sys.argv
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
rod([0,1.48,0],[0,2.06,0],.264,0,1.24,.81,9)
for j in range(5):
    band(1.55+.082*j,.316+.011*j,.82,1,.072)
    band(1.55+.082*j,.328+.011*j,.82,0,.017)
band(1.46,.344,.83,0,.152)
for i in range(3):
    band(1.48+.038*i,.35,.83,1,.022)
# Bound obi and knotted tie over the divided skirt
for j in range(17):
    a=(j-8)*.144
    def knot(u,y):return [.356*math.sin(u),y,-.297*math.cos(u)]
    rod(knot(a-.09,1.48),knot(a+.088,1.58),.013,0,1,k=5)
    rod(knot(a-.09,1.576),knot(a+.088,1.48),.011,1,1,k=5)
for s in [-1,1]:
    line([[0,1.52,-.312],[s*.085,1.585,-.331],[s*.107,1.505,-.327],[0,1.52,-.312],[s*.056,1.283,-.389]],.024,0)
    rod([s*.056,1.295,-.389],[s*.064,1.252,-.397],.021,2,1)
rod([0,1.58,-.324],[0,1.47,-.324],.043,1,1)

bone('chest','abdomen',[0,1.91,0])
rod([0,1.9,0],[0,2.43,0],.327,0,1.32,.655,10)
band(2.34,.428,.65,1,.085)
for j in range(4):band(2.398+j*.039,.306-j*.017,1.01,0 if j!=1 else 1,.055,-.028)
for s in [-1,1]:
    for j in range(4):
        x=s*(.172+.023*j);y=2.078+j*.097;z=-.228-j*.011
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
        plate([s*(.09+j*.085),1.53,.178],.179,.791+.132*((j+int(s>0))%3),0,s*(.127+.077*j),-.36,.095*s,.019)
    bone('waist'+L,'pelvis',[s*.184,1.51,-.037])
    for j in range(5):
        x=s*(.166+j*.017);y=1.49-j*.113;z=-.254-j*.024
        plate([x,y,z],.329,.146 if j<4 else .19,1,s*.024,.032,s*(.014 if j<4 else .067))
        plate([x,y-.086,z-.032],.342,.039,0,s*.018,.012,s*.023,.021)
        for f in [-1,1]:
            rod([x+.088*f,y-.023,z-.046],[x+.088*f,y-.069,z-.062],.009,3 if j%2==0 else 2,1,k=4)
        plate([s*(.307+j*.037),y,.014],.152,.16,1,s*.034,0,-s*.031,.239)
    for j in range(3):plate([s*(.136+j*.085),.938,-.339],.085,.122+.069*((j+int(s<0))%3),0,.063*s,.035,.069*s,.018)
    hip=V([s*.172,1.48,0]);knee=V([s*.217,.815,-.11]);ankle=V([s*.25,.152,.033])
    bone('leg'+L,'pelvis',hip);rod(hip,knee,.152,0,.73)
    # Fluted hakama gathered below the knee, with alternating deep pleats.
    rings=[]
    for dy,r,z in [(0,.171,0),(.29,.205,-.046),(.591,.242,-.064),(.733,.226,-.069),(.831,.138,-.061)]:
        rings.append([[hip[0]+s*dy*.126+r*(1-.17*(i%2))*math.cos(i*math.pi/10),
                       hip[1]-dy+.021*math.sin(i*1.9),z+r*(1-.17*(i%2))*math.sin(i*math.pi/10)] for i in range(20)])
    loft(rings,0)
    bone('leg'+L+'Knee','leg'+L,knee)
    rod(knee+[0,.044,0],ankle,.156,0,.77)
    for j in range(4):
        t=j/4;v=knee*(1-t)+ankle*t
        plate(v-[0,0,.128-.01*j],.242-.015*j,.193,1,.012*s,-.024,.023*s)
        rod(v-[0,.069,0],v-[0,.098,0],.172-.012*j,0,1)
    plate(knee+[0,.081,-.123],.184,.198,1,0,.012,s*.06)
    bone('leg'+L+'Foot','leg'+L+'Knee',ankle)
    rod(ankle+[0,.034,0],ankle-[0,.114,.074],.086,0,1.11)
    rod(ankle+[0,-.085,.056],ankle-[0,.096,.277],.136,0,1.04,.393,8)
    plate(ankle+[0,-.002,-.095],.173,.062,1,0,.149)
    sh=V([s*.397,2.343,0]);el=sh-[0,.526,0];hand=el-[0,.51,0]
    bone('shoulder'+L,'chest',sh)
    rod(sh+[0,.121,0],sh-[0,.231,0],.181,0,1.09,1.1)
    for j in range(5):
        o=sh+[s*(.041+j*.023),.153-.102*j,-.063]
        plate(o,.38,.146,1,s*.036,0,s*.018,.235)
        plate(o+[0,-.086,-.015],.395,.035,0,s*.035,0,s*.019,.248)
        for f in [-1,1]:rod(o+[f*.098,-.017,-.175],o+[f*.098,-.072,-.19],.012,3,1,k=4)
    bone('upper'+L,'shoulder'+L,sh)
    rod(sh,el,.143,0,.86)
    for j in range(3):rod(sh-[0,.287+j*.072,0],sh-[0,.336+j*.072,0],.132,1,.96)
    bone('lower'+L,'upper'+L,el)
    rod(el,hand,.112,0,.75)
    rod(el-[0,.058,0],hand+[0,.087,0],.139,1,.72)
    for j in range(3):rod(el-[0,.109+j*.137,0],el-[0,.142+j*.137,0],.142-.014*j,0,1)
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
            loft([[blade(h,y*(.08 if h==1 else 1),x) for y,x in [(lo,-.012),(hi,-.012),(hi,.012),(lo,.012)]] for h in [a,b]],t)
        if (i+(s>0))%5!=0:
            for f in [-1,1]:rod(blade(a,-.012,f*.014),blade(b,.002 if i%2 else -.016,f*.014),.006,3,.78,k=4)
    (out/'models'/('sword'+L+'.json')).write_text(json.dumps(cur,separators=(',',':')))
# Both exports share these pivots and all combat channels.
def select(n):
    global cur
    cur=next(b for b in bones if b['name']==n)
def streamer(points,widths,shade,edge=False):
    # Fold a fabric strip along a raised central seam. Each face has a back.
    v=[];fs=[];seam=[]
    for i,(q,w) in enumerate(zip(points,widths)):
        a=V(points[max(i-1,0)]);b=V(points[min(i+1,len(points)-1)])
        x=(b-a);y=V([x[1],-x[0],0]);y*=w/np.linalg.norm(y)
        v.extend([q-y,q+V([0,0,-.36*w]),q+y]);seam.append(q+y)
        if i:
            for j in [3*i-3,3*i-2]:fs.extend([[j,j+1,j+3],[j+1,j+4,j+3]])
    mesh(shade,v,fs+[t[::-1] for t in fs])
    if edge:line(seam,.011,3)
for s,L in [(-1,'L'),(1,'R')]:
    select('sash'+L)
    for j in range(6):
        length=.68+.17*math.sin(3.5*j)+.084*(j%3)
        streamer([V([s*(.12+.053*j),1.47,.221]),V([s*(.21+j*.067),1.1,.48]),
            V([s*(.27+j*.087),.83,.57]),V([s*(.34+.084*j),1.28-length,.73])],
            [.068,.096,.081,.008],0)
    bone('mantle'+L,'chest',[s*.268,2.385,.179])
    if phase2:
        for j in range(8):
            # Long split black silk with a red selvedge, thrown out behind the shoulders.
            w=j/7;end=1.98-w*.99+(.11 if s<0 else 0)
            pts=[(.19+w*.12,2.404-.124*w,.137),(.541,2.63-.442*w,.392),
                 (.824,2.738-.823*w,.551),(1.124-w*.267,2.574-1.144*w,.693),
                 (end*.85,2.634-w*1.573+.064*math.cos(j*2),.873+.047*j),
                 (end+.155*math.sin(j*4.33),2.996-w*2.371+.15*math.cos(j*2.68),1.018+.091*j)]
            streamer([V([s*x,y,z]) for x,y,z in pts],[.081,.111,.137,.149,.155,.006],1 if j in (1,4) else 0,j in (0,2,5,7))
        for j in range(3):
            pts=[(.165,2.41,.114),(.58,2.57,.227),(.94,2.49-.134*j,.292),(1.37,2.08-.083*j,.485),(1.69+.2*j,2.16+.044*j,.653)]
            streamer([V([s*x,y,z]) for x,y,z in pts],[.058,.084,.088,.047,.002],3 if j==1 else 0)
        select('shoulder'+L)
        for j in range(4):
            o=V([s*(.454+j*.021),2.466-j*.104,-.065])
            plate(o,.409,.085,0,s*.074,0,s*.044,.251)
            line([o+[s*.016,-.009,-.262],o+[s*.123,-.016,-.146],o+[s*.198,-.015,-.084]],.012,3)
        select('head')
        rod([s*.014,2.661,-.282],[s*.133,2.708,-.267],.014,3,.29,k=5)
        select('chest')
        for j in range(3):
            line([[s*.111,2.2+j*.031,-.33],[s*.218,2.192+.065*j,-.287],
                  [s*.264,2.144+.091*j,-.296],[s*(.33+.018*j),2.159+.106*j,-.261]],.012,3)
        select('lower'+L)
        line([[s*.41,1.775,-.14],[s*.34,1.629,-.13],[s*.411,1.599,-.129],[s*.369,1.427,-.101]],.011,3)
bone('eclipse','pelvis',[0,2.764,.642])
if phase2:
    # Discontinuous black lacquer arc carries two fine concentric lines of Ether.
    def arc(a,r,z=0):return V([r*math.sin(a),2.764+r*math.cos(a),.642+z])
    for j in range(48):
        if j in (2,3,10,16,17,21,24,27,31,32,38,45):continue
        a=j*math.tau/48;b=a+math.tau/48
        r=.925+.026*math.sin(j*1.17)
        rod(arc(a,r),arc(b,r),.062,0,.94,k=5)
        rod(arc(a,r,-.062),arc(b,r,-.062),.019,3,.73,k=5)
        rod(arc(a,.823),arc(b,.823),.006,3,.92,k=4)
        if j%4==0:
            rod(arc(a,1.019),arc(a+.052,1.157),.029,1,.03,k=4)
            rod(arc(a,1.011,-.027),arc(a+.039,1.09,-.023),.009,3,.15,k=4)

(out/'models'/('phase_two.json' if phase2 else 'rig.json')).write_text(json.dumps(bones,separators=(',',':')))
atlas=Image.new('RGBA',(192,128));glow=atlas.copy();pulse=atlas.copy()
rng=np.random.default_rng(3301)
for i,color in enumerate([(18,17,21),(43,42,48),(162,145,121),(206,10,27),(249,9,21),(255,133,102)]):
    for y in range(64):
        for x in range(64):
            k=.89+.16*math.cos((x+y*.47)*.19)+rng.uniform(-.063,.063)
            if i==1:
                if y<3 or x<2:k+=.32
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
(out/'models'/(name+('_phase_two' if phase2 else '')+'.bbmodel')).write_text(json.dumps(bb,separators=(',',':')))

if not phase2:subprocess.run([sys.executable,__file__,'--phase-two'],check=True)
