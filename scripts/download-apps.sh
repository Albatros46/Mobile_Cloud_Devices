#!/usr/bin/env bash
# Downloads Sauce Labs' My Demo App for Android into apps/ and checks its SHA-256.
# Optional: set APK_CACHE_DIR to a folder that keeps the APK between checkouts; it is used when it has the file
# and filled after a download.
set -euo pipefail

NAME=mda-2.3.0-27.apk
URL="https://github.com/saucelabs/my-demo-app-android/releases/download/2.3.0/$NAME"
SHA256=bd3a3d6f2d50e076b2701ed2cc6a0ca82157b40a7033cf5be9f5d084b6591ec8

APPS="$(cd "$(dirname "$0")/.." && pwd)/apps"
TARGET="$APPS/$NAME"
CACHE_DIR="${APK_CACHE_DIR:-}"
mkdir -p "$APPS"

sha256_of() {
  if command -v sha256sum >/dev/null 2>&1; then
    sha256sum "$1" | cut -d' ' -f1
  else
    shasum -a 256 "$1" | cut -d' ' -f1
  fi
}

if [ -f "$TARGET" ] && [ "$(sha256_of "$TARGET")" != "$SHA256" ]; then
  rm -f "$TARGET"
fi

if [ ! -f "$TARGET" ] && [ -n "$CACHE_DIR" ] && [ -f "$CACHE_DIR/$NAME" ]; then
  cp "$CACHE_DIR/$NAME" "$TARGET.part"
  if [ "$(sha256_of "$TARGET.part")" = "$SHA256" ]; then
    mv "$TARGET.part" "$TARGET"
  else
    rm -f "$TARGET.part"
    echo "$NAME in APK_CACHE_DIR has the wrong SHA-256 and is ignored" >&2
  fi
fi

if [ ! -f "$TARGET" ]; then
  curl --proto '=https' --proto-redir '=https' --tlsv1.2 -sSfL --retry 3 -o "$TARGET.part" "$URL"
  if [ "$(sha256_of "$TARGET.part")" != "$SHA256" ]; then
    rm -f "$TARGET.part"
    echo "SHA-256 of $NAME does not match the published value" >&2
    exit 1
  fi
  mv "$TARGET.part" "$TARGET"
  if [ -n "$CACHE_DIR" ]; then
    mkdir -p "$CACHE_DIR"
    cp "$TARGET" "$CACHE_DIR/$NAME"
  fi
fi

echo "OK: $TARGET"
