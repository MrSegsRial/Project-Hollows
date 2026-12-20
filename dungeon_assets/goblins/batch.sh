set -e
for r in "$@";do
 blender -b -t 2 --python-exit-code 1 -P forge.py -- "$r" > /tmp/"$r".log 2>&1
 grep COUNT /tmp/"$r".log
 git add "$r"
 git commit -qm "Export Goblin $r rig, textured mesh, timings and three views"
 git push
done
