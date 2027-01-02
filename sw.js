/* SiAdmin BI SMP — Service Worker (Build 41 / v3.18.0)
 * Menyediakan mode PWA offline penuh multi-device untuk Vercel & GitHub Pages tanpa mengganggu permintaan eksternal.
 */
const CACHE_NAME = "siadmin-bi-smp-v41";
const APP_SHELL = [
  "./",
  "./index.html",
  "./deep-learning-data.js",
  "./app.js",
  "./web-features.js",
  "./koreksi-ljk.html",
  "./manifest.webmanifest",
  "./assets/mitra-showcase.css",
  "./assets/icon-192.png",
  "./assets/icon-512.png",
  "./assets/icon-maskable-512.png",
  "./assets/apple-touch-icon.png",
  "./assets/logo-kab.png",
  "./assets/logo-sekolah.png",
  "./assets/logos/kab-mojokerto.png",
  "./assets/logos/smpn1-gondang.png",
  "./assets/logos/dies-natalis-44.png",
  "./lib/mitra-showcase.js",
  "./lib/update-notifier.js",
  "./lib/qrcode.min.js",
  "./lib/jszip.min.js",
  "./lib/xlsx.full.min.js",
  "./web-assets/ic_siadmin_mark.jpg",
  "./web-assets/img_hero_academic.jpg"
];

self.addEventListener("install", (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) =>
      Promise.allSettled(APP_SHELL.map((u) => cache.add(u).catch(() => null)))
    )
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
  if (url.pathname.endsWith("/version.json") || url.pathname === "/version.json") return;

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
