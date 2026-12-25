#!/bin/bash
# Usage: tools/install-server.sh <minecraft> <loader> <loader_version> <empty dir>
# Installs a dedicated server for testing. You accept the Minecraft EULA by using it.
set -euo pipefail
mc=$1 loader=$2 v=$3 dir=$4
mkdir -p "$dir"; cd "$dir"
case $mc in 1.18*|1.19*|1.20.1) j=17;; 1.21*) j=21;; *) j=25;; esac
java=/usr/lib/jvm/java-$j-openjdk-amd64/bin/java
echo eula=true > eula.txt
case $loader in
  fabric) curl -sfL "https://meta.fabricmc.net/v2/versions/loader/$mc/$v/1.1.1/server/jar" -o server-launch.jar; echo "run: $java -jar server-launch.jar nogui"; exit;;
  forge) url=https://maven.minecraftforge.net/net/minecraftforge/forge/$mc-$v/forge-$mc-$v-installer.jar;;
  neoforge) a=neoforge/$v/neoforge-$v; [ "$mc" = 1.20.1 ] && a=forge/1.20.1-$v/forge-1.20.1-$v
            url=https://maven.neoforged.net/releases/net/neoforged/$a-installer.jar;;
esac
curl -sfL "$url" -o installer.jar
"$java" -jar installer.jar --installServer > install.log 2>&1
echo "run: $java $(ls libraries/net/*/*/*/unix_args.txt | head -1 | sed 's/^/@/') nogui"
