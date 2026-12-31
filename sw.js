// Primero la red, para tener siempre lo último; la copia guardada solo se usa sin conexión.
const COPIA = 'rakku';
self.addEventListener('install', () => self.skipWaiting());
self.addEventListener('activate', e => e.waitUntil(self.clients.claim()));
self.addEventListener('fetch', e => {
  const u = new URL(e.request.url);
  if (e.request.method !== 'GET' || u.origin !== location.origin || u.pathname.endsWith('version.json')) return;
  const clave = u.origin + u.pathname;
  e.respondWith(
    fetch(clave, { cache: 'no-cache' })
      .then(r => {
        if (r.ok) { const c = r.clone(); caches.open(COPIA).then(k => k.put(clave, c)); }
        return r;
      })
      .catch(() => caches.match(clave).then(r => r || Response.error()))
  );
});
