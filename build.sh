#!/bin/bash
# Compila el APK debug con el wrapper de Gradle incluido en el proyecto.
# En ESTA máquina virtual el demonio de Gradle no funciona (ver README,
# sección "Reconstruir el APK"), así que aquí este script falla; en una
# máquina normal (o en Android Studio) compila sin problema.
# Si hay proxy con autenticación en las variables de entorno (https_proxy),
# se pasa a Gradle en cada ejecución y NO se guarda en ningún archivo
# (no hay contraseñas en este repo).
set -e
cd "$(dirname "$0")"
export JAVA_HOME="$HOME/workspace/android-sdk/jdk-17"
export ANDROID_HOME="$HOME/workspace/android-sdk"
export PATH="$JAVA_HOME/bin:$PATH"

PROXY_URL="${https_proxy:-$HTTPS_PROXY}"
if [ -n "$PROXY_URL" ]; then
  NO_SCHEME="${PROXY_URL#http://}"
  USERPASS="${NO_SCHEME%@*}"
  HOSTPORT="${NO_SCHEME#*@}"
  PROXY_USER="${USERPASS%%:*}"
  PROXY_PASS="${USERPASS#*:}"
  PROXY_HOST="${HOSTPORT%%:*}"
  PROXY_PORT="${HOSTPORT##*:}"
  PROXY_ARGS="-DsystemProp.http.proxyHost=$PROXY_HOST -DsystemProp.http.proxyPort=$PROXY_PORT -DsystemProp.http.proxyUser=$PROXY_USER -DsystemProp.http.proxyPassword=$PROXY_PASS -DsystemProp.http.nonProxyHosts=localhost|127.0.0.1 -DsystemProp.https.proxyHost=$PROXY_HOST -DsystemProp.https.proxyPort=$PROXY_PORT -DsystemProp.https.proxyUser=$PROXY_USER -DsystemProp.https.proxyPassword=$PROXY_PASS -DsystemProp.https.nonProxyHosts=localhost|127.0.0.1"
else
  PROXY_ARGS=""
fi

# shellcheck disable=SC2086
./gradlew assembleDebug $PROXY_ARGS "$@"
echo ""
echo "APKs: app/build/outputs/apk/debug/app-debug.apk"
echo "      wallpaper/build/outputs/apk/debug/wallpaper-debug.apk"
