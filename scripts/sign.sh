#!/usr/bin/env bash
# Sign a built APK with your release key.
# usage: ./scripts/sign.sh unsigned.apk signed.apk [release.keystore] [alias]
set -euo pipefail
IN="$1"; OUT="$2"; KS="${3:-release.keystore}"; ALIAS="${4:-twistcubee}"
apksigner sign --ks "$KS" --ks-key-alias "$ALIAS" --out "$OUT" "$IN"
apksigner verify --verbose --print-certs "$OUT"
