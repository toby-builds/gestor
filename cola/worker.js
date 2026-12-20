const JSON_H = { 'content-type': 'application/json; charset=utf-8' };
function json(data, status = 200) { return new Response(JSON.stringify(data), { status, headers: JSON_H }); }
function bad(msg, status = 400) { return json({ ok: false, error: msg }, status); }

// Indice de la cola en una sola clave. Evita hacer LIST en cada consulta:
// una consulta del aparato cuesta 1 lectura en vez de 1 listado + una lectura por orden.
// Se reescribe solo cuando algo cambia (orden nueva, recibo, orden vencida).
const CLAVE_INDICE = 'indice-cola';

async function leerIndice(env) {
  const raw = await env.COLA.get(CLAVE_INDICE);
  if (raw) {
    try {
      const i = JSON.parse(raw);
      if (i && Array.isArray(i.ordenes) && typeof i.nOrdenes === 'number' && typeof i.nRecibos === 'number') return i;
    } catch (e) { /* indice roto: se reconstruye */ }
  }
  return await reconstruirIndice(env);
}

// Reconstruye el indice desde las claves reales. Solo corre si falta o esta roto.
async function reconstruirIndice(env) {
  const lista = await env.COLA.list({ prefix: 'orden:', limit: 500 });
  const ahora = Date.now();
  const ordenes = [];
  let nOrdenes = 0;
  for (const k of lista.keys) {
    const raw = await env.COLA.get(k.name);
    if (!raw) continue;
    nOrdenes++;
    const o = JSON.parse(raw);
    if (o.estado === 'pendiente' && !(o.expira && Date.parse(o.expira) < ahora)) ordenes.push({ k: k.name, o });
  }
  const recibos = await env.COLA.list({ prefix: 'recibo:', limit: 500 });
  const idx = { nOrdenes, nRecibos: recibos.keys.length, ordenes };
  await env.COLA.put(CLAVE_INDICE, JSON.stringify(idx));
  return idx;
}

// ---------- Avisos push (FCM v1) ----------
// El perro guardian: el servidor despierta la app con un mensaje de Firebase. El aviso no
// lleva datos del usuario: solo dice "hay trabajo"; lo que hay que hacer se lee de la cola.
// La clave de la cuenta de servicio viaja como secreto (FCM_SA), nunca dentro del codigo.
const FCM_PROYECTO = 'calendario-toby';
const FCM_ALCANCE = 'https://www.googleapis.com/auth/firebase.messaging';
const FCM_CANAL = 'instinct_avisos';

function b64url(bytes) {
  const b = new Uint8Array(bytes);
  let s = '';
  for (let i = 0; i < b.length; i++) s += String.fromCharCode(b[i]);
  return btoa(s).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
}
function b64urlTexto(t) { return b64url(new TextEncoder().encode(t)); }

// Cambia la clave de la cuenta de servicio por un permiso de Google (vale una hora).
async function permisoGoogle(env) {
  const sa = JSON.parse(env.FCM_SA);
  const ahora = Math.floor(Date.now() / 1000);
  const cabecera = b64urlTexto(JSON.stringify({ alg: 'RS256', typ: 'JWT', kid: sa.private_key_id }));
  const cuerpo = b64urlTexto(JSON.stringify({ iss: sa.client_email, scope: FCM_ALCANCE, aud: sa.token_uri, iat: ahora, exp: ahora + 3600 }));
  const sinFirma = cabecera + '.' + cuerpo;
  const limpio = sa.private_key.replace(/-----[^-]+-----/g, '').replace(/\s+/g, '');
  const der = Uint8Array.from(atob(limpio), (c) => c.charCodeAt(0));
  const llave = await crypto.subtle.importKey('pkcs8', der, { name: 'RSASSA-PKCS1-v1_5', hash: 'SHA-256' }, false, ['sign']);
  const firma = await crypto.subtle.sign('RSASSA-PKCS1-v1_5', llave, new TextEncoder().encode(sinFirma));
  const jwt = sinFirma + '.' + b64url(firma);
  const r = await fetch('https://oauth2.googleapis.com/token', {
    method: 'POST',
    headers: { 'content-type': 'application/json' },
    body: JSON.stringify({ grant_type: 'urn:ietf:params:oauth:grant-type:jwt-bearer', assertion: jwt }),
  });
  const j = await r.json().catch(() => ({}));
  if (!r.ok || !j.access_token) throw new Error('google: ' + String(j.error_description || j.error || r.status));
  return j.access_token;
}

