/* Live Action v2.4.4 — Service Worker (100% Offline-First + Parches OTA) */
const CACHE_NAME = 'live-action-v2.4.4';
const CORE_ASSETS = [
  './',
  './index.html',
  './chart.umd.min.js',
  './manifest.json',
  './icon.svg',
  './icon-192.png',
  './icon-512.png',
  './icon-maskable-512.png',
  './apple-touch-icon.png'
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then(async (cache) => {
      await Promise.allSettled(
        CORE_ASSETS.map((url) =>
          cache.add(new Request(url, { cache: 'reload' })).catch(() => null)
        )
      );
      self.skipWaiting();
    })
  );
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(
        keys
          .filter((key) => key.startsWith('live-action-') && key !== CACHE_NAME)
          .map((key) => caches.delete(key))
      )
    ).then(() => self.clients.claim())
  );
});

self.addEventListener('message', (event) => {
  if (!event.data || typeof event.data !== 'object') return;
  if (event.data.type === 'SKIP_WAITING') {
    self.skipWaiting();
  } else if (event.data.type === 'GET_VERSION' && event.ports && event.ports[0]) {
    event.ports[0].postMessage({ cacheName: CACHE_NAME, version: '2.4.4' });
  }
});

self.addEventListener('notificationclick', (event) => {
  event.notification.close();
  const data = event.notification.data || {};
  const targetTab = data.tab || 'hoy';
  if (event.action === 'snooze') {
    event.waitUntil(
      self.clients.matchAll({ type: 'window', includeUncontrolled: true }).then((clients) => {
        for (const client of clients) {
          if ('postMessage' in client) {
            client.postMessage({
              type: 'SNOOZE_NOTIF',
              tab: targetTab,
              title: data.title || event.notification.title || 'Recordatorio · Live Action',
              body: data.body || event.notification.body || '',
              channelId: data.channelId || 'liveaction_reminders',
              tone: data.tone || 'default'
            });
            if ('focus' in client) return client.focus();
          }
        }
        return self.registration.showNotification(
          data.title || event.notification.title || 'Recordatorio · Live Action',
          {
            body: 'Pospuesto · ' + (data.body || event.notification.body || 'Tómate un momento para tu hábito.'),
            icon: './icon-192.png',
            badge: './icon-192.png',
            tag: 'live-action-snoozed',
            silent: data.tone === 'silent',
            data
          }
        ).catch(() => null);
      })
    );
    return;
  }
  event.waitUntil(
    self.clients.matchAll({ type: 'window', includeUncontrolled: true }).then((clients) => {
      for (const client of clients) {
        if ('focus' in client) {
          client.postMessage({ type: 'OPEN_TAB', tab: targetTab });
          return client.focus();
        }
      }
      if (self.clients.openWindow) {
        return self.clients.openWindow(`./index.html?tab=${encodeURIComponent(targetTab)}`);
      }
      return null;
    })
  );
});

self.addEventListener('fetch', (event) => {
  const req = event.request;
  if (req.method !== 'GET') return;

  const url = new URL(req.url);
  if (url.pathname.endsWith('update.json') || url.pathname.endsWith('patch.json')) {
    event.respondWith(fetch(req, { cache: 'no-store' }).catch(() => caches.match(req)));
    return;
  }

  // HTML navigations: stale-while-revalidate for fast startup + fresh updates
  if (req.mode === 'navigate' || (req.headers.get('accept') || '').includes('text/html')) {
    event.respondWith(
      caches.open(CACHE_NAME).then(async (cache) => {
        const cached = await cache.match('./index.html') || await cache.match(req);
        const networkPromise = fetch(req)
          .then((res) => {
            if (res && res.ok && url.origin === self.location.origin) {
              cache.put('./index.html', res.clone()).catch(() => null);
            }
            return res;
          })
          .catch(() => null);
        if (cached) {
          event.waitUntil(networkPromise);
          return cached;
        }
        const net = await networkPromise;
        return net || new Response('Sin conexión. Abre Live Action una vez con internet.', {
          status: 503,
          headers: { 'Content-Type': 'text/plain; charset=utf-8' }
        });
      })
    );
    return;
  }

  // Static local files & Chart.js CDN: cache-first with background fill
  const isLocal = url.origin === self.location.origin;
  const isChartCdn = url.hostname === 'cdn.jsdelivr.net' && url.pathname.includes('chart');
  const isFont = url.hostname === 'fonts.googleapis.com' || url.hostname === 'fonts.gstatic.com';

  if (isLocal || isChartCdn || isFont) {
    event.respondWith(
      caches.open(CACHE_NAME).then(async (cache) => {
        const cached = await cache.match(req);
        if (cached) return cached;
        try {
          const res = await fetch(req);
          if (res && (res.ok || res.type === 'opaque')) {
            cache.put(req, res.clone()).catch(() => null);
          }
          return res;
        } catch (err) {
          return cached || Response.error();
        }
      })
    );
  }
});
