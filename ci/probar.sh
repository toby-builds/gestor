#!/usr/bin/env bash
# Prueba de la app en el emulador: instala, abre, captura y busca FATAL o ANR.
raiz="${GITHUB_WORKSPACE:-$(pwd)}"
cd "$raiz" || true
# Todo lo que produce la prueba va a una carpeta absoluta, para que el paso que
# publica no dependa de en que directorio corre este script.
dest="${RUNNER_TEMP:-/tmp}/prueba"
mkdir -p "$dest"
log="$dest/install.txt"
: > "$log"
exec >> "$log" 2>&1
set -ex
echo "pwd=$(pwd)"
echo "raiz=$raiz"
ls -l "$raiz" | head -25

adb kill-server || true
adb start-server || true
adb wait-for-device || true
adb root || true
adb shell settings put global window_animation_scale 0 || true

apk=$(ls -1 "$raiz"/apk/*.apk 2>/dev/null | head -1)
if [ -z "$apk" ]; then
  apk=$(ls -1 "$raiz"/apk/*/*.apk 2>/dev/null | head -1)
fi
if [ -z "$apk" ]; then
  apk=$(find "$raiz" -name '*.apk' 2>/dev/null | head -1)
fi
echo "APK encontrado: [$apk]"
if [ -z "$apk" ]; then
  echo "NO HAY APK PARA INSTALAR"
  exit 1
fi
ls -l "$apk"
sha256sum "$apk" || true

adb install -r "$apk"
adb shell pm list packages | grep -i toby || true
adb shell appops set com.toby.gestor MANAGE_EXTERNAL_STORAGE allow || true
adb shell pm grant com.toby.gestor android.permission.READ_MEDIA_IMAGES || true
adb shell mkdir -p "/sdcard/toby de prueba" || true

adb shell am start -n com.toby.gestor/me.zhanghai.android.files.instinct.ui.ExplorarActivity || true
sleep 12
adb exec-out screencap -p > "$dest/pantalla-explorar.png" || true
adb shell am start -n com.toby.gestor/me.zhanghai.android.files.filelist.FileListActivity || true
sleep 8
adb exec-out screencap -p > "$dest/pantalla-clasica.png" || true
adb logcat -d -v threadtime > "$dest/logcat.txt" || true
ls -l "$dest"/pantalla-*.png || true

echo "== comprobando fallos en tiempo de ejecucion"
if grep -E "FATAL EXCEPTION|ANR in com.toby.gestor" "$dest/logcat.txt"; then
  echo "FALLO EN TIEMPO DE EJECUCION"
  exit 1
fi
echo "sin FATAL ni ANR"
