#!/usr/bin/env bash
# Official release AAR, pinned bytes; model weights are never shipped in the APK.
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p app/libs
file=app/libs/sherpa-onnx-2.0.1.aar
sha=a8d09d1d32f3eb8520482c6d3d43fae674681c5b050385967c70a3c2c9bf0ee7
if [[ -f "$file" ]] && printf '%s  %s\n' "$sha" "$file" | sha256sum -c --status; then exit 0; fi
trap 'rm -f "$file.part"' EXIT
curl --fail --location --retry 2 --connect-timeout 20 --max-time 600 \
  https://github.com/k2-fsa/sherpa-onnx/releases/download/v2.0.1/sherpa-onnx-2.0.1.aar -o "$file.part"
printf '%s  %s\n' "$sha" "$file.part" | sha256sum -c
mv "$file.part" "$file"
