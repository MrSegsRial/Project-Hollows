"""Annaza renderer events. Never use these for damage."""
persistent=[dict(effect=e,anchor=a,interval_ticks=d) for e,a,d in [
 ('blade_fire','swordL',1),('blade_fire','swordR',1),('halo_fire','eclipse',2),
 ('armor_smoke','mantleL',4),('armor_smoke','mantleR',5),('cinder','chest',2)]]
def decorate(k,m):
    events=m['vfx']=[]
    def emit(effect,t,anchor='root',end=None,**opts):
        events.append(dict(effect=effect,tick=t,end=t if end is None else end,anchor=anchor,**opts))
    marks=m.get('markers',{})
    if k=='judgement_of_the_death_judge':
        emit('core_charge',12,'nucleus',36,interval_ticks=6)
        for side in 'LR':
            emit('splinter',21,'shoulder'+side,36,interval_ticks=3)
            emit('blade_fire',28,'sword'+side,41)
            emit('cinder',46,'mantle'+side,count=15)
        emit('blast_ring',42)
    if 'eruption' in marks:emit('eruption',marks['eruption'],'pelvis')
    if k=='burning_judgement':
        for side in 'LR':emit('impact',3,'sword'+side)
    if 'parry' in m or 'clash' in marks:
        bind=m.get('parry',{})
        at=bind.get('contact',marks.get('clash'))
        for hand in bind.get('blade','LR'):
            socket='sword'+hand
            emit('clash',at,socket,along=.57)
            emit('splinter',at,socket,count=13,along=.57)
            emit('cinder',at,socket,count=18,along=.57)
            emit('razor',at,socket,min(at+3,m['duration']))
    hits=m.get('strikes',[])
    T=m['duration']
    m.setdefault('root_curve',[[0,0,0],[T,0,0]])
    m['trajectory']=k
    m['movement']='collision-sweep local XZ deltas, rebase after disappearance' if len(m['root_curve'])>2 else 'plant or follow gait speed'
    if hits or m.get('pillars'):
        m['selection']=('clear landing, alternate bearings' if k.startswith('execution') else
          'cluster or stationary target within 10 blocks' if m.get('pillars') else
          'open flank around target at 6 blocks' if k=='ashen_dance' else
          'unobstructed lane, 6 to 25 blocks' if k=='crimson_pursuit' else
          'unobstructed lane, 5 to 12 blocks' if k=='final_verdict' else
          'after successful redirect' if 'counter' in k and 'rejection' in k else
          'clear shot inside projectile range' if m.get('projectiles') else
          'in predicted swept reach after travel')
        m['anticipation_interval']=[0,hits[0]['impact'] if hits else 15]
        m['recovery_interval']=[hits[-1]['impact'] if hits else 41,T]
        if hits:
            m['allowed_next']=(['combat_idle','backstep','rejection','left_return','advancing_cuts'] if 1 in m['phase'] else [])+(
                ['phase_two_idle','phase_two_reset','phase_two_rend','rejection_ii'] if 2 in m['phase'] else [])
    if k=='false_judgement':emit('core_charge',2,'swordL')
    for i,h in enumerate(hits):
        t=h['impact'];style=h['style']
        profile=dict(rise='rising',fall='descending',level='wide',cross='crossed',rotation='turn',execution='finisher',scissors='crossed',cleave='finisher').get(style,'razor')
        if k=='final_verdict':profile=['razor','descending','rising','wide','razor','turn','finisher','crossed'][i]
        start,end=(marks['sweep'] if style=='rotation' else (t-2,t+2))
        for hand in ('LR' if style=='rotation' else h['blades']):
            socket='sword'+hand
            emit(profile,start,socket,end,beat=i)
            emit('ascended',start,socket,end,phase=2,beat=i)
            emit('blade_fire',max(0,start-1),socket,end,phase=1)
            emit('afterburn',t+1,socket,min(T,t+3))
            emit('impact',t,socket,along=.83,beat=i)
            emit('cinder',t,socket,count=16,phase=2,along=.85)
        if style=='cross':emit('eruption',t,'blade_intersection')
    if 'disappear' in marks:
        for tag,fx in [('disappear','vanish'),('reappear','return')]:
            t=marks[tag]
            emit(fx,t,'chest')
            emit('cinder',t,'chest',count=22)
            emit('splinter',t,'chest',count=8)
        for side in 'LR':emit('blade_fire',marks['reappear'],'sword'+side,marks['reappear']+8)
    if k in ('final_verdict','twin_crimson'):
        for side in 'LR':emit('blade_fire',marks['ignite'],'sword'+side,marks['lunge']+5)
    for a,b in ([(t,t+3) for t in marks.get('dash',[])]+{
        'crimson_pursuit':[(4,17)],'final_verdict':[(2,12),(76,80),(82,86)],
        'phase_two_sprint':[(0,T-1)],'twin_crimson':[(8,12),(14,18)]}.get(k,[])):
        emit('impact',a)
        emit('path',a,'root',b)
        emit('afterimage',a,'pelvis',b,interval_ticks=2)
        for side in 'LR':emit('speed',a,'shoulder'+side,b)
    for j,p in enumerate(m.get('projectiles',[])):
        emit(p['shape'],p['release'],p['origin'],projectile=j)
        p.update(trail='cinder',trail_interval_ticks=.5,expire_after_ticks=p['range_blocks']/p['speed_blocks_per_tick'])
    for j,p in enumerate(m.get('waves',[])):
        emit('telegraph',p['warning'],wave=j,lifetime_ticks=8)
        emit('blast_ring',p['release'],wave=j)
    if m.get('pillars'):emit('fractures',16,lifetime_ticks=23)
    for j,p in enumerate(m.get('pillars',[])):
        emit('telegraph',p['warning'],ring=j,lifetime_ticks=p['eruption']-p['warning'])
        for effect,offset in [('column',0),('armor_smoke',3),('cinder',7)]:emit(effect,p['eruption']+offset,ring=j)
    events.sort(key=lambda e:e['tick'])
    if k in ('rejection','rejection_hold','rejection_exit','deflect_left','deflect_right','reverse_grip'):
        m['phase']=[1]
    if k=='hellfire_dominion':
        m['allowed_next']+=['crimson_crescent_ii','phase_two_reset']
    if k=='ashen_dance':
        m['section_routes']={'forward':['left','withdraw'],'left':['right','withdraw'],
            'right':['turn','finish'],'turn':['withdraw','finish'],'withdraw':['reengage'],
            'reengage':['finish'],'finish':['exit']}
    for h in hits:
        t=h['impact']
        h['sample_interval']=[t-1,t]
        if h['style']=='rotation':
            h['sample_interval']=[10,15] if t==13 else [16,21] if t==19 else [42,50]
        h['deflect_pose']=None
        if h['parryable']:
            if k=='final_verdict' and t in (18,24,30,36):
                h['deflect_pose']='verdict_bind_'+str(1+(t-18)//6)
            else:h['deflect_pose']='parried_left' if h['blades']=='L' else 'parried'
    if k=='deaths_embrace':
        for e in events:
            if e.get('beat')==0 and e['effect'] in ('turn','ascended'):e['end']=15
            if e.get('beat')==1 and e['effect'] in ('turn','ascended'):e['tick']=16
    events.sort(key=lambda e:e['tick'])
