from flow import *
from flow_preview import ctx,render
from catalog import D
print(ctx.info['GL_VERSION'])
for k,m in A.items():
    for t in {0,m['duration'],*[h['impact'] for h in m.get('strikes',[])]}:
        for s in range(2):
            edge=sample(k,t,s)
            assert np.allclose(curve(edge,np.array([[0],[.5],[1]])),edge)
        for v in scene(k,t,0):
            assert v.shape[1:]==(2,7) and np.isfinite(v).all(),k
for q in range(3):
    for k,t in [('burning_judgement',4),('twin_crimson',20),('hellfire_dominion',39),('final_verdict',88)]:
        strips=list(scene(k,t,q))
        assert all(np.isfinite(v).all() for v in strips)
        print(q,k,len(strips),sum(len(v)*2 for v in strips))
        assert np.asarray(render(k,t,q))[:,:,0].max()>230
assert len(A)==len(B)==89 and sum(len(m.get('strikes',[])) for m in A.values())==75
