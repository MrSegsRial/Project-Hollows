"""Check the packaged common classes for references to client-only code."""
import sys,zipfile
with zipfile.ZipFile(sys.argv[1]) as jar:
    common=('hollow/PlayerStats','hollow/Attributes','hollow/PlayerSystem','hollow/SystemProfile','hollow/Dash')
    selected=[name for name in jar.namelist() if name.startswith(common) and name.endswith('.class')]
    for stem in common: assert stem+'.class' in selected
    for name in selected:
        code=jar.read(name)
        assert code[:4]==b'\xca\xfe\xba\xbe' and int.from_bytes(code[6:8],'big')==52
        for pkg in (b'net/minecraft/client/',b'net/minecraftforge/client/',b'hollow/client/',b'org/lwjgl/'):
            assert pkg not in code,(name,pkg)
    assert 'ascension/attributes.json' in jar.namelist()
    assert 'hollow/client/Capture.class' not in jar.namelist()
    print('Common class check OK',len(selected))
