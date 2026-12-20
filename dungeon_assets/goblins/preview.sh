set -e
for r in "$@";do
 blender -b "$r/master.blend" -t 2 --python-exit-code 1 -P reel.py >/tmp/reel-"$r" 2>&1
done
