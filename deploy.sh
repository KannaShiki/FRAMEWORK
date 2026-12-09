#!/bin/bash
# Compile l'application contre framework.jar, construit le WAR eclate et le deploie dans Tomcat.
#   ./deploy.sh              -> deploie dans /opt/tomcat
#   TOMCAT=/autre ./deploy.sh
#   APP=ROOT ./deploy.sh    -> site a la racine (http://localhost:8080/ sans /app)
set -e
cd "$(dirname "$0")"

TOMCAT="${TOMCAT:-/opt/tomcat}"
APP="${APP:-app}"
OUT="build/$APP"

[ -d "$TOMCAT/lib" ] || { echo "Tomcat introuvable : $TOMCAT"; exit 1; }

# framework.jar est compile pour Java 21 et utilise Servlet 4 / javax.servlet.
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
    echo "ERREUR : framework.jar requiert Java 21+ (version trouvee : $JAVA_VERSION)."
    exit 1
fi

if ! unzip -l "$TOMCAT"/lib/servlet-api.jar 2>/dev/null | grep -q "javax/servlet/http/PushBuilder.class"; then
    echo "ERREUR : framework.jar requiert Tomcat 9 (Servlet 4 / javax.servlet). Version trouvee incompatible."
    exit 1
fi

for j in framework gson postgresql core javase; do
    ls lib/$j*.jar >/dev/null 2>&1 || { echo "ERREUR : lib/$j*.jar manquant (voir lib/LISEZMOI.txt)"; exit 1; }
done

rm -rf build
mkdir -p "$OUT/WEB-INF/classes" "$OUT/WEB-INF/lib"

echo ">> Compilation (javac -parameters : indispensable pour le binding par nom)"
find src/main/java -name '*.java' > build/sources.txt
"$JAVAC_BIN" -parameters -encoding UTF-8 -cp "lib/*:$TOMCAT/lib/*" -d "$OUT/WEB-INF/classes" @build/sources.txt

echo ">> Assemblage"
cp -r src/main/webapp/. "$OUT/"
cp src/main/xml/web.xml "$OUT/WEB-INF/web.xml"
cp lib/framework*.jar lib/gson*.jar lib/postgresql*.jar lib/core*.jar lib/javase*.jar "$OUT/WEB-INF/lib/"

echo ">> Deploiement dans $TOMCAT/webapps/$APP"
"$TOMCAT/bin/shutdown.sh" >/dev/null 2>&1 || true
sleep 2

# on garde les photos deja envoyees
UP="$TOMCAT/webapps/$APP/uploads"
TMP="$(mktemp -d)"
[ -d "$UP" ] && cp -r "$UP/." "$TMP/"

rm -rf "$TOMCAT/webapps/$APP" "$TOMCAT/work/Catalina/localhost/$APP"
mkdir -p "$TOMCAT/webapps/$APP"
cp -r "$OUT/." "$TOMCAT/webapps/$APP/"
mkdir -p "$UP"
cp -r "$TMP/." "$UP/" 2>/dev/null || true
rm -rf "$TMP"

"$TOMCAT/bin/startup.sh"
if [ "$APP" = "ROOT" ]; then echo ">> Termine : http://localhost:8080/"; else echo ">> Termine : http://localhost:8080/$APP/"; fi
