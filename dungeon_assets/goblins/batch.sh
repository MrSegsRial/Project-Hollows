set -e
for r in "$@"; do
 bash make.sh "$r"
 git add "$r"/{master.blend,model.glb,combat.json,hide.png,view*.png,sky.png,torch.png}
 git commit -qm "Fit feral tribal proportions, worn kit and lighting studies to $r"
 git push
done
