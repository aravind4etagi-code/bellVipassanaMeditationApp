#!/bin/bash
set -e
./gradlew assembleDebug
echo "APK built at app/build/outputs/apk/debug/app-debug.apk"
