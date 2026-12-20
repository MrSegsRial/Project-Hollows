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
