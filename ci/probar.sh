#!/usr/bin/env bash
# Prueba de la app en el emulador: instala, abre, captura y busca FATAL o ANR.
# Todo lo que produce va a RUNNER_TEMP/prueba; el paso que publica copia de ahi.
raiz="${GITHUB_WORKSPACE:-$(pwd)}"
cd "$raiz" || true
dest="${RUNNER_TEMP:-/tmp}/prueba"
mkdir -p "$dest"
log="$dest/install.txt"
: > "$log"
exec >> "$log" 2>&1
set -ex

enviar() {
  set +x
  estado="$1"
  if [ -z "${COLA_DEVICE_KEY:-}" ]; then return 0; fi
  python3 -c '
import json, os, sys
estado = sys.argv[1]
ruta = sys.argv[2]
try:
    texto = open(ruta, encoding="utf-8", errors="replace").read()
except Exception:
    texto = ""
lineas = texto.splitlines()[-40:]
print(json.dumps({"id": "prueba-" + os.environ.get("GITHUB_RUN_ID", "0"),
                  "estado": estado, "archivos": 0, "bytes": 0,
                  "detalle": {"lineas": lineas}}))
' "$estado" "$log" > "$dest/recibo.json" || true
  curl -s -o /dev/null -X POST -H "x-clave: $COLA_DEVICE_KEY" -H 'content-type: application/json' \
    --data @"$dest/recibo.json" https://archivos-cola.cesarronier.workers.dev/recibo || true
}

trap 'enviar fallo_prueba' ERR

echo "COLA_DEVICE_KEY definida: $([ -n "${COLA_DEVICE_KEY:-}" ] && echo si || echo no)"
echo "curl: $(command -v curl || echo no hay)"
enviar prueba_inicio
echo "pwd=$(pwd)"
echo "raiz=$raiz"
echo "dest=$dest"
ls -l "$raiz" | head -25

adb kill-server || true
adb start-server || true
timeout 300 adb wait-for-device || { echo "el emulador no respondio"; exit 1; }
timeout 300 bash -c 'until adb shell service check input | grep -q "found"; do sleep 2; done'
timeout 300 bash -c 'until adb shell pm path android | grep -q package; do sleep 2; done'
adb root || true
adb shell settings put global window_animation_scale 0 || true

rep=$(find "$raiz"/apk -path '*replica*' -name '*.apk' 2>/dev/null | head -1)
cla=$(find "$raiz"/apk -path '*clasico*' -name '*.apk' 2>/dev/null | head -1)
if [ -z "$rep" ]; then rep=$(ls -1 "$raiz"/apk/*.apk 2>/dev/null | head -1); fi
echo "APK replica: [$rep]"
echo "APK clasico: [$cla]"
if [ -z "$rep" ]; then
  echo "NO HAY APK PARA INSTALAR"
  exit 1
fi
ls -l "$rep" ${cla:+"$cla"} || true
sha256sum "$rep" ${cla:+"$cla"} || true

timeout 300 adb install -r "$rep"
if [ -n "$cla" ]; then timeout 300 adb install -r "$cla" || echo "el clasico no instalo"; fi
adb shell pm list packages | grep -i toby || true
adb shell appops set com.toby.gestor MANAGE_EXTERNAL_STORAGE allow || true
adb shell pm grant com.toby.gestor android.permission.READ_MEDIA_IMAGES || true
adb shell appops set com.toby.gestor.clasico MANAGE_EXTERNAL_STORAGE allow || true
adb shell pm grant com.toby.gestor.clasico android.permission.READ_MEDIA_IMAGES || true
adb shell mkdir -p "/sdcard/toby de prueba" || true

timeout 120 adb shell am start -n com.toby.gestor/me.zhanghai.android.files.instinct.ui.ExplorarActivity || true
sleep 12
adb exec-out screencap -p > "$dest/pantalla-explorar.png" || true
timeout 120 adb shell am start -n com.toby.gestor.clasico/me.zhanghai.android.files.filelist.FileListActivity || true
sleep 10
adb exec-out screencap -p > "$dest/pantalla-clasica.png" || true
adb logcat -d -v threadtime > "$dest/logcat.txt" || true
ls -l "$dest"/pantalla-*.png || true

echo "== comprobando fallos en tiempo de ejecucion"
if grep -E "FATAL EXCEPTION|ANR in com.toby.gestor" "$dest/logcat.txt"; then
  echo "FALLO EN TIEMPO DE EJECUCION"
  exit 1
fi
echo "sin FATAL ni ANR"
# Los crashpad_handler que quedan vivos son los que dejan el trabajo colgado esperando.
pkill -f crashpad_handler || true
echo "crashpad_handler restantes: $(pgrep -fc crashpad_handler || echo 0)"
trap - ERR
enviar prueba_ok
