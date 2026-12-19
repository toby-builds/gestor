# Cola de ordenes (worker `archivos-cola`)

La app del gestor pregunta al Worker por ordenes y devuelve un recibo. El telefono nunca se
expone: lo unico que viaja es la orden y el recibo.

- Base: `https://archivos-cola.cesarronier.workers.dev`
- KV: `archivos-cola`. Claves `orden:<creado>:<id>` y `recibo:<recibido>:<id>`.
- Claves de acceso: en la boveda, "Archivos cola - clave de administracion" y
  "Archivos cola - clave del aparato". Van en el encabezado `x-clave`.

| Ruta | Metodo | Clave | Que hace |
| --- | --- | --- | --- |
| `/orden` | POST | administracion | Crea una orden: `{tipo, reglas[], nota}` |
| `/ordenes` | GET | aparato | Devuelve las pendientes no vencidas |
| `/recibo` | POST | aparato | Cierra una orden: `{id, estado, archivos, bytes, detalle}` |
| `/recibos` | GET | administracion | Lista los recibos, el mas nuevo primero |
| `/estado` | GET | administracion | Cuenta de ordenes y recibos |

Estados de una orden: `pendiente`, `tomada`, `hecha`, `parcial`, `rechazada`, `necesita_permiso`,
`expirada`. Una orden no se borra hasta que llega su recibo; si el telefono esta apagado, se
aplica al abrir.

Reglas (`que`): `apk` (con `desde`), `capturas`, `grabaciones`, `ruta` (con `ruta` exacta).
