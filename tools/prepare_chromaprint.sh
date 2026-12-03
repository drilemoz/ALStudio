#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
source_dir=.native-deps/chromaprint
mkdir -p .native-deps
if [[ ! -d "$source_dir/.git" ]]; then
  git clone --depth 1 --branch v1.6.0 https://github.com/acoustid/chromaprint.git "$source_dir"
fi
[[ "$(git -C "$source_dir" describe --tags --exact-match HEAD)" == v1.6.0 ]]
[[ -z "$(git -C "$source_dir" status --porcelain)" ]]
assets=app/src/main/assets/licenses/chromaprint
mkdir -p "$assets"
cp "$source_dir/LICENSE.md" "$assets/LICENSE.md"
# Include all upstream license notices relevant to the shipped dependencies.
find "$source_dir/src/3rdparty/kissfft" -maxdepth 1 -type f \( -iname 'copying*' -o -iname 'license*' \) -exec cp {} "$assets/" \;
find "$source_dir" -maxdepth 1 -type f \( -iname 'copying*' -o -iname 'license*' \) -exec cp {} "$assets/" \;
