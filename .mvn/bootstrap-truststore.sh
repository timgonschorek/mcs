#!/usr/bin/env bash
# Builds a project-local Java truststore that trusts the OVGU internal CA so Maven can reach
# https://sit.ovgu.de/nexus* without a global cacerts modification.
#
# Run once after checkout (or whenever your JDK changes):
#   .mvn/bootstrap-truststore.sh
#
# The generated `.mvn-truststore` file in the repo root is gitignored. `.mvn/jvm.config` already
# points Maven at it via -Djavax.net.ssl.trustStore=...
set -eu

here="$(cd "$(dirname "$0")"/.. && pwd)"
crt="${here}/sit.ovgu.de.crt"
out="${here}/.mvn-truststore"

if [ -z "${JAVA_HOME:-}" ]; then
    echo "JAVA_HOME is not set." >&2
    exit 1
fi

# JAVA_HOME on Windows often looks like C:\Program Files\Java\jdk-21; convert to a Unix-style
# path for the cp source so MSYS/Git-Bash users don't need any extra flags.
case "$JAVA_HOME" in
    *\\*|[A-Z]:*)
        jdk="$(cygpath -u "$JAVA_HOME" 2>/dev/null || echo "$JAVA_HOME")"
        ;;
    *)
        jdk="$JAVA_HOME"
        ;;
esac

cacerts="${jdk}/lib/security/cacerts"
if [ ! -f "$cacerts" ]; then
    echo "Could not find JDK cacerts at: $cacerts" >&2
    exit 1
fi
if [ ! -f "$crt" ]; then
    echo "Missing OVGU certificate: $crt" >&2
    exit 1
fi

cp "$cacerts" "$out"
"${jdk}/bin/keytool" -importcert -trustcacerts \
    -file "$crt" \
    -alias ovgu-internal-ca \
    -keystore "$out" \
    -storepass changeit \
    -noprompt

echo "Truststore written to: $out"
