#!/usr/bin/env bash
# Uploads the release jars in dist/ (see build-all.sh) to Modrinth, one Modrinth version per jar:
#   <mod_version>-bukkit                  plugin, every release from bukkit_min_minecraft up
#   <mod_version>+<minecraft>-neoforge    NeoForge jar for one Minecraft version
#   <mod_version>+<minecraft>-fabric      Fabric jar for one Minecraft version
# Versions already on Modrinth are skipped, so re-running is safe.
#
# Env: MODRINTH_TOKEN (required), CHANGELOG, VERSION_TYPE (release|beta|alpha), DRY_RUN=1
# Usage: scripts/publish-modrinth.sh [dist-dir]
set -euo pipefail
cd "$(dirname "$0")/.."

dist=${1:-dist}
: "${MODRINTH_TOKEN:?MODRINTH_TOKEN is not set}"

prop() { sed -n "s/^$1=//p" "$2" | tail -n 1; }
mod_version=$(prop mod_version gradle.properties)
project=$(prop modrinth_project gradle.properties)
bukkit_min=$(prop bukkit_min_minecraft gradle.properties)
version_type=${VERSION_TYPE:-release}
changelog=${CHANGELOG:-"See https://github.com/CelesteRed/PlayerLeashing/releases/tag/v$mod_version"}

api=https://api.modrinth.com/v2
ua="CelesteRed/PlayerLeashing (https://github.com/CelesteRed/PlayerLeashing)"
get() { curl -sS --fail-with-body -A "$ua" -H "Authorization: $MODRINTH_TOKEN" "$api/$1"; }

# Modrinth's release game versions, newest first.
mapfile -t releases < <(get tag/game_version | jq -r '.[] | select(.version_type == "release") | .version')
# Versions this project builds (versions/*.properties), oldest first.
supported=()
for ((i = ${#releases[@]} - 1; i >= 0; i--)); do
    [ -f "versions/${releases[i]}.properties" ] && supported+=("${releases[i]}")
done
[ "${#supported[@]}" -gt 0 ] || { echo "no versions/*.properties match a Modrinth game version" >&2; exit 1; }
newest=${supported[-1]}

# The plugin claims every release from bukkit_min_minecraft through the newest tested version.
bukkit_versions=()
in_range=false
for v in "${releases[@]}"; do
    [ "$v" = "$newest" ] && in_range=true
    $in_range && bukkit_versions+=("$v")
    [ "$v" = "$bukkit_min" ] && break
done

existing=$(get "project/$project/version" | jq -r '.[].version_number')

json_array() { printf '%s\n' "$@" | jq -R . | jq -sc .; }

# upload <jar> <version_number> <display name> <loaders json> <game versions json>
upload() {
    local jar=$1 number=$2 name=$3 loaders=$4 games=$5
    if grep -qxF "$number" <<<"$existing"; then
        echo "skip     $number (already on Modrinth)"
        return
    fi
    [ -f "$jar" ] || { echo "missing $jar - run ./build-all.sh first" >&2; exit 1; }

    local data
    data=$(mktemp)
    jq -n --arg name "$name" --arg number "$number" --arg changelog "$changelog" \
        --arg type "$version_type" --arg project "$project" \
        --argjson loaders "$loaders" --argjson games "$games" \
        '{name: $name, version_number: $number, changelog: $changelog, version_type: $type,
          project_id: $project, loaders: $loaders, game_versions: $games, dependencies: [],
          featured: false, file_parts: ["file"], primary_file: "file"}' > "$data"

    if [ -n "${DRY_RUN:-}" ]; then
        echo "dry-run  $number  $(basename "$jar")  $(jq -c '{loaders, game_versions, version_type}' "$data")"
    else
        curl -sS --fail-with-body -A "$ua" -H "Authorization: $MODRINTH_TOKEN" \
            -F "data=<$data;type=application/json" \
            -F "file=@$jar;type=application/java-archive" \
            "$api/version" | jq -r '"uploaded \(.version_number) (\(.id))"'
    fi
    rm -f "$data"
}

# Upload order sets Modrinth's listing order (newest upload first): plugin, then oldest to
# newest Minecraft version, so the newest Fabric build ends up on top.
upload "$dist/playerleashing-bukkit-$mod_version.jar" "$mod_version-bukkit" \
    "Player Leashing $mod_version (Plugin)" '["bukkit","spigot","paper","purpur"]' \
    "$(json_array "${bukkit_versions[@]}")"

for mc in "${supported[@]}"; do
    games=$(prop modrinth_game_versions "versions/$mc.properties")
    games=$(json_array ${games//,/ })
    for loader in neoforge fabric; do
        jar="$dist/playerleashing-$loader-$mod_version+$mc.jar"
        # Same loader policy as settings.gradle: 26.x and newer ship Fabric only.
        [ "$loader" = neoforge ] && [ "${mc%%.*}" -ge 26 ] && continue
        label=$([ "$loader" = fabric ] && echo Fabric || echo NeoForge)
        upload "$jar" "$mod_version+$mc-$loader" "Player Leashing $mod_version ($label $mc)" \
            "[\"$loader\"]" "$games"
    done
done
