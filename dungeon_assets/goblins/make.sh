set -e
for r in "$@";do
 blender -b -t 2 --python-exit-code 1 -P forge.py -- "$r" >/tmp/"$r".log 2>&1
 grep COUNT /tmp/"$r".log
 blender -b "$r/master.blend" -t 2 --python-exit-code 1 -P light.py >/tmp/"$r"-light.log 2>&1
done
