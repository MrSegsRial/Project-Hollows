#!/usr/bin/env bash
# Run from the project root in a disposable development checkout with Java 8.
set -eu
jar="${1:?Supply the Epic Fight 1.12.2-2.2.8 jar}"
dir=build/molten-test/local/epic/2.2.8
mkdir -p "$dir"
cp "$jar" "$dir/epic-2.2.8.jar"
unzip -p "$jar" META-INF/accesstransformer.cfg >build/molten-test/epic-at.cfg
echo '<project><modelVersion>4.0.0</modelVersion><groupId>local</groupId><artifactId>epic</artifactId><version>2.2.8</version></project>' >"$dir/epic-2.2.8.pom"
script=$(mktemp ./molten-test-XXXXXXXX.gradle)
trap 'rm -f "$script"' EXIT
cat build.gradle >"$script"
cat >>"$script" <<'GRADLE'

repositories { maven { url uri('build/molten-test') } }
dependencies { implementation fg.deobf('local:epic:2.2.8') }
minecraft.accessTransformer = file('build/molten-test/epic-at.cfg')
GRADLE
bash gradlew -PfistApi=local:epic:2.2.8 -b "$script" runClient -I verification/molten/test.gradle