// Manda un aviso al aparato: lee su identificador de la cola y llama a Firebase.
// Con titulo, ademas de despertar la app se ve la notificacion.
async function mandarAviso(env, quien, titulo, cuerpo, datos) {
  const identificador = await env.COLA.get('aviso:' + quien);
  if (!identificador) return { ok: false, error: 'sin identificador para ' + quien };
  const permiso = await permisoGoogle(env);
  const mensaje = { message: { token: identificador, android: { priority: 'high' }, data: {} } };
  for (const k of Object.keys(datos || {})) mensaje.message.data[k] = String(datos[k]);
  if (titulo) {
    mensaje.message.notification = { title: titulo, body: cuerpo || '' };
    mensaje.message.android.notification = { channel_id: FCM_CANAL, sound: 'default' };
  }
  const r = await fetch('https://fcm.googleapis.com/v1/projects/' + FCM_PROYECTO + '/messages:send', {
    method: 'POST',
    headers: { authorization: 'Bearer ' + permiso, 'content-type': 'application/json' },
    body: JSON.stringify(mensaje),
  });
  const j = await r.json().catch(() => ({}));
  if (!r.ok) {
    const motivo = (j.error && (j.error.message || j.error.status)) || ('fcm ' + r.status);
    return { ok: false, estado: r.status, error: motivo };
  }
  return { ok: true, mensaje: j.name, dispositivo: quien };
}

// Despierta a todos los aparatos apuntados. Se llama despues de contestar (ctx.waitUntil),
// asi una orden nunca espera a Firebase ni se pierde si Firebase falla.
async function avisarATodos(env, datos) {
  if (!env.FCM_SA) return;
  const lista = await env.COLA.list({ prefix: 'aviso:', limit: 20 });
  for (const k of lista.keys) {
    const quien = k.name.slice('aviso:'.length);
    try { await mandarAviso(env, quien, '', '', datos); } catch (e) { /* la orden manda */ }
  }
}

