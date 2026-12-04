#!/usr/bin/env bash
set -euo pipefail
: "${MAVEN_REPOSITORY:?Expected an isolated Maven repository}"
scratch=$(mktemp -d)
trap 'rm -rf "$scratch"' EXIT
cd "$scratch"

install_bundle() {
    local slug=$1 tag=$2 directory=$3 sha=$4
    local archive="$directory-maven.zip"
    curl -fsSL --retry 3 -o "$archive" "https://github.com/$slug/releases/download/$tag/$archive"
    echo "$sha  $archive" | shasum -a 256 -c -
    unzip -q "$archive"
    cp -R "$directory/repository/." "$MAVEN_REPOSITORY/"
}

install_bundle ljramones/dynamis-parent v1.0.1 dynamis-parent-1.0.1 255cb2855ca4829ac965c10b99d61c046fd1b9b4b0f46ddaaade1c54ed761bff
install_bundle ljramones/DynamisCore maven-1.0.1 dynamis-core-1.0.1 763cba617671dcee53579637ff43522618444ff76edfdafe8f12738b13de4625
