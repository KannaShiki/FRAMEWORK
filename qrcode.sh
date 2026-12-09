#!/bin/bash
# Programme autonome de rattrapage : cree le QR code JPG des patients qui n'en ont pas encore
# (chaque nouveau patient recoit deja le sien automatiquement a sa creation).
#   ./qrcode.sh <login> <motDePasse>          (compte MEDECIN)
#   QR_BASE_URL=auto (defaut) pour l'IP actuelle; QR_PORT=8080 et QR_APP_PATH=/app par defaut
#   Une IP changeante impose de regenerer les QR existants apres changement de reseau.
#   QR_REGENERER=1 remplace explicitement les QR existants (les copies imprimees doivent aussi etre remplacees)
set -e
cd "$(dirname "$0")"

if [ -n "${JAVA_HOME:-}" ]; then
    JAVA_BIN="$JAVA_HOME/bin/java"
    JAVAC_BIN="$JAVA_HOME/bin/javac"
else
    JAVA_BIN="$(command -v java || true)"
    JAVAC_BIN="$(command -v javac || true)"
fi

if [ ! -x "$JAVA_BIN" ] || [ ! -x "$JAVAC_BIN" ]; then
    echo "ERREUR : JDK 21+ introuvable (definir JAVA_HOME)."
    exit 1
fi

JAVA_VERSION=$("$JAVA_BIN" -version 2>&1 | sed -n '1s/.*version "\(.*\)".*/\1/p')
JAVA_MAJOR="${JAVA_VERSION%%.*}"
if [ "$JAVA_MAJOR" = "1" ]; then
    JAVA_MAJOR="$(printf '%s' "$JAVA_VERSION" | cut -d. -f2)"
fi
case "$JAVA_MAJOR" in
    ''|*[!0-9]*) echo "ERREUR : impossible de determiner la version de Java ($JAVA_VERSION)."; exit 1 ;;
esac
if [ "$JAVA_MAJOR" -lt 21 ]; then
    echo "ERREUR : le projet requiert Java 21+ (version trouvee : $JAVA_VERSION)."
    exit 1
fi

for j in gson core javase; do
    ls lib/$j*.jar >/dev/null 2>&1 || { echo "ERREUR : lib/$j*.jar manquant (voir lib/LISEZMOI.txt)"; exit 1; }
done

rm -rf build/qrcode
mkdir -p build/qrcode

"$JAVAC_BIN" -encoding UTF-8 -cp "lib/*" -d build/qrcode \
    src/main/java/app/model/Patient.java \
    src/main/java/app/util/Cdn.java \
    src/main/java/app/util/QrRegles.java \
    src/main/java/app/util/QrCodeGenerateur.java \
    src/tools/java/app/qrcode/QrCodeMain.java

"$JAVA_BIN" -cp "build/qrcode:lib/*" app.qrcode.QrCodeMain "$@"
