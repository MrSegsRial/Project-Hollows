set -e
for r in "$@"; do
 bash make.sh "$r"
 git add "$r"/{master.blend,model.glb,combat.json,hide.png,view*.png,sky.png,torch.png}
 git commit -qm "Build square-profile, lower-budget dungeon $r"
 git push
done
