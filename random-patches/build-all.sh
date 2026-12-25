#!/bin/sh
set -e
cd "$(dirname "$0")"
mkdir -p dist
build() {
	dir=$1; shift
	for mc in "$@"; do ./gradlew -p "$dir" build -Pmc="$mc"; done
	cp "$dir"/build/libs/RandomPatches-*.jar dist/
}
build fabric 26.1.2 26.2 26.3 26.4.1
build fabric-legacy 1.18.2 1.19.2 1.20.1 1.21.1 1.21.11
build neoforge 1.21.1 1.21.11 26.1.2 26.2 26.3 26.4.1
build forge 1.21.1 1.21.11 26.1.2 26.2 26.3 26.4.1
build forge-legacy 1.18.2 1.19.2 1.20.1
