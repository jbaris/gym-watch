#!/bin/bash
# Build the app and install it on the watch.
# Usage: tools/install.sh <ip:port>   (main "Wireless debugging" screen, not the pairing one)
set -euo pipefail
cd "$(dirname "$0")/.."
watch="${1:?usage: tools/install.sh <ip:port>}"
export JAVA_HOME="${GYM_JAVA_HOME:-$(/usr/libexec/java_home -v 21)}"
[ -f local.properties ] || echo "sdk.dir=${ANDROID_HOME:-$HOME/Library/Android/sdk}" > local.properties

./gradlew --console=plain :app:assembleDebug

# Own adb server: a long-running default one may not reach the watch.
adb="adb -P 5038"
$adb disconnect "$watch" >/dev/null 2>&1 || true
perl -e 'alarm 15; exec @ARGV' $adb connect "$watch"
$adb -s "$watch" install -r app/build/outputs/apk/debug/app-debug.apk
