#!/usr/bin/env bash
set -euxo pipefail
mkdir -p out
gradle :app:assembleDebug --no-daemon --stacktrace
cp app/build/outputs/apk/debug/app-debug.apk out/ios-phone-debug.apk
( cd out && sha256sum *.apk > SHA256.txt && cat SHA256.txt )
