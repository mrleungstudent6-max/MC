#!/bin/sh
# Builds every target into dist/. Gradle needs JAVA_HOME = JDK 25; forge-fg6 uses JAVA17_HOME.
set -e
cd "$(dirname "$0")"
: "${JAVA17_HOME:?set JAVA17_HOME to a JDK 17}"
mkdir -p dist
MID="1.21.2 1.21.3 1.21.4 1.21.5 1.21.6 1.21.7 1.21.8 1.21.9 1.21.10"
build() {
	dir=$1; shift
	for mc in "$@"; do ./gradlew -p "$dir" build -Pmc="$mc"; done
	cp "$dir"/build/libs/CustomMainMenu-*.jar dist/
}
build fabric 26.1.2 26.2 26.3 26.4.1
build fabric-legacy 1.16.5 1.18.2 1.19.2 1.20.1 1.21.1 $MID 1.21.11
build neoforge 1.21.1 $MID 1.21.11 26.1.2 26.2 26.3 26.4.1
build forge 1.21.1 ${MID#1.21.2 } 1.21.11 26.1.2 26.2 26.3 26.4.1
build forge-legacy 1.18.2 1.19.2 1.20.1
(cd forge-fg6 && JAVA_HOME="$JAVA17_HOME" ./gradlew build)
cp forge-fg6/build/libs/CustomMainMenu-*.jar dist/
