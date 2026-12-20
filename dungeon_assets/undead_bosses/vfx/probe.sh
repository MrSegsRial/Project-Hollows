set -eu
mkdir -p /tmp/fx
java -jar "$ECJ" -1.8 -proc:none -cp "$GSON" -d /tmp/fx LegionFx.java Probe.java
gcc -O3 -shared -fPIC raster.c -o /tmp/fx/raster.so -lm
java -cp "/tmp/fx:$GSON" Probe </dev/null
