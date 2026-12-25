#!/bin/bash
# Starts the development client of every target on a virtual display, lets SelfTestClient play through its
# script (preview, placing, undo packets, wand screen, config screen) and takes the screenshots it asks for.
#
#   WORK=/dir/of/server_tests OUT=/screenshot/dir tools/client_tests.sh target...
#
# Uses the worlds created by tools/server_tests.sh. Needs Xvfb, xdotool, ImageMagick and Mesa (llvmpipe).
# PROD=1 runs the remapped jar in a production like client (Fabric only, one target per call).
# WAND_LANG sets the game language (default zh_tw).
cd "$(dirname "$0")/.." || exit 1
WORK=${WORK:-$PWD/build/servers} OUT=${OUT:-$PWD/build/screenshots}
mkdir -p "$OUT"
mapfile -t all < <(./gradlew -q projects -Pselftest "-Ptargets=$(IFS=,; echo "$*")" | grep -oE "Project ':[^']+" | cut -d: -f2)
pids=(); tasks=()
for i in "${!all[@]}"; do
    t=${all[i]}; run=targets/$t/run-client
    rm -rf "$run/saves/wandtest" "$run/config/constructionwand"* "$run/shot.txt" "$run/input.txt" "$run/clienttest-result.txt" "$run/crash-reports"
    mkdir -p "$run/saves"; cp -r "$WORK/$t/world" "$run/saves/wandtest"; rm -f "$run/saves/wandtest/session.lock"
    printf '%s\n' "lang:${WAND_LANG:-zh_tw}" onboardAccessibility:false narrator:0 pauseOnLostFocus:false tutorialStep:none \
        overrideWidth:1280 overrideHeight:720 guiScale:3 maxFps:30 renderDistance:4 simulationDistance:5 'graphicsMode:0' soundCategory_master:0.0 > "$run/options.txt"
    # The loading window of NeoForge and Forge does not find a visual on Xvfb
    mkdir -p "$run/config"; echo 'earlyWindowControl = false' > "$run/config/fml.toml"
    Xvfb ":$((70 + i))" -screen 0 1280x720x24 > /dev/null 2>&1 & pids+=($!)
    ( while sleep 0.3; do
        if [[ -f $run/shot.txt ]]; then
            DISPLAY=:$((70 + i)) import -window root "$OUT/$t-$(cat "$run/shot.txt").png"; rm "$run/shot.txt"
        fi
        if [[ -f $run/input.txt ]]; then
            # xdotool arguments. There is no window manager, so the focus has to be set by hand.
            w=$(DISPLAY=:$((70 + i)) xdotool search --name Minecraft | tail -1)
            # shellcheck disable=SC2046
            DISPLAY=:$((70 + i)) xdotool windowfocus "$w" $(cat "$run/input.txt"); rm "$run/input.txt"
        fi
      done ) & pids+=($!)
    tasks+=(":$t:run${PROD:+Prod}Client")
done
# Production runs can only take the display from here, so start those one by one
DISPLAY=:70 LIBGL_ALWAYS_SOFTWARE=1 timeout "${LIMIT:-560}" ./gradlew "${tasks[@]}" --continue --parallel --max-workers="${JOBS:-3}" \
    -Pselftest ${JOIN:+-PjoinServer} -PdisplayBase=70 "-Ptargets=$(IFS=,; echo "$*")" > "$OUT/gradle.log" 2>&1
for t in "${all[@]}"; do
    r=targets/$t/run-client/clienttest-result.txt
    if [[ -f $r ]]; then echo "$t: $(grep -c ^PASS "$r") passed, $(tail -1 "$r")"; grep ^FAIL "$r"; else echo "FAIL $t: no result"; fi
done
kill "${pids[@]}" 2> /dev/null
