const CACHE='daily-promise-cache-v4';
const ASSETS=['./','./index.html','./manifest.json','./chest_press.jpg','./incline_dumbbell_press.jpg','./pec_deck.jpg','./triceps_pushdown.jpg','./lat_pulldown.jpg','./seated_cable_row.jpg','./bent_over_row.jpg','./dumbbell_curl.jpg','./leg_press.jpg','./leg_extension.jpg','./shoulder_press.jpg','./lateral_raise.jpg'];
self.addEventListener('install',e=>e.waitUntil(caches.open(CACHE).then(c=>c.addAll(ASSETS))));
self.addEventListener('activate',e=>e.waitUntil(caches.keys().then(keys=>Promise.all(keys.filter(k=>k!==CACHE).map(k=>caches.delete(k))))));
self.addEventListener('fetch',e=>e.respondWith(caches.match(e.request).then(r=>r||fetch(e.request).then(res=>{if(e.request.method==='GET'&&new URL(e.request.url).origin===location.origin){let copy=res.clone();caches.open(CACHE).then(c=>c.put(e.request,copy));}return res;}).catch(()=>caches.match('./index.html')))));
