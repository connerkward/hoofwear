#!/usr/bin/env bash
# Fetch Icy's Better Horses 2.1.8 (NeoForge 1.21.1) + GeckoLib 4.9.6 into libs/ for compilation only.
# Jars are gitignored and never redistributed. Hashes match docs/playtest-1211/core-pins.json.
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p libs
fetch() { # file url sha512
  curl -sLf "$2" -o "libs/$1"
  echo "$3  libs/$1" | shasum -a 512 -c - >/dev/null && echo "$1 sha512 OK"
}
fetch icys-better-horses-2.1.8-neo-1.21.1.jar "https://cdn.modrinth.com/data/XlUm5I57/versions/hIDmOrOO/icys-better-horses-2.1.8-neo-1.21.1.jar" a020fe74ea3c6ae4bb0e137d0fe1effcb3717128f5b67d33ca771f4921e958809cf04ddbb4d037f5326162e421d16b7342ffa19c6ed5e0ff093d5832be825119
fetch geckolib-neoforge-1.21.1-4.9.6.jar "https://cdn.modrinth.com/data/8BmcQJ2H/versions/k7D9pAsm/geckolib-neoforge-1.21.1-4.9.6.jar" 71c0a40068fcaeae30d22aae098de107a50d3584aac38f38e0479bd299e7bc1529c8bbdcf1176a7b92ed95fb841e636f07afeb41ab205a5e9ee857231409cf33
