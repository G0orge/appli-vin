#!/usr/bin/env bash
# Copie les bibliothèques libres (installées par « npm ci ») dans le dossier vendor/ de l'appli web publiée.
set -euo pipefail
cd "$(dirname "$0")"
dest="${1:?dossier de destination}/vendor"
mkdir -p "$dest"
nm=node_modules
cp "$nm/tesseract.js/dist/tesseract.min.js" "$nm/tesseract.js/dist/worker.min.js" "$dest/"
# Trois variantes du moteur : le lecteur choisit la plus rapide que le téléphone sait faire tourner.
cp "$nm"/tesseract.js-core/tesseract-core-{relaxedsimd-lstm,simd-lstm,lstm}.wasm.js "$dest/"
cp "$nm/@tesseract.js-data/fra/4.0.0_best_int/fra.traineddata.gz" "$dest/"
cp "$nm/jszip/dist/jszip.min.js" "$dest/"
