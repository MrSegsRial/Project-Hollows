"""Bake defensive beats and player-caused rebounds into the existing local rigs."""
from copy import deepcopy

# Anticipation, catch, redirect, release, rest. All times are local.
CLOCK={'humanoid':(3,5,7,10,15),'hunter':(2,3,5,7,11),'heavy':(5,8,11,15,22),
       'quadruped':(3,5,7,9,14),'avian':(2,4,6,9,13)}

def guards(n):
    """Deflect with the nearest armored surface, then clear it from the centerline."""
    if n=='quadruped':
        return [
          dict(torso=[-8,16],head=[-15,19,-15],frontL=[17],tail0=[9,-21]),
          dict(torso=[7,-11],head=[10,-38,23],frontL=[36],frontR=[8],tail0=[-13,28]),
          dict(torso=[13,-19],head=[19,-52,31],frontL=[52],tail0=[-21,41],tail1=[7,13]),
          dict(torso=[-4,5],head=[-6,17,-4],frontL=[11],tail0=[11,-22])]
    if n=='avian':
        return [
          dict(wingL=[0,21,-44],wingR=[0,-21,44],head=[-11],tail0=[8]),
          dict(wingL=[5,-64,-28],wingR=[-8,62,15],wingLJoint=[3,-46,20],wingRJoint=[9,41,-24],head=[-18]),
          dict(wingL=[-23,-28,-61],wingR=[-14,21,54],wingLJoint=[0,31,-17],wingRJoint=[0,-27,16],torso=[9,-14],tail0=[-22]),
          dict(wingL=[0,19,8],wingR=[0,-16,-4],head=[11],tail0=[14])]
    if n=='hunter':
        return [
          dict(torso=[-14,24,-12],armL=[44,7,-17],armR=[21,-15,32],armLJoint=[43]),
          dict(torso=[-19,-16,-7],armL=[64,-42,8],armR=[51,39,-7],armLJoint=[58,-23],armRJoint=[48,19],head=[13,24]),
          dict(torso=[-6,-33,14],armL=[87,36,-17],armR=[33,-25,17],armLJoint=[17],armRJoint=[38],head=[-6,19]),
          dict(torso=[-13,10],armL=[23,19,-22],armR=[27,-14,12],armRJoint=[17])]
    if n=='heavy':
        return [
          dict(torso=[-11,13],armL=[24,8,-15],armR=[25,-7,12],armLJoint=[42],armRJoint=[47]),
          dict(torso=[-5,2],armL=[51,-14],armR=[49,14],armLJoint=[84],armRJoint=[77],head=[-14]),
          dict(torso=[7,-13],armL=[76,15,-11],armR=[63,11,6],armLJoint=[35],armRJoint=[58],head=[-8,9]),
          dict(torso=[-9,5],armL=[34,8,-14],armR=[21,2,11],armLJoint=[34],armRJoint=[28])]
    return [
      dict(torso=[-9,-17],armR=[29,-22,26],armRJoint=[39],armL=[9,23,-11]),
      dict(torso=[-7,19],armR=[62,34,-8],armRJoint=[64,11],armL=[29,-7,-13],head=[7,-19]),
      dict(torso=[5,37],armR=[76,-19,22],armRJoint=[21],armL=[11,8,-22],head=[-3,-22]),
      dict(torso=[-8,9],armR=[45,-11,17],armRJoint=[32],armL=[33,9,-16],head=[5,-4])]

def rebound(n):
    # One frame of arrest, then torque away, catch balance, reset.
    if n=='quadruped':
        return [dict(torso=[17,-13],head=[28,41,-24],frontL=[53],frontR=[22],tail0=[-27,-34]),
                dict(torso=[6,9],head=[3,-18,13],frontR=[24],tail0=[14,29])]
    if n=='avian':
        return [dict(torso=[22,14,-16],head=[15,-21],wingL=[0,29,-61],wingR=[0,-17,15],wingRJoint=[17,-11,49],tail0=[-21]),
                dict(torso=[-9,-11,9],head=[-12],wingL=[9,-19,-6],wingR=[0,21,19],tail0=[12])]
    if n=='heavy':
        return [dict(torso=[12,-25,6],head=[17,14],armR=[93,-38,32],armRJoint=[37],armL=[14,17,-13]),
                dict(torso=[-8,16,-4],head=[-17],armR=[38,-27,22],armRJoint=[24],armL=[32,-9,-9])]
    if n=='hunter':
        return [dict(torso=[6,-39,17],head=[15,27],armR=[81,-65,13],armRJoint=[65],armL=[41,-17,-21]),
                dict(torso=[-18,17,-9],head=[8,-12],armR=[31,1,29],armL=[37,-21,12])]
    return [dict(torso=[18,-28,13],head=[15,24],armR=[101,-41,17],armRJoint=[31],armL=[46,21,-26]),
            dict(torso=[-11,9,-7],head=[-5,-14],armR=[36,-13,17],armRJoint=[45],armL=[24])]

def add(motion,rig,n):
    names={b['name'] for b in rig}
    idle=motion['idle']['keys'][0]['pose']
    attack=motion['attack']
    contact=deepcopy(next(k['pose'] for k in attack['keys'] if k['time']==attack['impact'][0]))
    if n in ('hunter','humanoid'):contact['armL']=[42,17,-24]
    def pose(main,f):
        p=deepcopy(idle)
        p.update(main)
        # Secondary recoil on each variant's actual articulated details.
        extra={'aureole':[14*f,0,31*f,0,.085*f,0],'throat':[-17*f],
               'mandible':[-27*f],'jaw':[-22*f],'nucleus':[0,0,8*f,0,0,.018*f]}
        for s,L in [(-1,'L'),(1,'R')]:
            extra.update({'ribs'+L:[6*f,22*s*f],'growth'+L:[11*f,0,24*s*f],
                          'shelf'+L:[-13*f,0,19*s*f]})
        for j in range(3):
            extra['rift'+str(j)]=[0,23*f,0,.099*f*(j-1),.14*f,.041*f]
        for b,v in extra.items():
            if b in names:p[b]=[round(x,5) for x in v]
        if n=='avian':p['root']=[0,0,0,0,.43*abs(f),0]
        return p
    wind,catch,redirect,release,end=CLOCK[n]
    a,b,c,d=guards(n);e,g=rebound(n)
    def clip(times,poses,markers):
        return dict(ticks=times[-1],loop=False,impact=[],parry=markers,
                    keys=[dict(time=t,pose=p) for t,p in zip(times,poses)])
    motion['parry']=clip([0,wind,catch,redirect,release,end],
        [idle,pose(a,-.28),pose(b,.66),pose(c,1),pose(d,-.34),idle],
        dict(role='defender',contact=catch,redirect=redirect,recovery=release))
    motion['parried']=clip([0,1,3,5,7],
        [contact,deepcopy(contact),pose(e,1),pose(g,-.42),idle],
        dict(role='attacker',contact=0,recoil=3,recovery=5))