export default {
  async fetch(request, env, ctx) {
    const url = new URL(request.url);
    const ruta = url.pathname.replace(/\/+$/, '') || '/';
    const clave = request.headers.get('x-clave') || '';
    const esAdmin = !!clave && clave === env.ADMIN_KEY;
    const esAparato = !!clave && clave === env.DEVICE_KEY;

    if (request.method === 'GET' && ruta === '/') return json({ ok: true, servicio: 'archivos-cola', version: 1 });

    if (request.method === 'POST' && ruta === '/orden') {
      if (!esAdmin) return bad('clave', 401);
      let c; try { c = await request.json(); } catch { return bad('json'); }
      if (!Array.isArray(c.reglas) || !c.reglas.length) return bad('reglas');
      const id = crypto.randomUUID();
      const creada = new Date().toISOString();
      const expira = c.expira || new Date(Date.now() + 7 * 864e5).toISOString();
      // Se guardan tal cual los campos que manda el cliente: sin parametros la app no sabe
      // que mover ni a donde, y sin dispositivo no se puede dirigir a un aparato.
      const orden = { id, tipo: c.tipo || 'contar', reglas: c.reglas, nota: c.nota || '', creada, expira,
        estado: 'pendiente', dispositivo: c.dispositivo || 'todos',
        parametros: c.parametros || {}, confirmado: c.confirmado === true };
      const nombre = `orden:${creada}:${id}`;
      await env.COLA.put(nombre, JSON.stringify(orden));
      const idx = await leerIndice(env);
      idx.nOrdenes += 1;
      idx.ordenes.push({ k: nombre, o: orden });
      await env.COLA.put(CLAVE_INDICE, JSON.stringify(idx));
      // El aviso es solo el despertador: la orden ya esta guardada y la app la vera igual
      // en su revision. Va despues de contestar para no hacer esperar al que crea la orden.
      if (ctx && ctx.waitUntil) ctx.waitUntil(avisarATodos(env, { tipo: 'trabajo', orden: id }));
      return json({ ok: true, orden });
    }

    if (request.method === 'GET' && ruta === '/ordenes') {
      if (!esAparato) return bad('clave', 401);
      const limite = Math.min(parseInt(url.searchParams.get('limite') || '10', 10) || 10, 20);
      const idx = await leerIndice(env);
      const ahora = Date.now();
      const vigentes = [];
      const fuera = [];
      const vencidas = [];
      for (const x of idx.ordenes) {
        if (x.o.estado !== 'pendiente') { fuera.push(x); continue; }
        // La clave de la orden manda: una orden puede haberse cerrado o cancelado sin pasar
        // por el indice, y entonces el indice se queda viejo. Se lee y se decide con la clave.
        const raw = await env.COLA.get(x.k);
        if (!raw) { fuera.push(x); continue; }
        const o = JSON.parse(raw);
        if (o.estado !== 'pendiente') { fuera.push(x); continue; }
        if (o.expira && Date.parse(o.expira) < ahora) { fuera.push(x); vencidas.push(x); continue; }
        vigentes.push(o);
      }
      // Lo que ya no esta pendiente sale del indice: si se queda, crece para siempre.
      if (fuera.length) {
        idx.ordenes = idx.ordenes.filter((x) => fuera.indexOf(x) === -1);
        await env.COLA.put(CLAVE_INDICE, JSON.stringify(idx));
        for (const x of vencidas) {
          const o = Object.assign({}, x.o, { estado: 'expirada' });
          await env.COLA.put(x.k, JSON.stringify(o));
        }
      }
      return json({ ok: true, ahora: new Date().toISOString(), ordenes: vigentes.slice(0, limite) });
    }

    if (request.method === 'POST' && ruta === '/recibo') {
      if (!esAparato) return bad('clave', 401);
      let c; try { c = await request.json(); } catch { return bad('json'); }
      if (!c.id) return bad('id');
      const recibo = { id: c.id, estado: c.estado || 'hecha', archivos: c.archivos ?? null, bytes: c.bytes ?? null,
        detalle: c.detalle ?? null, dispositivo: c.dispositivo || '', recibido: new Date().toISOString() };
      await env.COLA.put(`recibo:${recibo.recibido}:${c.id}`, JSON.stringify(recibo));
      const idx = await leerIndice(env);
      idx.nRecibos += 1;
      const quedan = [];
      for (const x of idx.ordenes) {
        if (!x.k.endsWith(c.id)) { quedan.push(x); continue; }
        // necesita_permiso no cierra la orden: queda pendiente para reintentar
        const estado = recibo.estado === 'necesita_permiso' ? 'pendiente' : recibo.estado;
        const o = Object.assign({}, x.o, { estado: estado, recibo: recibo.recibido });
        await env.COLA.put(x.k, JSON.stringify(o));
        if (estado === 'pendiente') quedan.push({ k: x.k, o: o });
        // si la orden se cerro, no se vuelve a meter en la lista
      }
      idx.ordenes = quedan;
      await env.COLA.put(CLAVE_INDICE, JSON.stringify(idx));
      return json({ ok: true, recibo });
    }

    if (request.method === 'GET' && ruta === '/recibos') {
      if (!esAdmin) return bad('clave', 401);
      const lista = await env.COLA.list({ prefix: 'recibo:', limit: 100 });
      const out = [];
      for (const k of lista.keys) { const raw = await env.COLA.get(k.name); if (raw) out.push(JSON.parse(raw)); }
      out.sort((a, b) => (a.recibido < b.recibido ? 1 : -1));
      return json({ ok: true, recibos: out });
    }

    if (request.method === 'GET' && ruta === '/estado') {
      if (!esAdmin) return bad('clave', 401);
      const idx = await leerIndice(env);
      return json({ ok: true, ordenes: idx.nOrdenes, recibos: idx.nRecibos });
    }

    // Registro del identificador de avisos del aparato (misma ruta que ya usa cola2).
    if (request.method === 'POST' && ruta === '/registro') {
      if (!esAparato) return bad('clave', 401);
      let c; try { c = await request.json(); } catch { return bad('json'); }
      const quien = c.dispositivo || '';
      if (!quien || !c.aviso) return bad('faltan datos');
      await env.COLA.put('aviso:' + quien, String(c.aviso));
      return json({ ok: true, dispositivo: quien });
    }

    // Despertar el aparato: manda el aviso de Firebase y devuelve el resultado literal.
    if (request.method === 'POST' && ruta === '/avisar') {
      if (!esAdmin) return bad('clave', 401);
      let c; try { c = await request.json(); } catch { return bad('json'); }
      if (!env.FCM_SA) return json({ ok: false, error: 'falta el secreto FCM_SA' }, 500);
      const quien = c.dispositivo || 'tecno-pova-4';
      const datos = (c.datos && Object.keys(c.datos).length) ? c.datos : (c.titulo ? {} : { tipo: 'trabajo' });
      try {
        const r = await mandarAviso(env, quien, c.titulo || '', c.cuerpo || '', datos);
        return json(r, r.ok ? 200 : 502);
      } catch (e) {
        return json({ ok: false, error: String((e && e.message) || e) }, 502);
      }
    }

    return bad('no existe', 404);
  }
};

