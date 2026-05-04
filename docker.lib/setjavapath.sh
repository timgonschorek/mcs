#!/usr/bin/env sh

# Resolve JAVA_HOME from the currently available java binary.
if command -v java >/dev/null 2>&1; then
  JAVA_BIN="$(command -v java)"
  JAVA_REAL="$(readlink -f "$JAVA_BIN")"
  export JAVA_HOME="$(dirname "$(dirname "$JAVA_REAL")")"
else
  export JAVA_HOME=/usr/local/openjdk-21
fi

export PATH="$JAVA_HOME/bin:$PATH"
