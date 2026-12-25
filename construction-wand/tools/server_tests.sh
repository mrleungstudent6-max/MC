#!/bin/bash
# Installs a real (production) dedicated server per target and runs the in-game self test on it.
#
#   ./gradlew assemble -Pselftest
#   WORK=/some/dir tools/server_tests.sh [target...]     e.g. 1.21.1-fabric 26.4.1-forge
#
# Needs JAVA_HOME_21_X64 and JAVA_HOME_25_X64. JOBS sets how many servers run at once (default 3).
# Running it means that you agree to the Minecraft EULA (https://aka.ms/MinecraftEULA).
cd "$(dirname "$0")/.." || exit 1
export ROOT=$PWD WORK=${WORK:-$PWD/build/servers}
FABRIC_LOADER=$(sed -n 's/^fabric_loader=//p' gradle.properties); export FABRIC_LOADER

run() {
    local target=$1 mc=${1%-*} loader=${1##*-} dir=$WORK/$1
    local -A p=()
    while IFS='=' read -r k v; do [[ $k == \#* || -z $k ]] || p[$k]=$v; done < "$ROOT/versions/$mc.properties"
    local jv=JAVA_HOME_${p[java]}_X64; local java=${!jv}/bin/java
    mkdir -p "$dir/mods"; cd "$dir" || return
    if [[ ! -f installed ]]; then
        case $loader in
            fabric)
                curl -sfL -o server.jar "https://meta.fabricmc.net/v2/versions/loader/$mc/$FABRIC_LOADER/1.1.1/server/jar" &&
                curl -sfL -o mods/fabric-api.jar "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/${p[fabric_api]}/fabric-api-${p[fabric_api]}.jar" ;;
            neoforge)
                curl -sfL -o installer.jar "https://maven.neoforged.net/releases/net/neoforged/neoforge/${p[neoforge]}/neoforge-${p[neoforge]}-installer.jar" &&
                "$java" -jar installer.jar --installServer > install.log 2>&1 ;;
            forge)
                curl -sfL -o installer.jar "https://maven.minecraftforge.net/net/minecraftforge/forge/${p[forge]}/forge-${p[forge]}-installer.jar" &&
                "$java" -jar installer.jar --installServer > install.log 2>&1 ;;
        esac && touch installed || { echo "FAIL $target: installation"; return; }
    fi
    rm -f mods/constructionwand-*.jar selftest-result.txt; rm -rf config/constructionwand* world crash-reports
    cp "$ROOT/targets/$target/build/libs/"constructionwand-*-"${SUFFIX:-selftest}".jar mods/
    echo eula=true > eula.txt
    printf 'online-mode=false\nwhite-list=false\nlevel-type=minecraft\\:flat\nview-distance=4\nsimulation-distance=4\nserver-port=%s\nmax-tick-time=-1\n' \
        $((20000 + $(cksum <<< "$target" | cut -d' ' -f1) % 20000)) > server.properties
    local cmd=(-jar server.jar)
    [[ $loader != fabric ]] && cmd=("@$(find libraries -name unix_args.txt | head -1)")
    timeout 400 "$java" -Xmx1500m "${cmd[@]}" nogui > run.log 2>&1 < /dev/null
    if [[ -f selftest-result.txt ]]; then echo "$target: $(tail -1 selftest-result.txt)"; grep '^FAIL' selftest-result.txt
    else echo "FAIL $target: no result, see $dir/run.log"; fi
}
export -f run
targets=("$@")
[[ $# -eq 0 ]] && for f in versions/*.properties; do for l in fabric neoforge forge; do targets+=("$(basename "$f" .properties)-$l"); done; done
printf '%s\n' "${targets[@]}" | xargs -P "${JOBS:-3}" -I{} bash -c 'run {}'
