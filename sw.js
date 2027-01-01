/* SiAdmin BI SMP — Service Worker (Build 22 / v2.9.0)
 * Menyediakan mode PWA offline penuh untuk GitHub Pages tanpa mengganggu permintaan Firebase/eksternal.
 */
const CACHE_NAME = "siadmin-bi-smp-v22";
const APP_SHELL = [
  "./",
  "./index.html",
  "./app.js",
  "./web-features.js",
  "./koreksi-ljk.html",
  "./manifest.webmanifest",
  "./web-assets/ic_siadmin_mark.jpg",
  "./web-assets/img_hero_academic.jpg"
];

self.addEventListener("install", (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(APP_SHELL)).catch(() => {})
  );
  self.skipWaiting();
});

self.addEventListener("activate", (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k)))
    )
  );
  self.clients.claim();
});

self.addEventListener("fetch", (event) => {
  const req = event.request;
  if (req.method !== "GET") return;
  const url = new URL(req.url);
  if (url.origin !== self.location.origin) return;

  // Network-first untuk HTML & JS agar rilis baru cepat aktif, dengan fallback cache saat offline
  event.respondWith(
    fetch(req)
      .then((res) => {
        if (res && res.status === 200 && res.type === "basic") {
          const clone = res.clone();
          caches.open(CACHE_NAME).then((cache) => cache.put(req, clone)).catch(() => {});
        }
        return res;
      })
      .catch(() => caches.match(req).then((cached) => cached || caches.match("./index.html")))
  );
});
