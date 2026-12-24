#!/bin/sh
# Build Morphe Desktop + the VLC patches bundle, then patch a VLC APK from the
# terminal. Based on the official Morphe development docs:
# https://github.com/MorpheApp/morphe-documentation/blob/main/docs/morphe-development/1_setup.md
#
# Directory layout expected (all siblings in one parent folder):
#   morphe-desktop/            clone of https://github.com/MorpheApp/morphe-desktop (dev branch)
#   <your-patches-repo>/       your fork of morphe-patches-template with this scaffold
#
# Usage:
#   ./patch.sh path/to/vlc.apk
set -e

if [ -z "$1" ]; then
    echo "Usage: ./patch.sh <input-vlc.apk>"
    exit 1
fi

# Update this if your patches repo folder is named differently.
PATCHES_DIR="$(cd "$(dirname "$0")" && pwd)"
DESKTOP_DIR="$PATCHES_DIR/../morphe-desktop"

echo "==> Building Morphe Desktop"
cd "$DESKTOP_DIR"
./gradlew build

echo "==> Building VLC patches bundle"
cd "$PATCHES_DIR"
rm -f patches/build/libs/patches*.mpp
./gradlew buildAndroid

echo "==> Patching $1"
cd ..
java -Xms1024m -jar morphe-desktop/build/libs/morphe-desktop*-all.jar patch \
    --patches "$PATCHES_DIR/patches/build/libs/patches"*.mpp \
    --out morphe-vlc-patched.apk \
    "$1" \
    --install

echo "==> Done. Output: morphe-vlc-patched.apk"
