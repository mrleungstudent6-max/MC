#!/bin/bash
# Joins a real dedicated server (release jar) with the development client: config sync, packets, read only settings.
#
#   ./gradlew assemble        (release jars)
#   WORK=/dir/of/server_tests OUT=/screenshot/dir tools/multiplayer_tests.sh target...
cd "$(dirname "$0")/.." || exit 1
ROOT=$PWD WORK=${WORK:-$PWD/build/servers} OUT=${OUT:-$PWD/build/screenshots}
declare -A offset=([fabric]=0 [neoforge]=1000 [forge]=2000)
pids=()
for t in "$@"; do
    mc=${t%-*} loader=${t##*-}
    num=$(sed -n 's/^num=//p' "versions/$mc.properties"); java=$(sed -n 's/^java=//p' "versions/$mc.properties")
    jv=JAVA_HOME_${java}_X64; dir=$WORK/$t
    rm -f "$dir/mods/constructionwand-"*; rm -rf "$dir/config/constructionwand"*
    find "targets/$t/build/libs" -name '*.jar' ! -name '*-selftest.jar' -exec cp {} "$dir/mods/" \;
    mkdir -p "$dir/config"; echo '{"features": {"AngelCore": false}}' > "$dir/config/constructionwand-server.json"
    grep -q white-list=false "$dir/server.properties" || sed -i "s/^white-list=.*/white-list=false/; s/^enforce-whitelist=.*/enforce-whitelist=false/" "$dir/server.properties"
    sed -i "s/^server-port=.*/server-port=$((20000 + num % 1000 + offset[$loader]))/" "$dir/server.properties"
    cd "$dir" || exit 1
    cmd=(-jar server.jar); [[ $loader != fabric ]] && cmd=("@$(find libraries -name unix_args.txt | head -1)")
    ( while sleep 2; do echo 'execute as @a unless items entity @s hotbar.0 constructionwand:iron_wand run item replace entity @s hotbar.0 with constructionwand:iron_wand'; grep -q 'lost connection' run.log && break; done; echo stop ) |
        "${!jv}/bin/java" -Xmx1200m "${cmd[@]}" nogui > run.log 2>&1 & pids+=($!)
    cd "$ROOT" || exit 1
done
for t in "$@"; do until grep -qE 'Done \(' "$WORK/$t/run.log"; do sleep 1; done; done
JOIN=1 WORK=$WORK OUT=$OUT tools/client_tests.sh "$@"
sleep 5; kill "${pids[@]}" 2> /dev/null
