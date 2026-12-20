# Estado del Gestor

Gestor de archivos propio, replica del Archivos de Apple, con canal de ordenes para que
Instinct pueda ver, crear, editar, mover, copiar y borrar archivos en el telefono.

## Verificado

- **19 dic 2026, 8:52 PM**: la version `1d61a23` **abre y navega en el telefono de Toby**
  (probado por el, con capturas). APK en la rama `apk`, 11 707 091 bytes,
  sha256 `f63a12cd19aab95cbaf611fe046fe123efa63d4fd165a2be76ca6f0c64095d6d`.
- Compila en verde con las tres pantallas de la replica unidas (Explorar, Carpeta abierta,
  Buscar) y la barra de pestañas abajo.
- La prueba automatica en emulador no logra instalar el APK todavia; **no bloquea la
  entrega**: el telefono de Toby es la prueba real. Corre solo a mano (`workflow_dispatch`).

## Que hace hoy

- **Pantallas** (codigo de Gemini, integrado y compilado):
  - Explorar: barra lateral con Favoritos, Ubicaciones, Etiquetas, Recientemente eliminados
    y la entrada Instinct; menu ... con Editar barra lateral; vista en lista e iconos.
  - Carpeta abierta: cabecera con volver, titulo, ... y buscar; menu ... en el orden del mapa
    (Seleccionar, Nueva carpeta, Escanear documentos, Conectar al servidor, Iconos/Lista,
    Ordenar por, Opciones de visualizacion); filas con icono, nombre y detalle; hoja de
    pulsacion larga completa.
  - Buscar: campo arriba, chips de ambito (Recientes, ubicacion, etiquetas), resultados con
    su ruta.
  - Barra de pestañas: Recientes, Compartidos, Explorar.
- **Via general de ordenes** por la cola (`archivos-cola`): `listar`, `leer`,
  `crear_carpeta`, `crear_archivo`, `escribir`, `renombrar`, `mover`, `copiar`, `borrar`,
  `contar`. Cada una devuelve recibo con que se hizo, la ruta, los bytes y el motivo si fallo.
- **Candado**: lo que crea, edita, mueve, copia o borra exige `confirmado`; solo lo manda
  Instinct. Sin candados por nombre de carpeta.
- **Papelera de 7 dias**: nada se borra directo. Lo borrado va a `.gestor-papelera/<fecha>/`
  y se purga a los 7 dias. El recibo dice donde quedo y cuando se purga.
- **Avisos**: el trabajo interno (conteo, guardian, duplicados) reporta a la cola en silencio.
  En el telefono solo aparece lo que pide una accion de Toby (por ejemplo, falta el permiso).
- **Nombre e icono propios**: "Gestor" en los 22 idiomas e icono de Apple montado como
  adaptativo.

## Que falta

- Terminar de mover cada funcion al sitio exacto del Archivos de Apple (mapa en
  `gestor-mapa-funciones-apple.md`): ajustes finos de la hoja del archivo, informacion del
  archivo, papelera, recibir/compartir, y las acciones que todavia son un no-op en las
  pantallas.
- Shizuku (API de Shizuku, ADB por depuracion inalambrica) para alcanzar `/sdcard/Android/data`
  y lo de otras apps. Va despues, como capacidad aparte; si Shizuku no esta arriba, la app cae
  al permiso normal y lo dice en el recibo.
- Subida a Koofr como destino de Mover/Copiar.
- Prueba automatica en emulador: hoy falla al instalar. La publicacion de la rama `capturas`
  ya se reescribio; falta que el registro de la prueba llegue (el script avisa a la cola al
  empezar y al terminar).

## Compilacion

- Repo: `toby-builds/gestor`. Rama `main` compila y publica el APK en la rama `apk`.
- El APK se firma con la llave permanente (`ANDROID_SIGNING_B64`), paquete `com.toby.gestor`.
- La clave del aparato entra por el secreto `COLA_DEVICE_KEY` (el codigo lleva `SIN_CLAVE`).
- Registro de compilacion y errores: rama `registro`. Capturas y logcat de la prueba: rama
  `capturas`.
- `minSdk 24` (lo exige Compose).
