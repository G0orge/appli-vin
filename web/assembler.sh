#!/usr/bin/env bash
# Construit l'appli web complète dans web/site/ : code compilé + bibliothèques libres + numéro de version.
set -euo pipefail
cd "$(dirname "$0")"
../gradlew -p . jsBrowserProductionWebpack --console=plain
rm -rf site && mkdir -p site
cp -r build/kotlin-webpack/js/productionExecutable/. site/
cp -r src/jsMain/resources/. site/
# Photos des plats de Mets & vins : les mêmes que dans l'appli Android.
mkdir -p site/plats && cp ../app/src/main/assets/plats/*.jpg ../app/src/main/assets/plats/CREDITS.md site/plats/
# Domaines et cuvées connus (X-Wines), les mêmes que dans l'appli Android.
cp ../vin-core/donnees/vins-connus.tsv site/
npm ci --ignore-scripts --no-audit --no-fund
./copier-vendor.sh site
version="${1:-$(git rev-parse --short HEAD 2>/dev/null || date +%s)}"
sed -i "s/__VERSION__/$version/" site/sw.js
rm -f site/*.map
echo "Appli web prête dans web/site (version $version)"
ls -la site
