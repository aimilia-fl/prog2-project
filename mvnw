#!/bin/sh

set -eu

MAVEN_VERSION=3.10.2
SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
MAVEN_DIR="$SCRIPT_DIR/.mvn/wrapper/dists/apache-maven-$MAVEN_VERSION"
MAVEN_CMD="$MAVEN_DIR/bin/mvn"

if [ -x "$MAVEN_CMD" ]; then
  exec "$MAVEN_CMD" "$@"
fi

if command -v mvn >/dev/null 2>&1; then
  exec mvn "$@"
fi

if [ -f "$SCRIPT_DIR/.mvn/wrapper/maven-wrapper.properties" ]; then
  DISTRIBUTION_URL=$(sed -n 's/^distributionUrl=//p' "$SCRIPT_DIR/.mvn/wrapper/maven-wrapper.properties" | head -n 1)
else
  echo "Missing .mvn/wrapper/maven-wrapper.properties" >&2
  exit 1
fi

if [ -z "${DISTRIBUTION_URL:-}" ]; then
  echo "distributionUrl is missing from maven-wrapper.properties" >&2
  exit 1
fi

mkdir -p "$SCRIPT_DIR/.mvn/wrapper/dists"
ARCHIVE="$SCRIPT_DIR/.mvn/wrapper/dists/apache-maven-$MAVEN_VERSION-bin.zip"

echo "Downloading Maven $MAVEN_VERSION..."
if command -v curl >/dev/null 2>&1; then
  curl --fail --location --retry 3 --output "$ARCHIVE" "$DISTRIBUTION_URL"
elif command -v wget >/dev/null 2>&1; then
  wget --tries=3 --output-document="$ARCHIVE" "$DISTRIBUTION_URL"
else
  echo "Maven Wrapper requires curl or wget." >&2
  exit 1
fi

if command -v unzip >/dev/null 2>&1; then
  unzip -q -o "$ARCHIVE" -d "$SCRIPT_DIR/.mvn/wrapper/dists"
else
  echo "Maven Wrapper requires unzip." >&2
  rm -f "$ARCHIVE"
  exit 1
fi

rm -f "$ARCHIVE"

if [ ! -x "$MAVEN_CMD" ]; then
  echo "Maven Wrapper could not install Maven $MAVEN_VERSION." >&2
  exit 1
fi

exec "$MAVEN_CMD" "$@"
