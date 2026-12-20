# Cheek scar and torn underbelt strips
rod(head,(.142,-.291,1.24),(.093,-.341,1.185),.007,9,.002,3)
rod(head,(.114,-.318,1.139),(.079,-.361,1.082),.005,9,.001,3)
for j in range(5):
 x=(j-2)*.069
 tube(hip,[(x-.021,-.19+abs(x)*.33,[.348,.293,.317,.37,.33][j],.009,.009),(x,-.196+abs(x)*.3,.41,.051,.017),(x,-.145+abs(x)*.25,.544,.04,.025)],9 if j%2 else 5,4)
if R=='fighter':
 # battered open sallet with rear neck guard
 tube(head,[(0,-.106,1.234,.218,.198),(0,-.106,1.256,.227,.21),(0,-.087,1.37,.166,.164),(0,-.079,1.406,.061,.097)],6,10,7)
 for s in [-1,1]:
  rod(head,(s*.159,-.244,1.239),(s*.191,-.209,1.086),.025,6,.018,4)
 spike("upper_l",(-.25,-.027,.932),(-.33,-.019,1.056),.035,7)
 rod(head,(0,-.318,1.225),(0,-.206,1.379),.02,8,.013,4)
 for j in range(3):
  tube(body,[(0,-.029,.642+.073*j,.163+.022*j,.109+.013*j),(0,-.036,.709+.073*j,.191+.021*j,.13+.013*j),(0,-.036,.721+.073*j,.191+.021*j,.13+.013*j)],6,9,7)
 rod(body,(-.19,-.124,.899),(.155,-.167,.635),.027,5,.031,5)
 for j in range(5):
  a=2*pi*j/5
  oval('hand_l',-.407+.187*cos(a),-.436,.594+.187*sin(a),.012,.008,.012,8,4)
 for j in [-1,1]:
  rod('hand_l',(-.407+j*.125,-.438,.714),(-.407,-.44,.438),.012,9,.005,4)
# Global bind edit applied to pivots and geometry together
def fit(v,n):
 x,y,z=v
 if n in ['head','jaw'] or n.startswith('ear'):
  return V((x*.79,(y+.11)*.9-.155,.94+(z-.94)*.855+.085))
 return V((x*1.07,y,z+.097*min(1,max(0,(z-.08)/.38))))
verts[:]=[fit(v,max(w,key=w.get)) for v,w in zip(verts,weights)]
for n,(p,a,z) in bones.copy().items():bones[n]=p,fit(a/size,n)*size,fit(z/size,n)*size
