# Worker "archivos-cola" (la cola del gestor)

Este trabajador es el que habla con la app del gestor: guarda las ordenes, recibe los recibos
y desde el 20 de diciembre de 2026 tambien manda los avisos de Firebase (FCM v1) para
despertar el telefono en el acto.

- `worker.js`: lo que esta publicado.
- `reverso-1-sin-fcm.js`: como estaba antes de saber mandar avisos (19 dic 2026).
- `reverso-2-con-avisar.js`: con la ruta /avisar pero sin aviso automatico al crear orden.

Rutas: `/` (vivo), `POST /orden` (clave de administracion), `GET /ordenes` y `POST /recibo`
(clave del aparato), `GET /recibos` y `GET /estado` (clave de administracion),
`POST /registro` (clave del aparato) y `POST /avisar` (clave de administracion).

La clave de Firebase NO va en el codigo: entra como secreto del worker, con el nombre FCM_SA.
Las otras dos claves tambien son secretos: ADMIN_KEY y DEVICE_KEY.

Para publicar: PUT a la API de Cloudflare con `metadata.json` (modulo principal worker.js y
el enlace a la cola KV) y el archivo como `worker.js`. Si el archivo se envia con otro nombre,
Cloudflare rechaza el despliegue.
