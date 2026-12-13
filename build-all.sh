#!/usr/bin/env bash
# Builds every Minecraft version in versions/ (one Gradle run each) and collects the
# release jars in dist/. Needs a JDK 25 (it can also target the Java 21 versions).
#
#   ./build-all.sh            # every version
#   ./build-all.sh 26.4 26.3  # just these
set -euo pipefail
cd "$(dirname "$0")"

mod_version=$(sed -n 's/^mod_version=//p' gradle.properties)
if [ "$#" -gt 0 ]; then
    versions=("$@")
else
    versions=()
    for f in versions/*.properties; do versions+=("$(basename "$f" .properties)"); done
fi

rm -rf dist
mkdir -p dist
for mc in "${versions[@]}"; do
    echo "==> Minecraft $mc"
    ./gradlew build -Pmc_version="$mc"
    for loader in fabric neoforge; do
        jar="$loader/build/libs/playerleashing-$loader-$mod_version+$mc.jar"
        if [ -f "$jar" ]; then cp "$jar" dist/; fi
    done
done
cp "bukkit/build/libs/playerleashing-bukkit-$mod_version.jar" dist/

echo
echo "Release jars in dist/:"
ls -1 dist
