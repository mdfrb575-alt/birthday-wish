const CACHE="skillswap-v2";
const ASSETS=["./","index.html","css/style.css","css/responsive.css","css/animations.css",
"css/premium.css","js/premium.js","js/main.js","js/translations.js","js/interactions.js","manifest.json",
"assets/icons/icon-192.png","assets/icons/icon-512.png"];
self.addEventListener("install",e=>{e.waitUntil(caches.open(CACHE).then(c=>c.addAll(ASSETS)).then(()=>self.skipWaiting()))});
self.addEventListener("activate",e=>{e.waitUntil(caches.keys().then(ks=>Promise.all(ks.filter(k=>k!==CACHE).map(k=>caches.delete(k)))).then(()=>self.clients.claim()))});
self.addEventListener("fetch",e=>{
 if(e.request.method!=="GET")return;
 e.respondWith(fetch(e.request).then(r=>{const copy=r.clone();caches.open(CACHE).then(c=>c.put(e.request,copy));return r})
 .catch(()=>caches.match(e.request).then(r=>r||caches.match("index.html"))));
});
