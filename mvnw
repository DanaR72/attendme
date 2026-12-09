#!/bin/sh
set -e
MAVEN_VERSION=3.9.9
BASE_DIR="$(cd "$(dirname "$0")" && pwd)"
DIST_DIR="$HOME/.m2/wrapper/dists/apache-maven-$MAVEN_VERSION"
MVN="$DIST_DIR/apache-maven-$MAVEN_VERSION/bin/mvn"
URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MAVEN_VERSION/apache-maven-$MAVEN_VERSION-bin.zip"

if [ ! -x "$MVN" ]; then
    echo "Downloading Maven $MAVEN_VERSION (first run only)..."
    mkdir -p "$DIST_DIR"
    TMP="$DIST_DIR/maven.zip"
    if command -v curl >/dev/null 2>&1; then
        curl -fsSL -o "$TMP" "$URL"
    else
        wget -q -O "$TMP" "$URL"
    fi
    unzip -q -o "$TMP" -d "$DIST_DIR"
    rm -f "$TMP"
    chmod +x "$MVN"
fi

cd "$BASE_DIR"
exec "$MVN" "$@"
