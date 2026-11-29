#!/usr/bin/env bash
# Genera en web/sitio la pagina y el .jar que se publican en GitHub Pages.
set -euo pipefail
cd "$(dirname "$0")/.."

SITIO=web/sitio
TEMPORAL=web/temporal
rm -rf "$SITIO" "$TEMPORAL"
mkdir -p "$SITIO" "$TEMPORAL/clases"

# El navegador usa Java 17, que no admite "_" como parametro sin usar (Java 22).
cp -r src "$TEMPORAL/src"
find "$TEMPORAL/src" -name '*.java' -exec sed -i 's/\b_ ->/sinUso ->/g' {} +

# La concatenacion "inline" evita preparativos que en el navegador tardan al arrancar.
javac -encoding utf-8 --release 17 -XDstringConcat=inline -d "$TEMPORAL/clases" $(find "$TEMPORAL/src" -name '*.java')

# Solo los datos iniciales: nunca partidas guardadas ni historial.
mkdir -p "$TEMPORAL/clases/datos"
cp datos/escenario.txt datos/mapa.txt datos/unidades.txt "$TEMPORAL/clases/datos/"

jar --create --file "$SITIO/imperios.jar" --main-class Proyecto.web.MainWeb -C "$TEMPORAL/clases" .
cp web/index.html web/precarga.js "$SITIO/"
rm -rf "$TEMPORAL"
echo "Sitio generado en $SITIO"
