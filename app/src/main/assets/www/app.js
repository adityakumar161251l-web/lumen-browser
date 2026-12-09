/* ---------- AUTHENTIC ORIGINAL SEARCH ENGINE SVG LOGOS ---------- */
const BUILTIN_ENGINES = [
  {
    id:'google', name:'Google', color:'#4285F4', hint:'Default · Most popular',
    domain:'google.com',
    template:'https://www.google.com/search?q=%s',
    svg:`<svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><path fill="#4285F4" d="M23.49 12.27c0-.79-.07-1.54-.2-2.27H12v4.51h6.47a5.54 5.54 0 0 1-2.4 3.63v3.01h3.88c2.27-2.09 3.54-5.17 3.54-8.88z"/><path fill="#34A853" d="M12 24c3.24 0 5.96-1.07 7.95-2.91l-3.88-3.01c-1.08.72-2.45 1.15-4.07 1.15-3.13 0-5.78-2.11-6.73-4.96H1.27v3.1A12 12 0 0 0 12 24z"/><path fill="#FBBC05" d="M5.27 14.27A7.2 7.2 0 0 1 4.9 12c0-.79.14-1.56.37-2.27V6.63H1.27A12 12 0 0 0 0 12c0 1.94.46 3.77 1.27 5.37l4-3.1z"/><path fill="#EA4335" d="M12 4.77c1.76 0 3.34.61 4.58 1.8l3.44-3.44C17.95 1.19 15.23 0 12 0A12 12 0 0 0 1.27 6.63l4 3.1c.95-2.85 3.6-4.96 6.73-4.96z"/></svg>`
  },
  {
    id:'ddg', name:'DuckDuckGo', color:'#DE5833', hint:'Private by default',
    domain:'duckduckgo.com',
    template:'https://duckduckgo.com/?q=%s',
    svg:`<svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><circle cx="12" cy="12" r="11.5" fill="#DE5833"/><path fill="#fff" d="M15.4 17.6c-.8.4-1.9.6-3.1.6-2.4 0-4.2-.8-4.8-2.3-.3-.9-.2-2 .2-3.4.4-1.5.7-3.4.9-5.1.2-1.7 1.5-2.8 3.2-2.8 1.9 0 3.3 1.3 3.5 3.1.1 1 .1 2.2.3 3.1.2.8.8 1.2 1.8 1.4.8.2 1.3.7 1.1 1.3-.2.7-1.1 1-2.2 1.1-.4 0-.7.3-.9 1v2.1z"/><circle cx="10.8" cy="8.9" r="1" fill="#1E293B"/><circle cx="13.8" cy="8.9" r="1" fill="#1E293B"/><path fill="#FCD209" d="M12.2 10.6c1.5 0 3.2.5 3.5 1.3.2.6-.7 1.3-2.3 1.3-1.3 0-2.6-.4-2.8-1.1-.2-.7.6-1.5 1.6-1.5z"/><path fill="#65BC46" d="M8.8 16.5l3.2 1.4 3.2-1.4v2.6l-3.2-1.3-3.2 1.3z"/></svg>`
  },
  {
    id:'bing', name:'Bing', color:'#008373', hint:'Microsoft Rewards',
    domain:'bing.com',
    template:'https://www.bing.com/search?q=%s',
    svg:`<svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><path fill="#008373" d="M5.5 2.5l4 1.4v12.8l5.8-3.3-2.9-1.3-1.8-4.5 9.1 3.2v4.6L9.5 21.5l-4-2.3V2.5z"/><path fill="#00A4EF" d="M10.6 7.6l9.1 3.2v4.6l-10.2 6.1v-4.8l5.8-3.3-2.9-1.3-1.8-4.5z" opacity=".92"/></svg>`
  },
  {
    id:'brave', name:'Brave', color:'#FB542B', hint:'No tracking, ever',
    domain:'search.brave.com',
    template:'https://search.brave.com/search?q=%s',
    svg:`<svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><path fill="#FB542B" d="M12 1.5l5.4 1.6 2.9 3.1-1.3 4.1 1 3.7-3.2 5.4L12 22.5l-4.8-3.1L4 14l1-3.7-1.3-4.1 2.9-3.1L12 1.5z"/><path fill="#fff" d="M12 5.2l3.8 1.4.9 2.3-2.2 1.1 1.4 2.4-1.5 1.7L12 15.8l-2.4-1.7-1.5-1.7 1.4-2.4-2.2-1.1.9-2.3L12 5.2zm0 5.3l-1.4 1.2 1.4 1.5 1.4-1.5-1.4-1.2z"/></svg>`
  },
  {
    id:'ecosia', name:'Ecosia', color:'#2E8B57', hint:'Plants trees',
    domain:'ecosia.org',
    template:'https://www.ecosia.org/search?q=%s',
    svg:`<svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><circle cx="12" cy="12" r="11" fill="#008009"/><path fill="#66E070" d="M12 4.5c-3.2 0-5.8 2.4-6 5.5-.1 1.6.5 3.1 1.6 4.1.7.6 1.7 1 2.7 1h3.4c2.4 0 4.3-1.9 4.3-4.3 0-1.9-1.2-3.5-2.9-4.1C14.3 5.4 13.2 4.5 12 4.5z"/><path fill="#fff" d="M11.2 11.2h1.6v8.3h-1.6z"/><path fill="#fff" d="M12 14.8l2.8-2.3.9 1.1-3.7 3zM12 13.4l-2.5-2-.9 1.1 3.4 2.7z"/></svg>`
  }
];

/* ---------- DNS PRESETS (DEFAULT OFF) ---------- */
const DNS_PRESETS = [
  { id:'off',           name:'Current Service Provider',      short:'Off',           hint:'Use default network DNS',              url:'' },
  { id:'google',        name:'Google (Public DNS)',           short:'Google',        hint:'dns.google · Fast & reliable',         url:'https://8.8.8.8/dns-query' },
  { id:'cloudflare',    name:'Cloudflare (1.1.1.1)',          short:'1.1.1.1',       hint:'1.1.1.1 · Fast & private DoH',         url:'https://1.1.1.1/dns-query' },
  { id:'cleanbrowsing', name:'CleanBrowsing (Family Filter)', short:'CleanBrowsing', hint:'doh.cleanbrowsing.org · Family safe',  url:'https://doh.cleanbrowsing.org/doh/family-filter/' },
  { id:'opendns',       name:'OpenDNS',                       short:'OpenDNS',       hint:'doh.opendns.com · Cisco OpenDNS DoH',  url:'https://doh.opendns.com/dns-query' }
];

/* ---------- 6 BUILT-IN OFFLINE ART WALLPAPERS (CRISP VECTOR 2K) ---------- */
function svgUri(svg){ return `url("data:image/svg+xml,${encodeURIComponent(svg)}")`; }

const ART_WALLPAPERS = [
  {
    id:'art_html_glass', name:'Liquid Glass (HTML)',
    css: svgUri(`<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 900 1600" preserveAspectRatio="xMidYMid slice"><defs><radialGradient id="o1" cx="15%" cy="10%" r="48%"><stop offset="0%" stop-color="#007aff" stop-opacity=".24"/><stop offset="100%" stop-color="#f8fafc" stop-opacity="0"/></radialGradient><radialGradient id="o2" cx="88%" cy="34%" r="52%"><stop offset="0%" stop-color="#4c4aca" stop-opacity=".19"/><stop offset="100%" stop-color="#f8fafc" stop-opacity="0"/></radialGradient><radialGradient id="o3" cx="14%" cy="74%" r="46%"><stop offset="0%" stop-color="#0070eb" stop-opacity=".18"/><stop offset="100%" stop-color="#f8fafc" stop-opacity="0"/></radialGradient></defs><rect width="900" height="1600" fill="#f8fafc"/><rect width="900" height="1600" fill="url(#o1)"/><rect width="900" height="1600" fill="url(#o2)"/><rect width="900" height="1600" fill="url(#o3)"/></svg>`)
  },
  {
    id:'art_rose_prism', name:'Rose Prism',
    css: svgUri(`<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 900 1600" preserveAspectRatio="xMidYMid slice"><defs><radialGradient id="r1" cx="20%" cy="14%" r="50%"><stop offset="0%" stop-color="#f472b6" stop-opacity=".28"/><stop offset="100%" stop-color="#faf9fe" stop-opacity="0"/></radialGradient><radialGradient id="r2" cx="85%" cy="42%" r="54%"><stop offset="0%" stop-color="#8b5cf6" stop-opacity=".22"/><stop offset="100%" stop-color="#faf9fe" stop-opacity="0"/></radialGradient><radialGradient id="r3" cx="25%" cy="80%" r="48%"><stop offset="0%" stop-color="#fb923c" stop-opacity=".20"/><stop offset="100%" stop-color="#faf9fe" stop-opacity="0"/></radialGradient></defs><rect width="900" height="1600" fill="#faf9fe"/><rect width="900" height="1600" fill="url(#r1)"/><rect width="900" height="1600" fill="url(#r2)"/><rect width="900" height="1600" fill="url(#r3)"/></svg>`)
  },
  {
    id:'art_mint_aura', name:'Emerald Mist',
    css: svgUri(`<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 900 1600" preserveAspectRatio="xMidYMid slice"><defs><radialGradient id="m1" cx="18%" cy="12%" r="50%"><stop offset="0%" stop-color="#10b981" stop-opacity=".22"/><stop offset="100%" stop-color="#f4fbf9" stop-opacity="0"/></radialGradient><radialGradient id="m2" cx="86%" cy="38%" r="52%"><stop offset="0%" stop-color="#06b6d4" stop-opacity=".20"/><stop offset="100%" stop-color="#f4fbf9" stop-opacity="0"/></radialGradient><radialGradient id="m3" cx="20%" cy="78%" r="48%"><stop offset="0%" stop-color="#4c4aca" stop-opacity=".16"/><stop offset="100%" stop-color="#f4fbf9" stop-opacity="0"/></radialGradient></defs><rect width="900" height="1600" fill="#f4fbf9"/><rect width="900" height="1600" fill="url(#m1)"/><rect width="900" height="1600" fill="url(#m2)"/><rect width="900" height="1600" fill="url(#m3)"/></svg>`)
  },
  { id:'art_aurora', name:'Aurora Glass', isAurora:true, css:'linear-gradient(135deg,#a78bfa,#60a5fa,#f9a8d4)' },
  {
    id:'art_dusk', name:'Mountain Dusk', photoTone:true,
    css: svgUri(`<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 900 1600" preserveAspectRatio="xMidYMid slice"><defs><linearGradient id="g" x1="0" y1="0" x2="0" y2="1"><stop offset="0%" stop-color="#1e1b4b"/><stop offset="45%" stop-color="#6d28d9"/><stop offset="78%" stop-color="#f472b6"/><stop offset="100%" stop-color="#fdba74"/></linearGradient></defs><rect width="900" height="1600" fill="url(#g)"/><circle cx="650" cy="420" r="110" fill="#fef3c7" opacity=".88"/><path d="M0 1020 L230 780 L480 960 L720 740 L900 900 L900 1600 L0 1600Z" fill="#312e81" opacity=".68"/><path d="M0 1160 L190 980 L430 1120 L680 930 L900 1090 L900 1600 L0 1600Z" fill="#1e1b4b" opacity=".85"/><path d="M0 1320 L300 1180 L610 1300 L900 1190 L900 1600 L0 1600Z" fill="#0f172a"/></svg>`)
  },
  {
    id:'art_waves', name:'Silk Waves', photoTone:true,
    css: svgUri(`<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 900 1600" preserveAspectRatio="xMidYMid slice"><defs><linearGradient id="g" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#0ea5e9"/><stop offset="50%" stop-color="#2563eb"/><stop offset="100%" stop-color="#4f46e5"/></linearGradient></defs><rect width="900" height="1600" fill="url(#g)"/><path d="M0 520 Q240 400 480 540 T900 500 L900 1600 L0 1600Z" fill="#38bdf8" opacity=".28"/><path d="M0 780 Q280 650 540 810 T900 760 L900 1600 L0 1600Z" fill="#1d4ed8" opacity=".42"/><path d="M0 1080 Q220 940 500 1100 T900 1040 L900 1600 L0 1600Z" fill="#1e1b4b" opacity=".55"/></svg>`)
  },
  {
    id:'art_cosmos', name:'Starry Cosmos', photoTone:true,
    css: svgUri(`<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 900 1600" preserveAspectRatio="xMidYMid slice"><defs><radialGradient id="n1" cx="25%" cy="28%" r="55%"><stop offset="0%" stop-color="#7c3aed" stop-opacity=".75"/><stop offset="100%" stop-color="#090d1a" stop-opacity="0"/></radialGradient><radialGradient id="n2" cx="80%" cy="72%" r="50%"><stop offset="0%" stop-color="#0284c7" stop-opacity=".65"/><stop offset="100%" stop-color="#090d1a" stop-opacity="0"/></radialGradient></defs><rect width="900" height="1600" fill="#090d1a"/><rect width="900" height="1600" fill="url(#n1)"/><rect width="900" height="1600" fill="url(#n2)"/><g fill="#fff" opacity=".8"><circle cx="140" cy="210" r="3"/><circle cx="310" cy="140" r="2"/><circle cx="620" cy="240" r="3.5"/><circle cx="780" cy="390" r="2.2"/><circle cx="220" cy="520" r="2.5"/><circle cx="510" cy="480" r="2"/><circle cx="710" cy="720" r="3"/><circle cx="160" cy="960" r="2.2"/><circle cx="430" cy="1120" r="3"/><circle cx="790" cy="1280" r="2.5"/></g></svg>`)
  },
  {
    id:'art_dunes', name:'Desert Dunes',
    css: svgUri(`<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 900 1600" preserveAspectRatio="xMidYMid slice"><defs><linearGradient id="g" x1="0" y1="0" x2="0" y2="1"><stop offset="0%" stop-color="#fef3c7"/><stop offset="50%" stop-color="#fdba74"/><stop offset="100%" stop-color="#ea580c"/></linearGradient></defs><rect width="900" height="1600" fill="url(#g)"/><circle cx="260" cy="360" r="95" fill="#fff7ed" opacity=".9"/><path d="M0 900 Q300 780 600 920 T900 880 L900 1600 L0 1600Z" fill="#f97316" opacity=".55"/><path d="M0 1120 Q280 990 560 1140 T900 1090 L900 1600 L0 1600Z" fill="#c2410c" opacity=".72"/><path d="M0 1320 Q340 1200 660 1340 T900 1300 L900 1600 L0 1600Z" fill="#7c2d12"/></svg>`)
  },
  {
    id:'art_hills', name:'Emerald Hills', photoTone:true,
    css: svgUri(`<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 900 1600" preserveAspectRatio="xMidYMid slice"><defs><linearGradient id="g" x1="0" y1="0" x2="0" y2="1"><stop offset="0%" stop-color="#064e3b"/><stop offset="48%" stop-color="#0f766e"/><stop offset="100%" stop-color="#a7f3d0"/></linearGradient></defs><rect width="900" height="1600" fill="url(#g)"/><path d="M0 860 Q250 720 520 880 T900 820 L900 1600 L0 1600Z" fill="#065f46" opacity=".62"/><path d="M0 1080 Q320 960 600 1120 T900 1050 L900 1600 L0 1600Z" fill="#064e3b" opacity=".82"/><path d="M0 1290 Q240 1190 540 1310 T900 1260 L900 1600 L0 1600Z" fill="#022c22"/></svg>`)
  }
];

/* ---------- 6 COLOUR GRADIENTS ---------- */
const GRAD_WALLPAPERS = [
  { id:'grad_rose',     name:'Sunset Rose',   css:'linear-gradient(155deg,#ff9a9e 0%,#fad0c4 48%,#fbc2eb 100%)' },
  { id:'grad_ocean',    name:'Deep Ocean',    css:'linear-gradient(160deg,#0f2027 0%,#203a43 48%,#2c5364 100%)', photoTone:true },
  { id:'grad_lavender', name:'Lavender Silk', css:'linear-gradient(150deg,#e0c3fc 0%,#8ec5fc 100%)' },
  { id:'grad_emerald',  name:'Emerald Glow',  css:'linear-gradient(150deg,#134e5e 0%,#71b280 100%)', photoTone:true },
  { id:'grad_amber',    name:'Warm Amber',    css:'linear-gradient(155deg,#f6d365 0%,#fda085 100%)' },
  { id:'grad_slate',    name:'Midnight Slate',css:'linear-gradient(160deg,#141e30 0%,#243b55 58%,#4b1248 100%)', photoTone:true }
];

/* ---------- POOL OF 24 HD INTERNET WALLPAPERS (SERVED IN BATCHES OF 6 AT 1080p / 2K) ---------- */
const INTERNET_POOL = [
  { id:'net_01', tone:'light', name:'Alpine Peaks',    credit:'HD · Swiss Alps',      base:'https://images.unsplash.com/photo-1506905925346-21bda4d32df4', fb:'linear-gradient(160deg,#1e3c72,#2a5298)' },
  { id:'net_02', tone:'dark', name:'Northern Lights', credit:'HD · Arctic Aurora',   base:'https://images.unsplash.com/photo-1531366936337-7c912a4589a7', fb:'linear-gradient(160deg,#0f2027,#2c5364)' },
  { id:'net_03', tone:'light', name:'Ocean Coast',     credit:'HD · Pacific Waves',   base:'https://images.unsplash.com/photo-1507525428034-b723cf961d3e', fb:'linear-gradient(160deg,#2193b0,#6dd5ed)' },
  { id:'net_04', tone:'dark', name:'Misty Pines',     credit:'HD · Quiet Forest',    base:'https://images.unsplash.com/photo-1448375240586-882707db888b', fb:'linear-gradient(160deg,#134e5e,#71b280)' },
  { id:'net_05', tone:'light', name:'Golden Dunes',    credit:'HD · Sahara Sunset',   base:'https://images.unsplash.com/photo-1509316975850-ff9c5deb0cd9', fb:'linear-gradient(160deg,#c94b4b,#4b134f)' },
  { id:'net_06', tone:'dark', name:'Mirror Lake',     credit:'HD · Mountain Lake',   base:'https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05', fb:'linear-gradient(160deg,#373b44,#4286f4)' },

  { id:'net_07', tone:'dark', name:'Neon Skyline',    credit:'HD · Night City',      base:'https://images.unsplash.com/photo-1519501025264-65ba15a82390', fb:'linear-gradient(160deg,#141e30,#243b55)' },
  { id:'net_08', tone:'dark', name:'Autumn Trail',    credit:'HD · Golden Leaves',   base:'https://images.unsplash.com/photo-1507041957456-9c397ce39c97', fb:'linear-gradient(160deg,#cb356b,#bd3f32)' },
  { id:'net_09', tone:'light', name:'Snowy Ridge',     credit:'HD · Winter Summit',   base:'https://images.unsplash.com/photo-1464822759023-fed622ff2c3b', fb:'linear-gradient(160deg,#2c3e50,#3498db)' },
  { id:'net_10', tone:'light', name:'Emerald Valley',  credit:'HD · Green Highlands', base:'https://images.unsplash.com/photo-1501785888041-af3ef285b470', fb:'linear-gradient(160deg,#11998e,#38ef7d)' },
  { id:'net_11', tone:'dark', name:'Starry Canyon',   credit:'HD · Milky Way',       base:'https://images.unsplash.com/photo-1419242902214-272b3f66ee7a', fb:'linear-gradient(160deg,#090d1a,#312e81)' },
  { id:'net_12', tone:'light', name:'Coral Sunset',    credit:'HD · Tropical Horizon',base:'https://images.unsplash.com/photo-1495616811223-4d98c6e9c869', fb:'linear-gradient(160deg,#ff5f6d,#ffc371)' },

  { id:'net_13', tone:'dark', name:'Waterfall Mist',  credit:'HD · Iceland Falls',   base:'https://images.unsplash.com/photo-1433086966358-54859d0ed716', fb:'linear-gradient(160deg,#1f4037,#99f2c8)' },
  { id:'net_14', tone:'light', name:'Cloud Sea',       credit:'HD · Above Clouds',    base:'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee', fb:'linear-gradient(160deg,#3a7bd5,#3a6073)' },
  { id:'net_15', tone:'light', name:'Sakura Bloom',    credit:'HD · Spring Petals',   base:'https://images.unsplash.com/photo-1522383225653-ed111181a951', fb:'linear-gradient(160deg,#f8b500,#fceabb)' },
  { id:'net_16', tone:'light', name:'Blue Glacier',    credit:'HD · Polar Ice',       base:'https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1', fb:'linear-gradient(160deg,#005c97,#363795)' },
  { id:'net_17', tone:'dark', name:'Calm Fjord',      credit:'HD · Nordic Waters',   base:'https://images.unsplash.com/photo-1469474968028-56623f02e42e', fb:'linear-gradient(160deg,#134e5e,#71b280)' },
  { id:'net_18', tone:'dark', name:'Tokyo Glow',      credit:'HD · Evening Street',  base:'https://images.unsplash.com/photo-1503899036084-c55cdd92da26', fb:'linear-gradient(160deg,#232526,#414345)' }
];

/* ---------- 8 POPULAR USEFUL WEBSITES + ORIGINAL BRAND SVG ICONS ---------- */
const DEFAULT_QUICKLINKS = [
  { id:'youtube',   name:'YouTube',   color:'#FF0000', url:'https://m.youtube.com',     icon:'youtube',   desc:'Watch videos & play audio in background' },
  { id:'google',    name:'Google',    color:'#4285F4', url:'https://www.google.com',    icon:'google',    desc:'Fast search, news & everyday tools' },
  { id:'wikipedia', name:'Wikipedia', color:'#111827', url:'https://en.wikipedia.org',  icon:'wikipedia', desc:'Free encyclopedia with distraction-free reading' },
  { id:'amazon',    name:'Amazon',    color:'#FF9900', url:'https://www.amazon.in',     icon:'amazon',    desc:'Shop & compare prices without ad trackers' },
  { id:'instagram', name:'Instagram', color:'#E1306C', url:'https://www.instagram.com', icon:'instagram', desc:'Photos, reels & stories in clean web view' },
  { id:'x',         name:'X',         color:'#0f1420', url:'https://x.com',             icon:'x',         desc:'Live news, trends & conversations' },
  { id:'github',    name:'GitHub',    color:'#181717', url:'https://github.com',        icon:'github',    desc:'Repositories, open-source code & docs' }
];

const BRAND_ICONS = {
  youtube: `<svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><path fill="#FF0000" d="M23.5 6.2a3 3 0 0 0-2.1-2.1C19.5 3.5 12 3.5 12 3.5s-7.5 0-9.4.6A3 3 0 0 0 .5 6.2 31.4 31.4 0 0 0 0 12a31.4 31.4 0 0 0 .5 5.8 3 3 0 0 0 2.1 2.1c1.9.6 9.4.6 9.4.6s7.5 0 9.4-.6a3 3 0 0 0 2.1-2.1c.5-1.9.5-5.8.5-5.8s0-3.9-.5-5.8z"/><path fill="#fff" d="M9.6 15.6V8.4l6.3 3.6-6.3 3.6z"/></svg>`,
  google: BUILTIN_ENGINES[0].svg,
  wikipedia: `<svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><circle cx="12" cy="12" r="11" fill="#F1F5F9" stroke="#CBD5E1" stroke-width="1"/><path fill="#0F172A" d="M4.6 7.4h3.2v.7c-.6.1-.9.3-.7.9l2.4 6.2 1.7-4.4-.9-2.2c-.2-.4-.5-.5-1-.5v-.7h3.3v.7c-.5.1-.7.3-.5.8l.5 1.3.7-1.6c.2-.4 0-.5-.5-.5v-.7h2.7v.7c-.5.1-.8.3-1 .8l-1.1 2.4 1.6 4.1 2.3-5.8c.2-.5 0-.8-.7-.8v-.7h2.9v.7c-.6.1-.9.4-1.2 1.1l-3.6 8.5h-.7l-1.9-4.7-2 4.7h-.7L5.6 8.9c-.2-.5-.5-.7-1-.8v-.7z"/></svg>`,
  amazon: `<svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><path fill="#111827" d="M14.7 13.7c-.5.4-1.2.7-1.9.7-1.1 0-1.8-.5-1.8-1.6 0-1.3 1-1.9 2.6-1.9h1.1v2.8zm2.4 1.6c-.2-.3-.2-.7-.2-1.2V9.8c0-2-1.2-3.3-3.8-3.3-1.6 0-3 .5-3.8 1.5l1.3 1.4c.6-.6 1.4-1 2.3-1 1.2 0 1.8.6 1.8 1.6v.4h-1.4c-2.6 0-4.4 1.1-4.4 3.4 0 2 1.4 3.2 3.4 3.2 1.2 0 2.2-.5 2.8-1.3.2.5.4.9.7 1.2l1.3-1.6z"/><path fill="#FF9900" d="M4.2 17.5c2.4 1.9 5.5 2.9 8.7 2.9 2.5 0 5.1-.7 7.1-2 .3-.2.1-.6-.3-.4-2.1.9-4.5 1.3-6.9 1.3-2.9 0-5.8-.8-8.2-2.2-.4-.2-.7.2-.4.4z"/><path fill="#FF9900" d="M20.6 16.7c-.4-.5-2.2-.2-3-.1-.2 0-.3.2-.1.3 1.4.4 2.1.5 2.2.8.1.3-.3 1.5-.8 2.2-.1.2 0 .4.2.3 1-.7 1.9-2.8 1.5-3.5z"/></svg>`,
  instagram: `<svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><defs><radialGradient id="ig" cx="30%" cy="107%" r="150%"><stop offset="0%" stop-color="#fdf497"/><stop offset="5%" stop-color="#fdf497"/><stop offset="45%" stop-color="#fd5949"/><stop offset="60%" stop-color="#d6249f"/><stop offset="90%" stop-color="#285AEB"/></radialGradient></defs><rect x="2" y="2" width="20" height="20" rx="6" fill="url(#ig)"/><rect x="6.5" y="6.5" width="11" height="11" rx="3.2" fill="none" stroke="#fff" stroke-width="1.8"/><circle cx="12" cy="12" r="2.7" fill="none" stroke="#fff" stroke-width="1.8"/><circle cx="15.7" cy="8.3" r="1" fill="#fff"/></svg>`,
  x: `<svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><rect x="2" y="2" width="20" height="20" rx="5.5" fill="#0F1419"/><path fill="#fff" d="M16.9 6.2h2.2l-4.8 5.5L20 18.8h-4.4l-3.4-4.5-3.9 4.5H6.1l5.1-5.9L5.8 6.2h4.5l3.1 4.1 3.5-4.1zm-.8 11.3h1.2L9.6 7.4H8.3l7.8 10.1z"/></svg>`,
  github: `<svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><path fill="#181717" d="M12 1.8a10.2 10.2 0 0 0-3.2 19.9c.5.1.7-.2.7-.5v-1.8c-2.9.6-3.5-1.4-3.5-1.4-.5-1.2-1.1-1.5-1.1-1.5-.9-.6.1-.6.1-.6 1 .1 1.6 1 1.6 1 .9 1.6 2.4 1.1 3 .9.1-.7.4-1.1.7-1.4-2.3-.3-4.7-1.2-4.7-5.1 0-1.1.4-2.1 1.1-2.8-.1-.3-.5-1.3.1-2.7 0 0 .9-.3 2.8 1a9.8 9.8 0 0 1 5.2 0c2-1.3 2.8-1 2.8-1 .6 1.4.2 2.4.1 2.7.7.7 1.1 1.6 1.1 2.8 0 4-2.4 4.8-4.7 5.1.4.3.7 1 .7 1.9v2.8c0 .3.2.6.7.5A10.2 10.2 0 0 0 12 1.8z"/></svg>`,
  chatgpt: `<svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><circle cx="12" cy="12" r="10.5" fill="#10A37F"/><path fill="none" stroke="#fff" stroke-width="1.55" stroke-linejoin="round" d="M12 6.4a3.2 3.2 0 0 1 3.1 2.3l2.2 1.3a3.2 3.2 0 0 1 .4 4.9l-.5 2.4a3.2 3.2 0 0 1-4.5 1.8l-2.4.7a3.2 3.2 0 0 1-4.3-2.6l-1.5-2a3.2 3.2 0 0 1 1.5-4.7l1.3-2.2A3.2 3.2 0 0 1 12 6.4z"/><circle cx="12" cy="12" r="2.2" fill="none" stroke="#fff" stroke-width="1.5"/></svg>`
};

/* ---------- BACKGROUND AUDIO TRACKS ---------- */
const BG_TRACKS = [
  { title:'Lo-Fi Focus Radio',      sub:'YouTube · Background Play', freqs:[261.63,329.63,392.00,493.88] },
  { title:'Midnight Rain & Synth',  sub:'Music · Background Play',   freqs:[220.00,261.63,329.63,392.00] },
  { title:'Deep Work Ambient',      sub:'Podcast · Background Play', freqs:[196.00,246.94,293.66,392.00] }
];

/* ---------- PERSISTENT STATE ---------- */
const STORAGE_KEY = 'lumen_ios_browser_v10';
const defaultState = {
  uiStyle: 'home',        // 'home' | 'bento' | 'shield' | 'media'
  engineId: 'google',
  customEngines: [],
  dnsMode: 'off',
  customDns: '',
  pageZoom: 100,
  showZoomInMenu: true,
  forceZoom: false,
  bgPlay: true,
  forceWebDark: false,
  desktopSite: false,
  swipeGestures: true,
  cleanUrlShare: true,
  showFullUrl: false,
  topSearchBar: false,
  floatBallMode: false,
  pinCode: '',
  sitePerms: {
    location: 'ask',
    camera: 'ask',
    microphone: 'ask',
    notifications: 'ask',
    popups: 'block',
    javascript: 'allow',
    cookies: 'block',
    autoplay: 'allow'
  },
  perSitePerms: {},
  wallpaperId: 'art_html_glass',
  wallpaperAuto: 'off',
  wallpaperQuality: '1080p', // '1080p' | '2k'
  wallpaperBatch: 0,         // rotates 0, 1, 2 across 18 internet wallpapers (6 at a time)
  wallpaperLastChange: 0,
  adblock: true,
  blockTrackers: true,
  blockPopups: true,
  blocked: 0,
  trackersBlocked: 0,
  dataSavedMB: 0,
  siteVisits: {},
  siteStorageKB: {},
  use24h: false,
  weather: {
    city: 'Dhanbad',
    region: 'Jharkhand, India',
    lat: 23.7957,
    lon: 86.4304,
    unit: 'C',
    tempC: null,
    feelsC: null,
    highC: null,
    lowC: null,
    humidity: null,
    windKmh: null,
    code: 0,
    updatedAt: ''
  },
  theme: 'light',
  quickNote: '',
  privateMode: false,
  readerMode: false,
  readerSize: 16,
  readerSepia: false,
  readerTheme: 'light',
  quickLinks: DEFAULT_QUICKLINKS,
  bookmarks: [
    { title:'Wikipedia', url:'https://en.wikipedia.org', domain:'en.wikipedia.org' },
    { title:'GitHub', url:'https://github.com', domain:'github.com' },
    { title:'YouTube', url:'https://m.youtube.com', domain:'m.youtube.com' },
    { title:'ChatGPT', url:'https://chatgpt.com', domain:'chatgpt.com' }
  ],
  history: [],
  downloads: [],
  tabs: [
    { id: 1, history: [{ type:'home', title:'Start Page', url:'' }], index: 0 },
    { id: 2, history: [{ type:'site', title:'Wikipedia — Free Encyclopedia', url:'https://en.wikipedia.org', domain:'en.wikipedia.org', qlId:'wikipedia' }], index: 0 }
  ],
  activeTabId: 1,
  nextTabId: 3
};

/* ---------- PURE BROWSER UTILS (READER THEME, FONT CLAMP, TAB SEARCH) ---------- */
const LumenBrowserUtils = {
  normalizeReaderTheme(theme, legacySepia){
    if(theme === 'dark' || theme === 'sepia' || theme === 'light') return theme;
    return legacySepia ? 'sepia' : 'light';
  },
  nextReaderTheme(theme){
    const order = ['light', 'sepia', 'dark'];
    const idx = order.indexOf(this.normalizeReaderTheme(theme, false));
    return order[(idx + 1) % order.length];
  },
  readerThemeLabel(theme){
    const t = this.normalizeReaderTheme(theme, false);
    if(t === 'sepia') return 'Sepia';
    if(t === 'dark') return 'Dark';
    return 'Light';
  },
  clampReaderSize(size){
    const n = Number(size);
    if(!Number.isFinite(n)) return 16;
    return Math.max(12, Math.min(24, Math.round(n)));
  },
  matchesTabSearch(cardText, query){
    const q = String(query || '').trim().toLowerCase();
    if(!q) return true;
    return String(cardText || '').toLowerCase().includes(q);
  }
};
window.LumenBrowserUtils = LumenBrowserUtils;

function loadState(){
  try{
    const raw = localStorage.getItem(STORAGE_KEY);
    if(!raw) return JSON.parse(JSON.stringify(defaultState));
    const parsed = JSON.parse(raw);
    const merged = Object.assign(JSON.parse(JSON.stringify(defaultState)), parsed);
    if(!Array.isArray(merged.customEngines)) merged.customEngines = [];
    if(!Array.isArray(merged.quickLinks) || !merged.quickLinks.length) merged.quickLinks = JSON.parse(JSON.stringify(DEFAULT_QUICKLINKS));
    merged.readerTheme = LumenBrowserUtils.normalizeReaderTheme(parsed.readerTheme, merged.readerSepia);
    merged.readerSepia = merged.readerTheme === 'sepia';
    merged.readerSize = LumenBrowserUtils.clampReaderSize(merged.readerSize);
    return merged;
  }catch(_){
    return JSON.parse(JSON.stringify(defaultState));
  }
}
let _saveStateTimer = 0;
let _saveStateDirty = false;
function flushStateNow(){
  if(!_saveStateDirty) return;
  _saveStateDirty = false;
  if(_saveStateTimer){ clearTimeout(_saveStateTimer); _saveStateTimer = 0; }
  try{ localStorage.setItem(STORAGE_KEY, JSON.stringify(state)); }catch(_){}
}
function saveState(){
  _saveStateDirty = true;
  if(_saveStateTimer) clearTimeout(_saveStateTimer);
  _saveStateTimer = setTimeout(() => {
    _saveStateTimer = 0;
    if(typeof window.requestIdleCallback === 'function'){
      window.requestIdleCallback(flushStateNow, { timeout: 600 });
    } else {
      flushStateNow();
    }
  }, 320);
}
window.addEventListener('pagehide', flushStateNow);
window.addEventListener('beforeunload', flushStateNow);
document.addEventListener('visibilitychange', () => { if(document.hidden) flushStateNow(); });
function _setTxt(el, val){ if(el && el.textContent !== val) el.textContent = val; }
function _setAttr(el, k, val){ if(el && el.getAttribute(k) !== val) el.setAttribute(k, val); }
function _scheduleDeferredRender(fn){
  setTimeout(() => {
    requestAnimationFrame(() => { try{ fn(); }catch(_){} });
  }, 330);
}

let state = loadState();
let incognitoTabs = [];
let activeIncognito = false;
let activeIncognitoTabId = null;
let nextIncognitoId = 10001;

let tabsViewIncognito = false;
let editingQlId = null;
let currentPageAds = 0;
let findMatches = [];
let findIdx = -1;
let toastTimer = null;
let recognition = null;
let zapperActive = false;
let zappedElements = [];

// Background Audio Engine
let bgAudioCtx = null;
let bgOscs = [];
let bgGain = null;
let bgPlaying = false;
let bgActive = false;
let bgTrackIdx = 0;
let bgProgress = 0;
let bgProgTimer = null;

const $ = s => document.querySelector(s);
const screenEl   = $('#screen');
const omni       = $('#omni');
const calmOmni   = $('#calmOmni');
const engineBtn  = $('#engineBtn');
const engineList = $('#engineList');
const scrim      = $('#scrim');
const pageview   = $('#pageview');
const pageBody   = $('#pageBody');
const toast      = $('#toast');
const suggestions= $('#suggestions');

/* ---------- HELPERS ---------- */
function escHtml(s){
  return String(s).replace(/[&<>"']/g, m => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[m]));
}
function getAllEngines(){
  const custom = state.customEngines.map(ce => ({
    id: ce.id,
    name: ce.name,
    color: ce.color || '#0A84FF',
    hint: `Custom · ${ce.domain}`,
    domain: ce.domain,
    template: ce.template,
    isCustom: true,
    svg: `<svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><circle cx="12" cy="12" r="11" fill="${ce.color || '#0A84FF'}"/><text x="12" y="16.2" text-anchor="middle" fill="#fff" font-size="12" font-weight="800" font-family="system-ui,sans-serif">${escHtml(ce.name.charAt(0).toUpperCase())}</text></svg>`
  }));
  return [...BUILTIN_ENGINES, ...custom];
}
function getActiveEngine(){
  const all = getAllEngines();
  return all.find(e => e.id === state.engineId) || all[0];
}
function buildSearchUrl(eng, q){
  const encoded = encodeURIComponent(q);
  if(eng.template.includes('%s')) return eng.template.replace(/%s/g, encoded);
  return eng.template + encoded;
}
function getActiveDnsLabel(){
  if(state.dnsMode === 'off') return 'Off (System Default)';
  if(state.dnsMode === 'custom') return state.customDns ? `Custom · ${state.customDns}` : 'Custom DNS';
  const p = DNS_PRESETS.find(d => d.id === state.dnsMode);
  return p ? p.name : 'Off (System Default)';
}
function getActiveDnsShort(){
  if(state.dnsMode === 'off') return '';
  if(state.dnsMode === 'custom') return 'Custom DNS';
  const p = DNS_PRESETS.find(d => d.id === state.dnsMode);
  return p ? p.short : '';
}

function getNetUrl(item){
  return `${item.base}?auto=format&fit=crop&w=1080&q=80`;
}
function getCurrentInternetBatch(){
  const totalBatches = Math.floor(INTERNET_POOL.length / 6);
  const b = ((state.wallpaperBatch || 0) % totalBatches + totalBatches) % totalBatches;
  return INTERNET_POOL.slice(b * 6, b * 6 + 6).map(item => ({
    id: item.id,
    name: item.name,
    credit: `${item.credit} (1080p)`,
    url: getNetUrl(item),
    thumb: `${item.base}?auto=format&fit=crop&w=220&q=55`,
    fallback: item.fb,
    tone: item.tone || 'dark',
    isNet: true
  }));
}
function getAllActiveWallpapers(){
  return [...ART_WALLPAPERS, ...GRAD_WALLPAPERS, ...getCurrentInternetBatch()];
}

function createRegularTab(){
  return { id: state.nextTabId++, history: [{ type:'home', title:'Start Page', url:'' }], index: 0 };
}
function createIncognitoTab(){
  return { id: nextIncognitoId++, incognito: true, history: [{ type:'home', title:'Incognito Tab', url:'' }], index: 0 };
}
function activeTab(){
  if(activeIncognito){
    let t = incognitoTabs.find(x => x.id === activeIncognitoTabId);
    if(!t){
      t = incognitoTabs[0] || createIncognitoTab();
      if(!incognitoTabs.length) incognitoTabs.push(t);
      activeIncognitoTabId = t.id;
    }
    return t;
  }
  let t = state.tabs.find(x => x.id === state.activeTabId);
  if(!t){
    t = state.tabs[0] || createRegularTab();
    if(!state.tabs.length) state.tabs.push(t);
    state.activeTabId = t.id;
  }
  return t;
}
function currentEntry(){
  const t = activeTab();
  return t.history[t.index] || { type:'home', title: activeIncognito ? 'Incognito Tab' : 'Start Page', url:'' };
}
let toastUndoAction = null;
function toastMsg(text, iconColor='#34C759', undoFn=null){
  $('#toastText').textContent = text;
  $('#toastIco').setAttribute('stroke', iconColor);
  toastUndoAction = typeof undoFn === 'function' ? undoFn : null;
  const uBtn = $('#toastUndoBtn');
  if(uBtn) uBtn.classList.toggle('hidden', !toastUndoAction);
  toast.classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => {
    toast.classList.remove('show');
    toastUndoAction = null;
  }, undoFn ? 4200 : 2300);
}

/* ---------- LIVE TIME, DATE & STATUS WIDGET ---------- */
var _homeUiReady = false;
function updateWidgets(){
  if(_homeUiReady && typeof syncHomeUIs === 'function') syncHomeUIs();
}

function handleNetworkStateChange(){
  updateWidgets();
  if(typeof syncNeoWidgets === 'function') syncNeoWidgets();
  if(typeof renderQuickLinks === 'function' && currentEntry().type === 'home') renderQuickLinks();
}
window.addEventListener('online', handleNetworkStateChange);
window.addEventListener('offline', handleNetworkStateChange);
window.onNativeNetworkChanged = function(isOnline){
  handleNetworkStateChange();
  if(!isOnline) toastMsg('Offline Mode — cached pages & widgets active', '#FF9500');
};
updateWidgets();
// Unified visibility- & animation-aware 1s clock tick (prevents dual timer leaks & animation jank)
let _lumenMasterClockId = setInterval(() => {
  if(document.hidden) return;
  if(typeof _uiAnimatingUntil === 'number' && performance.now() < _uiAnimatingUntil) return;
  if(screenEl && screenEl.classList.contains('on-web')) return;
  if(document.querySelector('.sheet.show, .sheet.sheet-closing, .tabs-view.show')) return;
  updateWidgets();
  if(typeof syncNeoWidgets === 'function') syncNeoWidgets();
}, 1000);
document.addEventListener('visibilitychange', () => {
  if(!document.hidden){
    updateWidgets();
    if(typeof syncNeoWidgets === 'function') syncNeoWidgets();
  }
});

/* ---------- 4 LIQUID GLASS HOME UIs (HOME / BENTO / SHIELD / MEDIA) ---------- */
var VALID_UI_STYLES = ['home', 'bento', 'shield', 'media'];
var LEGACY_UI_MAP = { neo: 'shield', calm: 'bento', lumen: 'home' };
function normalizeUiStyle(s){
  if(s === 'home' || s === 'bento' || s === 'shield' || s === 'media') return s;
  if(s === 'neo') return 'shield';
  if(s === 'calm') return 'bento';
  return 'home';
}
state.uiStyle = normalizeUiStyle(state.uiStyle);

let _lastAppliedUiStyle = null;
let _uiSwitchTimer = null;
function applyUiStyle(forceRender){
  const nextStyle = normalizeUiStyle(state.uiStyle);
  state.uiStyle = nextStyle;
  const isFirst = _lastAppliedUiStyle === null;
  const changed = !isFirst && _lastAppliedUiStyle !== nextStyle;
  if(!isFirst && !changed && !forceRender) return;
  _lastAppliedUiStyle = nextStyle;
  VALID_UI_STYLES.forEach(s => screenEl.classList.toggle('ui-' + s, nextStyle === s));
  screenEl.classList.remove('ui-neo', 'ui-calm');
  document.querySelectorAll('[data-uistyle]').forEach(btn => {
    btn.classList.toggle('active', btn.dataset.uistyle === nextStyle);
  });
  renderQuickLinks(true);
  if(typeof syncHomeUIs === 'function') syncHomeUIs();
  if(typeof window.syncNativeAdSlot === "function") requestAnimationFrame(window.syncNativeAdSlot);
  if(changed){
    const inner = document.querySelector('#homeView .home-inner');
    if(inner){
      inner.classList.remove('ui-switching');
      requestAnimationFrame(() => {
        inner.classList.add('ui-switching');
        clearTimeout(_uiSwitchTimer);
        _uiSwitchTimer = setTimeout(() => inner.classList.remove('ui-switching'), 300);
      });
    }
  }
}
document.querySelectorAll('[data-uistyle]').forEach(btn => {
  btn.addEventListener('click', () => {
    state.uiStyle = normalizeUiStyle(btn.dataset.uistyle);
    saveState();
    applyUiStyle();
    toastMsg({
      home: 'UI: Liquid Home',
      bento: 'UI: Editorial Bento',
      shield: 'UI: Shield & Pulse',
      media: 'UI: Media Stream'
    }[state.uiStyle] || 'UI Updated', '#0A84FF');
  });
});

$('#calmGoBtn').addEventListener('click', () => {
  if(calmOmni.value.trim()) navigateTo(calmOmni.value);
});
calmOmni.addEventListener('keydown', e => {
  if(e.key === 'Enter' && calmOmni.value.trim()) navigateTo(calmOmni.value);
});
$('#calmSavedLink').addEventListener('click', () => {
  openSheet('bookmarksSheet');
  _scheduleDeferredRender(renderBookmarks);
});

/* ---------- WALLPAPERS (6 ART + 6 GRADIENTS + 6 INTERNET 1080p/2K + RESET) ---------- */
let _lastWallpaperSig = '';
let _wpApplyToken = 0;
const _wpImgCache = new Map();
function _preloadImage(url){
  if(_wpImgCache.has(url)) return _wpImgCache.get(url);
  const pr = new Promise(resolve => {
    const img = new Image();
    img.decoding = 'async';
    let done = false;
    const fin = ok => { if(done) return; done = true; resolve(ok); };
    img.onload = () => {
      if(typeof img.decode === 'function') img.decode().then(() => fin(true), () => fin(true));
      else fin(true);
    };
    img.onerror = () => { _wpImgCache.delete(url); fin(false); };
    setTimeout(() => { if(!done){ _wpImgCache.delete(url); fin(false); } }, 15000);
    img.src = url;
  });
  _wpImgCache.set(url, pr);
  return pr;
}
function applyWallpaper(force){
  const _wpSig = [state.wallpaperId, state.customWallpaperUrl || '', state.wallpaperAuto, state.wallpaperQuality, screenEl.classList.contains('dark') ? 1 : 0].join('|');
  if(!force && _lastWallpaperSig === _wpSig) return;
  _lastWallpaperSig = _wpSig;
  const all = getAllActiveWallpapers();
  let wp = all.find(w => w.id === state.wallpaperId);
  if(!wp){
    // Fallback if previous batch internet wallpaper was reset
    wp = ART_WALLPAPERS[0];
    state.wallpaperId = wp.id;
  }
  const layer = $('#wallpaperLayer');
  const credit = $('#wpCredit');

  if(wp.isAurora){
    screenEl.classList.remove('has-wallpaper', 'wp-photo', 'wp-light');
    layer.style.backgroundImage = 'none';
    credit.textContent = '';
  } else if(wp.isNet){
    const isDarkPhoto = (wp.tone !== 'light');
    screenEl.classList.add('has-wallpaper');
    screenEl.classList.toggle('wp-photo', isDarkPhoto);
    screenEl.classList.toggle('wp-light', !isDarkPhoto);
    // v53: show fallback gradient instantly, swap in the photo only after it is decoded (no main-thread stall)
    layer.style.backgroundImage = wp.fallback;
    credit.textContent = wp.credit;
    const _tok = ++_wpApplyToken;
    _preloadImage(wp.url).then(ok => {
      if(!ok || _tok !== _wpApplyToken) return;
      layer.style.backgroundImage = `url("${wp.url}"), ${wp.fallback}`;
    });
  } else {
    screenEl.classList.add('has-wallpaper');
    screenEl.classList.toggle('wp-photo', !!wp.photoTone);
    screenEl.classList.toggle('wp-light', !wp.photoTone);
    layer.style.backgroundImage = wp.css;
    credit.textContent = '';
  }
  if(typeof window.syncNativeStatusBarIcons === 'function') window.syncNativeStatusBarIcons();

  const autoMap = { off:'Auto Off', hourly:'Every Hour', every_open:'Every Open' };
  state.wallpaperQuality = '1080p';
  $('#setWallpaperSub').textContent = `${wp.name} · ${autoMap[state.wallpaperAuto] || 'Auto Off'} · 1080p`;
  if($('#wpQualLabel')) $('#wpQualLabel').textContent = '1080p';

  document.querySelectorAll('.wp-tile').forEach(t => {
    t.classList.toggle('sel', t.dataset.wp === wp.id);
  });
  document.querySelectorAll('[data-wpauto]').forEach(b => {
    b.classList.toggle('active', b.dataset.wpauto === state.wallpaperAuto);
  });
  document.querySelectorAll('[data-wpqual]').forEach(b => {
    b.classList.toggle('active', b.dataset.wpqual === state.wallpaperQuality);
  });
}

function rotateWallpaper(silent=false){
  const all = getAllActiveWallpapers();
  const idx = all.findIndex(w => w.id === state.wallpaperId);
  const next = all[(idx + 1) % all.length];
  state.wallpaperId = next.id;
  state.wallpaperLastChange = Date.now();
  saveState();
  applyWallpaper();
  if(!silent) toastMsg(`Wallpaper: ${next.name}`, '#8b5cf6');
}

function checkAutoWallpaper(isInitialOpen=false){
  if(state.wallpaperAuto === 'every_open' && isInitialOpen){
    rotateWallpaper(true);
  } else if(state.wallpaperAuto === 'hourly'){
    const elapsed = Date.now() - (state.wallpaperLastChange || 0);
    if(elapsed >= 3600000){
      rotateWallpaper(true);
    }
  }
}

async function downloadWallpaperFile(wp){
  const fname = `${wp.name.toLowerCase().replace(/[^a-z0-9]+/g,'-')}-${state.wallpaperQuality}.jpg`;
  if(typeof window.LumenNative !== 'undefined'){
    try{ window.LumenNative.downloadUrl(wp.url, fname); }catch(_){}
    return;
  }
  toastMsg(`Downloading ${wp.name} (${state.wallpaperQuality.toUpperCase()})…`, '#0A84FF');
  try{
    const res = await fetch(wp.url);
    if(!res.ok) throw new Error('fetch fail');
    const blob = await res.blob();
    const objUrl = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = objUrl;
    a.download = fname;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    setTimeout(() => URL.revokeObjectURL(objUrl), 4000);
    if(!activeIncognito){
      state.downloads.unshift({ name: fname, size: `${(blob.size/1024/1024).toFixed(1)} MB`, date:'Just now' });
      saveState();
    }
    toastMsg(`Saved ${fname}`, '#34C759');
  }catch(_){
    window.open(wp.url, '_blank', 'noopener,noreferrer');
    toastMsg(`Opened ${state.wallpaperQuality.toUpperCase()} image to save`, '#0A84FF');
  }
}

async function resetAndDownloadNewWallpapers(){
  const totalBatches = Math.floor(INTERNET_POOL.length / 6);
  state.wallpaperBatch = ((state.wallpaperBatch || 0) + 1) % totalBatches;
  // Clear old cached wallpapers if Cache API exists
  if('caches' in window){
    try{ await caches.delete('lumen-wallpapers-v1'); }catch(_){}
  }
  const newBatch = getCurrentInternetBatch();
  // If user had an old internet wallpaper active, switch to the first new one
  if(String(state.wallpaperId).startsWith('net_')){
    state.wallpaperId = newBatch[0].id;
  }
  saveState();
  renderWallpaperGrids(true);
  applyWallpaper();
  toastMsg(`Downloading 6 new ${state.wallpaperQuality.toUpperCase()} wallpapers…`, '#0A84FF');

  // v53: only the small thumbnails are fetched now; the full image loads when a wallpaper is tapped
  hydrateWpThumbs();
}

let _v48WpBatchKey = '';
function renderWallpaperGrids(forceRebuild){
  const artG = $('#artWpGrid');
  const gradG = $('#gradWpGrid');
  const netG = $('#onlineWpGrid');
  if(!artG || !gradG || !netG) return;
  const batchKey = String(state.wallpaperBatch || 0) + ':' + String(state.wallpaperQuality || '1080p');
  if(!forceRebuild && _v48WpBatchKey === batchKey && artG.childElementCount > 0 && netG.childElementCount > 0){
    document.querySelectorAll('.wp-tile').forEach(el => {
      el.classList.toggle('sel', el.dataset.wp === state.wallpaperId);
    });
    return;
  }
  _v48WpBatchKey = batchKey;
  artG.innerHTML = '';
  gradG.innerHTML = '';
  netG.innerHTML = '';

  ART_WALLPAPERS.forEach(wp => {
    const b = document.createElement('button');
    b.className = 'wp-tile' + (wp.id === state.wallpaperId ? ' sel' : '');
    b.dataset.wp = wp.id;
    b.style.backgroundImage = wp.css;
    b.innerHTML = `<span class="wp-name">${escHtml(wp.name)}</span>`;
    b.addEventListener('click', () => {
      state.wallpaperId = wp.id;
      state.wallpaperLastChange = Date.now();
      saveState(); applyWallpaper();
      toastMsg(`Wallpaper: ${wp.name}`, '#8b5cf6');
    });
    artG.appendChild(b);
  });

  GRAD_WALLPAPERS.forEach(wp => {
    const b = document.createElement('button');
    b.className = 'wp-tile' + (wp.id === state.wallpaperId ? ' sel' : '');
    b.dataset.wp = wp.id;
    b.style.backgroundImage = wp.css;
    b.innerHTML = `<span class="wp-name">${escHtml(wp.name)}</span>`;
    b.addEventListener('click', () => {
      state.wallpaperId = wp.id;
      state.wallpaperLastChange = Date.now();
      saveState(); applyWallpaper();
      toastMsg(`Gradient: ${wp.name}`, '#8b5cf6');
    });
    gradG.appendChild(b);
  });

  const qTag = '1080p';
  getCurrentInternetBatch().forEach(wp => {
    const tile = document.createElement('div');
    tile.className = 'wp-tile' + (wp.id === state.wallpaperId ? ' sel' : '');
    tile.dataset.wp = wp.id;
    tile.style.backgroundImage = wp.fallback;
    tile.dataset.thumb = wp.thumb;
    tile.dataset.fb = wp.fallback;
    tile.innerHTML = `
      <span class="wp-badge">${qTag}</span>
      <button class="wp-dl-btn" aria-label="Download ${escHtml(wp.name)}" title="Download ${qTag}">↓</button>
      <span class="wp-name">${escHtml(wp.name)}</span>`;
    tile.addEventListener('click', () => {
      state.wallpaperId = wp.id;
      state.wallpaperLastChange = Date.now();
      saveState(); applyWallpaper();
      toastMsg(`Applied ${qTag}: ${wp.name}`, '#0A84FF');
    });
    tile.querySelector('.wp-dl-btn').addEventListener('click', ev => {
      ev.stopPropagation();
      downloadWallpaperFile(wp);
    });
    netG.appendChild(tile);
  });
}

function hydrateWpThumbs(){
  const tiles = Array.from(document.querySelectorAll('#onlineWpGrid .wp-tile[data-thumb]'));
  let i = 0;
  const next = () => {
    if(i >= tiles.length) return;
    const t = tiles[i++];
    const th = t.dataset.thumb, fb = t.dataset.fb || '';
    if(!th || t.dataset.thumbDone){ next(); return; }
    _preloadImage(th).then(ok => {
      if(ok){ t.style.backgroundImage = `url("${th}"), ${fb}`; t.dataset.thumbDone = '1'; }
      setTimeout(next, 60);   // one at a time so the UI thread never stalls
    });
  };
  next();
}
$('#nextWpBtn').addEventListener('click', () => rotateWallpaper(false));
$('#resetNetWpBtn').addEventListener('click', resetAndDownloadNewWallpapers);
document.querySelectorAll('[data-wpauto]').forEach(btn => {
  btn.addEventListener('click', () => {
    state.wallpaperAuto = btn.dataset.wpauto;
    state.wallpaperLastChange = Date.now();
    saveState(); applyWallpaper();
    const msg = { off:'Auto wallpaper OFF', hourly:'Wallpaper changes every hour', every_open:'Wallpaper changes every open' }[state.wallpaperAuto];
    toastMsg(msg, '#8b5cf6');
  });
});
document.querySelectorAll('[data-wpqual]').forEach(btn => {
  btn.addEventListener('click', () => {
    state.wallpaperQuality = btn.dataset.wpqual;
    saveState();
    renderWallpaperGrids(false);
    applyWallpaper();
    toastMsg(`Wallpaper quality: ${state.wallpaperQuality.toUpperCase()}`, '#0A84FF');
  });
});

/* ---------- THEME ---------- */
let _lastAppliedDark = null;
let _themeSwitchTimer = null;
function getSystemPrefersDark(){
  try{
    if(typeof window.LumenNative !== 'undefined' && typeof window.LumenNative.isSystemDarkMode === 'function'){
      return !!window.LumenNative.isSystemDarkMode();
    }
  }catch(_){}
  return !!(window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches);
}
function applyTheme(){
  const prefersDark = getSystemPrefersDark();
  const isDark = state.theme === 'dark' || (state.theme === 'auto' && prefersDark);
  if(_lastAppliedDark !== null && _lastAppliedDark !== isDark){
    screenEl.classList.add('theme-switching');
    clearTimeout(_themeSwitchTimer);
    _themeSwitchTimer = setTimeout(() => screenEl.classList.remove('theme-switching'), 280);
  }
  _lastAppliedDark = isDark;
  screenEl.classList.toggle('dark', isDark);

  if(typeof syncHomeUIs === 'function') syncHomeUIs();
  if($('#mPrivate')) $('#mPrivate').classList.toggle('on', !!state.privateMode);
  $('#mIncognito').classList.toggle('inc-on', !!activeIncognito);

  const _pb = $('#privateBanner'); if(_pb) _pb.classList.toggle('show', !!state.privateMode && !activeIncognito);
  const _ib = $('#incognitoBanner'); if(_ib) _ib.classList.toggle('show', !!activeIncognito);

  _setTxt($('#calmSavedLink'), `Saved · ${state.bookmarks.length}`);
  document.querySelectorAll('.theme-opt[data-theme]').forEach(btn => {
    btn.classList.toggle('active', btn.dataset.theme === state.theme);
  });
  applyUiStyle();
  applyWallpaper();
  const _nativeThemeVal = state.theme || (isDark ? 'dark' : 'light');
  if(window.__lastNativeThemeSent !== _nativeThemeVal && typeof window.LumenNative !== 'undefined' && typeof window.LumenNative.setAppTheme === 'function'){
    window.__lastNativeThemeSent = _nativeThemeVal;
    try{ window.LumenNative.setAppTheme(_nativeThemeVal); }catch(_){}
  }
}
window.onNativeSystemThemeChanged = function(){
  if(state.theme === 'auto') applyTheme();
};
if(window.matchMedia){
  try{
    window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', () => {
      if(state.theme === 'auto') applyTheme();
    });
  }catch(_){}
}

// Old qt*/bentoWeatherBtn listeners replaced by 4-UI bindings

/* ---------- PAGE ZOOM & ACCESSIBILITY ---------- */
function applyZoomSettings(){
  const z = Math.max(50, Math.min(200, Number(state.pageZoom) || 100));
  state.pageZoom = z;
  document.documentElement.style.setProperty('--page-zoom', String(z / 100));
  $('#setZoomVal').textContent = `${z}%`;
  $('#setZoomSlider').value = String(z);
  $('#menuZoomVal').textContent = `${z}%`;
  $('#menuZoomSlider').value = String(z);
  $('#swMenuZoom').dataset.on = String(!!state.showZoomInMenu);
  $('#swForceZoom').dataset.on = String(!!state.forceZoom);
  $('#menuZoomBar').classList.toggle('hidden', !state.showZoomInMenu);

  const vp = $('#viewportMeta');
  if(vp){
    vp.setAttribute('content', state.forceZoom
      ? 'width=device-width,initial-scale=1,maximum-scale=5,user-scalable=yes,viewport-fit=cover'
      : 'width=device-width,initial-scale=1,maximum-scale=1,viewport-fit=cover');
  }
}

$('#setZoomSlider').addEventListener('input', e => {
  state.pageZoom = Number(e.target.value);
  saveState(); applyZoomSettings();
});
$('#menuZoomSlider').addEventListener('input', e => {
  state.pageZoom = Number(e.target.value);
  saveState(); applyZoomSettings();
});
$('#setZoomReset').addEventListener('click', () => {
  state.pageZoom = 100;
  saveState(); applyZoomSettings();
  toastMsg('Zoom reset to 100%', '#0A84FF');
});
$('#mzReset').addEventListener('click', () => {
  state.pageZoom = 100;
  saveState(); applyZoomSettings();
  toastMsg('Zoom reset to 100%', '#0A84FF');
});
$('#swMenuZoom').addEventListener('click', () => {
  state.showZoomInMenu = !state.showZoomInMenu;
  saveState(); applyZoomSettings();
  toastMsg(state.showZoomInMenu ? 'Zoom shown in Main Menu' : 'Zoom hidden from Main Menu', '#0A84FF');
});
$('#swForceZoom').addEventListener('click', () => {
  state.forceZoom = !state.forceZoom;
  saveState(); applyZoomSettings();
  toastMsg(state.forceZoom ? 'Force Enable Zoom ON' : 'Force Enable Zoom OFF', '#8b5cf6');
});

/* ---------- BACKGROUND VIDEO / AUDIO PLAYER WITH NOTIFICATION CONTROL ---------- */
function startAmbientTone(freqs){
  try{
    if(!bgAudioCtx){
      const AC = window.AudioContext || window.webkitAudioContext;
      if(AC) bgAudioCtx = new AC();
    }
    if(!bgAudioCtx) return;
    if(bgAudioCtx.state === 'suspended') bgAudioCtx.resume();
    stopAmbientTone();
    bgGain = bgAudioCtx.createGain();
    bgGain.gain.value = 0.025;
    bgGain.connect(bgAudioCtx.destination);
    bgOscs = freqs.map((f, i) => {
      const osc = bgAudioCtx.createOscillator();
      osc.type = i % 2 === 0 ? 'sine' : 'triangle';
      osc.frequency.value = f;
      osc.connect(bgGain);
      osc.start();
      return osc;
    });
  }catch(_){}
}
function stopAmbientTone(){
  bgOscs.forEach(o => { try{ o.stop(); o.disconnect(); }catch(_){} });
  bgOscs = [];
  if(bgGain){ try{ bgGain.disconnect(); }catch(_){} bgGain = null; }
}
function updateMediaSession(){
  const tr = BG_TRACKS[bgTrackIdx];
  $('#mnTitle').textContent = tr.title;
  $('#mnSub').textContent = tr.sub;
  $('#mediaNotif').classList.toggle('show', bgActive);
  $('#mediaNotif').classList.toggle('paused', !bgPlaying);
  if($('#mBgAudio')) $('#mBgAudio').classList.toggle('on', !!state.bgPlay);
  $('#mnPlayIco').innerHTML = bgPlaying
    ? '<path d="M6 5h4v14H6zm8 0h4v14h-4z"/>'
    : '<path d="M8 5v14l11-7z"/>';

  if('mediaSession' in navigator){
    try{
      navigator.mediaSession.metadata = new MediaMetadata({
        title: tr.title,
        artist: tr.sub,
        album: 'Smart Browser'
      });
      navigator.mediaSession.playbackState = bgPlaying ? 'playing' : 'paused';
      navigator.mediaSession.setActionHandler('play', () => playBgTrack(bgTrackIdx));
      navigator.mediaSession.setActionHandler('pause', () => pauseBgTrack());
      navigator.mediaSession.setActionHandler('previoustrack', () => playBgTrack((bgTrackIdx - 1 + BG_TRACKS.length) % BG_TRACKS.length));
      navigator.mediaSession.setActionHandler('nexttrack', () => playBgTrack((bgTrackIdx + 1) % BG_TRACKS.length));
    }catch(_){}
  }
}
function playBgTrack(){ return; /* Fake preset synth removed */
  bgTrackIdx = idx;
  bgActive = true;
  bgPlaying = true;
  startAmbientTone(BG_TRACKS[bgTrackIdx].freqs);
  clearInterval(bgProgTimer);
  bgProgTimer = setInterval(() => {
    if(!bgPlaying) return;
    bgProgress = (bgProgress + 2) % 100;
    $('#mnProgFill').style.width = `${bgProgress}%`;
  }, 500);
  updateMediaSession();
}
function pauseBgTrack(){
  bgPlaying = false;
  stopAmbientTone();
  updateMediaSession();
}
function stopBgTrack(){
  bgPlaying = false;
  bgActive = false;
  bgProgress = 0;
  $('#mnProgFill').style.width = '0%';
  clearInterval(bgProgTimer);
  stopAmbientTone();
  updateMediaSession();
}

$('#mnPlayPause').addEventListener('click', () => {
  if(typeof window.LumenNative !== 'undefined' && window.LumenNative.controlLiveMedia && currentEntry().type !== 'home'){
    try{ window.LumenNative.controlLiveMedia('playpause'); }catch(_){}
  }
  bgPlaying ? pauseBgTrack() : playBgTrack(bgTrackIdx);
});
$('#mnPrev').addEventListener('click', () => {
  if(typeof window.LumenNative !== 'undefined' && window.LumenNative.controlLiveMedia && currentEntry().type !== 'home'){
    try{ window.LumenNative.controlLiveMedia('prev'); }catch(_){}
  }
  playBgTrack((bgTrackIdx - 1 + BG_TRACKS.length) % BG_TRACKS.length);
});
$('#mnNext').addEventListener('click', () => {
  if(typeof window.LumenNative !== 'undefined' && window.LumenNative.controlLiveMedia && currentEntry().type !== 'home'){
    try{ window.LumenNative.controlLiveMedia('next'); }catch(_){}
  }
  playBgTrack((bgTrackIdx + 1) % BG_TRACKS.length);
});
$('#mnClose').addEventListener('click', () => {
  if(typeof window.LumenNative !== 'undefined' && window.LumenNative.controlLiveMedia){
    try{ window.LumenNative.controlLiveMedia('stop'); }catch(_){}
  }
  stopBgTrack();
  toastMsg('Background playback stopped');
});
$('#swBgPlay').addEventListener('click', () => {
  state.bgPlay = !state.bgPlay;
  saveState();
  $('#swBgPlay').dataset.on = String(state.bgPlay);
  if($('#mBgAudio')) $('#mBgAudio').classList.toggle('on', state.bgPlay);
  if(typeof window.LumenNative !== 'undefined' && window.LumenNative.setBgPlay){
    try{ window.LumenNative.setBgPlay(state.bgPlay); }catch(_){}
  }
  toastMsg(state.bgPlay ? 'Background Play ON' : 'Background Play OFF', '#ec4899');
});
document.addEventListener('visibilitychange', () => {
  if(document.hidden && !state.bgPlay && bgPlaying) pauseBgTrack();
});

/* ---------- SECURE DNS SETTINGS ---------- */
function renderDnsSheet(){
  const list = $('#dnsList');
  list.innerHTML = '';
  const badges = {
    off:           { txt: '✕',  bg: 'linear-gradient(145deg,#94a3b8,#64748b)', fg: '#fff' },
    google:        { txt: '8.8', bg: 'linear-gradient(145deg,#3b82f6,#1d4ed8)', fg: '#fff' },
    cloudflare:    { txt: '1.1', bg: 'linear-gradient(145deg,#f97316,#ea580c)', fg: '#fff' },
    cleanbrowsing: { txt: 'CB',  bg: 'linear-gradient(145deg,#10b981,#047857)', fg: '#fff' },
    opendns:       { txt: 'OD',  bg: 'linear-gradient(145deg,#f59e0b,#d97706)', fg: '#fff' }
  };
  DNS_PRESETS.forEach(d => {
    const b = document.createElement('button');
    const st = badges[d.id] || { txt: 'DNS', bg: 'linear-gradient(145deg,#0ea5e9,#0284c7)', fg: '#fff' };
    b.className = 'engine-item' + (state.dnsMode === d.id ? ' sel' : '');
    b.innerHTML = `
      <span class="eng-logo" style="background:${st.bg};color:${st.fg}">${st.txt}</span>
      <span class="eng-txt"><span class="eng-name">${escHtml(d.name)}</span><span class="eng-hint">${escHtml(d.hint)}</span></span>
      <svg class="check" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12.5l4.5 4.5L19 7"/></svg>`;
    b.addEventListener('click', () => {
      state.dnsMode = d.id;
      saveState();
      renderDnsSheet();
      updateWidgets();
      if(typeof window.LumenNative !== 'undefined' && window.LumenNative.setAppDns){
        try{ window.LumenNative.setAppDns(d.url || '', d.name); }catch(_){}
      }
      toastMsg(d.id === 'off' ? 'App-Only DNS turned OFF' : `App-Only DoH: ${d.name}`, d.id === 'off' ? '#FF9500' : '#0A84FF');
    });
    list.appendChild(b);
  });

  if(state.customDns){
    const cb = document.createElement('button');
    cb.className = 'engine-item' + (state.dnsMode === 'custom' ? ' sel' : '');
    cb.innerHTML = `
      <span class="eng-logo" style="background:linear-gradient(145deg,#a855f7,#7c3aed);color:#fff">⚙</span>
      <span class="eng-txt"><span class="eng-name">Custom DNS</span><span class="eng-hint">${escHtml(state.customDns)}</span></span>
      <svg class="check" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12.5l4.5 4.5L19 7"/></svg>`;
    cb.addEventListener('click', () => {
      state.dnsMode = 'custom';
      saveState(); renderDnsSheet(); updateWidgets();
      toastMsg(`Custom DNS active`, '#8b5cf6');
    });
    list.appendChild(cb);
  }
  $('#customDnsInput').value = state.customDns || '';
  const activeLbl = getActiveDnsLabel();
  $('#setDnsName').textContent = activeLbl;
  const dnsOn = state.dnsMode !== 'off';
  const heroTitle = $('#dnsHeroTitle'); if(heroTitle) heroTitle.textContent = activeLbl;
  const heroState = $('#dnsHeroState'); if(heroState) heroState.textContent = dnsOn ? 'Protected · Encrypted' : 'Standard Network';
  const heroDot = $('#dnsLiveDot'); if(heroDot) heroDot.classList.toggle('on', dnsOn);
  const protoTag = $('#dnsProtoTag'); if(protoTag) protoTag.textContent = dnsOn ? 'DoH' : 'STD';
  const heroBox = $('#dnsHero'); if(heroBox) heroBox.classList.toggle('active-dns', dnsOn);
  const qtDns = $('#qtDns'); if(qtDns) qtDns.classList.toggle('on', dnsOn);
  const h3Dns = $('#h3DnsBtn'); if(h3Dns) h3Dns.classList.toggle('on', dnsOn);
}

const openAndroidDnsBtn = $('#openAndroidDnsBtn');
if(openAndroidDnsBtn){
  openAndroidDnsBtn.addEventListener('click', () => {
    if(typeof window.LumenNative !== 'undefined'){
      try{ window.LumenNative.openSystemDnsSettings(); }catch(_){}
    } else {
      toastMsg('Available in Android APK (Settings → Network → Private DNS)', '#0A84FF');
    }
  });
}
$('#saveCustomDnsBtn').addEventListener('click', () => {
  const val = $('#customDnsInput').value.trim();
  if(!val){ toastMsg('Enter a DoH URL or DNS address', '#FF9500'); return; }
  const dohUrl = val.startsWith('https://') ? val : ('https://' + val + (val.includes('/') ? '' : '/dns-query'));
  state.customDns = dohUrl;
  state.dnsMode = 'custom';
  saveState();
  renderDnsSheet();
  updateWidgets();
  if(typeof window.LumenNative !== 'undefined' && window.LumenNative.setAppDns){
    try{ window.LumenNative.setAppDns(dohUrl, 'Custom DoH'); }catch(_){}
  }
  toastMsg('App-Only Custom DoH activated', '#8b5cf6');
});

/* ---------- FREE LIVE WEATHER (SMART CITY + STATE GEOCODING) ---------- */
var WMO_MAP = {
  0:['Clear Sky','☀️'], 1:['Mainly Clear','🌤️'], 2:['Partly Cloudy','⛅'], 3:['Overcast','☁️'],
  45:['Foggy','🌫️'], 48:['Rime Fog','🌫️'],
  51:['Light Drizzle','🌦️'], 53:['Drizzle','🌦️'], 55:['Dense Drizzle','🌧️'],
  61:['Light Rain','🌦️'], 63:['Rain','🌧️'], 65:['Heavy Rain','🌧️'],
  71:['Light Snow','🌨️'], 73:['Snow','❄️'], 75:['Heavy Snow','❄️'],
  80:['Rain Showers','🌦️'], 81:['Showers','🌧️'], 82:['Heavy Showers','⛈️'],
  95:['Thunderstorm','⛈️'], 96:['Storm & Hail','⛈️'], 99:['Severe Storm','⛈️']
};
function fmtTemp(c){
  if(c === null || c === undefined || Number.isNaN(c)) return '--°';
  const v = state.weather.unit === 'F' ? Math.round((c * 9/5) + 32) : Math.round(c);
  return `${v}°`;
}
function renderWeatherUI(){
  const w = state.weather || defaultState.weather;
  const [cond, ico] = (WMO_MAP && WMO_MAP[w.code]) || ['Partly Cloudy','⛅'];
  if(typeof syncHomeUIs === 'function') syncHomeUIs();

  const fullTitle = w.region ? `${w.city}, ${w.region}` : w.city;
  $('#wxSheetTitle').textContent = `${w.city} Weather`;
  $('#wxUnitBtn').textContent = w.unit === 'C' ? 'Switch to °F' : 'Switch to °C';
  $('#wxHeroTemp').textContent = fmtTemp(w.tempC);
  $('#wxHeroCond').textContent = w.tempC !== null
    ? `${cond} · H:${fmtTemp(w.highC)} L:${fmtTemp(w.lowC)}${w.region ? ' · ' + w.region : ''}`
    : `${fullTitle} · Tap refresh`;
  $('#wxHeroIcon').textContent = ico;
  $('#wxFeels').textContent = fmtTemp(w.feelsC);
  $('#wxHum').textContent = w.humidity !== null ? `${w.humidity}%` : '--%';
  $('#wxWind').textContent = w.windKmh !== null ? `${w.windKmh} km/h` : '-- km/h';
  $('#wxUpdated').textContent = w.updatedAt
    ? `Updated ${w.updatedAt} · Open-Meteo (Free)`
    : 'Powered by Open-Meteo (100% Free, No API Key)';
}

async function fetchWithTimeout(url, timeoutMs = 6000){
  if(typeof AbortController === 'undefined') return fetch(url);
  const ctrl = new AbortController();
  const timer = setTimeout(() => ctrl.abort(), timeoutMs);
  try{
    return await fetch(url, { signal: ctrl.signal });
  } finally {
    clearTimeout(timer);
  }
}

async function fetchLiveWeather(lat, lon, cityName, showToast=false, regionName=''){
  if(navigator.onLine === false){
    renderWeatherUI();
    if(showToast) toastMsg('Offline — showing last saved weather', '#FF9500');
    return;
  }
  try{
    _setTxt($('#h1WxCond'), 'Updating…'); _setTxt($('#h2WxMeta'), 'Updating…'); _setTxt($('#h4WxCond'), 'Updating…');
    const url = `https://api.open-meteo.com/v1/forecast?latitude=${encodeURIComponent(lat)}&longitude=${encodeURIComponent(lon)}&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m&daily=temperature_2m_max,temperature_2m_min&timezone=auto`;
    const res = await fetchWithTimeout(url, 6000);
    if(!res.ok) throw new Error('Weather API error');
    const data = await res.json();
    const cur = data.current || {};
    const daily = data.daily || {};
    state.weather = Object.assign({}, state.weather, {
      city: cityName || state.weather.city,
      region: regionName !== undefined ? regionName : state.weather.region,
      lat, lon,
      tempC: typeof cur.temperature_2m === 'number' ? cur.temperature_2m : null,
      feelsC: typeof cur.apparent_temperature === 'number' ? cur.apparent_temperature : null,
      humidity: typeof cur.relative_humidity_2m === 'number' ? Math.round(cur.relative_humidity_2m) : null,
      windKmh: typeof cur.wind_speed_10m === 'number' ? Math.round(cur.wind_speed_10m) : null,
      code: typeof cur.weather_code === 'number' ? cur.weather_code : 2,
      highC: Array.isArray(daily.temperature_2m_max) ? daily.temperature_2m_max[0] : null,
      lowC: Array.isArray(daily.temperature_2m_min) ? daily.temperature_2m_min[0] : null,
      updatedAt: new Date().toLocaleTimeString([], { hour:'2-digit', minute:'2-digit' })
    });
    saveState();
    renderWeatherUI();
    if(typeof syncNeoWidgets === 'function') syncNeoWidgets();
    if(showToast) toastMsg(`Weather: ${state.weather.city}${regionName ? ', ' + regionName : ''}`, '#0A84FF');
  }catch(_){
    renderWeatherUI();
    if(showToast) toastMsg('Offline — showing last saved weather', '#FF9500');
  }
}

async function queryOpenMeteoGeo(name, count=10){
  if(navigator.onLine === false) return [];
  try{
    const geoUrl = `https://geocoding-api.open-meteo.com/v1/search?name=${encodeURIComponent(name)}&count=${count}&language=en&format=json`;
    const res = await fetchWithTimeout(geoUrl, 5000);
    if(!res.ok) return [];
    const data = await res.json();
    return Array.isArray(data.results) ? data.results : [];
  }catch(_){
    return [];
  }
}

function pickBestGeoMatch(results, filterTokens){
  if(!results.length) return null;
  if(!filterTokens.length) return results[0];
  let best = results[0];
  let bestScore = -1;
  results.forEach(r => {
    const haystack = [r.name, r.admin1, r.admin2, r.admin3, r.country, r.country_code]
      .filter(Boolean).join(' ').toLowerCase();
    let score = 0;
    filterTokens.forEach(tok => { if(haystack.includes(tok)) score += 3; });
    if(score > bestScore){ bestScore = score; best = r; }
  });
  return best;
}

async function queryPhotonGeo(q, limit=8){
  if(navigator.onLine === false) return [];
  try{
    const url = `https://photon.komoot.io/api/?q=${encodeURIComponent(q)}&limit=${limit}&lang=en`;
    const res = await fetchWithTimeout(url, 5000);
    if(!res.ok) return [];
    const data = await res.json();
    const feats = Array.isArray(data.features) ? data.features : [];
    return feats.map(f => {
      const p = f.properties || {};
      const coords = (f.geometry && f.geometry.coordinates) || [];
      const lon = coords[0], lat = coords[1];
      const name = p.name || p.city || p.town || p.village || p.county || '';
      const subParts = [p.locality, p.district, p.county, p.city, p.state, p.country]
        .filter(Boolean)
        .filter((v, i, arr) => v !== name && arr.indexOf(v) === i);
      return { name, sub: subParts.join(', '), lat, lon };
    }).filter(x => x.name && typeof x.lat === 'number' && typeof x.lon === 'number');
  }catch(_){
    return [];
  }
}

let wxDebounceTimer = null;
let wxSearchSeq = 0;

async function searchWeatherSuggestions(){
  const raw = $('#wxCityInput').value.trim();
  const listEl = $('#wxResultsList');
  if(raw.length < 2){
    listEl.classList.remove('show');
    listEl.innerHTML = '';
    return;
  }
  if(navigator.onLine === false){
    listEl.innerHTML = '<div class="wx-res-state">Offline — connect to search locations</div>';
    listEl.classList.add('show');
    return;
  }
  const seq = ++wxSearchSeq;
  listEl.innerHTML = '<div class="wx-res-state">Searching locations…</div>';
  listEl.classList.add('show');

  try{
    const [photonRes, meteoRaw] = await Promise.all([
      queryPhotonGeo(raw, 8),
      queryOpenMeteoGeo(raw, 6)
    ]);
    if(seq !== wxSearchSeq) return;

    const meteoRes = meteoRaw.map(r => ({
      name: r.name,
      sub: [r.admin3, r.admin2, r.admin1, r.country].filter(Boolean).filter((v, i, a) => v !== r.name && a.indexOf(v) === i).join(', '),
      lat: r.latitude,
      lon: r.longitude
    }));

    const combined = [];
    const seen = new Set();
    [...photonRes, ...meteoRes].forEach(item => {
      const key = `${item.name.toLowerCase()}|${item.lat.toFixed(1)}|${item.lon.toFixed(1)}`;
      if(!seen.has(key)){
        seen.add(key);
        combined.push(item);
      }
    });

    if(!combined.length){
      listEl.innerHTML = '<div class="wx-res-state">No location found — try another spelling</div>';
      return;
    }

    listEl.innerHTML = '';
    combined.slice(0, 10).forEach(loc => {
      const row = document.createElement('button');
      row.className = 'wx-res-item';
      row.innerHTML = `
        <span class="wx-pin"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linejoin="round"><path d="M12 21s7-6.2 7-11a7 7 0 1 0-14 0c0 4.8 7 11 7 11z"/><circle cx="12" cy="10" r="2.5"/></svg></span>
        <span class="wx-res-txt"><b>${escHtml(loc.name)}</b><span>${escHtml(loc.sub || 'Location')}</span></span>`;
      row.addEventListener('click', async () => {
        listEl.classList.remove('show');
        listEl.innerHTML = '';
        $('#wxCityInput').value = '';
        await fetchLiveWeather(loc.lat, loc.lon, loc.name, true, loc.sub);
      });
      listEl.appendChild(row);
    });
  }catch(_){
    if(seq === wxSearchSeq){
      listEl.innerHTML = '<div class="wx-res-state">Could not reach location service</div>';
    }
  }
}

$('#wxCityInput').addEventListener('input', () => {
  clearTimeout(wxDebounceTimer);
  wxDebounceTimer = setTimeout(searchWeatherSuggestions, 350);
});
$('#wxSearchBtn').addEventListener('click', searchWeatherSuggestions);
$('#wxCityInput').addEventListener('keydown', e => { if(e.key === 'Enter'){ clearTimeout(wxDebounceTimer); searchWeatherSuggestions(); } });
$('#wxRefreshBtn').addEventListener('click', () => {
  fetchLiveWeather(state.weather.lat, state.weather.lon, state.weather.city, true, state.weather.region);
});
$('#wxUnitBtn').addEventListener('click', () => {
  state.weather.unit = state.weather.unit === 'C' ? 'F' : 'C';
  saveState(); renderWeatherUI();
  toastMsg(`Switched to °${state.weather.unit}`, '#0A84FF');
});
$('#wxGpsBtn').addEventListener('click', () => {
  if(!navigator.geolocation){ toastMsg('GPS not available here', '#FF9500'); return; }
  toastMsg('Detecting location…', '#0A84FF');
  navigator.geolocation.getCurrentPosition(
    pos => fetchLiveWeather(pos.coords.latitude, pos.coords.longitude, 'My Location', true, 'GPS'),
    () => toastMsg('Location permission denied — search city instead', '#FF9500'),
    { timeout: 8000 }
  );
});

/* ---------- RENDER ENGINES (SHEET + CALMLY PILL BAR) ---------- */
function renderEngines(){
  const all = getAllEngines();
  engineList.innerHTML = '';
  const calmBar = $('#calmEnginesBar');
  calmBar.innerHTML = '';

  all.forEach(e => {
    // Sheet row
    const b = document.createElement('div');
    b.className = 'engine-item' + (e.id === state.engineId ? ' sel' : '');
    b.innerHTML = `
      <span class="eng-logo">${e.svg}</span>
      <span class="eng-txt"><span class="eng-name">${escHtml(e.name)}</span><span class="eng-hint">${escHtml(e.hint)}</span></span>
      ${e.isCustom ? `<button class="icon-del" data-del-eng="${escHtml(e.id)}" aria-label="Delete custom engine">×</button>` : ''}
      <svg class="check" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12.5l4.5 4.5L19 7"/></svg>`;
    b.addEventListener('click', () => selectEngine(e.id));
    const del = b.querySelector('[data-del-eng]');
    if(del){
      del.addEventListener('click', ev => {
        ev.stopPropagation();
        state.customEngines = state.customEngines.filter(x => x.id !== e.id);
        if(state.engineId === e.id) state.engineId = 'google';
        saveState(); renderEngines();
        toastMsg(`Removed ${e.name}`);
      });
    }
    engineList.appendChild(b);

    // Calmly UI horizontal engine pill
    const pill = document.createElement('button');
    pill.className = 'ce-pill' + (e.id === state.engineId ? ' active' : '');
    pill.innerHTML = `${e.svg}<span>${escHtml(e.name)}</span>`;
    pill.addEventListener('click', () => selectEngine(e.id));
    calmBar.appendChild(pill);
  });

  const cur = getActiveEngine();
  engineBtn.innerHTML = cur.svg;
  $('#setEngineName').textContent = cur.name;
  $('#setEngineIco').innerHTML = `<div style="width:24px;height:24px;background:#fff;border-radius:7px;display:grid;place-items:center;padding:2px">${cur.svg}</div>`;
  if(currentEntry().type === 'home'){
    omni.placeholder = `Search ${cur.name} or enter website`;
    if(calmOmni) calmOmni.placeholder = `Search ${cur.name} or enter website name`;
    const h4o = $('#h4Omni'); if(h4o) h4o.placeholder = `Search ${cur.name}, news, or URL`;
  }
}

function selectEngine(id){
  state.engineId = id;
  saveState();
  renderEngines();
  closeSheets();
  const cur = getActiveEngine();
  toastMsg(`Search engine: ${cur.name}`, cur.color);
  const entry = currentEntry();
  if(entry.type === 'search' && entry.query){
    entry.engineId = id;
    entry.url = buildSearchUrl(cur, entry.query);
    entry.domain = cur.domain;
    renderActiveTab();
  }
}

$('#addCustomEngBtn').addEventListener('click', () => {
  const name = $('#customEngName').value.trim();
  let tpl = $('#customEngUrl').value.trim();
  if(!name || !tpl){ toastMsg('Enter engine name and search URL', '#FF9500'); return; }
  if(!/^https?:\/\//i.test(tpl)) tpl = 'https://' + tpl;
  const domain = tpl.replace(/^https?:\/\//i,'').split('/')[0].replace(/^www\./,'');
  const palette = ['#0A84FF','#8b5cf6','#ec4899','#10b981','#f59e0b'];
  const id = 'ce_' + Date.now();
  state.customEngines.push({
    id, name: name.slice(0, 22), template: tpl, domain,
    color: palette[state.customEngines.length % palette.length]
  });
  state.engineId = id;
  $('#customEngName').value = '';
  $('#customEngUrl').value = '';
  saveState(); renderEngines();
  closeSheets();
  toastMsg(`Added & selected ${name}`, '#0A84FF');
});

/* ---------- RENDER QUICK LINKS + LONG-PRESS EDIT / DELETE ---------- */
function getMaxShortcutsForUi(){
  return 8;
}
function extractDomain(url){
  return String(url || '').replace(/^https?:\/\//i, '').split('/')[0].replace(/^www\./, '') || 'google.com';
}
function getFallbackIconHtml(ql){
  if(BRAND_ICONS[ql.icon]) return BRAND_ICONS[ql.icon];
  return `<span class="qi-letter" style="color:${escHtml(ql.color || '#0A84FF')}">${escHtml((ql.name || 'W').charAt(0).toUpperCase())}</span>`;
}
function openShortcutEditor(ql){
  editingQlId = ql.id;
  $('#editQlName').value = ql.name;
  $('#editQlUrl').value = ql.url;
  openSheet('shortcutSheet');
}

let _lastQlSig = '';
function renderQuickLinks(force){
  const ui = normalizeUiStyle(state.uiStyle);
  const maxAllowed = ui === 'home' ? 9 : getMaxShortcutsForUi();
  const visibleLinks = state.quickLinks.slice(0, maxAllowed);
  const qlSig = ui + '|' + maxAllowed + '|' + (navigator.onLine === false ? 0 : 1) + '|' + visibleLinks.map(q => q.id + ':' + q.name + ':' + q.url + ':' + (q.icon||'') + ':' + (q.color||'')).join(',');

  if(ui === 'media'){
    const strip = $('#qlStripMedia');
    if(!strip) return;
    if(!force && _lastQlSig === qlSig && strip.childElementCount > 0) return;
    _lastQlSig = qlSig;
    const frag = document.createDocumentFragment();
    const addPill = document.createElement('button');
    addPill.type = 'button';
    addPill.className = 'lg-app-pill';
    addPill.innerHTML = '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="var(--blue)" stroke-width="2.4" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg><span>Add App</span>';
    addPill.addEventListener('click', () => {
      $('#homeAddQlName').value = '';
      $('#homeAddQlUrl').value = '';
      openSheet('addShortcutSheet');
      setTimeout(() => $('#homeAddQlName').focus(), 220);
    });
    frag.appendChild(addPill);

    visibleLinks.forEach(ql => {
      const pill = document.createElement('button');
      pill.type = 'button';
      pill.className = 'lg-app-pill';
      pill.title = `${ql.name} — Hold to edit`;
      const dot = document.createElement('span');
      dot.className = 'lg-pill-dot';
      dot.style.background = ql.color || '#0A84FF';
      dot.textContent = (ql.name || '?')[0].toUpperCase();
      pill.appendChild(dot);
      pill.appendChild(document.createTextNode(ql.name));
      let pt = null, lp = false;
      const sp = () => { lp = false; pt = setTimeout(() => { lp = true; openShortcutEditor(ql); }, 480); };
      const cp = () => clearTimeout(pt);
      pill.addEventListener('pointerdown', sp);
      pill.addEventListener('pointerup', cp);
      pill.addEventListener('pointerleave', cp);
      pill.addEventListener('pointercancel', cp);
      pill.addEventListener('contextmenu', ev => { ev.preventDefault(); cp(); openShortcutEditor(ql); });
      pill.addEventListener('click', () => { if(!lp) navigateTo(ql.url); });
      frag.appendChild(pill);
    });
    strip.innerHTML = '';
    strip.appendChild(frag);
    return;
  }

  const gridId = ui === 'home' ? '#qlGridHome' : (ui === 'bento' ? '#qlGridBento' : '#qlGridShield');
  const grid = $(gridId);
  if(!grid) return;
  if(!force && _lastQlSig === qlSig && grid.childElementCount > 0) return;
  _lastQlSig = qlSig;
  const frag = document.createDocumentFragment();

  const makeAddBtn = () => {
    const addBtn = document.createElement('button');
    addBtn.type = 'button';
    addBtn.className = 'ql ql-add';
    addBtn.title = 'Add quick shortcut';
    addBtn.innerHTML = `<span class="qi"><svg width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg></span>Add`;
    addBtn.addEventListener('click', () => {
      $('#homeAddQlName').value = '';
      $('#homeAddQlUrl').value = '';
      openSheet('addShortcutSheet');
      setTimeout(() => $('#homeAddQlName').focus(), 220);
    });
    return addBtn;
  };

  if(ui === 'home') frag.appendChild(makeAddBtn());

  visibleLinks.forEach(ql => {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'ql';
    btn.title = `${ql.name} — Hold to edit or delete`;
    const qi = document.createElement('span');
    qi.className = 'qi';
    qi.style.setProperty('--c', ql.color || '#0A84FF');

    if(ql.icon && BRAND_ICONS[ql.icon]){
      qi.dataset.brand = ql.icon;
      qi.innerHTML = BRAND_ICONS[ql.icon];
    } else if(navigator.onLine === false){
      qi.innerHTML = getFallbackIconHtml(ql);
    } else {
      const dom = extractDomain(ql.url);
      const img = document.createElement('img');
      img.className = 'qi-img';
      img.alt = ql.name;
      img.loading = 'lazy';
      img.src = `https://www.google.com/s2/favicons?domain=${encodeURIComponent(dom)}&sz=128`;
      img.onerror = () => { qi.innerHTML = getFallbackIconHtml(ql); };
      qi.appendChild(img);
    }

    btn.appendChild(qi);
    btn.appendChild(document.createTextNode(ql.name));

    let pressTimer = null;
    let longPressed = false;
    const startPress = () => {
      longPressed = false;
      pressTimer = setTimeout(() => {
        longPressed = true;
        if(navigator.vibrate) try{ navigator.vibrate(25); }catch(_){}
        openShortcutEditor(ql);
      }, 480);
    };
    const cancelPress = () => clearTimeout(pressTimer);

    btn.addEventListener('pointerdown', startPress);
    btn.addEventListener('pointerup', cancelPress);
    btn.addEventListener('pointerleave', cancelPress);
    btn.addEventListener('pointercancel', cancelPress);
    btn.addEventListener('contextmenu', ev => {
      ev.preventDefault();
      cancelPress();
      openShortcutEditor(ql);
    });
    btn.addEventListener('click', () => {
      if(longPressed) return;
      navigateTo(ql.url);
    });
    frag.appendChild(btn);
  });

  if(ui !== 'home' && visibleLinks.length < maxAllowed){
    frag.appendChild(makeAddBtn());
  }
  grid.innerHTML = '';
  grid.appendChild(frag);
}

$('#saveQlBtn').addEventListener('click', () => {
  const ql = state.quickLinks.find(x => x.id === editingQlId);
  if(!ql) return;
  const name = $('#editQlName').value.trim();
  let url = $('#editQlUrl').value.trim();
  if(!name || !url){ toastMsg('Name and URL required', '#FF9500'); return; }
  if(!/^https?:\/\//i.test(url)) url = 'https://' + url;
  ql.name = name.slice(0, 12);
  ql.url = url;
  ql.desc = url;
  saveState(); renderQuickLinks(); closeSheets();
  toastMsg(`Updated ${ql.name}`, '#0A84FF');
});

$('#deleteQlBtn').addEventListener('click', () => {
  const ql = state.quickLinks.find(x => x.id === editingQlId);
  state.quickLinks = state.quickLinks.filter(x => x.id !== editingQlId);
  saveState(); renderQuickLinks(); closeSheets();
  toastMsg(ql ? `Deleted ${ql.name}` : 'Shortcut deleted', '#FF3B30');
});

/* ---------- AD BLOCKER ---------- */
function updateAdblockUI(){
  const on = state.adblock;
  ['#adSwitch','#adSwitch2','#adSwitch3'].forEach(sel => {
    const el = $(sel);
    if(el) el.dataset.on = String(on);
  });
  $('#swTrackers').dataset.on = String(state.blockTrackers);
  $('#swPopups').dataset.on = String(state.blockPopups);
  $('#swBgPlay').dataset.on = String(state.bgPlay);

  const _aci = $('#adCardIco'); if(_aci) _aci.classList.toggle('off', !on);
  $('#menuAdIco').classList.toggle('off', !on);
  $('#shieldMainIco').classList.toggle('off', !on);

  _setTxt($('#adCardTitle'), on ? 'Ad-blocking on' : 'Ad-blocking off');
  _setTxt($('#adStat'), on ? `${state.blocked} ads & trackers blocked` : 'Protection paused · Ads visible');
  $('#menuAdSub').textContent = on
    ? 'Block ads & trackers everywhere'
    : 'Paused — tap to re-enable';

  $('#shAds').textContent = state.blocked;
  $('#shTrackers').textContent = state.trackersBlocked;
  $('#shData').textContent = `${state.dataSavedMB.toFixed(1)} MB`;

  const pShield = $('#pageShieldBtn');
  if(pShield) pShield.classList.toggle('off', !on);
  updateWidgets();
}

function setAdblock(on, silent=false){
  state.adblock = on;
  saveState();
  updateAdblockUI();
  if(currentEntry().type !== 'home') renderActiveTab(false);
  if(!silent){
    toastMsg(on ? 'Ad-blocking enabled' : 'Ad-blocking paused — Ads visible', on ? '#34C759' : '#FF9500');
  }
}

['#adSwitch','#adSwitch2','#adSwitch3','#h3AdSwitch'].forEach(sel => {
  const el = $(sel);
  if(el) el.addEventListener('click', ev => { ev.stopPropagation(); setAdblock(!state.adblock); });
});
$('#swTrackers').addEventListener('click', () => {
  state.blockTrackers = !state.blockTrackers;
  saveState(); updateAdblockUI();
  toastMsg(state.blockTrackers ? 'Tracker blocking ON' : 'Tracker blocking OFF');
});
$('#swPopups').addEventListener('click', () => {
  state.blockPopups = !state.blockPopups;
  saveState(); updateAdblockUI();
  toastMsg(state.blockPopups ? 'Cookie pop-up blocker ON' : 'Cookie pop-up blocker OFF');
});
$('#resetShieldStatsBtn').addEventListener('click', () => {
  state.blocked = 0; state.trackersBlocked = 0; state.dataSavedMB = 0;
  saveState(); updateAdblockUI();
  toastMsg('Ad Shield stats reset');
});

/* ---------- NAVIGATION & PAGE ENGINE ---------- */
function isLikelyUrl(input){
  return /^(https?:\/\/)?([a-z0-9-]+\.)+[a-z]{2,}(\/.*)?$/i.test(input.trim());
}

function navigateTo(rawInput, customTitle=null, qlMeta=null){
  const q = rawInput.trim();
  if(!q) return;
  closeFind();
  suggestions.classList.remove('show');
  omni.blur();
  calmOmni.blur();

  const tab = activeTab();
  const eng = getActiveEngine();
  let entry;

  if(isLikelyUrl(q)){
    const fullUrl = /^https?:\/\//i.test(q) ? q : `https://${q}`;
    let domain = q.replace(/^https?:\/\//i,'').split('/')[0].replace(/^www\./,'');
    entry = {
      type: 'site',
      title: customTitle || domain.charAt(0).toUpperCase() + domain.slice(1),
      url: fullUrl,
      domain,
      qlId: qlMeta ? qlMeta.id : null,
      desc: qlMeta ? qlMeta.desc : `Fast, secure mobile web view for ${domain}`
    };
  } else {
    entry = {
      type: 'search',
      query: q,
      title: `${q} — ${eng.name}`,
      url: buildSearchUrl(eng, q),
      domain: eng.domain,
      engineId: eng.id
    };
  }

  tab.history = tab.history.slice(0, tab.index + 1);
  tab.history.push(entry);
  tab.index = tab.history.length - 1;

  if(!activeIncognito && !state.privateMode && (state.dontSaveHistory === false)){
    state.history.unshift({
      title: entry.title,
      url: entry.url,
      domain: entry.domain,
      time: new Date().toLocaleTimeString([], { hour:'2-digit', minute:'2-digit' })
    });
    if(state.history.length > 50) state.history.pop();
  }

  if(!activeIncognito && entry.domain){
    if(!state.siteVisits) state.siteVisits = {};
    if(!state.siteStorageKB) state.siteStorageKB = {};
    state.siteVisits[entry.domain] = new Date().toLocaleDateString([], { month:'short', day:'numeric' }) + ' · ' + new Date().toLocaleTimeString([], { hour:'2-digit', minute:'2-digit' });
    state.siteStorageKB[entry.domain] = (state.siteStorageKB[entry.domain] || 0) + (state.sitePerms && state.sitePerms.cookies === 'allow' ? 24 : 0);
  }

  if(typeof window.LumenNative === 'undefined'){
    const adsOnPage = entry.type === 'search' ? 2 : 3;
    const trkOnPage = (state.adblock && state.blockTrackers) ? 2 : 0;
    currentPageAds = state.adblock ? (adsOnPage + trkOnPage) : 0;
    if(state.adblock && !activeIncognito){
      state.blocked += (adsOnPage + trkOnPage);
      state.trackersBlocked += trkOnPage;
      state.dataSavedMB = +(state.dataSavedMB + 0.2).toFixed(1);
      setTimeout(() => toastMsg(`${currentPageAds} ads & trackers blocked`), 260);
    } else if(!state.adblock){
      setTimeout(() => toastMsg('Ad-blocker is OFF — ads & trackers visible', '#FF9500'), 260);
    }
  } else if(!state.adblock){
    setTimeout(() => toastMsg('Ad-blocker is OFF — ads & trackers visible', '#FF9500'), 260);
  }

  if(!activeIncognito) saveState();
  renderActiveTab();
}

function buildAdBlockMarkup(title, desc, label='Sponsored Ad'){
  if(state.adblock) return '';
  return `
    <div class="ad-unit">
      <span class="ad-tag">${label}</span>
      <h4>${escHtml(title)}</h4>
      <p>${escHtml(desc)}</p>
      <button class="ad-enable-cta" data-enable-adblock>Enable Ad-Blocker to Hide</button>
    </div>`;
}

function buildPageHtml(entry){
  const allEng = getAllEngines();
  const eng = allEng.find(e => e.id === entry.engineId) || getActiveEngine();
  const notice = '';

  const mediaCard = (entry.qlId === 'youtube' || /youtube|music|spotify/i.test(entry.domain || ''))
    ? `<div class="bg-media-card">
         <div style="flex:1">
           <b>Background Video / Audio Play</b>
           <span>${state.bgPlay ? 'Continues playing with notification controls when you switch tabs or go Home.' : 'Enable Background Play in Settings to keep audio running.'}</span>
         </div>
         <button class="bg-play-btn" data-start-bgplay>${bgPlaying ? 'Playing ♪' : 'Play BG ▶'}</button>
       </div>`
    : '';

  if(entry.type === 'search'){
    const q = entry.query;
    const ad1 = buildAdBlockMarkup(`Best Deals on "${q}" — 70% Off Today!`, `Sponsored promotion · Tracking pixels active because Ad-Blocker is disabled.`);
    const ad2 = buildAdBlockMarkup(`Try CloudBoost Pro for ${q}`, `Promoted banner ad · Cross-site retargeting enabled.`);
    return `
      ${notice}
      <div class="page-hero">
        <h2>${escHtml(q)}</h2>
        <p>Results via <b>${escHtml(eng.name)}</b> · Tap any result or tap <b>Live ↗</b> above to open on the web.</p>
      </div>
      ${ad1}
      <div class="res" data-open-url="https://en.wikipedia.org/wiki/${encodeURIComponent(q.replace(/\s+/g,'_'))}" data-open-title="${escHtml(q)} — Wikipedia">
        <div class="res-meta">wikipedia.org · Encyclopedia</div>
        <h4>${escHtml(q)} — Overview & Key Facts</h4>
        <p>Concise summary, history, and core details about ${escHtml(q)}. Clean layout ready for Reader Mode with zero pop-ups.</p>
      </div>
      <div class="res" data-open-url="${escHtml(buildSearchUrl(eng, q + ' guide'))}" data-open-title="${escHtml(q)} — Complete Guide">
        <div class="res-meta">${escHtml(eng.domain)} · Top Result</div>
        <h4>Complete Guide to ${escHtml(q)} (2026)</h4>
        <p>Step-by-step breakdown, best practices, and community-verified tips for ${escHtml(q)}.</p>
      </div>
      ${ad2}
      <div class="res" data-open-url="https://m.youtube.com/results?search_query=${encodeURIComponent(q)}" data-open-title="${escHtml(q)} — Videos">
        <div class="res-meta">youtube.com · Videos</div>
        <h4>Watch Videos & Tutorials on ${escHtml(q)}</h4>
        <p>Top visual explainers, walkthroughs, and hands-on demos related to ${escHtml(q)}.</p>
      </div>`;
  }

  const siteCards = {
    youtube: [
      { t:'Lo-Fi Focus Radio · 24/7 Live Stream', m:'youtube.com · Background Audio Ready', d:'Tap Play BG above to keep audio playing with notification controls while browsing.' },
      { t:'Trending Tech & Mobile UI Builds', m:'youtube.com · 4K Stream', d:'Clean video browsing without pre-roll ad interruptions.' }
    ],
    google: [
      { t:'Top Stories & Live Headlines', m:'google.com · News', d:'Fast access to trending global and local updates.' },
      { t:'Google Translate, Maps & Workspace', m:'google.com · Tools', d:'Tap Live ↗ in the top-right to open full Google Search.' }
    ],
    wikipedia: [
      { t:'Featured Article of the Day', m:'wikipedia.org · Encyclopedia', d:'Open Menu → Reader Mode for comfortable serif typography and Sepia paper theme.' },
      { t:'On This Day in History', m:'wikipedia.org · Knowledge', d:'Distraction-free reference reading with zero trackers.' }
    ],
    amazon: [
      { t:'Today’s Top Deals & Price Drops', m:'amazon.in · Clean View', d:'Browse products without retargeting cookies or sponsored clutter.' },
      { t:'Electronics & Mobile Accessories', m:'amazon.in · Trending', d:'Chargers, stands, earbuds, and everyday essentials.' }
    ],
    instagram: [
      { t:'Reels & Creator Highlights', m:'instagram.com · Web View', d:'Lightweight browsing with cross-site tracker scripts blocked.' },
      { t:'Explore Photography & Design', m:'instagram.com · Feed', d:'Tap Live ↗ above to open Instagram directly.' }
    ],
    x: [
      { t:'Trending Worldwide & Tech News', m:'x.com · Live', d:'Real-time updates without third-party ad pixels.' },
      { t:'Developer & Design Communities', m:'x.com · Topics', d:'Follow live threads and product launches.' }
    ],
    github: [
      { t:'Trending Open-Source Repositories', m:'github.com · Code', d:'Explore web apps, Android tools, and mobile UI kits.' },
      { t:'Your Repositories & Gists', m:'github.com · Workspace', d:'Tap Live ↗ above to sign in on GitHub.' }
    ],
    chatgpt: [
      { t:'Start a New AI Conversation', m:'chatgpt.com · AI Assistant', d:'Draft emails, debug code, or brainstorm ideas cleanly.' },
      { t:'Quick Prompts & Research', m:'chatgpt.com · Web', d:'Tap Live ↗ above to launch ChatGPT.' }
    ]
  };

  const items = siteCards[entry.qlId] || [
    { t:`Explore ${entry.title}`, m:`${entry.domain} · Reader Ready`, d:`Loaded ${entry.url} inside clean view. Tap Live ↗ in the top-right to open the live external website.` },
    { t:`Privacy Check for ${entry.domain}`, m:'Ad Shield', d: state.adblock ? 'Active protection stripped ad scripts and third-party trackers.' : 'Protection is paused. Enable Ad-Blocker to hide sponsored banners.' }
  ];

  const adTop = buildAdBlockMarkup(`FLASH SALE on ${entry.domain}!`, 'Limited-time sponsored banner · Visible because Ad-Blocker is disabled.', 'Banner Ad');
  const adBot = buildAdBlockMarkup('Accept All 142 Advertising Cookies?', 'Third-party ad networks want to track your browsing across sites.', 'Cookie Pop-up');

  return `
    ${notice}
    <div class="page-hero">
      <h2>${escHtml(entry.title)}</h2>
      <p>${escHtml(entry.desc || entry.url)}</p>
    </div>
    ${mediaCard}
    ${adTop}
    ${items.map(it => `
      <div class="res" data-open-url="${escHtml(entry.url)}" data-open-title="${escHtml(it.t)}">
        <div class="res-meta">${escHtml(it.m)}</div>
        <h4>${escHtml(it.t)}</h4>
        <p>${escHtml(it.d)}</p>
      </div>
    `).join('')}
    ${adBot}
  `;
}

function renderActiveTab(resetScroll=true){
  const tab = activeTab();
  const entry = currentEntry();
  const eng = getActiveEngine();

  const tabCount = activeIncognito ? (incognitoTabs.length || 1) : (state.tabs.length || 1);
  const badgeEl = $('#tabBadge');
  const prevCount = badgeEl.textContent;
  badgeEl.textContent = tabCount;
  badgeEl.classList.toggle('inc', !!activeIncognito);
  if(prevCount && prevCount !== String(tabCount)){
    badgeEl.classList.remove('badge-pop');
    requestAnimationFrame(() => badgeEl.classList.add('badge-pop'));
    setTimeout(() => badgeEl.classList.remove('badge-pop'), 320);
  }

  $('#backBtn').classList.toggle('disabled', tab.index <= 0);
  $('#fwdBtn').classList.toggle('disabled', tab.index >= tab.history.length - 1);
  $('#homeBtn').classList.toggle('active-blue', entry.type === 'home');
  screenEl.classList.toggle('on-home', entry.type === 'home');

  if(entry.type === 'home'){
    zappedElements = [];
    if(zapperActive && typeof setZapper === 'function') setZapper(false);
    pageview.classList.remove('show');
    omni.value = '';
    calmOmni.value = '';
    omni.placeholder = activeIncognito
      ? `Incognito · Search ${eng.name}`
      : `Search ${eng.name} or enter website`;
    calmOmni.placeholder = activeIncognito
      ? `Incognito · Search ${eng.name}`
      : `Search ${eng.name} or enter website name`;
    $('#engineBtn').classList.remove('hidden');
    $('#urlChipBtn').classList.add('hidden');
    $('#pageShieldBtn').classList.add('hidden');
    $('#reloadBtn').classList.add('hidden');
    $('#clearOmniBtn').classList.add('hidden');
    $('#micBtn').classList.remove('hidden');
    applyReaderMode();
  } else {
    zappedElements = [];
    if(resetScroll && zapperActive && typeof setZapper === 'function') setZapper(false);
    $('#engineBtn').classList.add('hidden');
    $('#urlChipBtn').classList.remove('hidden');
    $('#pageShieldBtn').classList.remove('hidden');
    $('#reloadBtn').classList.remove('hidden');
    omni.value = getOmniboxDisplayText(entry);
    $('#clearOmniBtn').classList.add('hidden');
    $('#micBtn').classList.add('hidden');

    pageBody.innerHTML = buildPageHtml(entry);
    if(resetScroll) pageBody.scrollTop = 0;
    pageview.classList.add('show');
    applyReaderMode();
    if(typeof updateZapperUi === 'function') updateZapperUi();

    pageBody.querySelectorAll('[data-enable-adblock]').forEach(b => {
      b.addEventListener('click', ev => { ev.stopPropagation(); setAdblock(true); });
    });
    pageBody.querySelectorAll('[data-disable-adblock]').forEach(b => {
      b.addEventListener('click', ev => { ev.stopPropagation(); setAdblock(false); });
    });
    pageBody.querySelectorAll('[data-start-bgplay]').forEach(b => {
      b.addEventListener('click', ev => {
        ev.stopPropagation();
        if(!state.bgPlay){
          toastMsg('Enable Background Play in Settings first', '#FF9500');
          return;
        }
        playBgTrack(0);
        toastMsg('Playing in background with notification controls', '#ec4899');
        renderActiveTab(false);
      });
    });
    pageBody.querySelectorAll('.res[data-open-url]').forEach(card => {
      card.addEventListener('click', () => {
        navigateTo(card.dataset.openUrl, card.dataset.openTitle);
      });
    });
  }

  updateAdblockUI();
  applyTheme();
  applyZoomSettings();
}

/* ---------- CHROME-STYLE HOME BUTTON ---------- */
$('#homeBtn').addEventListener('click', () => {
  closeFind();
  closeSheets();
  suggestions.classList.remove('show');
  const tab = activeTab();
  const cur = currentEntry();
  if(cur.type === 'home'){
    $('#homeView').scrollTo({ top:0, behavior:'smooth' });
    return;
  }
  tab.history = tab.history.slice(0, tab.index + 1);
  tab.history.push({ type:'home', title: activeIncognito ? 'Incognito Tab' : 'Start Page', url:'' });
  tab.index = tab.history.length - 1;
  if(!activeIncognito) saveState();
  renderActiveTab();
});

/* ---------- READER MODE ---------- */
function applyReaderMode(){
  const activeOnPage = !!state.readerMode && currentEntry().type !== 'home';
  const theme = LumenBrowserUtils.normalizeReaderTheme(state.readerTheme, state.readerSepia);
  const size = LumenBrowserUtils.clampReaderSize(state.readerSize);
  state.readerTheme = theme;
  state.readerSepia = theme === 'sepia';
  state.readerSize = size;

  pageview.classList.toggle('reader', activeOnPage);
  pageview.classList.toggle('sepia', activeOnPage && theme === 'sepia');
  pageview.classList.toggle('reader-dark', activeOnPage && theme === 'dark');
  pageBody.style.fontSize = activeOnPage ? `${size}px` : '';
  if($('#mReader')) $('#mReader').classList.toggle('on', activeOnPage);

  const rb = $('#readerBar');
  if(rb) rb.classList.toggle('show', activeOnPage);
  if(screenEl) screenEl.classList.toggle('has-mode-bar', activeOnPage || zapperActive);
  const sizeLbl = $('#readerSizeLbl');
  if(sizeLbl) sizeLbl.textContent = `${size}px`;
  const themeBtn = $('#sepiaBtn');
  if(themeBtn){
    themeBtn.textContent = LumenBrowserUtils.readerThemeLabel(theme);
    themeBtn.classList.toggle('active-theme', theme !== 'light');
  }

  if(typeof window.LumenNative !== 'undefined'){
    try{
      if(typeof window.LumenNative.setReaderModeTheme === 'function'){
        window.LumenNative.setReaderModeTheme(activeOnPage, size, theme);
      } else {
        window.LumenNative.setReaderMode(activeOnPage, size, theme === 'sepia');
      }
      if(typeof window.syncNativeDockHeight === 'function') window.syncNativeDockHeight();
    }catch(_){}
  }
}
$('#fontDec').addEventListener('click', () => {
  state.readerSize = LumenBrowserUtils.clampReaderSize((state.readerSize || 16) - 1);
  saveState(); applyReaderMode();
});
$('#fontInc').addEventListener('click', () => {
  state.readerSize = LumenBrowserUtils.clampReaderSize((state.readerSize || 16) + 1);
  saveState(); applyReaderMode();
});
$('#sepiaBtn').addEventListener('click', () => {
  state.readerTheme = LumenBrowserUtils.nextReaderTheme(state.readerTheme);
  state.readerSepia = state.readerTheme === 'sepia';
  saveState(); applyReaderMode();
  toastMsg(`Reader Theme: ${LumenBrowserUtils.readerThemeLabel(state.readerTheme)}`, '#0A84FF');
});
$('#exitReaderBtn').addEventListener('click', () => {
  state.readerMode = false;
  saveState(); applyReaderMode();
  toastMsg('Exited Reader Mode');
});

/* ---------- FIND IN PAGE ---------- */
function openFind(){
  if(currentEntry().type === 'home'){ toastMsg('Open a page first to search text', '#FF9500'); return; }
  $('#findBar').classList.add('show');
  setTimeout(() => { try{ $('#findInput').focus(); }catch(_){} }, 40);
}
function closeFind(){
  $('#findBar').classList.remove('show');
  $('#findInput').value = '';
  clearFindHighlights();
  $('#findCount').textContent = '0/0';
  if(typeof window.LumenNative !== 'undefined'){
    try{ window.LumenNative.clearFind(); }catch(_){}
  }
}
function clearFindHighlights(){
  pageBody.querySelectorAll('mark.find-hl').forEach(m => m.replaceWith(document.createTextNode(m.textContent)));
  pageBody.normalize();
  findMatches = [];
  findIdx = -1;
}
function runFind(term){
  clearFindHighlights();
  const q = term.trim();
  if(!q){ $('#findCount').textContent = '0/0'; return; }
  const walker = document.createTreeWalker(pageBody, NodeFilter.SHOW_TEXT);
  const nodes = [];
  let n;
  while((n = walker.nextNode())){
    if(n.nodeValue.toLowerCase().includes(q.toLowerCase())) nodes.push(n);
  }
  const re = new RegExp(`(${q.replace(/[.*+?^${}()|[\]\\]/g,'\\$&')})`, 'gi');
  nodes.forEach(node => {
    const frag = document.createDocumentFragment();
    node.nodeValue.split(re).forEach(part => {
      if(part.toLowerCase() === q.toLowerCase()){
        const mk = document.createElement('mark');
        mk.className = 'find-hl';
        mk.textContent = part;
        frag.appendChild(mk);
        findMatches.push(mk);
      } else if(part){
        frag.appendChild(document.createTextNode(part));
      }
    });
    node.parentNode.replaceChild(frag, node);
  });
  if(findMatches.length){ findIdx = 0; highlightCurrentMatch(); }
  else { $('#findCount').textContent = '0/0'; }
}
function highlightCurrentMatch(){
  findMatches.forEach((m, i) => m.classList.toggle('cur', i === findIdx));
  if(findMatches[findIdx]){
    findMatches[findIdx].scrollIntoView({ behavior:'smooth', block:'center' });
    $('#findCount').textContent = `${findIdx + 1}/${findMatches.length}`;
  }
}
$('#findInput').addEventListener('input', e => {
  if(typeof window.LumenNative !== 'undefined'){
    try{ window.LumenNative.findInPage(e.target.value); }catch(_){}
    if(!e.target.value.trim()) $('#findCount').textContent = '0/0';
    return;
  }
  runFind(e.target.value);
});
$('#findInput').addEventListener('keydown', e => {
  if(e.key === 'Enter'){
    e.preventDefault();
    if(e.shiftKey) $('#findPrev').click();
    else $('#findNext').click();
  } else if(e.key === 'Escape'){
    e.preventDefault();
    closeFind();
  }
});
$('#findNext').addEventListener('click', () => {
  if(typeof window.LumenNative !== 'undefined'){ try{ window.LumenNative.findNext(true); }catch(_){} return; }
  if(!findMatches.length) return; findIdx = (findIdx + 1) % findMatches.length; highlightCurrentMatch();
});
$('#findPrev').addEventListener('click', () => {
  if(typeof window.LumenNative !== 'undefined'){ try{ window.LumenNative.findNext(false); }catch(_){} return; }
  if(!findMatches.length) return; findIdx = (findIdx - 1 + findMatches.length) % findMatches.length; highlightCurrentMatch();
});
$('#findClose').addEventListener('click', closeFind);

/* ---------- OMNIBOX & LIVE SUGGESTIONS ---------- */
omni.addEventListener('input', () => {
  const v = omni.value.trim();
  const hasVal = v.length > 0;
  $('#clearOmniBtn').classList.toggle('hidden', !hasVal);
  $('#micBtn').classList.toggle('hidden', hasVal);
  $('#reloadBtn').classList.add('hidden');
  if(!v){ suggestions.classList.remove('show'); return; }

  const eng = getActiveEngine();
  const items = [];
  items.push({ label: v, sub: `Search ${eng.name}`, action: () => navigateTo(v) });
  if(!activeIncognito){
    state.bookmarks.filter(b => b.title.toLowerCase().includes(v.toLowerCase()) || b.domain.includes(v.toLowerCase()))
      .slice(0,2).forEach(b => items.push({ label: b.title, sub: 'Bookmark', action: () => navigateTo(b.url, b.title) }));
  }
  state.quickLinks.filter(q => q.name.toLowerCase().includes(v.toLowerCase()))
    .slice(0,2).forEach(q => items.push({ label: q.name, sub: 'Quick Link', action: () => navigateTo(q.url, q.name, q) }));
  if(!isLikelyUrl(v)) items.push({ label: `${v}.com`, sub: 'Go to site', action: () => navigateTo(`${v}.com`) });

  suggestions.innerHTML = '';
  items.forEach(it => {
    const btn = document.createElement('button');
    btn.className = 'sug-item';
    btn.innerHTML = `<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg><span>${escHtml(it.label)}</span><span class="sug-sub">${escHtml(it.sub)}</span>`;
    let _sx = 0, _sy = 0, _smoved = false;
    btn.addEventListener('touchstart', ev => { const t = ev.touches[0]; _sx = t.clientX; _sy = t.clientY; _smoved = false; }, { passive: true });
    btn.addEventListener('touchmove', ev => { const t = ev.touches[0]; if(Math.abs(t.clientX - _sx) > 10 || Math.abs(t.clientY - _sy) > 10) _smoved = true; }, { passive: true });
    btn.addEventListener('mousedown', ev => ev.preventDefault());
    btn.addEventListener('click', ev => { if(_smoved) return; ev.preventDefault(); it.action(); });
    suggestions.appendChild(btn);
  });
  suggestions.classList.add('show');
});
omni.addEventListener('blur', () => setTimeout(() => {
  suggestions.classList.remove('show');
  if(document.activeElement === omni) return;
  const cur = currentEntry();
  if(cur && cur.type !== 'home'){
    $('#reloadBtn').classList.remove('hidden');
    $('#clearOmniBtn').classList.add('hidden');
    $('#micBtn').classList.add('hidden');
    if(!omni.value.trim()) omni.value = getOmniboxDisplayText(cur);
  } else {
    $('#clearOmniBtn').classList.toggle('hidden', !omni.value.trim());
    $('#micBtn').classList.toggle('hidden', !!omni.value.trim());
  }
}, 140));
omni.addEventListener('keydown', e => { if(e.key === 'Enter') navigateTo(omni.value); });
$('#clearOmniBtn').addEventListener('click', () => {
  omni.value = ''; omni.focus();
  $('#clearOmniBtn').classList.add('hidden');
  $('#micBtn').classList.remove('hidden');
  suggestions.classList.remove('show');
});
$('#reloadBtn').addEventListener('click', () => {
  if(typeof window.LumenNative !== 'undefined' && typeof window.LumenNative.reload === 'function'){
    try{ window.LumenNative.reload(); }catch(_){}
    toastMsg('Page reloaded');
    return;
  }
  renderActiveTab(true);
  toastMsg('Page reloaded');
});

/* ---------- BACK & FORWARD ---------- */
$('#backBtn').addEventListener('click', () => {
  if(typeof window.LumenNative !== 'undefined'){
    if(currentEntry().type !== 'home'){
      try{ window.LumenNative.goBack(); }catch(_){}
    }
    return;
  }
  const tab = activeTab();
  if(tab.index > 0){ tab.index--; if(!activeIncognito) saveState(); renderActiveTab(); }
});
$('#fwdBtn').addEventListener('click', () => {
  if(typeof window.LumenNative !== 'undefined'){
    if(currentEntry().type !== 'home'){
      try{ window.LumenNative.goForward(); }catch(_){}
    }
    return;
  }
  const tab = activeTab();
  if(tab.index < tab.history.length - 1){ tab.index++; if(!activeIncognito) saveState(); renderActiveTab(); }
});

/* ---------- PRIVATE MODE & INCOGNITO MODE ---------- */
function togglePrivateMode(){
  if(activeIncognito) activeIncognito = false;
  state.privateMode = !state.privateMode;
  saveState(); closeSheets(); renderActiveTab();
  toastMsg(state.privateMode ? 'Private Mode ON · History not saved' : 'Private Mode OFF', '#0A84FF');
}
function toggleIncognitoMode(){
  if(!activeIncognito){
    activeIncognito = true;
    if(!incognitoTabs.length){
      const nt = createIncognitoTab();
      incognitoTabs.push(nt);
      activeIncognitoTabId = nt.id;
    } else if(!activeIncognitoTabId){
      activeIncognitoTabId = incognitoTabs[0].id;
    }
    closeSheets(); renderActiveTab();
    toastMsg('Incognito Mode · Nothing saved, clears on close', '#7c3aed');
  } else {
    activeIncognito = false;
    closeSheets(); renderActiveTab();
    toastMsg('Returned to Regular Tabs', '#0A84FF');
  }
}

/* ---------- ONE-HANDED BOTTOM TABS MANAGER ---------- */
const MAX_TAB_THUMBS = 12;
const tabThumbCache = {};
const tabThumbOrder = [];
let tabUndoTimer = null;

function setTabThumb(tabKey, dataUrl){
  if(!tabKey || !dataUrl) return;
  const idx = tabThumbOrder.indexOf(tabKey);
  if(idx !== -1) tabThumbOrder.splice(idx, 1);
  tabThumbOrder.push(tabKey);
  tabThumbCache[tabKey] = dataUrl;
  while(tabThumbOrder.length > MAX_TAB_THUMBS){
    const oldest = tabThumbOrder.shift();
    if(oldest) delete tabThumbCache[oldest];
  }
}
function deleteTabThumb(tabKey){
  if(!tabKey) return;
  delete tabThumbCache[tabKey];
  const idx = tabThumbOrder.indexOf(tabKey);
  if(idx !== -1) tabThumbOrder.splice(idx, 1);
}
function clearTabThumbsByPrefix(prefix){
  for(let i = tabThumbOrder.length - 1; i >= 0; i--){
    const k = tabThumbOrder[i];
    if(k.startsWith(prefix)){
      delete tabThumbCache[k];
      tabThumbOrder.splice(i, 1);
    }
  }
}

window.onNativeTabThumb = function(tabKey, dataUrl){
  if(tabKey && dataUrl){
    setTabThumb(tabKey, dataUrl);
    if($('#tabsView') && $('#tabsView').classList.contains('show')) renderTabsGrid();
  }
};

function showTabUndoFor5Sec(label){
  const bar = $('#tabUndoBanner');
  const txt = $('#tabUndoText');
  if(!bar) return;
  if(txt) txt.textContent = label || 'Tab closed';
  bar.classList.remove('hidden');
  clearTimeout(tabUndoTimer);
  tabUndoTimer = setTimeout(() => {
    bar.classList.add('hidden');
  }, 5000);
}

function renderTabsGrid(){
  $('#segNormal').classList.toggle('active', !tabsViewIncognito);
  $('#segIncognito').classList.toggle('active', tabsViewIncognito);
  const list = tabsViewIncognito ? incognitoTabs : state.tabs;
  const countEl = $('#tabsCountPill');
  if(countEl) countEl.textContent = String(list.length);
  const nc = $('#segNormalCnt'); if(nc) nc.textContent = String(state.tabs.length);
  const ic = $('#segIncCnt'); if(ic) ic.textContent = String(incognitoTabs.length);
  const titleEl = $('#tabsDrawerTitle');
  if(titleEl) titleEl.textContent = tabsViewIncognito ? 'Incognito' : 'Tabs';

  const grid = $('#tabsGrid');
  grid.innerHTML = '';

  if(!list.length){
    grid.innerHTML = `
      <div class="rich-empty" style="grid-column:1/-1">
        <div class="re-orb ${tabsViewIncognito ? 'inc' : ''}">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><rect x="4" y="6" width="16" height="12" rx="3"/><path d="M12 9v6M9 12h6"/></svg>
        </div>
        <b>No ${tabsViewIncognito ? 'Incognito' : 'Regular'} Tabs</b>
        <span>Tap + below to open a new tab.</span>
      </div>`;
    return;
  }

  const allEng = getAllEngines();
  list.forEach(t => {
    const cur = t.history[t.index] || { type:'home', title: tabsViewIncognito ? 'Incognito Tab' : 'Start Page', url:'' };
    const isAct = tabsViewIncognito ? (activeIncognito && t.id === activeIncognitoTabId) : (!activeIncognito && t.id === state.activeTabId);
    const card = document.createElement('div');
    card.className = 'v15-tab-card' + (tabsViewIncognito ? ' inc-card' : '') + (isAct ? ' active' : '');
    const engMatch = allEng.find(e => e.id === cur.engineId) || getActiveEngine();
    const domText = cur.domain || (tabsViewIncognito ? 'Private Tab' : 'Lumen Home');
    const tabKey = (tabsViewIncognito ? 'inc_' : 'reg_') + t.id;
    const thumb = cur.type !== 'home' ? tabThumbCache[tabKey] : null;

    const compassSvg = `<svg viewBox="0 0 24 24" fill="none" stroke="${tabsViewIncognito ? '#7c3aed' : '#0A84FF'}" stroke-width="2"><circle cx="12" cy="12" r="9"/><path d="M15.5 8.5l-2 5-5 2 2-5 5-2z"/></svg>`;
    const badgeHtml = cur.type === 'search'
      ? engMatch.svg
      : (cur.domain
          ? `<span class="v15-letter-ico">${escHtml(cur.domain.replace(/^www\./,'').charAt(0).toUpperCase())}</span>`
          : compassSvg);

    const visualArea = thumb
      ? `<img class="v15-tab-img" src="${thumb}" alt="">`
      : `<div class="v15-tab-center-ico">${badgeHtml}</div>`;

    card.innerHTML = `
      <div class="v15-tab-visual ${thumb ? 'has-img' : ''}">${visualArea}</div>
      <div class="v15-tab-foot">
        <span class="v15-foot-ico">${badgeHtml}</span>
        <div class="v15-foot-txt">
          <b>${escHtml(cur.title)}</b>
          <span>${escHtml(domText)}</span>
        </div>
        <button class="tab-close" aria-label="Close tab">×</button>
      </div>`;

    card.addEventListener('click', () => {
      const prevId = activeIncognito ? activeIncognitoTabId : state.activeTabId;
      const switched = (tabsViewIncognito !== activeIncognito) || (prevId !== t.id);
      if(tabsViewIncognito){ activeIncognito = true; activeIncognitoTabId = t.id; }
      else { activeIncognito = false; state.activeTabId = t.id; saveState(); }
      closeTabsDrawer(250);
      renderActiveTab();
      if(switched && typeof triggerTabSwitchMotion === 'function') triggerTabSwitchMotion('fade');
    });
    card.querySelector('.tab-close').addEventListener('click', ev => {
      ev.stopPropagation();
      if(tabsViewIncognito){
        deleteTabThumb('inc_' + t.id);
        if(typeof window.LumenNative !== 'undefined'){ try{ window.LumenNative.destroyTab('inc_' + t.id); }catch(_){} }
        incognitoTabs = incognitoTabs.filter(x => x.id !== t.id);
        if(!incognitoTabs.length){
          activeIncognitoTabId = null; activeIncognito = false;
          toastMsg('Incognito tab & data deleted', '#7c3aed');
        } else if(activeIncognitoTabId === t.id){
          activeIncognitoTabId = incognitoTabs[0].id;
          toastMsg('Incognito tab closed', '#7c3aed');
        }
      } else {
        closedTabsStack.push(JSON.parse(JSON.stringify(t)));
        if(closedTabsStack.length > 10) closedTabsStack.shift();
        deleteTabThumb('reg_' + t.id);
        if(typeof window.LumenNative !== 'undefined'){ try{ window.LumenNative.destroyTab('reg_' + t.id); }catch(_){} }
        state.tabs = state.tabs.filter(x => x.id !== t.id);
        if(!state.tabs.length){ const nt = createRegularTab(); state.tabs.push(nt); state.activeTabId = nt.id; }
        else if(state.activeTabId === t.id){ state.activeTabId = state.tabs[0].id; }
        saveState();
        showTabUndoFor5Sec('Tab closed');
      }
      renderTabsGrid();
      renderActiveTab();
    });
    grid.appendChild(card);
  });
}

function openNewTab(isIncog = activeIncognito){
  if(isIncog){
    const nt = createIncognitoTab();
    incognitoTabs.push(nt);
    activeIncognitoTabId = nt.id;
    activeIncognito = true;
  } else {
    const nt = createRegularTab();
    state.tabs.push(nt);
    state.activeTabId = nt.id;
    activeIncognito = false;
    saveState();
  }
  closeTabsDrawer(240);
  closeSheets();
  renderActiveTab();
  toastMsg(isIncog ? 'New Incognito tab · Nothing saved' : 'New tab opened', isIncog ? '#7c3aed' : '#0A84FF');
}

let _tabsCloseTimer = 0;
let _tabsOpenRaf = 0;
function openTabsDrawer(){
  const tv = $('#tabsView');
  if(!tv) return;
  clearTimeout(_tabsCloseTimer);
  if(_tabsOpenRaf){ cancelAnimationFrame(_tabsOpenRaf); _tabsOpenRaf = 0; }
  tv.classList.remove('tabs-closing', 'tabs-prep', 'dragging-scrim');
  tv.style.opacity = '';
  const dr = $('#tabsDrawer');
  if(dr){
    dr.classList.remove('dragging', 'snapping', 'dismissing');
    dr.style.removeProperty('--drag-y');
    dr.style.removeProperty('--sheet-close-dur');
    dr.style.removeProperty('--sheet-close-fade');
  }
  if(typeof window.__lumenMarkAnimating === 'function') window.__lumenMarkAnimating(490);
  _tabsOpenRaf = requestAnimationFrame(() => {
    _tabsOpenRaf = 0;
    tv.classList.add('show');
  });
}
function closeTabsDrawer(customDurMs){
  const tv = $('#tabsView');
  if(!tv) return;
  if(_tabsOpenRaf){ cancelAnimationFrame(_tabsOpenRaf); _tabsOpenRaf = 0; }
  tv.classList.remove('tabs-prep', 'dragging-scrim');
  tv.style.opacity = '';
  if(!tv.classList.contains('show')) return;
  const dur = Math.max(260, Math.min(460, Number(customDurMs) || 400));
  const dr = $('#tabsDrawer');
  if(dr){
    dr.style.setProperty('--sheet-close-dur', `${dur}ms`);
    dr.style.setProperty('--sheet-close-fade', `${Math.max(220, dur - 80)}ms`);
  }
  tv.classList.add('tabs-closing');
  tv.classList.remove('show');
  if(typeof window.__lumenMarkAnimating === 'function') window.__lumenMarkAnimating(dur + 35);
  clearTimeout(_tabsCloseTimer);
  _tabsCloseTimer = setTimeout(() => {
    tv.classList.remove('tabs-closing');
    if(typeof window.syncOverlayState === 'function') window.syncOverlayState();
    if(dr){
      dr.style.removeProperty('--sheet-close-dur');
      dr.style.removeProperty('--sheet-close-fade');
    }
  }, dur + 30);
}
$('#tabsBtn').addEventListener('click', () => {
  if(document.querySelector('.sheet.show')) closeSheets();
  tabsViewIncognito = !!activeIncognito;
  openTabsDrawer();
  _scheduleDeferredRender(renderTabsGrid);
  if(typeof window.LumenNative !== 'undefined' && window.LumenNative.captureActiveTabThumb){
    setTimeout(() => { try{ window.LumenNative.captureActiveTabThumb(); }catch(_){} }, 520);
  }
});
$('#tabsView').addEventListener('click', ev => { if(ev.target === $('#tabsView')) closeTabsDrawer(); });
$('#closeTabsViewBtn').addEventListener('click', () => closeTabsDrawer());
$('#segNormal').addEventListener('click', () => { tabsViewIncognito = false; renderTabsGrid(); });
$('#segIncognito').addEventListener('click', () => { tabsViewIncognito = true; renderTabsGrid(); });
$('#newTabFromGridBtn').addEventListener('click', () => openNewTab(tabsViewIncognito));
$('#closeAllTabsBtn').addEventListener('click', () => {
  if(tabsViewIncognito){
    clearTabThumbsByPrefix('inc_');
    if(typeof window.LumenNative !== 'undefined' && window.LumenNative.destroyTab){
      incognitoTabs.forEach(t => { try{ window.LumenNative.destroyTab('inc_' + t.id); }catch(_){} });
    }
    incognitoTabs = []; activeIncognitoTabId = null; activeIncognito = false;
    toastMsg('All Incognito tabs & data permanently deleted', '#7c3aed');
  } else {
    clearTabThumbsByPrefix('reg_');
    if(typeof window.LumenNative !== 'undefined' && window.LumenNative.destroyTab){
      state.tabs.forEach(t => { try{ window.LumenNative.destroyTab('reg_' + t.id); }catch(_){} });
    }
    state.tabs = [createRegularTab()]; state.activeTabId = state.tabs[0].id; activeIncognito = false;
    saveState(); toastMsg('All regular tabs cleared');
  }
  renderTabsGrid(); renderActiveTab();
});

/* ---------- BOOKMARKS, HISTORY, DOWNLOADS & DELETE DATA ---------- */
function renderBookmarks(){
  const list = $('#bookmarksList');
  const cur = currentEntry();
  const canSave = cur.type !== 'home' && !activeIncognito;
  const exists = canSave && state.bookmarks.some(b => b.url === cur.url);
  $('#toggleCurrentBmBtn').textContent = exists ? 'Saved ✓' : '+ Save Page';
  $('#toggleCurrentBmBtn').style.display = canSave ? '' : 'none';

  if(!state.bookmarks.length){ list.innerHTML = `<div class="empty-state">No bookmarks saved yet.</div>`; return; }
  const frag = document.createDocumentFragment();
  state.bookmarks.forEach((b, idx) => {
    const row = document.createElement('div');
    row.className = 'list-item';
    row.innerHTML = `<div class="list-ico">${escHtml(b.title.charAt(0).toUpperCase())}</div><div class="list-main"><b>${escHtml(b.title)}</b><span>${escHtml(b.domain || b.url)}</span></div><button class="icon-del" aria-label="Remove bookmark">×</button>`;
    row.addEventListener('click', () => { closeSheets(); navigateTo(b.url, b.title); });
    row.querySelector('.icon-del').addEventListener('click', ev => {
      ev.stopPropagation(); state.bookmarks.splice(idx, 1);
      saveState(); renderBookmarks(); renderActiveTab(false);
      toastMsg('Bookmark removed');
    });
    frag.appendChild(row);
  });
  list.replaceChildren(frag);
}

function toggleCurrentBookmark(){
  if(activeIncognito){ toastMsg('Incognito: bookmarks are not saved', '#7c3aed'); return; }
  const cur = currentEntry();
  if(cur.type === 'home'){ toastMsg('Open a webpage first to bookmark', '#FF9500'); return; }
  const idx = state.bookmarks.findIndex(b => b.url === cur.url);
  if(idx >= 0){ state.bookmarks.splice(idx, 1); toastMsg('Removed from Bookmarks'); }
  else { state.bookmarks.unshift({ title: cur.title, url: cur.url, domain: cur.domain }); toastMsg('Saved to Bookmarks'); }
  saveState(); renderBookmarks(); renderActiveTab(false);
}

let historyFilterDomain = '';
function renderHistory(){
  const list = $('#historyList');
  const items = historyFilterDomain
    ? state.history.map((h, i) => ({ h, i })).filter(x => (x.h.domain || '').includes(historyFilterDomain))
    : state.history.map((h, i) => ({ h, i }));
  if(!items.length){
    list.innerHTML = historyFilterDomain
      ? `<div class="empty-state">No saved history for <b>${escHtml(historyFilterDomain)}</b>.<br><button class="pill-btn" id="showAllHistBtn" style="margin-top:10px">Show All History</button></div>`
      : `<div class="empty-state">Your browsing history is empty.</div>`;
    const b = $('#showAllHistBtn');
    if(b) b.addEventListener('click', () => { historyFilterDomain = ''; renderHistory(); });
    return;
  }
  list.innerHTML = '';
  if(historyFilterDomain){
    const bar = document.createElement('div');
    bar.style.cssText = 'display:flex;align-items:center;justify-content:space-between;padding:8px 10px;margin-bottom:8px;border-radius:12px;background:var(--omni-bg);font-size:12px;font-weight:600';
    bar.innerHTML = `<span>Site: <b>${escHtml(historyFilterDomain)}</b> (${items.length})</span><button class="pill-btn" id="showAllHistBtn" style="padding:4px 10px;font-size:11px">Show All</button>`;
    list.appendChild(bar);
    bar.querySelector('#showAllHistBtn').addEventListener('click', () => { historyFilterDomain = ''; renderHistory(); });
  }
  const frag = document.createDocumentFragment();
  items.forEach(({ h, i: idx }) => {
    const row = document.createElement('div');
    row.className = 'list-item';
    row.innerHTML = `<div class="list-ico">🕒</div><div class="list-main"><b>${escHtml(h.title)}</b><span>${escHtml(h.domain)} · ${escHtml(h.time)}</span></div><button class="icon-del" aria-label="Delete history item">×</button>`;
    row.addEventListener('click', () => { closeSheets(); navigateTo(h.url, h.title); });
    row.querySelector('.icon-del').addEventListener('click', ev => { ev.stopPropagation(); state.history.splice(idx, 1); saveState(); renderHistory(); });
    frag.appendChild(row);
  });
  list.appendChild(frag);
}

let activeDlFilter = 'all';

function getDownloadCategory(name){
  const ext = (String(name || '').split('.').pop() || '').toLowerCase();
  if(['mp3','wav','m4a','ogg','flac','aac'].includes(ext)) return { cat:'music', label:'Music', cls:'dlc-music', ico:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M9 18V5l12-2v13"/><circle cx="6" cy="18" r="3"/><circle cx="18" cy="16" r="3"/></svg>' };
  if(['mp4','mkv','webm','mov','avi'].includes(ext)) return { cat:'video', label:'Video', cls:'dlc-video', ico:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linejoin="round"><polygon points="6 4 20 12 6 20 6 4"/></svg>' };
  if(['jpg','jpeg','png','webp','gif','svg'].includes(ext)) return { cat:'image', label:'Image', cls:'dlc-img', ico:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linejoin="round"><rect x="3" y="4" width="18" height="16" rx="3"/><circle cx="9" cy="10" r="1.6"/><path d="M21 16l-5-5-4 4-2-2-7 7"/></svg>' };
  if(['zip','rar','7z','tar','gz'].includes(ext)) return { cat:'zip', label:'ZIP', cls:'dlc-zip', ico:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linejoin="round"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6M10 12h4M10 16h4"/></svg>' };
  if(['apk'].includes(ext)) return { cat:'apk', label:'APK', cls:'dlc-apk', ico:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linejoin="round"><rect x="5" y="9" width="14" height="11" rx="2"/><path d="M8 9V7a4 4 0 0 1 8 0v2"/></svg>' };
  return { cat:'doc', label:'File', cls:'dlc-doc', ico:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linejoin="round"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6"/></svg>' };
}

function renderDownloads(){
  const list = $('#downloadsList');
  const badge = $('#dlCountBadge');
  if(badge) badge.textContent = String(state.downloads.length);

  const items = state.downloads
    .map((d, idx) => ({ d, idx, meta: getDownloadCategory(d.name) }))
    .filter(x => activeDlFilter === 'all' || x.meta.cat === activeDlFilter);

  if(!items.length){
    list.innerHTML = `
      <div class="rich-empty">
        <div class="re-orb">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 4v11"/><path d="M8 11.5l4 4 4-4"/><path d="M5 19h14"/></svg>
        </div>
        <b>${activeDlFilter === 'all' ? 'No Downloads Yet' : 'No ' + activeDlFilter.toUpperCase() + ' Files'}</b>
        <span>Downloaded music, videos, ZIP, APK &amp; images appear here.</span>
      </div>`;
    return;
  }

  list.innerHTML = '';
  // Group by date like Google Chrome
  const groups = new Map();
  items.forEach(item => {
    const key = item.d.date || 'Today';
    if(!groups.has(key)) groups.set(key, []);
    groups.get(key).push(item);
  });

  groups.forEach((groupItems, dateLabel) => {
    const hdr = document.createElement('div');
    hdr.className = 'dl-date-hdr';
    hdr.textContent = dateLabel;
    list.appendChild(hdr);

    const card = document.createElement('div');
    card.className = 'ai-set-card dl-chrome-card';
    groupItems.forEach(({ d, idx, meta }) => {
      const row = document.createElement('div');
      row.className = 'dl-chrome-row';
      const subParts = [d.size || 'File', d.domain || meta.label].filter(Boolean).join(' · ');
      row.innerHTML = `
        <div class="dlc-ico ${meta.cls}">${meta.ico}</div>
        <div class="dl-main">
          <b>${escHtml(d.name)}</b>
          <div class="dl-meta"><span>${escHtml(subParts)}</span></div>
        </div>
        <button class="icon-del" aria-label="Delete download">×</button>`;
      row.addEventListener('click', () => {
        if(typeof window.LumenNative !== 'undefined'){
          try{
            if(d.ref && window.LumenNative.openDownload) window.LumenNative.openDownload(d.ref, d.mime || '*/*');
            else window.LumenNative.openDownloadsFolder();
          }catch(_){
            try{ window.LumenNative.openDownloadsFolder(); }catch(__){}
          }
        } else {
          toastMsg(`Opened ${d.name}`);
        }
      });
      row.querySelector('.icon-del').addEventListener('click', ev => {
        ev.stopPropagation();
        const removed = state.downloads.splice(idx, 1)[0];
        saveState(); renderDownloads();
        toastMsg(`Deleted ${removed.name}`, '#FF9500', () => {
          state.downloads.splice(idx, 0, removed);
          saveState(); renderDownloads();
        });
      });
      card.appendChild(row);
    });
    list.appendChild(card);
  });
}

if($('#dlFilterRow')){
  $('#dlFilterRow').querySelectorAll('.dl-fchip').forEach(btn => {
    btn.addEventListener('click', () => {
      activeDlFilter = btn.dataset.dlf || 'all';
      $('#dlFilterRow').querySelectorAll('.dl-fchip').forEach(b => b.classList.toggle('active', b === btn));
      renderDownloads();
    });
  });
}

function openClearDataSheet(){
  $('#cdHistoryCount').textContent = `${state.history.length} items`;
  $('#cdDownloadsCount').textContent = `${state.downloads.length} items`;
  $('#cdTabsCount').textContent = `${state.tabs.length} tabs`;
  $('#cdBookmarksCount').textContent = `${state.bookmarks.length} saved`;
  openSheet('clearDataSheet');
}

$('#confirmClearDataBtn').addEventListener('click', () => {
  const cleared = [];
  if($('#cdHistory').checked){ state.history = []; cleared.push('History'); }
  if($('#cdCache').checked){
    state.blocked = 0; state.trackersBlocked = 0; state.dataSavedMB = 0; cleared.push('Cache & Cookies');
    if(typeof window.LumenNative !== 'undefined'){
      try{ window.LumenNative.clearBrowsingData(true, true); }catch(_){}
    }
  }
  if($('#cdDownloads').checked){ state.downloads = []; cleared.push('Downloads'); }
  if($('#cdTabs').checked){
    if(typeof window.LumenNative !== 'undefined' && window.LumenNative.destroyTab){
      state.tabs.forEach(t => { try{ window.LumenNative.destroyTab('reg_' + t.id); }catch(_){} });
      incognitoTabs.forEach(t => { try{ window.LumenNative.destroyTab('inc_' + t.id); }catch(_){} });
    }
    incognitoTabs = []; activeIncognitoTabId = null;
    state.tabs = [createRegularTab()]; state.activeTabId = state.tabs[0].id; activeIncognito = false; cleared.push('Tabs');
  }
  if($('#cdBookmarks').checked){ state.bookmarks = []; cleared.push('Bookmarks'); }
  if(!cleared.length){ toastMsg('Select at least one item', '#FF9500'); return; }
  saveState(); closeSheets(); renderActiveTab();
  toastMsg(`Deleted: ${cleared.join(', ')}`, '#FF3B30');
});

$('#toggleCurrentBmBtn').addEventListener('click', toggleCurrentBookmark);
$('#clearHistoryBtn').addEventListener('click', () => { state.history = []; saveState(); renderHistory(); toastMsg('History cleared'); });
if($('#savePageFileBtn')) $('#savePageFileBtn').addEventListener('click', () => {
  if(activeIncognito){ toastMsg('Incognito: downloads are not saved', '#7c3aed'); return; }
  const cur = currentEntry();
  if(cur.type === 'home'){ toastMsg('Open a webpage first to save', '#FF9500'); return; }
  const slug = (cur.title || 'saved-page').toLowerCase().replace(/[^a-z0-9]+/g,'-').slice(0,26);
  if(typeof window.LumenNative !== 'undefined'){
    try{ window.LumenNative.saveCurrentPageOffline(slug); closeSheets(); }catch(_){}
    return;
  }
  state.downloads.unshift({ name:`${slug}.html`, size:`${Math.floor(Math.random()*35)+14} KB`, date:'Just now' });
  saveState(); renderDownloads();
  toastMsg('Page saved to Downloads');
});

/* ---------- SHARE SHEET ---------- */
function copyText(str){
  if(navigator.clipboard && navigator.clipboard.writeText){
    navigator.clipboard.writeText(str).then(() => toastMsg('Link copied!')).catch(() => fallbackCopy(str));
  } else fallbackCopy(str);
}
function fallbackCopy(str){
  const ta = document.createElement('textarea');
  ta.value = str; document.body.appendChild(ta); ta.select();
  try{ document.execCommand('copy'); toastMsg('Link copied!'); }catch(_){ toastMsg('Copy unavailable', '#FF9500'); }
  document.body.removeChild(ta);
}
$('#shareBtn').addEventListener('click', () => {
  const cur = currentEntry();
  $('#shareTitle').textContent = cur.title || 'Start Page';
  $('#shareUrl').textContent = cur.url || 'browser://home';
  $('#shareFav').textContent = (cur.title || 'S').charAt(0).toUpperCase();
  openSheet('shareSheet');
});
$('#shCopy').addEventListener('click', () => {
  const raw = currentEntry().url || 'https://www.google.com';
  const cleaned = state.cleanUrlShare ? cleanTrackingUrl(raw) : raw;
  copyText(cleaned);
  closeSheets();
});
$('#shBm').addEventListener('click', () => { toggleCurrentBookmark(); closeSheets(); });
$('#shPin').addEventListener('click', () => {
  const cur = currentEntry();
  if(cur.type === 'home'){ toastMsg('Open a website to pin it', '#FF9500'); return; }
  if(state.quickLinks.some(q => q.url === cur.url)){
    toastMsg('Already pinned on Home');
    closeSheets();
    return;
  }
  if(state.quickLinks.length >= 8){
    toastMsg('Quick Launch limit is 8 — remove one to add', '#FF9500');
    closeSheets();
    return;
  }
  state.quickLinks.push({ id:'c_'+Date.now(), name: cur.title.slice(0,11), color:'#0A84FF', url: cur.url, icon:'custom', desc: cur.url });
  saveState(); renderQuickLinks(); toastMsg('Pinned to Home Screen');
  closeSheets();
});
if($('#shExt')) $('#shExt').addEventListener('click', () => {
  const url = currentEntry().url || buildSearchUrl(getActiveEngine(), 'news');
  if(typeof window.LumenNative !== 'undefined'){
    try{ window.LumenNative.openExternalUrl(url); }catch(_){}
  } else {
    window.open(url, '_blank', 'noopener,noreferrer');
  }
  closeSheets();
});
const shNativeBtn = $('#shNativeShare');
if(shNativeBtn){
  shNativeBtn.addEventListener('click', () => {
    const cur = currentEntry();
    const raw = cur.url || 'https://www.google.com';
    const cleaned = state.cleanUrlShare ? cleanTrackingUrl(raw) : raw;
    if(typeof window.LumenNative !== 'undefined'){
      try{ window.LumenNative.shareText(cur.title || 'Smart Browser', cleaned); }catch(_){}
    } else if(navigator.share){
      navigator.share({ title: cur.title || 'Smart Browser', url: cleaned }).catch(() => copyText(cleaned));
    } else {
      copyText(cleaned);
    }
    closeSheets();
  });
}

/* ---------- VOICE SEARCH ---------- */
function startVoice(){
  if(typeof window.LumenNative !== 'undefined'){
    try{ window.LumenNative.startVoiceSearch(); return; }catch(_){}
  }
  openSheet('voiceSheet');
  const SR = window.SpeechRecognition || window.webkitSpeechRecognition;
  if(SR){
    try{
      recognition = new SR();
      recognition.lang = 'en-US';
      recognition.interimResults = false;
      $('#voiceStatus').textContent = 'Listening… Speak now';
      recognition.onresult = ev => {
        const text = ev.results[0][0].transcript;
        $('#voiceStatus').textContent = `"${text}"`;
        setTimeout(() => { closeSheets(); navigateTo(text); }, 400);
      };
      recognition.onerror = () => { $('#voiceStatus').textContent = 'Mic unavailable — tap a quick query below'; };
      recognition.start();
    }catch(_){ $('#voiceStatus').textContent = 'Tap a quick voice query below'; }
  } else { $('#voiceStatus').textContent = 'Tap a quick voice query below'; }
}
$('#micBtn').addEventListener('click', startVoice);
document.querySelectorAll('.vchip').forEach(btn => {
  btn.addEventListener('click', () => { closeSheets(); navigateTo(btn.dataset.vq); });
});

/* ---------- SHEETS CONTROLLER (GPU LAYER PRE-WARM & CLOSE LOCK) ---------- */
let _uiAnimatingUntil = 0;
window.__lumenMarkAnimating = function(ms){
  _uiAnimatingUntil = Math.max(_uiAnimatingUntil, performance.now() + (Number(ms) || 460));
};
const _sheetCloseTimers = new WeakMap();
const _sheetOpenRafs = new WeakMap();
let _scrimCloseTimer = 0;

function resetSheetDragStyles(el){
  if(!el) return;
  const prevTimer = _sheetCloseTimers.get(el);
  if(prevTimer){ clearTimeout(prevTimer); _sheetCloseTimers.delete(el); }
  const prevRaf = _sheetOpenRafs.get(el);
  if(prevRaf){ cancelAnimationFrame(prevRaf); _sheetOpenRafs.delete(el); }
  el.classList.remove('dragging', 'snapping', 'dismissing', 'sheet-closing', 'sheet-prep', 'sheet-swap-out');
  el.style.removeProperty('--drag-y');
  el.style.removeProperty('--sheet-close-dur');
  el.style.removeProperty('--sheet-close-fade');
  el.style.transform = '';
  el.style.transition = '';
}
function openSheet(id){
  const target = document.getElementById(id);
  if(!target) return;
  if(id === 'menuSheet' && typeof window.syncMenuBadges === 'function'){
    setTimeout(() => { try{ window.syncMenuBadges(); }catch(_){} }, 360);
  }
  document.querySelectorAll('.sheet.show, .sheet.sheet-prep').forEach(s => {
    if(s !== target){
      const r = _sheetOpenRafs.get(s);
      if(r){ cancelAnimationFrame(r); _sheetOpenRafs.delete(s); }
      const pt = _sheetCloseTimers.get(s);
      if(pt){ clearTimeout(pt); _sheetCloseTimers.delete(s); }
      s.classList.remove('show', 'sheet-prep', 'sheet-warm', 'dragging', 'snapping', 'dismissing', 'sheet-closing', 'sheet-swap-out');
    }
  });
  const prevOpen = _sheetOpenRafs.get(target);
  if(prevOpen){ cancelAnimationFrame(prevOpen); _sheetOpenRafs.delete(target); }
  const prevClose = _sheetCloseTimers.get(target);
  if(prevClose){ clearTimeout(prevClose); _sheetCloseTimers.delete(target); }
  resetSheetDragStyles(target);
  target.classList.remove('sheet-warm', 'sheet-prep', 'sheet-closing', 'sheet-swap-out');
  clearTimeout(_scrimCloseTimer);
  scrim.classList.remove('dragging-scrim', 'scrim-closing');
  scrim.style.opacity = '';
  scrim.classList.add('show');
  window.__lumenMarkAnimating(420);
  // v54 FluidUI compositor open: zero root-class recalc, zero visibility flip, instant GPU glide
  target.classList.add('show');
}
function closeSheets(stopRec=true, customDurMs=0){
  const dur = customDurMs ? Math.max(300, Math.min(420, Math.round(customDurMs))) : 340;
  const fadeDur = Math.max(240, dur - 60);
  let closedAny = false;
  document.querySelectorAll('.sheet.show, .sheet.sheet-prep').forEach(s => {
    closedAny = true;
    const prevRaf = _sheetOpenRafs.get(s);
    if(prevRaf){ cancelAnimationFrame(prevRaf); _sheetOpenRafs.delete(s); }
    const prevTimer = _sheetCloseTimers.get(s);
    if(prevTimer){ clearTimeout(prevTimer); _sheetCloseTimers.delete(s); }
    s.classList.remove('sheet-prep', 'dragging', 'snapping', 'dismissing');
    s.style.removeProperty('--drag-y');
    s.style.transform = '';
    s.style.transition = '';
    s.style.setProperty('--sheet-close-dur', `${dur}ms`);
    s.style.setProperty('--sheet-close-fade', `${fadeDur}ms`);
    s.classList.add('sheet-closing');
    s.classList.remove('show');
    const t = setTimeout(() => {
      s.classList.remove('sheet-closing');
      s.style.removeProperty('--sheet-close-dur');
      s.style.removeProperty('--sheet-close-fade');
      _sheetCloseTimers.delete(s);
      if(typeof window.syncOverlayState === 'function') window.syncOverlayState();
    }, dur + 30);
    _sheetCloseTimers.set(s, t);
  });

  if(scrim.classList.contains('show') || closedAny){
    clearTimeout(_scrimCloseTimer);
    scrim.classList.remove('dragging-scrim');
    scrim.style.opacity = '';
    scrim.classList.add('scrim-closing');
    scrim.classList.remove('show');
    _scrimCloseTimer = setTimeout(() => scrim.classList.remove('scrim-closing'), dur + 30);
    window.__lumenMarkAnimating(dur + 35);
  }
  if(stopRec && recognition){ try{ recognition.stop(); }catch(_){} recognition = null; }
}
scrim.addEventListener('click', () => closeSheets());
document.querySelectorAll('[data-close]').forEach(b => b.addEventListener('click', () => closeSheets()));

/* ---------- BUTTON WIRING ---------- */
$('#engineBtn').addEventListener('click', () => openSheet('engineSheet'));
$('#menuBtn').addEventListener('click', () => openSheet('menuSheet'));
if($('#openShieldBtn')) $('#openShieldBtn').addEventListener('click', () => openSheet('shieldSheet'));
$('#pageShieldBtn').addEventListener('click', () => openSheet('shieldSheet'));

$('#mNewTab').addEventListener('click', () => openNewTab(activeIncognito));
$('#mIncognito').addEventListener('click', () => toggleIncognitoMode());
if($('#mPrivate')) $('#mPrivate').addEventListener('click', () => togglePrivateMode());
$('#mSaved').addEventListener('click', () => { openSheet('bookmarksSheet'); _scheduleDeferredRender(renderBookmarks); });
$('#mHistory').addEventListener('click', () => { historyFilterDomain = ''; openSheet('historySheet'); _scheduleDeferredRender(renderHistory); });
$('#mDownloads').addEventListener('click', () => { openSheet('downloadsSheet'); _scheduleDeferredRender(renderDownloads); });
$('#mFind').addEventListener('click', () => { closeSheets(); openFind(); });
$('#mReader').addEventListener('click', () => {
  if(currentEntry().type === 'home'){ toastMsg('Open a page first for Reader Mode', '#FF9500'); return; }
  const nextReader = !state.readerMode;
  if(nextReader && zapperActive && typeof setZapper === 'function') setZapper(false);
  state.readerMode = nextReader; saveState(); applyReaderMode(); closeSheets();
  toastMsg(state.readerMode ? 'Reader Mode ON' : 'Reader Mode OFF');
});
if($('#mBgAudio')) $('#mBgAudio').addEventListener('click', () => {
  state.bgPlay = !state.bgPlay;
  saveState();
  $('#swBgPlay').dataset.on = String(state.bgPlay);
  if($('#mBgAudio')) $('#mBgAudio').classList.toggle('on', state.bgPlay);
  if(typeof window.LumenNative !== 'undefined' && window.LumenNative.setBgPlay){
    try{ window.LumenNative.setBgPlay(state.bgPlay); }catch(_){}
  }
  closeSheets();
  toastMsg(state.bgPlay ? 'Background Play ON · Controls in Android Notification' : 'Background Play OFF', state.bgPlay ? '#16a34a' : '#FF9500');
});
$('#mClearData').addEventListener('click', () => openClearDataSheet());
if($('#mWallpaper')) $('#mWallpaper').addEventListener('click', () => { openSheet('wallpaperSheet'); _scheduleDeferredRender(() => { renderWallpaperGrids(false); hydrateWpThumbs(); }); });
$('#mSettings').addEventListener('click', () => openSheet('settingsSheet'));
document.querySelectorAll('.theme-opt[data-theme]').forEach(btn => {
  btn.addEventListener('click', () => {
    state.theme = btn.dataset.theme; saveState(); applyTheme();
    toastMsg(`Theme: ${btn.textContent}`);
  });
});
$('#setWallpaperRow').addEventListener('click', () => { openSheet('wallpaperSheet'); _scheduleDeferredRender(() => { renderWallpaperGrids(false); hydrateWpThumbs(); }); });
$('#setEngineRow').addEventListener('click', () => openSheet('engineSheet'));
$('#setDnsRow').addEventListener('click', () => { openSheet('dnsSheet'); _scheduleDeferredRender(renderDnsSheet); });
$('#addQlBtn').addEventListener('click', () => {
  const maxAllowed = typeof getMaxShortcutsForUi === 'function' ? getMaxShortcutsForUi() : 16;
  if(state.quickLinks.length >= maxAllowed){
    toastMsg(`Max ${maxAllowed} shortcuts for this Home style`, '#FF9500');
    return;
  }
  const name = $('#customQlName').value.trim();
  const url  = $('#customQlUrl').value.trim();
  if(!name || !url){ toastMsg('Enter both name and URL', '#FF9500'); return; }
  const full = /^https?:\/\//i.test(url) ? url : `https://${url}`;
  const colors = ['#0A84FF','#34C759','#FF9500','#AF52DE','#FF2D55','#00B4D8'];
  state.quickLinks.push({ id: 'ql_' + Date.now(), name: name.slice(0, 11), color: colors[state.quickLinks.length % colors.length], url: full, icon: 'custom', desc: full });
  $('#customQlName').value = ''; $('#customQlUrl').value = '';
  saveState(); renderQuickLinks(); toastMsg(`Added ${name} to Home`);
});
$('#resetQlBtn').addEventListener('click', () => {
  state.quickLinks = JSON.parse(JSON.stringify(DEFAULT_QUICKLINKS));
  saveState(); renderQuickLinks(); toastMsg('Default 8 shortcuts restored', '#0A84FF');
});
$('#setShortcutRow').addEventListener('click', () => openSheet('manageShortcutsSheet'));
$('#setClearAllBtn').addEventListener('click', () => openClearDataSheet());

/* ---------- INIT ---------- */
checkAutoWallpaper(true);
setInterval(() => checkAutoWallpaper(false), 60000);
applyUiStyle();
renderQuickLinks();
try{ renderEngines(); }catch(_){}
applyZoomSettings();
renderActiveTab();
setTimeout(() => {
  try{ renderEngines(); }catch(_){}
  try{ renderDnsSheet(); }catch(_){}
  try{ renderWallpaperGrids(false); }catch(_){}
  try{ renderWeatherUI(); }catch(_){}
}, 140);
fetchLiveWeather(state.weather.lat, state.weather.lon, state.weather.city, false, state.weather.region);

/* ---------- NEO AURA LIVE WIDGETS SYNC ---------- */
function syncHomeUIs(){
  const now = new Date();
  const h24 = now.getHours();
  const m = now.getMinutes();
  const mins = String(m).padStart(2, '0');
  const daysFull = ['Sunday','Monday','Tuesday','Wednesday','Thursday','Friday','Saturday'];
  const daysShort = ['Sun','Mon','Tue','Wed','Thu','Fri','Sat'];
  const monthsShort = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'];
  const monthsFull = ['January','February','March','April','May','June','July','August','September','October','November','December'];

  const timeNum = state.use24h ? `${String(h24).padStart(2,'0')}:${mins}` : `${h24 % 12 || 12}:${mins}`;
  const ampm = state.use24h ? '24H' : (h24 >= 12 ? 'PM' : 'AM');
  const greet = h24 < 12 ? 'Good Morning' : (h24 < 17 ? 'Good Afternoon' : 'Good Evening');
  const pct = Math.round(((h24 * 60 + m) / 1440) * 100);
  const dateFull = `${daysFull[now.getDay()]}, ${now.getDate()} ${monthsFull[now.getMonth()]}`;
  const dateMed = `${daysFull[now.getDay()]}, ${now.getDate()} ${monthsShort[now.getMonth()]}`;
  const dateShort = `${daysShort[now.getDay()]}, ${now.getDate()} ${monthsShort[now.getMonth()]}`;

  const w = state.weather || defaultState.weather;
  const [cond, ico] = (WMO_MAP && WMO_MAP[w.code]) || ['Partly Cloudy','⛅'];
  const tempStr = fmtTemp(w.tempC);
  const hiLo = (w.highC !== null && w.lowC !== null) ? `H:${fmtTemp(w.highC)} · L:${fmtTemp(w.lowC)}` : 'Tap to load';
  const condStr = w.tempC !== null ? cond : 'Tap for live weather';
  const blockedStr = state.adblock ? String(state.blocked) : 'OFF';
  const savedMB = state.adblock ? `${state.dataSavedMB.toFixed(1)} MB` : 'Paused';
  const online = navigator.onLine !== false;
  const ui = normalizeUiStyle(state.uiStyle);

  if(ui === 'home'){
    _setTxt($('#h1Greet'), greet);
    _setTxt($('#h1ShieldCount'), blockedStr);
    _setTxt($('#h1PopTitle'), state.adblock ? 'Privacy Shield Active' : 'Privacy Shield Paused');
    _setTxt($('#h1PopSub'), state.adblock ? `${state.blocked} ads & trackers blocked · ${savedMB} saved` : 'Tap to re-enable protection');
    _setTxt($('#h1PopBadge'), state.adblock ? 'Protected' : 'Paused');
    // #h1PrivBtn is now 1-tap Wallpaper Changer in v23
    _setTxt($('#h1Time'), timeNum);
    _setTxt($('#h1AmPm'), ampm);
    _setTxt($('#h1Date'), dateMed);
    _setTxt($('#h1DayPct'), `${pct}% day`);
    _setTxt($('#h1WxCity'), w.city || 'Weather');
    _setTxt($('#h1WxIcon'), ico);
    _setTxt($('#h1WxTemp'), tempStr);
    _setTxt($('#h1WxCond'), condStr);
    _setTxt($('#h1WxHiLo'), hiLo);
    _setTxt($('#h1BlockedStat'), state.adblock ? `${state.blocked} blocked` : 'Paused');
    _setTxt($('#h1SavedStat'), savedMB);
    _setTxt($('#h1ShieldSub'), state.adblock ? 'Ads & trackers filtered' : 'Tap to re-enable');
  } else if(ui === 'bento'){
    _setTxt($('#calmDate'), dateFull);
    _setTxt($('#h2StatusPill'), !online ? 'Offline' : (state.adblock ? 'Protected' : 'Ads Visible'));
    _setTxt($('#h2Time'), state.use24h ? timeNum : `${timeNum} ${ampm}`);
    _setTxt($('#h2DayPct'), `${pct}% of day`);
    _setTxt($('#h2WxCity'), (w.city || 'Weather').toUpperCase());
    _setTxt($('#h2WxIcon'), ico);
    _setTxt($('#h2WxTemp'), tempStr);
    _setTxt($('#h2WxMeta'), w.tempC !== null ? `${cond} · ${hiLo}` : 'Tap for live weather');
    _setTxt($('#calmSavedLink'), `Saved · ${state.bookmarks.length}`);
  } else if(ui === 'shield'){
    const nd = $('#h3NetDot'); if(nd) nd.classList.toggle('offline', !online);
    _setTxt($('#h3GreetDate'), `${greet} · ${dateShort}`);
    _setTxt($('#h3DataSaved'), savedMB);
    _setTxt($('#h3BlockedCount'), state.adblock ? `${state.blocked} blocked` : 'Ad-block off');
    const sw = $('#h3AdSwitch'); if(sw) sw.dataset.on = String(!!state.adblock);
    const pb = $('#h3PrivBtn'); if(pb) pb.classList.toggle('on', !!state.privateMode);
    const ib = $('#h3IncBtn'); if(ib) ib.classList.toggle('inc-on', !!activeIncognito);
    const db = $('#h3DnsBtn'); if(db) db.classList.toggle('on', state.dnsMode !== 'off');
  } else if(ui === 'media'){
    _setTxt($('#h4ShieldCount'), blockedStr);
    _setTxt($('#h4WxCity'), w.city || 'Weather');
    _setTxt($('#h4WxIcon'), ico);
    _setTxt($('#h4WxTemp'), tempStr);
    _setTxt($('#h4WxCond'), condStr);
    _setTxt($('#h4Time'), timeNum);
    _setTxt($('#h4Date'), dateShort);
    _setTxt($('#h4DayPct'), `${pct}% of day`);
    _setTxt($('#h4BlockedStat'), blockedStr);
    _setTxt($('#h4SavedStat'), state.adblock ? `${savedMB} saved` : 'Paused');
  }
}
function syncNeoWidgets(){ syncHomeUIs(); }

function _toggle12h24h(){
  state.use24h = !state.use24h; saveState(); syncHomeUIs();
  toastMsg(state.use24h ? '24-hour clock' : '12-hour clock', '#0A84FF');
}
function _swapFeed(el, updateFn){
  if(!el) return;
  el.classList.add('lg-swapping');
  setTimeout(() => {
    updateFn();
    requestAnimationFrame(() => el.classList.remove('lg-swapping'));
  }, 150);
}

const _h1ShBtn = $('#h1ShieldBtn'), _h1ShPop = $('#h1ShieldPopover');
if(_h1ShBtn && _h1ShPop){
  _h1ShBtn.addEventListener('click', () => {
    const open = !_h1ShPop.hidden;
    if(open){
      _h1ShPop.classList.add('lg-pop-hide');
      _h1ShBtn.setAttribute('aria-expanded', 'false');
      setTimeout(() => { _h1ShPop.hidden = true; }, 200);
    } else {
      _h1ShPop.hidden = false;
      _h1ShPop.classList.add('lg-pop-hide');
      _h1ShBtn.setAttribute('aria-expanded', 'true');
      requestAnimationFrame(() => _h1ShPop.classList.remove('lg-pop-hide'));
    }
  });
}
if($('#h1ShieldPopOpen')) $('#h1ShieldPopOpen').addEventListener('click', () => openSheet('shieldSheet'));
if($('#h1ShieldCard')) $('#h1ShieldCard').addEventListener('click', () => openSheet('shieldSheet'));
if($('#h1PrivBtn')) $('#h1PrivBtn').addEventListener('click', () => { rotateWallpaper(false); });
if($('#h1ViewAllBtn')) $('#h1ViewAllBtn').addEventListener('click', () => { openSheet('bookmarksSheet'); _scheduleDeferredRender(renderBookmarks); });
if($('#h1ClockCard')) $('#h1ClockCard').addEventListener('click', _toggle12h24h);
if($('#h1WxCard')) $('#h1WxCard').addEventListener('click', () => { openSheet('weatherSheet'); _scheduleDeferredRender(renderWeatherUI); });

const H1_CAT_DATA = {
  foryou: { s1:'Tech', t1:'Next-Gen Mobile Chips Cut Power Use by 40%', s2:'World', t2:'High-Speed Electric Rail Expands Express Routes', r1:'Deep-Ocean Sensor Grid Maps Climate Currents Live', r2:'Global Markets Hold Steady Ahead of Policy Update' },
  tech:   { s1:'Hardware', t1:'Mobile GPUs Bring Real-Time Ray Tracing to Handhelds', s2:'Web', t2:'Open-Source Engines Adopt Zero-Copy Glass Compositing', r1:'Passkey Adoption Crosses 70% Across Consumer Apps', r2:'Solid-State Battery Prototypes Reach 1,200 Cycles' },
  finance:{ s1:'Markets', t1:'Semiconductor Index Hits Record High on AI Demand', s2:'Green', t2:'Clean Energy Bond Issuance Climbs 28% Globally', r1:'Central Banks Signal Steady Rates Ahead of Retail Data', r2:'Fintech Platforms Roll Out Instant Cross-Border Payments' },
  world:  { s1:'Transit', t1:'Nordic Ports Unveil Zero-Emission Autonomous Terminals', s2:'Rail', t2:'Coastal High-Speed Rail Opens All-Electric Express Line', r1:'Ocean Buoy Network Maps North Atlantic Currents Live', r2:'Global Aviation Summit Sets Sustainable Fuel Targets' }
};
document.querySelectorAll('[data-h1-cat]').forEach(btn => {
  btn.addEventListener('click', () => {
    const d = H1_CAT_DATA[btn.dataset.h1Cat]; if(!d) return;
    document.querySelectorAll('[data-h1-cat]').forEach(p => { p.classList.toggle('active', p === btn); p.setAttribute('aria-selected', String(p === btn)); });
    _swapFeed($('#h1FeedBody'), () => {
      _setTxt($('#h1TrendSrc1'), d.s1); _setTxt($('#h1Trend1'), d.t1);
      _setTxt($('#h1TrendSrc2'), d.s2); _setTxt($('#h1Trend2'), d.t2);
      _setTxt($('#h1Read1'), d.r1); _setTxt($('#h1Read2'), d.r2);
    });
  });
});

if($('#h2StatusPill')) $('#h2StatusPill').addEventListener('click', () => openSheet('shieldSheet'));
if($('#h2ClockCard')) $('#h2ClockCard').addEventListener('click', _toggle12h24h);
if($('#h2WxCard')) $('#h2WxCard').addEventListener('click', () => { openSheet('weatherSheet'); _scheduleDeferredRender(renderWeatherUI); });

const H2_TAB_DATA = {
  top:      { s1:'Nature', c1:'Solar Orbiter Maps Upper Winds', s2:'Wired', c2:'Photonic Chips Enter Production', r1:'Coastal Electric Rail Cuts Commute Times by 35 Min', r2:'Ocean Buoy Network Releases Live Thermal Forecast' },
  science:  { s1:'Space', c1:'Deep-Space Relay Tests Laser Downlink', s2:'Quantum', c2:'Quantum Sensors Detect Subsurface Water', r1:'Arctic Research Vessel Completes Autonomous Mapping', r2:'Ocean Buoy Network Releases Live Thermal Forecast' },
  business: { s1:'Markets', c1:'Clean Tech Funds See Record Inflows', s2:'Chips', c2:'Chipmakers Expand Glass Substrate Lines', r1:'Coastal Electric Rail Cuts Commute Times by 35 Min', r2:'Global Logistics Firms Adopt Predictive Routing' }
};
document.querySelectorAll('[data-h2-tab]').forEach(btn => {
  btn.addEventListener('click', () => {
    const d = H2_TAB_DATA[btn.dataset.h2Tab]; if(!d) return;
    document.querySelectorAll('[data-h2-tab]').forEach(p => { p.classList.toggle('active', p === btn); p.setAttribute('aria-selected', String(p === btn)); });
    _swapFeed($('#h2FeedBody'), () => {
      _setTxt($('#h2CardSrc1'), d.s1); _setTxt($('#h2Card1'), d.c1);
      _setTxt($('#h2CardSrc2'), d.s2); _setTxt($('#h2Card2'), d.c2);
      _setTxt($('#h2Row1'), d.r1); _setTxt($('#h2Row2'), d.r2);
    });
  });
});

if($('#h3WpCycle')) $('#h3WpCycle').addEventListener('click', () => rotateWallpaper(false));
if($('#h3ThemeBtn')) $('#h3ThemeBtn').addEventListener('click', () => {
  state.theme = state.theme === 'dark' ? 'light' : 'dark';
  saveState(); applyTheme();
  toastMsg(state.theme === 'dark' ? 'Dark Mode ON' : 'Light Mode ON', '#0A84FF');
});
if($('#h3ShieldOpen')) $('#h3ShieldOpen').addEventListener('click', () => openSheet('shieldSheet'));
if($('#h3PrivBtn')) $('#h3PrivBtn').addEventListener('click', () => { togglePrivateMode(); syncHomeUIs(); });
if($('#h3IncBtn')) $('#h3IncBtn').addEventListener('click', () => { toggleIncognitoMode(); syncHomeUIs(); });
if($('#h3DnsBtn')) $('#h3DnsBtn').addEventListener('click', () => { openSheet('dnsSheet'); _scheduleDeferredRender(renderDnsSheet); });
if($('#h3BmBtn')) $('#h3BmBtn').addEventListener('click', () => { openSheet('bookmarksSheet'); _scheduleDeferredRender(renderBookmarks); });
document.querySelectorAll('[data-h3-mode]').forEach(btn => {
  btn.addEventListener('click', () => {
    const mode = btn.dataset.h3Mode;
    document.querySelectorAll('[data-h3-mode]').forEach(p => p.classList.toggle('active', p === btn));
    _swapFeed($('#h3PulseBody'), () => {
      if(mode === 'watch'){
        _setTxt($('#h3Tag1'), 'Video · 12 min'); _setTxt($('#h3Row1'), 'Watch: Inside Optical Silicon Fabrication Labs');
        _setTxt($('#h3Tag2'), 'Replay · Live');  _setTxt($('#h3Row2'), 'Watch: Orbital Launch & Telemetry Highlights');
      } else {
        _setTxt($('#h3Tag1'), 'Markets · Live');   _setTxt($('#h3Row1'), 'Global tech equities climb as semiconductor demand accelerates');
        _setTxt($('#h3Tag2'), 'Aerospace · 2h ago'); _setTxt($('#h3Row2'), 'New orbital relay cuts maritime satellite latency in half');
      }
    });
  });
});

const _h4Omni = $('#h4Omni');
if(_h4Omni){
  _h4Omni.addEventListener('keydown', e => {
    if(e.key === 'Enter' && _h4Omni.value.trim()) navigateTo(_h4Omni.value);
  });
}
if($('#h4ShieldBtn')) $('#h4ShieldBtn').addEventListener('click', () => openSheet('shieldSheet'));
if($('#h4ShieldCard')) $('#h4ShieldCard').addEventListener('click', () => openSheet('shieldSheet'));
if($('#h4WxCard')) $('#h4WxCard').addEventListener('click', () => { openSheet('weatherSheet'); _scheduleDeferredRender(renderWeatherUI); });
if($('#h4ClockCard')) $('#h4ClockCard').addEventListener('click', _toggle12h24h);
document.querySelectorAll('[data-h4-tab]').forEach(btn => {
  btn.addEventListener('click', () => {
    const mode = btn.dataset.h4Tab;
    document.querySelectorAll('[data-h4-tab]').forEach(p => p.classList.toggle('active', p === btn));
    _swapFeed($('#h4StreamBody'), () => {
      if(mode === 'video'){
        _setTxt($('#h4LeadSrc'), 'Watch Live · Featured');
        _setTxt($('#h4Lead'), 'Inside the New Era of All-Electric High-Speed Transit');
        _setTxt($('#h4Row1'), 'Video: How Ocean Buoys Track Deep Currents');
        _setTxt($('#h4Row2'), 'Replay: Solar Orbiter Telemetry Highlights');
      } else {
        _setTxt($('#h4LeadSrc'), 'Top Story · Bloomberg');
        _setTxt($('#h4Lead'), 'All-Electric Coastal Express Launches High-Speed Fleet');
        _setTxt($('#h4Row1'), 'Nordic Ocean Sensors Predict Winter Storm Tracks Early');
        _setTxt($('#h4Row2'), 'Orbital Research Satellites Test Direct Laser Links');
      }
    });
  });
});

$('#homeView').addEventListener('click', ev => {
  const sheetBtn = ev.target.closest('[data-open-sheet]');
  if(sheetBtn){
    const sid = sheetBtn.dataset.openSheet;
    openSheet(sid);
    if(sid === 'weatherSheet') _scheduleDeferredRender(renderWeatherUI);
    return;
  }
  const navBtn = ev.target.closest('[data-nav]');
  if(navBtn){
    navigateTo(navBtn.dataset.nav);
    return;
  }
  const navElBtn = ev.target.closest('[data-nav-el]');
  if(navElBtn){
    const targetEl = document.getElementById(navElBtn.dataset.navEl);
    if(targetEl && targetEl.textContent.trim()) navigateTo(targetEl.textContent.trim());
  }
});

_homeUiReady = true;
syncHomeUIs();

/* ---------- V12 INTERACTIONS: CUSTOM ENGINE SHEET, ADD SHORTCUT, NAV FLASH, DRAG HANDLES ---------- */
$('#openCustomEngSheetBtn').addEventListener('click', () => openSheet('customEngineSheet'));

// Add Shortcut from Home "+ Add" tile
$('#homeAddQlSaveBtn').addEventListener('click', () => {
  const maxAllowed = getMaxShortcutsForUi();
  if(state.quickLinks.length >= maxAllowed){
    toastMsg(`Maximum ${maxAllowed} shortcuts reached`, '#FF9500');
    closeSheets();
    return;
  }
  const name = $('#homeAddQlName').value.trim();
  let url = $('#homeAddQlUrl').value.trim();
  if(!name || !url){ toastMsg('Enter both name and URL', '#FF9500'); return; }
  if(!/^https?:\/\//i.test(url)) url = 'https://' + url;
  const colors = ['#0A84FF','#34C759','#FF9500','#AF52DE','#FF2D55','#00B4D8'];
  state.quickLinks.push({
    id: 'ql_' + Date.now(),
    name: name.slice(0, 11),
    color: colors[state.quickLinks.length % colors.length],
    url,
    icon: 'custom',
    desc: url
  });
  saveState();
  renderQuickLinks();
  closeSheets();
  toastMsg(`Added ${name} to Home`, '#0A84FF');
});

// Temporary color flash + click animation on ALL bottom nav buttons
document.querySelectorAll('.navrow .navbtn').forEach(btn => {
  let _tapTimer = 0;
  btn.addEventListener('click', () => {
    btn.classList.remove('tap-flash');
    clearTimeout(_tapTimer);
    requestAnimationFrame(() => {
      btn.classList.add('tap-flash');
      _tapTimer = setTimeout(() => btn.classList.remove('tap-flash'), 320);
    });
  });
});

// Pure iOS spring & velocity drag-to-dismiss math (zero layout thrash, 60Hz/120Hz)
const LumenMotionPhysics = {
  computeRubberBandDy(rawDy, containerHeight){
    if(rawDy >= 0) return rawDy;
    const h = Math.max(180, Number(containerHeight) || 400);
    const limit = Math.min(44, Math.max(24, h * 0.09));
    const pull = Math.abs(rawDy) * 0.24;
    return -((pull * limit) / (pull + limit));
  },
  computeVelocity(samples, endTime){
    if(!samples || samples.length < 2) return 0;
    const last = samples[samples.length - 1];
    if(typeof endTime === 'number' && (endTime - last.t) > 75) return 0;
    let ref = samples[0];
    for(let i = samples.length - 2; i >= 0; i--){
      ref = samples[i];
      if(last.t - ref.t >= 48) break;
    }
    const dt = last.t - ref.t;
    if(dt < 1) return 0;
    return (last.y - ref.y) / dt;
  },
  shouldDismissDrag(opts){
    const dy = Number(opts && opts.dy) || 0;
    const vy = Number(opts && opts.vy) || 0;
    const h = Math.max(180, Number(opts && opts.containerHeight) || 400);
    const moved = !!(opts && opts.moved);
    const elapsedMs = Number(opts && opts.elapsedMs) || 0;
    if(!moved && Math.abs(dy) < 6 && elapsedMs < 350) return true;
    if(vy < -0.25) return false;
    const distThreshold = Math.min(110, Math.max(64, h * 0.22));
    if(dy > distThreshold) return true;
    if(dy > 20 && vy > 0.48) return true;
    return false;
  },
  computeScrimOpacity(dy, containerHeight){
    if(dy <= 0) return 1;
    const h = Math.max(220, (Number(containerHeight) || 400) * 0.88);
    return Math.max(0.12, Math.min(1, 1 - (dy / h)));
  },
  computeDismissDurationMs(remainingPx, vy){
    const speed = Math.max(0.45, Math.min(2.6, Math.abs(vy) || 0.72));
    const ms = Math.round(Math.max(0, remainingPx) / speed);
    return Math.max(220, Math.min(380, ms));
  }
};
window.LumenMotionPhysics = LumenMotionPhysics;

let _tabMotionTimer = null;
function triggerTabSwitchMotion(dir){
  const entry = currentEntry();
  const target = entry.type === 'home' ? $('#homeView') : pageview;
  if(!target) return;
  const cls = dir === 'next' ? 'tab-switch-next' : (dir === 'prev' ? 'tab-switch-prev' : 'tab-switch-fade');
  target.classList.remove('tab-switch-next', 'tab-switch-prev', 'tab-switch-fade');
  clearTimeout(_tabMotionTimer);
  requestAnimationFrame(() => {
    target.classList.add(cls);
    _tabMotionTimer = setTimeout(() => {
      target.classList.remove('tab-switch-next', 'tab-switch-prev', 'tab-switch-fade');
    }, 320);
  });
}

// Working Drag-to-Dismiss Handle (.grabber) on ALL Sheets & Tabs Drawer (60Hz/120Hz Spring Physics)
function attachDragHandle(container, isSheet, onClose){
  const handle = container ? container.querySelector('.grabber') : null;
  if(!handle) return;
  const backdrop = isSheet ? scrim : $('#tabsView');
  let startY = 0, startTime = 0, rawDy = 0, visualDy = 0, containerH = 400;
  let dragging = false, moved = false, rafId = 0, snapTimer = 0;
  let samples = [];

  const applyFrame = () => {
    rafId = 0;
    if(!dragging) return;
    const y = visualDy;
    container.style.setProperty('--drag-y', `${y.toFixed(1)}px`);
    if(backdrop){
      backdrop.style.opacity = String(LumenMotionPhysics.computeScrimOpacity(y, containerH));
    }
  };

  const onStart = ev => {
    if(ev.button !== undefined && ev.button !== 0) return;
    clearTimeout(snapTimer);
    dragging = true;
    moved = false;
    rawDy = 0;
    visualDy = 0;
    startY = ev.clientY;
    startTime = performance.now();
    containerH = container.getBoundingClientRect().height || 400;
    samples = [{ y: ev.clientY, t: startTime }];
    container.classList.remove('snapping', 'dismissing');
    container.style.removeProperty('--sheet-close-dur');
    container.style.setProperty('--drag-y', '0px');
    container.classList.add('dragging');
    if(backdrop) backdrop.classList.add('dragging-scrim');
    if(handle.setPointerCapture){
      try{ handle.setPointerCapture(ev.pointerId); }catch(_){}
    }
  };

  const onMove = ev => {
    if(!dragging) return;
    rawDy = ev.clientY - startY;
    if(Math.abs(rawDy) >= 6) moved = true;
    visualDy = LumenMotionPhysics.computeRubberBandDy(rawDy, containerH);
    const now = performance.now();
    samples.push({ y: ev.clientY, t: now });
    if(samples.length > 8) samples.shift();
    if(!rafId) rafId = requestAnimationFrame(applyFrame);
  };

  const onEnd = () => {
    if(!dragging) return;
    dragging = false;
    if(rafId){ cancelAnimationFrame(rafId); rafId = 0; }
    const now = performance.now();
    const vy = LumenMotionPhysics.computeVelocity(samples, now);
    const elapsedMs = now - startTime;
    const dismiss = LumenMotionPhysics.shouldDismissDrag({
      dy: rawDy,
      vy,
      containerHeight: containerH,
      moved,
      elapsedMs
    });

    container.classList.remove('dragging');
    if(backdrop){
      backdrop.classList.remove('dragging-scrim');
      backdrop.style.opacity = '';
    }

    if(dismiss){
      const dur = LumenMotionPhysics.computeDismissDurationMs(Math.max(40, containerH - Math.max(0, visualDy)), vy);
      container.style.removeProperty('--drag-y');
      onClose(dur);
    } else {
      container.classList.add('snapping');
      container.style.removeProperty('--drag-y');
      snapTimer = setTimeout(() => {
        container.classList.remove('snapping');
      }, 440);
    }
  };

  handle.addEventListener('pointerdown', onStart);
  handle.addEventListener('pointermove', onMove);
  handle.addEventListener('pointerup', onEnd);
  handle.addEventListener('pointercancel', onEnd);
}

document.querySelectorAll('.sheet').forEach(sheet => {
  attachDragHandle(sheet, true, dur => closeSheets(true, dur));
});
attachDragHandle($('#tabsDrawer'), false, dur => closeTabsDrawer(dur));

/* ---------- V13 POWER FEATURES: SITE SETTINGS, SWIPE GESTURES, FORCE DARK, ZAPPER, UNDO TAB, PIN LOCK ---------- */
const PERM_DEFS = [
  { key:'location',      label:'Location',            desc:'Access GPS & approximate location', cycle:['ask','allow','block'] },
  { key:'camera',        label:'Camera',              desc:'Use device camera on websites',     cycle:['ask','allow','block'] },
  { key:'microphone',    label:'Microphone',          desc:'Use mic for voice & calls',         cycle:['ask','allow','block'] },
  { key:'notifications', label:'Notifications',       desc:'Show site alerts & updates',        cycle:['ask','allow','block'] },
  { key:'popups',        label:'Pop-ups & Redirects', desc:'Block intrusive pop-up windows',    cycle:['block','allow'] },
  { key:'javascript',    label:'JavaScript',          desc:'Run interactive page scripts',      cycle:['allow','block'] },
  { key:'cookies',       label:'3rd-Party Cookies',   desc:'Cross-site advertising cookies',    cycle:['block','allow'] },
  { key:'autoplay',      label:'Auto-Play Media',     desc:'Allow video/audio to play automatically', cycle:['allow','block'] }
];

let siteScope = 'global';
let closedTabsStack = [];

function cleanTrackingUrl(urlStr){
  try{
    const u = new URL(urlStr);
    const bad = ['fbclid','gclid','dclid','msclkid','igshid','mc_cid','mc_eid','ref','si'];
    [...u.searchParams.keys()].forEach(k => {
      if(k.toLowerCase().startsWith('utm_') || bad.includes(k.toLowerCase())) u.searchParams.delete(k);
    });
    return u.toString();
  }catch(_){
    return urlStr;
  }
}

function updateUndoTabBtn(){
  const b = $('#tabUndoBanner');
  if(b && !closedTabsStack.length) b.classList.add('hidden');
}

function restoreLastClosedTab(){
  if(!closedTabsStack.length) return;
  const restored = closedTabsStack.pop();
  restored.id = state.nextTabId++;
  state.tabs.push(restored);
  state.activeTabId = restored.id;
  activeIncognito = false;
  clearTimeout(tabUndoTimer);
  const bar = $('#tabUndoBanner');
  if(bar) bar.classList.add('hidden');
  saveState();
  updateUndoTabBtn();
  renderTabsGrid();
  renderActiveTab();
  toastMsg('Closed tab restored', '#34C759');
}

$('#toastUndoBtn').addEventListener('click', () => {
  if(toastUndoAction){
    const fn = toastUndoAction;
    toastUndoAction = null;
    toast.classList.remove('show');
    fn();
  }
});
$('#undoClosedTabBtn').addEventListener('click', restoreLastClosedTab);

/* --- Site Settings & Site Permissions --- */
function getCurrentDomainForPerms(){
  const cur = currentEntry();
  return (cur && cur.type !== 'home' && cur.domain) ? cur.domain : null;
}

function renderSitePermissions(){
  const dom = getCurrentDomainForPerms();
  const hasSite = !!dom;
  $('#siteScopeCurrent').style.display = hasSite ? '' : 'none';
  if(!hasSite) siteScope = 'global';

  $('#siteScopeGlobal').classList.toggle('active', siteScope === 'global');
  $('#siteScopeCurrent').classList.toggle('active', siteScope === 'current');

  const banner = $('#siteDomainBanner');
  if(siteScope === 'current' && dom){
    banner.textContent = `Custom permissions for ${dom}`;
    banner.classList.remove('hidden');
  } else {
    banner.classList.add('hidden');
  }

  const store = (siteScope === 'current' && dom)
    ? Object.assign({}, state.sitePerms, state.perSitePerms[dom] || {})
    : state.sitePerms;

  const list = $('#sitePermsList');
  list.innerHTML = '';
  PERM_DEFS.forEach(p => {
    const val = store[p.key] || p.cycle[0];
    const row = document.createElement('div');
    row.className = 'perm-row';
    const labelMap = { allow:'Allow', ask:'Ask', block:'Block' };
    row.innerHTML = `
      <div class="perm-info"><b>${escHtml(p.label)}</b><span>${escHtml(p.desc)}</span></div>
      <button class="perm-pill ${val}">${labelMap[val] || val}</button>`;
    row.querySelector('.perm-pill').addEventListener('click', () => {
      const next = p.cycle[(p.cycle.indexOf(val) + 1) % p.cycle.length];
      if(siteScope === 'current' && dom){
        if(!state.perSitePerms[dom]) state.perSitePerms[dom] = {};
        state.perSitePerms[dom][p.key] = next;
      } else {
        state.sitePerms[p.key] = next;
      }
      saveState();
      renderSitePermissions();
      toastMsg(`${p.label}: ${labelMap[next]}`, next === 'block' ? '#FF3B30' : '#34C759');
    });
    list.appendChild(row);
  });
}

function openSiteSettings(preferCurrent=false){
  const dom = getCurrentDomainForPerms();
  siteScope = (preferCurrent && dom) ? 'current' : 'global';
  renderSitePermissions();
  openSheet('siteSettingsSheet');
}

$('#siteScopeGlobal').addEventListener('click', () => { siteScope = 'global'; renderSitePermissions(); });
$('#siteScopeCurrent').addEventListener('click', () => { siteScope = 'current'; renderSitePermissions(); });
$('#resetSitePermsBtn').addEventListener('click', () => {
  const dom = getCurrentDomainForPerms();
  if(siteScope === 'current' && dom){
    delete state.perSitePerms[dom];
    toastMsg(`Reset permissions for ${dom}`);
  } else {
    state.sitePerms = JSON.parse(JSON.stringify(defaultState.sitePerms));
    toastMsg('Default site permissions restored');
  }
  saveState();
  renderSitePermissions();
});
$('#setSiteSettingsRow').addEventListener('click', () => openSiteSettings(false));
if($('#mSitePerms')) $('#mSitePerms').addEventListener('click', () => openSiteSettings(true));
$('#urlChipBtn').addEventListener('click', () => openBraveSiteInfo());

/* --- Force Web Dark Mode & Desktop Site & Clean URL & Swipe Toggles --- */
function syncPowerToggles(){
  $('#swForceWebDark').dataset.on = String(!!state.forceWebDark);
  $('#swSwipeGestures').dataset.on = String(!!state.swipeGestures);
  $('#swCleanUrl').dataset.on = String(!!state.cleanUrlShare);
  $('#mForceDark').classList.toggle('on', !!state.forceWebDark);
  $('#mDesktopSite').classList.toggle('on', !!state.desktopSite);
  pageview.classList.toggle('force-dark', !!state.forceWebDark);
  pageview.classList.toggle('desktop-site', !!state.desktopSite);
  $('#deskTag').classList.toggle('hidden', !state.desktopSite);
  $('#setPinSub').textContent = state.pinCode ? 'Enabled · 4-digit PIN active' : 'Off · Tap to set 4-digit PIN';
}

$('#swForceWebDark').addEventListener('click', () => {
  state.forceWebDark = !state.forceWebDark; saveState(); syncPowerToggles();
  toastMsg(state.forceWebDark ? 'Force Web Dark Mode ON' : 'Force Web Dark Mode OFF', '#0A84FF');
});
$('#mForceDark').addEventListener('click', () => {
  state.forceWebDark = !state.forceWebDark; saveState(); syncPowerToggles(); closeSheets();
  toastMsg(state.forceWebDark ? 'AMOLED Web Dark ON' : 'Web Dark OFF', '#0A84FF');
});
$('#mDesktopSite').addEventListener('click', () => {
  state.desktopSite = !state.desktopSite; saveState(); syncPowerToggles(); closeSheets();
  toastMsg(state.desktopSite ? 'Desktop Site ON' : 'Mobile Site ON', '#0A84FF');
});
$('#swSwipeGestures').addEventListener('click', () => {
  state.swipeGestures = !state.swipeGestures; saveState(); syncPowerToggles();
  toastMsg(state.swipeGestures ? 'Bottom Swipe Gestures ON' : 'Swipe Gestures OFF', '#8b5cf6');
});
$('#swCleanUrl').addEventListener('click', () => {
  state.cleanUrlShare = !state.cleanUrlShare; saveState(); syncPowerToggles();
  toastMsg(state.cleanUrlShare ? 'Clean URL Sharing ON' : 'Clean URL Sharing OFF', '#34C759');
});

/* --- Element Zapper (Brave-Style Tap to Hide Page Elements + Undo) --- */
function updateZapperUi(){
  const statusEl = $('#zapperStatus');
  const undoBtn = $('#undoZapperBtn');
  const isNative = typeof window.LumenNative !== 'undefined';
  const count = zappedElements.length;
  if(statusEl){
    statusEl.textContent = count > 0
      ? `⚡ Zapper · ${count} hidden`
      : '⚡ Zapper — Tap any element to hide';
  }
  if(undoBtn){
    undoBtn.classList.toggle('hidden', !(count > 0 || (isNative && zapperActive)));
  }
}
function setZapper(on){
  const onPage = currentEntry().type !== 'home';
  const nextActive = !!on && onPage;
  if(nextActive && state.readerMode){
    state.readerMode = false;
    saveState();
    applyReaderMode();
  }
  zapperActive = nextActive;
  pageview.classList.toggle('zapping', zapperActive);
  if($('#mZapper')) $('#mZapper').classList.toggle('on', zapperActive);
  const zb = $('#zapperBar');
  if(zb) zb.classList.toggle('show', zapperActive);
  if(screenEl) screenEl.classList.toggle('has-mode-bar', zapperActive || (!!state.readerMode && onPage));
  updateZapperUi();
  if(typeof window.LumenNative !== 'undefined'){
    try{
      window.LumenNative.setZapper(zapperActive);
      if(typeof window.syncNativeDockHeight === 'function') window.syncNativeDockHeight();
    }catch(_){}
  }
}
$('#mZapper').addEventListener('click', () => {
  if(currentEntry().type === 'home'){ toastMsg('Open a webpage first to use Zapper', '#FF9500'); return; }
  closeSheets();
  setZapper(!zapperActive);
  toastMsg(zapperActive ? 'Zapper ON — Tap any element to hide' : 'Zapper OFF', '#f59e0b');
});
$('#exitZapperBtn').addEventListener('click', () => {
  setZapper(false);
  toastMsg('Exited Element Zapper');
});
if($('#undoZapperBtn')){
  $('#undoZapperBtn').addEventListener('click', () => {
    if(typeof window.LumenNative !== 'undefined' && typeof window.LumenNative.undoZapper === 'function'){
      try{ window.LumenNative.undoZapper(); }catch(_){}
      toastMsg('Restored last hidden element', '#34C759');
      return;
    }
    const last = zappedElements.pop();
    if(!last || !last.el){
      updateZapperUi();
      return;
    }
    last.el.classList.remove('zap-hiding');
    last.el.style.display = last.prevDisplay || '';
    last.el.classList.add('zap-restoring');
    setTimeout(() => last.el.classList.remove('zap-restoring'), 260);
    updateZapperUi();
    toastMsg('Element restored', '#34C759');
  });
}
pageBody.addEventListener('click', ev => {
  if(!zapperActive) return;
  ev.preventDefault();
  ev.stopPropagation();
  let target = ev.target.closest('.res, .ad-unit, .ad-blocked-notice, .page-hero, .bg-media-card');
  if(!target && ev.target !== pageBody){
    let cur = ev.target;
    while(cur && cur.parentElement && cur.parentElement !== pageBody){
      cur = cur.parentElement;
    }
    if(cur && cur.parentElement === pageBody) target = cur;
  }
  if(!target || target.classList.contains('zap-hiding')) return;
  const record = { el: target, prevDisplay: target.style.display || '' };
  zappedElements.push(record);
  target.classList.add('zap-hiding');
  setTimeout(() => {
    if(target.classList.contains('zap-hiding')) target.style.display = 'none';
  }, 155);
  updateZapperUi();
  toastMsg('Element hidden · Tap Undo to restore', '#f59e0b');
}, true);

/* --- One-Handed Swipe Gestures on Bottom Dock --- */
(function initDockGestures(){
  const dockEl = $('.dock');
  if(!dockEl) return;
  let sx = 0, sy = 0, active = false;
  dockEl.addEventListener('pointerdown', ev => {
    if(!state.swipeGestures || ev.target.tagName === 'INPUT') return;
    active = true; sx = ev.clientX; sy = ev.clientY;
  });
  dockEl.addEventListener('pointerup', ev => {
    if(!active || !state.swipeGestures) return;
    active = false;
    const dx = ev.clientX - sx;
    const dy = ev.clientY - sy;
    if(dy < -42 && Math.abs(dy) > Math.abs(dx)){
      closeSheets();
      tabsViewIncognito = !!activeIncognito;
      renderTabsGrid();
      updateUndoTabBtn();
      openTabsDrawer();
    } else if(Math.abs(dx) > 54 && Math.abs(dx) > Math.abs(dy)){
      const list = activeIncognito ? incognitoTabs : state.tabs;
      if(list.length < 2) return;
      const curId = activeIncognito ? activeIncognitoTabId : state.activeTabId;
      const idx = list.findIndex(t => t.id === curId);
      const nextIdx = dx < 0 ? (idx + 1) % list.length : (idx - 1 + list.length) % list.length;
      const nextTab = list[nextIdx];
      if(activeIncognito) activeIncognitoTabId = nextTab.id;
      else { state.activeTabId = nextTab.id; saveState(); }
      renderActiveTab();
      if(typeof triggerTabSwitchMotion === 'function') triggerTabSwitchMotion(dx < 0 ? 'next' : 'prev');
      const entry = nextTab.history[nextTab.index] || { title:'Start Page' };
      toastMsg(`Switched tab: ${entry.title}`, '#0A84FF');
    }
  });
  dockEl.addEventListener('pointercancel', () => { active = false; });
})();

/* --- Privacy PIN Lock --- */
function showPinLock(){
  if(!state.pinCode) return;
  $('#pinUnlockInput').value = '';
  $('#pinErr').textContent = '';
  $('#pinOverlay').classList.add('show');
}
$('#setPinLockRow').addEventListener('click', () => {
  $('#pinSetupInput').value = '';
  openSheet('pinSheet');
});
$('#savePinBtn').addEventListener('click', () => {
  const v = $('#pinSetupInput').value.trim();
  if(!/^\d{4}$/.test(v)){ toastMsg('Enter a valid 4-digit number', '#FF9500'); return; }
  state.pinCode = v; saveState(); syncPowerToggles(); closeSheets();
  toastMsg('4-digit Privacy PIN saved', '#7c3aed');
});
$('#lockNowBtn').addEventListener('click', () => {
  if(!state.pinCode){ toastMsg('Set a 4-digit PIN first', '#FF9500'); return; }
  closeSheets(); showPinLock();
});
$('#removePinBtn').addEventListener('click', () => {
  state.pinCode = ''; saveState(); syncPowerToggles(); closeSheets();
  toastMsg('PIN Lock disabled');
});
function attemptPinUnlock(){
  if($('#pinUnlockInput').value.trim() === state.pinCode){
    $('#pinOverlay').classList.remove('show');
    toastMsg('Unlocked', '#34C759');
  } else {
    $('#pinErr').textContent = 'Incorrect PIN — try again';
    $('#pinUnlockInput').value = '';
  }
}
$('#pinUnlockBtn').addEventListener('click', attemptPinUnlock);
$('#pinUnlockInput').addEventListener('keydown', e => { if(e.key === 'Enter') attemptPinUnlock(); });

syncPowerToggles();
updateUndoTabBtn();

/* ---------- V14 BRAVE-STYLE SITE INFO (CONNECTION, COOKIES & DATA, CERTIFICATE) ---------- */
let siSubView = 'main';

function showSiView(view){
  const changed = siSubView !== view;
  siSubView = view;
  const views = { main: $('#siMainView'), cookies: $('#siCookiesView'), cert: $('#siCertView') };
  views.main.classList.toggle('hidden', view !== 'main');
  views.cookies.classList.toggle('hidden', view !== 'cookies');
  views.cert.classList.toggle('hidden', view !== 'cert');
  $('#siBackBtn').classList.toggle('hidden', view === 'main');
  const activeEl = views[view];
  if(changed && activeEl){
    activeEl.classList.remove('si-sub-enter');
    requestAnimationFrame(() => activeEl.classList.add('si-sub-enter'));
  }
}

function openBraveSiteInfo(){
  const cur = currentEntry();
  const dom = (cur && cur.domain) ? cur.domain : 'lumen.browser';
  const isHttps = !cur.url || /^https:/i.test(cur.url);

  $('#siDomain').textContent = dom;
  $('#siFav').innerHTML = navigator.onLine
    ? `<img src="https://www.google.com/s2/favicons?domain=${encodeURIComponent(dom)}&sz=64" alt="" loading="lazy" onerror="this.parentElement.textContent='🌐'">`
    : '🌐';

  $('#siConnTitle').textContent = isHttps ? 'Connection is secure' : 'Connection is not secure';
  $('#siConnSub').textContent = isHttps ? 'HTTPS verified · Tap for certificate' : 'Unencrypted HTTP connection';

  const siteCookies = (state.perSitePerms && state.perSitePerms[dom] && state.perSitePerms[dom].cookies)
    || (state.sitePerms && state.sitePerms.cookies) || 'block';
  const cookiesAllowed = siteCookies === 'allow';
  $('#siCookiesSub').textContent = cookiesAllowed ? 'Third-party cookies allowed' : 'Third-party cookies blocked';
  $('#si3pStatus').textContent = cookiesAllowed ? 'Allowed' : 'Blocked';
  $('#si3pSwitch').dataset.on = String(cookiesAllowed);

  const kb = (state.siteStorageKB && state.siteStorageKB[dom]) || 0;
  $('#siStoredBytes').textContent = kb > 0 ? `${kb} KB stored data` : '0 B stored data';

  const lastVisit = (state.siteVisits && state.siteVisits[dom]) || 'Today';
  $('#siLastVisited').textContent = 'Last visited today';
  $('#siVisitCount').textContent = lastVisit;

  $('#certHost').textContent = `www.${dom.replace(/^www\./, '')}`;
  $('#certCn').textContent = dom;
  $('#certProto').textContent = isHttps ? 'HTTPS · TLS 1.3' : 'HTTP (Unencrypted)';
  if($('#certStatus')) $('#certStatus').textContent = isHttps ? 'Encrypted & Valid HTTPS' : 'Not Encrypted';

  showSiView('main');
  openSheet('siteInfoSheet');
}

$('#siBackBtn').addEventListener('click', () => showSiView('main'));
$('#siConnRow').addEventListener('click', () => showSiView('cert'));
$('#siCookiesRow').addEventListener('click', () => showSiView('cookies'));
$('#siOpenPermsRow').addEventListener('click', () => openSiteSettings(true));
$('#si3pSwitch').addEventListener('click', () => {
  const dom = getCurrentDomainForPerms();
  if(!dom) return;
  if(!state.perSitePerms) state.perSitePerms = {};
  if(!state.perSitePerms[dom]) state.perSitePerms[dom] = {};
  const curVal = state.perSitePerms[dom].cookies || (state.sitePerms && state.sitePerms.cookies) || 'block';
  const nextVal = curVal === 'allow' ? 'block' : 'allow';
  state.perSitePerms[dom].cookies = nextVal;
  saveState();
  openBraveSiteInfo();
  showSiView('cookies');
  toastMsg(nextVal === 'allow' ? `Third-party cookies allowed for ${dom}` : `Third-party cookies blocked for ${dom}`, nextVal === 'allow' ? '#FF9500' : '#34C759');
});
$('#siClearSiteDataBtn').addEventListener('click', () => {
  const dom = getCurrentDomainForPerms();
  if(dom && state.siteStorageKB){
    state.siteStorageKB[dom] = 0;
    saveState();
  }
  if(typeof window.LumenNative !== 'undefined'){
    try{ window.LumenNative.clearSiteData(currentEntry().url || ''); }catch(_){}
  }
  $('#siStoredBytes').textContent = '0 B stored data';
  toastMsg(`Cleared stored data for ${dom || 'site'}`, '#34C759');
});


/* ============================================================================
   ANDROID NATIVE WEBVIEW (CHROMIUM) BRIDGE v3 — ALL BUGS & FEATURES FIXED
   ============================================================================ */
(function initLumenNativeBridge(){
  if(typeof window.LumenNative === 'undefined'){
    // Even in web preview, enforce PIN Lock on launch if configured
    if(state.pinCode) showPinLock();
    return;
  }
  const N = window.LumenNative;
  let nativeCanGoBack = false;
  let nativeCanGoForward = false;
  let adSaveTimer = null;

  document.documentElement.classList.add('native-apk');
  const style = document.createElement('style');
  style.textContent = `
    .native-apk .pageview.show { background: transparent !important; pointer-events: none !important; }
    .native-apk .pageview .page-scroll { display: none !important; }
  `;
  document.head.appendChild(style);

  function getEffectiveSitePerms(domain){
    const base = Object.assign({}, state.sitePerms || {});
    if(domain && state.perSitePerms && state.perSitePerms[domain]){
      Object.assign(base, state.perSitePerms[domain]);
    }
    return base;
  }

  function pushAllNativeSettings(domain){
    try{
      N.setAdBlockConfig(!!state.adblock, !!state.blockTrackers, !!state.blockPopups);
      N.setZoom(Number(state.pageZoom) || 100, !!state.forceZoom);
      N.setDesktopMode(!!state.desktopSite);
      N.setForceDark(!!state.forceWebDark);
      N.setBgPlay(!!state.bgPlay);
      N.setIncognito(!!activeIncognito);
      N.setSitePermissions(JSON.stringify(getEffectiveSitePerms(domain)));
    }catch(_){}
  }

  window.syncNativeDockHeight = function(){
    const zapOpen = $('#zapperBar') && $('#zapperBar').classList.contains('show');
    const rdrOpen = $('#readerBar') && $('#readerBar').classList.contains('show');
    let h = 126;
    if(zapOpen) h += 54;
    if(rdrOpen) h += 54;
    try{ N.setDockHeightDp(h); }catch(_){}
  };

  window.syncNativeStatusBarIcons = function(){
    try{
      const liveBrowsing = screenEl.classList.contains('browsing-live');
      const isDarkUi = screenEl.classList.contains('dark') || (screenEl.classList.contains('has-wallpaper') && screenEl.classList.contains('wp-photo'));
      N.setSystemBarDarkIcons(!isDarkUi || liveBrowsing);
    }catch(_){}
  };

  let _overlayShrinkTimer = 0;
  let _lastModalSent = null;
  let _lastOverlayFsSent = null;
  let _lastDarkBarIconsSent = null;
  let _dockHeightRaf = 0;
  function _scheduleDockSync(){
    if(_dockHeightRaf) return;
    _dockHeightRaf = requestAnimationFrame(() => {
      _dockHeightRaf = 0;
      if(typeof window.syncNativeDockHeight === 'function') window.syncNativeDockHeight();
    });
  }
  function syncOverlayState(){
    const anySheet = !!document.querySelector('.sheet.show, .sheet.sheet-prep');
    const tabsOpen = $('#tabsView').classList.contains('show') || $('#tabsView').classList.contains('tabs-prep');
    const pinOpen = $('#pinOverlay').classList.contains('show') || ($('#imgPreviewOverlay') && $('#imgPreviewOverlay').classList.contains('show'));
    const sugOpen = $('#suggestions').classList.contains('show');
    const findOpen = $('#findBar').classList.contains('show');
    const onHome = currentEntry().type === 'home';
    screenEl.classList.toggle('on-web', !onHome);
    const modalOpen = !!(anySheet || tabsOpen || pinOpen || sugOpen || findOpen);
    if(_lastModalSent !== modalOpen){
      _lastModalSent = modalOpen;
      try{ if(N && N.setAnySheetOpen) N.setAnySheetOpen(modalOpen); }catch(_){}
    }
    if(typeof window.syncNativeAdSlot === "function") window.syncNativeAdSlot();
    const liveBrowsing = !onHome && !modalOpen;
    clearTimeout(_overlayShrinkTimer);
    const applyLiveState = (targetLive) => {
      screenEl.classList.toggle('browsing-live', !onHome);
      const wantFs = !targetLive;
      if(_lastOverlayFsSent !== wantFs){
        _lastOverlayFsSent = wantFs;
        try{ N.setOverlayFullscreen(wantFs); }catch(_){}
      }
      const isDarkUi = screenEl.classList.contains('dark') || (screenEl.classList.contains('has-wallpaper') && screenEl.classList.contains('wp-photo'));
      const wantDarkIcons = !isDarkUi || targetLive;
      if(_lastDarkBarIconsSent !== wantDarkIcons){
        _lastDarkBarIconsSent = wantDarkIcons;
        try{ N.setSystemBarDarkIcons(wantDarkIcons); }catch(_){}
      }
      if(!modalOpen) _scheduleDockSync();
    };
    if(!liveBrowsing){
      applyLiveState(false);
    } else {
      const stillAnimating = performance.now() < _uiAnimatingUntil;
      if(stillAnimating){
        const waitMs = Math.max(40, Math.min(440, Math.ceil(_uiAnimatingUntil - performance.now())));
        _overlayShrinkTimer = setTimeout(() => {
          const recheckSheet = !!document.querySelector('.sheet.show, .sheet.sheet-prep');
          const recheckTabs = $('#tabsView').classList.contains('show') || $('#tabsView').classList.contains('tabs-prep');
          if(!recheckSheet && !recheckTabs && currentEntry().type !== 'home'){
            applyLiveState(true);
          }
        }, waitMs);
      } else {
        applyLiveState(true);
      }
    }
  }

  const _openSheet = window.openSheet;
  const _closeSheets = window.closeSheets;
  const _renderActiveTab = window.renderActiveTab;
  const _navigateTo = window.navigateTo;
  const _syncPowerToggles = window.syncPowerToggles;
  const _applyZoomSettings = window.applyZoomSettings;
  const _updateAdblockUI = window.updateAdblockUI;
  const _renderSitePermissions = window.renderSitePermissions;

  window.syncOverlayState = syncOverlayState;
  const _openTabsDrawer = window.openTabsDrawer;
  if(typeof _openTabsDrawer === 'function'){
    window.openTabsDrawer = function(){
      clearTimeout(_overlayShrinkTimer);
      screenEl.classList.remove('browsing-live');
      if(_lastOverlayFsSent !== true){
        _lastOverlayFsSent = true;
        try{ N.setOverlayFullscreen(true); }catch(_){}
      }
      _openTabsDrawer();
      _scheduleOverlaySync();
    };
  }
  window.openSheet = function(id){
    clearTimeout(_overlayShrinkTimer);
    screenEl.classList.remove('browsing-live');
    if(_lastOverlayFsSent !== true){
      _lastOverlayFsSent = true;
      try{ N.setOverlayFullscreen(true); }catch(_){}
    }
    _openSheet(id);
    _scheduleOverlaySync();
  };
  window.closeSheets = function(stopRec, customDurMs){
    _closeSheets(stopRec, customDurMs);
    syncOverlayState();
  };
  window.renderActiveTab = function(resetScroll){
    _renderActiveTab(resetScroll);
    const tab = activeTab();
    const entry = currentEntry();
    const tabKey = (activeIncognito ? 'inc_' : 'reg_') + tab.id;
    try{
      if(entry.type === 'home'){
        N.showHome();
        nativeCanGoBack = false;
        nativeCanGoForward = false;
        $('#backBtn').classList.add('disabled');
        $('#fwdBtn').classList.add('disabled');
        if($('#zapperBar')) $('#zapperBar').classList.remove('show');
        if($('#readerBar')) $('#readerBar').classList.remove('show');
      } else {
        N.loadUrl(entry.url, tabKey);
        $('#backBtn').classList.remove('disabled');
        $('#fwdBtn').classList.toggle('disabled', !nativeCanGoForward);
      }
      pushAllNativeSettings(entry.domain);
    }catch(_){}
    syncOverlayState();
  };
  window.navigateTo = function(rawInput, customTitle, qlMeta){
    _navigateTo(rawInput, customTitle, qlMeta);
    syncOverlayState();
  };
  window.syncPowerToggles = function(){
    _syncPowerToggles();
    pushAllNativeSettings(currentEntry().domain);
  };
  window.applyZoomSettings = function(){
    _applyZoomSettings();
    try{ N.setZoom(Number(state.pageZoom) || 100, !!state.forceZoom); }catch(_){}
  };
  window.updateAdblockUI = function(){
    _updateAdblockUI();
    try{ N.setAdBlockConfig(!!state.adblock, !!state.blockTrackers, !!state.blockPopups); }catch(_){}
  };
  window.renderSitePermissions = function(){
    _renderSitePermissions();
    try{ N.setSitePermissions(JSON.stringify(getEffectiveSitePerms(currentEntry().domain))); }catch(_){}
  };

  $('#swBgPlay').addEventListener('click', () => {
    try{ N.setBgPlay(!!state.bgPlay); }catch(_){}
  });
  $('#si3pSwitch').addEventListener('click', () => {
    try{ N.setSitePermissions(JSON.stringify(getEffectiveSitePerms(currentEntry().domain))); }catch(_){}
  });

  omni.addEventListener('focus', () => { try{ N.setOverlayFullscreen(true); }catch(_){} });
  omni.addEventListener('blur', () => setTimeout(syncOverlayState, 180));
  let _obsSyncRaf = 0;
  const _scheduleOverlaySync = () => {
    if(_obsSyncRaf) return;
    _obsSyncRaf = requestAnimationFrame(() => { _obsSyncRaf = 0; syncOverlayState(); });
  };
  ['tabsView','suggestions','findBar','pinOverlay','imgPreviewOverlay'].forEach(id => {
    const el = document.getElementById(id);
    if(el){
      new MutationObserver(_scheduleOverlaySync).observe(el, { attributes:true, attributeFilter:['class'] });
    }
  });

  const _openBraveSiteInfo = window.openBraveSiteInfo;
  window.openBraveSiteInfo = function(){
    _openBraveSiteInfo();
    try{
      const raw = N.getSslInfo();
      if(raw){
        const info = JSON.parse(raw);
        if(info.cn) $('#certCn').textContent = info.cn;
        if($('#certOrg')) $('#certOrg').textContent = info.org || 'Not specified';
        if(info.issuer && $('#certIssuer')) $('#certIssuer').textContent = info.issuer;
        if(info.validFrom && $('#certValidFrom')) $('#certValidFrom').textContent = info.validFrom;
        if(info.validUntil && $('#certValidUntil')) $('#certValidUntil').textContent = info.validUntil;
        if($('#certSerial')) $('#certSerial').textContent = info.serial || '—';
        if($('#certSha256')) $('#certSha256').textContent = info.sha256 || '—';
      }
    }catch(_){}
  };

  window.onNativeNavState = function(url, title, canBack, canFwd){
    nativeCanGoBack = !!canBack;
    nativeCanGoForward = !!canFwd;
    const entry = currentEntry();
    if(entry && entry.type !== 'home'){
      if(url && url !== 'about:blank'){
        entry.url = url;
        try{ entry.domain = new URL(url).hostname.replace(/^www\./, ''); }catch(_){}
        if(document.activeElement !== omni) omni.value = getOmniboxDisplayText(entry);
      }
      if(title) entry.title = title;
      $('#backBtn').classList.remove('disabled');
      $('#fwdBtn').classList.toggle('disabled', !nativeCanGoForward);
    }
  };

  window.onNativePageFinished = function(url, title){
    const entry = currentEntry();
    if(entry && entry.type !== 'home'){
      entry.url = url || entry.url;
      entry.title = title || entry.title;
      try{ entry.domain = new URL(url).hostname.replace(/^www\./, ''); }catch(_){}
      if(document.activeElement !== omni) omni.value = getOmniboxDisplayText(entry);
      try{ N.setSitePermissions(JSON.stringify(getEffectiveSitePerms(entry.domain))); }catch(_){}
    }
  };

  window.onNativeAdBlocked = function(domain, type){
    if(activeIncognito) return;
    state.blocked = (state.blocked || 0) + 1;
    if(type === 'tracker'){
      state.trackersBlocked = (state.trackersBlocked || 0) + 1;
    }
    state.dataSavedMB = +((state.dataSavedMB || 0) + 0.04).toFixed(2);
    clearTimeout(adSaveTimer);
    adSaveTimer = setTimeout(() => saveState(), 600);
    _updateAdblockUI();
    if(typeof syncNeoWidgets === 'function') syncNeoWidgets();
  };

  window.onNativeFindResult = function(current, total){
    $('#findCount').textContent = `${current}/${total}`;
  };

  window.onNativeVoiceResult = function(spoken){
    closeSheets();
    if(spoken && spoken.trim()) navigateTo(spoken.trim());
  };
  window.onNativeVoiceUnavailable = function(){
    openSheet('voiceSheet');
    $('#voiceStatus').textContent = 'Voice recognizer unavailable — tap a quick query';
  };

  window.onNativeDownloadStarted = function(fileName, sizeLabel, ref, mime){
    if(!activeIncognito && fileName){
      state.downloads.unshift({
        name: fileName,
        size: sizeLabel || 'Downloaded',
        date: 'Just now',
        ref: ref || '',
        mime: mime || '*/*'
      });
      if(state.downloads.length > 40) state.downloads.pop();
      saveState();
      if($('#downloadsSheet').classList.contains('show')) renderDownloads();
    }
  };

  window.openUrlInNewTabFromNative = function(url){
    if(!url) return;
    openNewTab(activeIncognito);
    navigateTo(url);
  };

  window.closeAnyNativeOverlay = function(){
    if($('#pinOverlay').classList.contains('show')) return true;
    if($('#imgPreviewOverlay') && $('#imgPreviewOverlay').classList.contains('show')){ $('#imgPreviewOverlay').classList.remove('show'); syncOverlayState(); return true; }
    if(document.querySelector('.sheet.show')){ closeSheets(); return true; }
    if($('#tabsView').classList.contains('show')){ closeTabsDrawer(250); syncOverlayState(); return true; }
    if($('#suggestions').classList.contains('show')){ $('#suggestions').classList.remove('show'); syncOverlayState(); return true; }
    if($('#findBar').classList.contains('show')){ closeFind(); syncOverlayState(); return true; }
    if(zapperActive){ setZapper(false); syncOverlayState(); return true; }
    if(state.readerMode && currentEntry().type !== 'home'){ state.readerMode = false; saveState(); applyReaderMode(); syncOverlayState(); return true; }
    return false;
  };

  window.goHomeFromNative = function(){
    $('#homeBtn').click();
  };

  window.onNativeAppResume = function(){
    if(state.pinCode){
      showPinLock();
      syncOverlayState();
    }
  };

  // Enforce Privacy PIN Lock immediately on app launch if enabled!
  if(state.pinCode){
    showPinLock();
  }
  pushAllNativeSettings(currentEntry().domain);
  syncOverlayState();
})();


/* ---------- CHROME-STYLE LONG-PRESS CONTEXT MENU & IMAGE PREVIEW ---------- */
let ctxCurrentImgUrl = '';
function openImagePreview(url){
  if(!url) return;
  ctxCurrentImgUrl = url;
  $('#imgPreviewEl').src = url;
  $('#imgPreviewOverlay').classList.add('show');
}
$('#imgPreviewClose').addEventListener('click', () => $('#imgPreviewOverlay').classList.remove('show'));
$('#imgPreviewOverlay').addEventListener('click', ev => {
  if(ev.target === $('#imgPreviewOverlay')) $('#imgPreviewOverlay').classList.remove('show');
});
$('#imgPreviewDl').addEventListener('click', () => {
  if(!ctxCurrentImgUrl) return;
  const fname = 'image-' + Date.now() + '.jpg';
  if(typeof window.LumenNative !== 'undefined'){
    try{ window.LumenNative.downloadUrl(ctxCurrentImgUrl, fname); }catch(_){}
  } else {
    window.open(ctxCurrentImgUrl, '_blank', 'noopener,noreferrer');
  }
  toastMsg('Downloading image…', '#0A84FF');
});
$('#imgPreviewShare').addEventListener('click', () => {
  if(!ctxCurrentImgUrl) return;
  if(typeof window.LumenNative !== 'undefined'){
    try{ window.LumenNative.shareText('Shared Image', ctxCurrentImgUrl); }catch(_){}
  } else {
    copyText(ctxCurrentImgUrl);
  }
});

window.onNativeContextMenu = function(type, imgUrl, linkUrl, title){
  const thumb = $('#ctxThumb');
  const titleEl = $('#ctxTitle');
  const subEl = $('#ctxSub');
  const actionsEl = $('#ctxActions');
  actionsEl.innerHTML = '';

  const targetUrl = (type === 'image' && imgUrl) ? imgUrl : (linkUrl || imgUrl || '');
  if(!targetUrl) return;

  if(type === 'image' && imgUrl){
    thumb.src = imgUrl;
    thumb.classList.remove('hidden');
    titleEl.textContent = title || 'Image';
    subEl.textContent = imgUrl;
  } else {
    thumb.classList.add('hidden');
    titleEl.textContent = title || extractDomain(targetUrl);
    subEl.textContent = targetUrl;
  }

  const addAction = (label, svgPath, fn) => {
    const b = document.createElement('button');
    b.className = 'ctx-btn';
    b.innerHTML = `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">${svgPath}</svg><span>${escHtml(label)}</span>`;
    b.addEventListener('click', () => { closeSheets(); fn(); });
    actionsEl.appendChild(b);
  };

  if(type === 'image' && imgUrl){
    addAction('Open image in new tab', '<path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"/><path d="M15 3h6v6"/><path d="M10 14L21 3"/>', () => {
      openNewTab(activeIncognito);
      navigateTo(imgUrl);
    });
    addAction('Preview image', '<rect x="3" y="4" width="18" height="16" rx="3"/><circle cx="9" cy="10" r="1.8"/><path d="M21 16l-5-5-4 4-2-2-7 7"/>', () => {
      openImagePreview(imgUrl);
    });
    addAction('Copy image link', '<rect x="9" y="9" width="11" height="11" rx="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/>', () => {
      copyText(imgUrl);
    });
    addAction('Download image', '<path d="M12 4v11"/><path d="M8 11.5l4 4 4-4"/><path d="M5 19h14"/>', () => {
      const fname = 'image-' + Date.now() + '.jpg';
      if(typeof window.LumenNative !== 'undefined'){
        try{ window.LumenNative.downloadUrl(imgUrl, fname); }catch(_){}
      }
    });
    addAction('Search image with Google Lens', '<circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/>', () => {
      const lensUrl = 'https://lens.google.com/uploadbyurl?url=' + encodeURIComponent(imgUrl);
      openNewTab(activeIncognito);
      navigateTo(lensUrl, 'Google Lens');
    });
    addAction('Share image', '<circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/><path d="M8.6 13.5l6.8 4M15.4 6.5l-6.8 4"/>', () => {
      if(typeof window.LumenNative !== 'undefined'){
        try{ window.LumenNative.shareText(title || 'Image', imgUrl); }catch(_){}
      } else { copyText(imgUrl); }
    });
  }

  if(linkUrl){
    addAction('Open link in new tab', '<path d="M12 5v14M5 12h14"/>', () => {
      openNewTab(activeIncognito);
      navigateTo(linkUrl);
    });
    addAction('Open in Incognito tab', '<path d="M3 11h18M5 11l2-5h10l2 5"/><circle cx="8" cy="16.5" r="2.2"/><circle cx="16" cy="16.5" r="2.2"/>', () => {
      openNewTab(true);
      navigateTo(linkUrl);
    });
    addAction('Copy link address', '<rect x="9" y="9" width="11" height="11" rx="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/>', () => {
      const cleaned = state.cleanUrlShare ? cleanTrackingUrl(linkUrl) : linkUrl;
      copyText(cleaned);
    });
    addAction('Share link', '<circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/><path d="M8.6 13.5l6.8 4M15.4 6.5l-6.8 4"/>', () => {
      const cleaned = state.cleanUrlShare ? cleanTrackingUrl(linkUrl) : linkUrl;
      if(typeof window.LumenNative !== 'undefined'){
        try{ window.LumenNative.shareText(title || 'Link', cleaned); }catch(_){}
      } else { copyText(cleaned); }
    });
  }

  openSheet('contextMenuSheet');
};

/* ========== V14: AI STUDIO SHEET INTERACTIONS (CATEGORY TABS, SEARCH, MENU COUNTS) ========== */
(function initAiStudioSheetBindings(){
  // 1. Settings Category Tabs & Instant Search Filter
  const catTabs = $('#settingsCatTabs');
  const setSearch = $('#settingsSearchInput');
  const setPanes = Array.from(document.querySelectorAll('.ai-set-pane'));
  let activeSetSec = 'layout';

  function renderSettingsVisibility(){
    const q = (setSearch ? setSearch.value : '').trim().toLowerCase();
    if(catTabs) catTabs.style.display = q ? 'none' : '';
    if(!q){
      setPanes.forEach(p => p.classList.toggle('active', p.dataset.pane === activeSetSec));
      return;
    }
    let matched = 0;
    setPanes.forEach(p => {
      const hay = (p.dataset.keywords || '') + ' ' + p.textContent.toLowerCase();
      const ok = hay.includes(q);
      p.classList.toggle('active', ok);
      if(ok) matched++;
    });
    if(!matched) setPanes.forEach(p => p.classList.add('active'));
  }

  if(catTabs){
    catTabs.querySelectorAll('.ai-cat-pill').forEach(btn => {
      btn.addEventListener('click', () => {
        activeSetSec = btn.dataset.sec || 'layout';
        catTabs.querySelectorAll('.ai-cat-pill').forEach(b => b.classList.toggle('active', b === btn));
        renderSettingsVisibility();
      });
    });
  }
  if(setSearch){
    setSearch.addEventListener('input', renderSettingsVisibility);
  }

  // 2. Menu Live Counts & Inline Zoom +/- Buttons
  function syncMenuBadges(){
    const bm = $('#mBmCount'); if(bm) bm.textContent = String(state.bookmarks.length);
    const hi = $('#mHistCount'); if(hi) hi.textContent = String(state.history.length);
    const dl = $('#mDlCount'); if(dl) dl.textContent = String(state.downloads.length);
    const pr = $('#mPrivState'); if(pr) pr.textContent = state.privateMode ? 'On' : 'Off';
    const fl = $('#mFloatState'); if(fl) fl.textContent = state.floatBallMode ? 'On' : 'Off';
    const flBtn = $('#mFloatBall'); if(flBtn) flBtn.classList.toggle('on', !!state.floatBallMode);
    const bg = $('#mBgAudio'); if(bg) bg.classList.toggle('on', !!state.bgPlay);
  }
  window.syncMenuBadges = syncMenuBadges;
  const menuBtnEl = $('#menuBtn');
  if(menuBtnEl) menuBtnEl.addEventListener('click', syncMenuBadges);

  const mzDec = $('#mzDec');
  const mzInc = $('#mzInc');
  if(mzDec) mzDec.addEventListener('click', () => {
    state.pageZoom = Math.max(50, (state.pageZoom || 100) - 10);
    saveState(); applyZoomSettings();
  });
  if(mzInc) mzInc.addEventListener('click', () => {
    state.pageZoom = Math.min(200, (state.pageZoom || 100) + 10);
    saveState(); applyZoomSettings();
  });

  // 3. Tabs Switcher: Live Regular/Incognito Counts + Instant Search Filter
  const tabsSearch = $('#tabsSearchInput');
  function syncTabsExtras(){
    const nc = $('#segNormalCnt'); if(nc) nc.textContent = String(state.tabs.length);
    const ic = $('#segIncCnt'); if(ic) ic.textContent = String(incognitoTabs.length);
    const q = (tabsSearch ? tabsSearch.value : '').trim().toLowerCase();
    document.querySelectorAll('#tabsGrid .v15-tab-card, #tabsGrid .tab-card').forEach(card => {
      card.style.display = LumenBrowserUtils.matchesTabSearch(card.textContent, q) ? '' : 'none';
    });
  }
  if(tabsSearch) tabsSearch.addEventListener('input', syncTabsExtras);
  let _tabsExtRaf = 0;
  const _schedTabsExtras = () => {
    if(_tabsExtRaf) return;
    _tabsExtRaf = requestAnimationFrame(() => { _tabsExtRaf = 0; syncTabsExtras(); });
  };
  ['tabsBtn', 'segNormal', 'segIncognito', 'closeAllTabsBtn'].forEach(id => {
    const el = $('#' + id);
    if(el) el.addEventListener('click', _schedTabsExtras);
  });
  const gridObs = new MutationObserver(_schedTabsExtras);
  const tg = $('#tabsGrid');
  if(tg) gridObs.observe(tg, { childList: true });
})();

/* ========== V18: CHROME-MATCHING APP-ONLY SECURE DNS CALLBACK ========== */
window.onNativeDnsStatus = function(active, name, count){
  const dot = $('#dnsLiveDot'); if(dot) dot.classList.toggle('on', !!active);
  const hero = $('#dnsHero'); if(hero) hero.classList.toggle('active-dns', !!active);
  const st = $('#dnsHeroState');
  if(st) st.textContent = active ? `Lumen DoH Active · ${count || 0} queries` : 'Current Service Provider';
  const tag = $('#dnsProtoTag'); if(tag) tag.textContent = active ? 'DoH' : 'STD';
  if(!active && state.dnsMode !== 'off'){
    state.dnsMode = 'off'; saveState(); renderDnsSheet(); updateWidgets();
  }
};


/* ---------- V24: OMNIBOX LOADING PROGRESS LINE ---------- */
(function(){
  const box = document.querySelector('.omnibox');
  if(!box) return;
  let line = document.getElementById('omniProgLine');
  if(!line){
    line = document.createElement('div');
    line.id = 'omniProgLine';
    line.className = 'omni-prog-line';
    box.appendChild(line);
  }
  let hideTimer = 0;
  window.onNativeLoadProgress = function(pct){
    clearTimeout(hideTimer);
    if(pct <= 0){
      line.classList.remove('active');
      line.style.setProperty('--prog-scale', '0');
      return;
    }
    line.classList.add('active');
    const sc = Math.max(0.08, Math.min(1, (Number(pct) || 0) / 100));
    line.style.setProperty('--prog-scale', String(sc));
    if(pct >= 100){
      hideTimer = setTimeout(() => {
        line.classList.remove('active');
        setTimeout(() => { if(!line.classList.contains('active')) line.style.setProperty('--prog-scale', '0'); }, 200);
      }, 220);
    }
  };
})();


/* ---------- V25: SHOW FULL LINK & DYNAMIC DOCK CLEARANCE ---------- */
function getOmniboxDisplayText(entry){
  if(!entry || entry.type === 'home') return '';
  if(state.showFullUrl) return entry.url || entry.domain || '';
  return entry.type === 'search' ? (entry.query || entry.url || '') : (entry.domain || entry.url || '');
}
(function(){
  const swFull = $('#swFullUrl');
  if(swFull){
    swFull.dataset.on = String(!!state.showFullUrl);
    swFull.addEventListener('click', () => {
      state.showFullUrl = !state.showFullUrl;
      swFull.dataset.on = String(state.showFullUrl);
      saveState();
      const cur = currentEntry();
      if(cur && cur.type !== 'home' && document.activeElement !== omni){
        omni.value = getOmniboxDisplayText(cur);
      }
      toastMsg(state.showFullUrl ? 'Showing full links in search bar' : 'Showing short domain');
    });
  }
  omni.addEventListener('focus', () => {
    const cur = currentEntry();
    if(cur && cur.type !== 'home' && cur.url && state.showFullUrl){
      omni.value = cur.url;
    }
  });
  function syncDockCssVar(){
    const dw = document.querySelector('.dock-wrap');
    const h = dw ? Math.ceil(dw.getBoundingClientRect().height) : 120;
    const safeBot = parseFloat(getComputedStyle(document.documentElement).getPropertyValue('--safe-bottom')) || 0;
    const dockOnly = Math.max(88, Math.round(h - safeBot));
    document.documentElement.style.setProperty('--dock-px', (dockOnly + 6) + 'px');
  }
  syncDockCssVar();
  window.addEventListener('resize', syncDockCssVar);
  setTimeout(syncDockCssVar, 200);
})();


/* ---------- V26: SHOW FULL LINK INSIDE SEARCH BAR SUGGESTIONS ---------- */
(function(){
  function injectFullLinkBar(){
    const sug = document.getElementById('suggestions');
    const cur = currentEntry();
    if(!sug || !cur || cur.type === 'home' || !cur.url) return;
    let bar = document.getElementById('sugFullLinkBar');
    if(!bar){
      bar = document.createElement('div');
      bar.id = 'sugFullLinkBar';
      bar.className = 'sug-full-link-bar';
      sug.prepend(bar);
    }
    const isFull = !!state.showFullUrl;
    bar.innerHTML =
      `<button type="button" class="sug-full-link-btn" id="sugFullToggleBtn">${isFull ? 'Show Domain' : 'Show Full Link'}</button>`;
    const btn = document.getElementById('sugFullToggleBtn');
    if(btn){
      btn.addEventListener('mousedown', e => e.preventDefault());
      btn.addEventListener('click', e => {
        e.stopPropagation();
        state.showFullUrl = !state.showFullUrl;
        saveState();
        omni.value = state.showFullUrl ? cur.url : getOmniboxDisplayText(cur);
        btn.textContent = state.showFullUrl ? 'Show Domain' : 'Show Full Link';
        toastMsg(state.showFullUrl ? 'Showing full link' : 'Showing short domain');
      });
    }
  }
  omni.addEventListener('focus', () => {
    const cur = currentEntry();
    if(cur && cur.type !== 'home' && cur.url){
      const sug = document.getElementById('suggestions');
      if(sug){
        sug.classList.add('show');
        injectFullLinkBar();
      }
    }
  });
  omni.addEventListener('input', () => {
    setTimeout(injectFullLinkBar, 0);
  });
})();


/* ---------- V27: LIVE INTERNET SEARCH SUGGESTIONS ---------- */
(function(){
  let _sugTimer = 0;
  let _lastSugQuery = '';
  omni.addEventListener('input', () => {
    clearTimeout(_sugTimer);
    const v = omni.value.trim();
    if(!v || v.length < 2 || isLikelyUrl(v)) return;
    const eng = getActiveEngine();
    _sugTimer = setTimeout(() => {
      if(document.activeElement !== omni) return;
      _lastSugQuery = v;
      if(typeof window.LumenNative !== 'undefined' && typeof window.LumenNative.fetchSearchSuggestions === 'function'){
        try{ window.LumenNative.fetchSearchSuggestions(v, eng.id || 'google'); }catch(_){}
      }
    }, 130);
  });

  window.onNativeSearchSuggestions = function(q, list){
    if(document.activeElement !== omni) return;
    if(omni.value.trim() !== q || !Array.isArray(list) || !list.length) return;
    const sug = document.getElementById('suggestions');
    if(!sug) return;
    sug.querySelectorAll('.sug-live-item').forEach(el => el.remove());
    const existing = new Set(Array.from(sug.querySelectorAll('.sug-item span:first-of-type')).map(s => s.textContent.toLowerCase()));
    list.forEach(term => {
      const t = String(term || '').trim();
      if(!t || existing.has(t.toLowerCase())) return;
      existing.add(t.toLowerCase());
      const btn = document.createElement('button');
      btn.className = 'sug-item sug-live-item';
      btn.innerHTML = `<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg><span>${escHtml(t)}</span><span class="sug-sub">Suggest</span>`;
      let _lx = 0, _ly = 0, _lmoved = false;
      btn.addEventListener('touchstart', ev => { const p = ev.touches[0]; _lx = p.clientX; _ly = p.clientY; _lmoved = false; }, { passive: true });
      btn.addEventListener('touchmove', ev => { const p = ev.touches[0]; if(Math.abs(p.clientX - _lx) > 10 || Math.abs(p.clientY - _ly) > 10) _lmoved = true; }, { passive: true });
      btn.addEventListener('mousedown', ev => ev.preventDefault());
      btn.addEventListener('click', ev => { if(_lmoved) return; ev.preventDefault(); navigateTo(t); });
      sug.appendChild(btn);
    });
    sug.classList.add('show');
  };
})();


/* ---------- V28: MOVEABLE SEARCH BAR (TOP / BOTTOM ON WEB ONLY) ---------- */
(function(){
  const box = document.getElementById('dockOmnibox');
  const posBtn = document.getElementById('omniPosBtn');

  function applyOmniboxPosition(){
    const onWeb = currentEntry().type !== 'home';
    const isTop = onWeb && !!state.topSearchBar;
    screenEl.classList.toggle('top-omni', isTop);
    const omni = document.getElementById('dockOmnibox');
    const dock = document.querySelector('.dock');
    if(omni && dock){
      if(isTop){
        if(omni.parentElement !== screenEl) screenEl.appendChild(omni);
      } else {
        if(omni.parentElement !== dock) dock.insertBefore(omni, dock.firstChild);
      }
    }
    if(posBtn) posBtn.classList.toggle('hidden', !onWeb);
    if(typeof window.LumenNative !== 'undefined' && typeof window.LumenNative.setTopBarHeightDp === 'function'){
      try{ window.LumenNative.setTopBarHeightDp(isTop ? 56 : 0); }catch(_){}
    }
    if(typeof window.syncNativeDockHeight === 'function') window.syncNativeDockHeight();
  }
  window.applyOmniboxPosition = applyOmniboxPosition;

  const _origSyncOverlay = window.syncOverlayState;
  const _origRenderTab = window.renderActiveTab;
  window.renderActiveTab = function(resetScroll){
    _origRenderTab(resetScroll);
    applyOmniboxPosition();
  };

  if(posBtn){
    posBtn.addEventListener('click', e => {
      e.stopPropagation();
      if(currentEntry().type === 'home') return;
      state.topSearchBar = !state.topSearchBar;
      saveState();
      applyOmniboxPosition();
      toastMsg(state.topSearchBar ? 'Search bar moved to top' : 'Search bar moved to bottom');
    });
  }

  if(box){
    let sy = 0, sx = 0, tracking = false;
    box.addEventListener('touchstart', e => {
      if(currentEntry().type === 'home' || e.touches.length !== 1) return;
      sy = e.touches[0].clientY;
      sx = e.touches[0].clientX;
      tracking = true;
    }, { passive: true });
    box.addEventListener('touchend', e => {
      if(!tracking || currentEntry().type === 'home') return;
      tracking = false;
      const t = e.changedTouches[0];
      const dy = t.clientY - sy;
      const dx = t.clientX - sx;
      if(Math.abs(dy) > 28 && Math.abs(dy) > Math.abs(dx) * 1.4){
        const wantTop = dy < 0;
        if(!!state.topSearchBar !== wantTop){
          state.topSearchBar = wantTop;
          saveState();
          applyOmniboxPosition();
          toastMsg(wantTop ? 'Search bar moved to top' : 'Search bar moved to bottom');
        }
      }
    }, { passive: true });
  }
  setTimeout(applyOmniboxPosition, 60);
})();


/* ---------- V31: NATIVE FLOATING BALL BRIDGE & SCROLL AUTO-HIDE ---------- */
(function(){
  const mBtn = document.getElementById('mFloatBall');
  const mState = document.getElementById('mFloatState');

  function applyFloatMode(){
    const onWeb = currentEntry().type !== 'home';
    const active = !!state.floatBallMode && onWeb;
    screenEl.classList.toggle('float-mode', active);
    if(mBtn) mBtn.classList.toggle('on', !!state.floatBallMode);
    if(mState) mState.textContent = state.floatBallMode ? 'On' : 'Off';
    const webBall = document.getElementById('lumenFloatBall');
    if(webBall && typeof window.LumenNative === 'undefined'){
      webBall.classList.toggle('hidden', !active);
    }
    if(typeof window.LumenNative !== 'undefined' && typeof window.LumenNative.setFloatBallMode === 'function'){
      try{ window.LumenNative.setFloatBallMode(active); }catch(_){}
    }
  }
  window.applyFloatMode = applyFloatMode;

  window.openMenuFromFloatBall = function(){
    if(typeof window.openMenuSheet === 'function') window.openMenuSheet();
    else openSheet('menuSheet');
  };

  window.onNativeWebScroll = function(dir){
    const hide = !(currentEntry().type === 'home' || state.floatBallMode) && (dir === 'down');
    screenEl.classList.toggle('web-bars-hidden', hide);
    screenEl.classList.toggle('top-omni-hidden', hide);
    if(window.LumenNative && window.LumenNative.setTopBarHidden){
      try{ window.LumenNative.setTopBarHidden(hide); }catch(_){}
    }
  };

  const _prevRender = window.renderActiveTab;
  window.renderActiveTab = function(resetScroll){
    screenEl.classList.remove('web-bars-hidden', 'top-omni-hidden');
    if(window.LumenNative && window.LumenNative.setTopBarHidden){
      try{ window.LumenNative.setTopBarHidden(false); }catch(_){}
    }
    _prevRender(resetScroll);
    applyFloatMode();
  };

  if(mBtn){
    mBtn.addEventListener('click', () => {
      state.floatBallMode = !state.floatBallMode;
      saveState();
      closeSheets();
      applyFloatMode();
      if(typeof window.applyOmniboxPosition === 'function') window.applyOmniboxPosition();
      if(typeof window.syncOverlayState === 'function') window.syncOverlayState();
      toastMsg(state.floatBallMode ? (currentEntry().type === 'home' ? 'Float Ball ON — will appear on websites' : 'Float Ball ON — tap ball for Menu') : 'Dock restored');
    });
  }

  // Smooth draggable web Float Ball (active when running outside Android APK)
  const webBall = document.getElementById('lumenFloatBall');
  if(webBall && typeof window.LumenNative === 'undefined'){
    let bDrag = false, bMoved = false, bx = 0, by = 0, bl = 16, bt = 320, dimTimer = 0;
    const armDim = () => {
      clearTimeout(dimTimer);
      webBall.classList.remove('dimmed');
      dimTimer = setTimeout(() => webBall.classList.add('dimmed'), 4000);
    };
    webBall.addEventListener('pointerdown', ev => {
      bDrag = true; bMoved = false;
      armDim();
      const rect = webBall.getBoundingClientRect();
      bx = ev.clientX - rect.left;
      by = ev.clientY - rect.top;
      bl = rect.left; bt = rect.top;
      try{ webBall.setPointerCapture(ev.pointerId); }catch(_){}
    });
    webBall.addEventListener('pointermove', ev => {
      if(!bDrag) return;
      const nx = Math.max(8, Math.min(window.innerWidth - 58, ev.clientX - bx));
      const ny = Math.max(24, Math.min(window.innerHeight - 68, ev.clientY - by));
      if(Math.abs(nx - bl) > 5 || Math.abs(ny - bt) > 5) bMoved = true;
      webBall.style.left = nx + 'px';
      webBall.style.top = ny + 'px';
    });
    const endDrag = () => {
      if(!bDrag) return;
      bDrag = false;
      armDim();
      if(!bMoved) openSheet('menuSheet');
    };
    webBall.addEventListener('pointerup', endDrag);
    webBall.addEventListener('pointercancel', endDrag);
  }

  setTimeout(applyFloatMode, 80);
})();

/* ---------- V35: ADAPTIVE PERFORMANCE TIER & SOURCE/ICON EXPORT SHEET ---------- */
(function initV35Enhancements(){
  try{
    const mem = typeof navigator.deviceMemory === 'number' ? navigator.deviceMemory : null;
    const cores = typeof navigator.hardwareConcurrency === 'number' ? navigator.hardwareConcurrency : null;
    const reduce = typeof window.matchMedia === 'function' && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    let tier = 'balanced';
    if(reduce || (mem !== null && mem <= 2) || (cores !== null && cores <= 2)) tier = 'low';
    else if((mem !== null && mem >= 6) || (cores !== null && cores >= 8)) tier = 'high';
    screenEl.classList.remove('perf-low', 'perf-balanced', 'perf-high');
    screenEl.classList.add('perf-' + tier);
  }catch(_){}

  const exportRow = document.getElementById('setExportV35Row');
  if(exportRow) exportRow.addEventListener('click', () => openSheet('exportV35Sheet'));

  const dlBtn = document.getElementById('downloadV35CodeBtn');
  if(dlBtn){
    dlBtn.addEventListener('click', async () => {
      try{
        const a = document.createElement('a');
        a.href = '/lumen_v48_full_code.txt';
        a.download = 'lumen_v48_full_code.txt';
        document.body.appendChild(a);
        a.click();
        a.remove();
        toastMsg('Downloading lumen_v48_full_code.txt', '#0A84FF');
      }catch(_){
        toastMsg('Open /lumen_v48_full_code.txt to save', '#FF9500');
      }
    });
  }

  const copyXmlBtn = document.getElementById('copyV35IconXmlBtn');
  if(copyXmlBtn){
    copyXmlBtn.addEventListener('click', () => {
      const xml = `<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
  <background android:drawable="@drawable/ic_lumen_bg" />
  <foreground android:drawable="@drawable/ic_lumen_fg" />
  <monochrome android:drawable="@drawable/ic_lumen_fg" />
</adaptive-icon>`;
      copyText(xml);
      toastMsg('Adaptive Icon XML copied', '#34C759');
    });
  }
})();


/* ---------- V36: COLD-START / APP-UPDATE RESTORE FIX (ZERO WHITE SCREEN) ---------- */
(function(){
  if(typeof window.LumenNative === 'undefined') return;
  try{
    const cur = currentEntry();
    if(cur && cur.type !== 'home' && cur.url){
      window.renderActiveTab(false);
    } else {
      window.LumenNative.showHome();
      if(typeof window.syncOverlayState === 'function') window.syncOverlayState();
    }
    if(typeof window.applyOmniboxPosition === 'function') window.applyOmniboxPosition();
    if(typeof window.applyFloatMode === 'function') window.applyFloatMode();
  }catch(_){}
})();


/* ---------- V39: SITE HISTORY TAP, REAL STORAGE BYTES, NOTIF PERM & RENDER CRASH RECOVERY ---------- */
(function(){
  const histRow = document.getElementById('siHistoryRow');
  if(histRow){
    histRow.addEventListener('click', () => {
      historyFilterDomain = getCurrentDomainForPerms() || '';
      renderHistory();
      openSheet('historySheet');
    });
  }

  function formatBytes(b){
    const n = Number(b) || 0;
    if(n <= 0) return '0 B stored data';
    if(n < 1024) return `${n} B stored data`;
    if(n < 1048576) return `${(n / 1024).toFixed(1)} KB stored data`;
    return `${(n / 1048576).toFixed(2)} MB stored data`;
  }

  window.onNativeSiteStorageBytes = function(host, bytes){
    const el = document.getElementById('siStoredBytes');
    if(el) el.textContent = formatBytes(bytes);
  };

  const _origSi = window.openBraveSiteInfo;
  if(typeof _origSi === 'function'){
    window.openBraveSiteInfo = function(){
      _origSi();
      try{
        const cur = currentEntry();
        if(cur && cur.url && window.LumenNative && window.LumenNative.querySiteStorageBytes){
          window.LumenNative.querySiteStorageBytes(cur.url);
        }
      }catch(_){}
    };
  }

  window.onNativeNotifPermChoice = function(host, choice){
    const dom = (host || getCurrentDomainForPerms() || '').replace(/^www\./, '');
    if(!dom) return;
    if(!state.perSitePerms) state.perSitePerms = {};
    if(!state.perSitePerms[dom]) state.perSitePerms[dom] = {};
    state.perSitePerms[dom].notifications = choice;
    saveState();
  };

  window.onNativeRenderCrash = function(){
    toastMsg('Page reloaded after renderer recovery', '#FF9500');
    setTimeout(() => { try{ window.renderActiveTab(false); }catch(_){} }, 250);
  };
})();


/* ---------- NATIVE AD SLOT SYNC (rAF-THROTTLED + DIFF-CACHED FOR 120HZ SCROLL) ---------- */
(function(){
  const adState = { capsule: false, calm: false };
  const slot = document.getElementById('homeAdSlot');
  const homeView = document.getElementById('homeView');
  const dockEl = document.querySelector('.dock');
  let _adSyncRaf = 0;
  let _lastAdSig = '';
  function updateSlotVisibility(){
    if(!slot) return;
    const style = (state && state.uiStyle) || 'neo';
    const ready = style === 'calm' ? adState.calm : adState.capsule;
    slot.classList.toggle('ad-ready', !!ready);
  }
  function _doSyncNativeAdSlot(){
    _adSyncRaf = 0;
    updateSlotVisibility();
    try{
      const N = window.LumenNative;
      if(!N || !N.syncNativeAdSlot) return;
      const style = (state && state.uiStyle) || 'neo';
      const isDark = screenEl.classList.contains('dark') || (screenEl.classList.contains('has-wallpaper') && screenEl.classList.contains('wp-photo'));
      const onHome = currentEntry().type === 'home';
      const anySheet = !!document.querySelector('.sheet.show');
      const tabsOpen = $('#tabsView').classList.contains('show');
      const pinOpen = $('#pinOverlay').classList.contains('show') || ($('#imgPreviewOverlay') && $('#imgPreviewOverlay').classList.contains('show'));
      const sugOpen = $('#suggestions').classList.contains('show');
      const findOpen = $('#findBar').classList.contains('show');
      const modalOpen = !!(anySheet || tabsOpen || pinOpen || sugOpen || findOpen);
      if(!slot || !onHome || modalOpen || !slot.classList.contains('ad-ready')){
        const sig = style + '|' + (isDark?1:0) + '|0';
        if(_lastAdSig !== sig){
          _lastAdSig = sig;
          N.syncNativeAdSlot(style, isDark, false, 0, 0, 0, 0);
        }
        return;
      }
      const r = slot.getBoundingClientRect();
      const dockTop = dockEl ? dockEl.getBoundingClientRect().top : window.innerHeight;
      const visible = r.width > 40 && r.height > 40 && r.top >= 4 && r.bottom <= (dockTop + 10);
      const lx = Math.round(r.left), ty = Math.round(r.top), rw = Math.round(r.width), rh = Math.round(r.height);
      const sig = style + '|' + (isDark?1:0) + '|' + (visible?1:0) + '|' + lx + '|' + ty + '|' + rw + '|' + rh;
      if(_lastAdSig !== sig){
        _lastAdSig = sig;
        N.syncNativeAdSlot(style, isDark, visible, lx, ty, rw, rh);
      }
    }catch(_){}
  }
  function syncNativeAdSlot(){
    if(_adSyncRaf) return;
    _adSyncRaf = requestAnimationFrame(_doSyncNativeAdSlot);
  }
  window.syncNativeAdSlot = syncNativeAdSlot;
  window.onNativeAdReady = function(kind, ready){
    if(kind === 'calm') adState.calm = !!ready;
    else adState.capsule = !!ready;
    syncNativeAdSlot();
  };
  if(homeView) homeView.addEventListener('scroll', () => {
    if(!adState.capsule && !adState.calm) return;
    syncNativeAdSlot();
  }, { passive: true });
  window.addEventListener('resize', syncNativeAdSlot, { passive: true });
  if(slot && typeof ResizeObserver !== 'undefined'){
    new ResizeObserver(() => {
      if(adState.capsule || adState.calm) syncNativeAdSlot();
    }).observe(slot);
  }
  setTimeout(syncNativeAdSlot, 400);
})();

/* ========== V48 KERNEL: SILENT IDLE DATA PRE-HYDRATION (ZERO LAYOUT THRASH) ========== */
(function v48IdleHydrate(){
  const tasks = [
    () => { try{ renderBookmarks(); }catch(_){} },
    () => { try{ renderHistory(); }catch(_){} },
    () => { try{ renderDownloads(); }catch(_){} },
    () => { try{ renderTabsGrid(); }catch(_){} },
    () => { try{ renderSitePermissions(); }catch(_){} }
  ];
  let idx = 0;
  function runNext(){
    if(idx >= tasks.length) return;
    if(document.hidden || (typeof _uiAnimatingUntil === 'number' && performance.now() < _uiAnimatingUntil)){
      setTimeout(runNext, 450);
      return;
    }
    const task = tasks[idx++];
    if(typeof window.requestIdleCallback === 'function'){
      window.requestIdleCallback(() => { task(); setTimeout(runNext, 120); }, { timeout: 1000 });
    } else {
      setTimeout(() => { task(); setTimeout(runNext, 120); }, 60);
    }
  }
  setTimeout(runNext, 500);
})();



/* v50: Pre-build wallpaper tiles during idle time so first tap opens at 120fps */
(function(){
  if(window.__v50PrewarmWp) return;
  window.__v50PrewarmWp = true;
  const warm = () => {
    try{ if(typeof renderWallpaperGrids === 'function') renderWallpaperGrids(false); }catch(_){}
  };
  if(typeof requestIdleCallback === 'function'){
    requestIdleCallback(warm, { timeout: 1800 });
  } else {
    setTimeout(warm, 1200);
  }
})();


/* =====================================================================
   SMART BROWSER: FULL-BLEED ADMOB SLOT, LIVE MARKETS (IN/US), PERSONALIZED NEWS
   ===================================================================== */
(function initSmartBrowserFeatures(){
  // 1. Full-Bleed AdMob Native Ad Slot Sync
  let _adReady = false;
  let _adHeightDp = 256;
  const AD_HOSTS = {
    home:   { host: 'homeAdHost',   slot: 'homeAdSlot' },
    bento:  { host: 'bentoAdHost',  slot: 'bentoAdSlot' },
    shield: { host: 'shieldAdHost', slot: 'shieldAdSlot' },
    media:  { host: 'mediaAdHost',  slot: 'mediaAdSlot' }
  };

  window.onNativeAdReady = function(ready, heightDp){
    _adReady = !!ready;
    if(heightDp && heightDp > 140 && heightDp < 360) _adHeightDp = Math.round(heightDp);
    Object.values(AD_HOSTS).forEach(pair => {
      const s = document.getElementById(pair.slot);
      const h = document.getElementById(pair.host);
      if(s) s.style.height = _adHeightDp + 'px';
      if(h) h.classList.toggle('ad-active', _adReady);
    });
    if(typeof window.syncSmartAdPosition === 'function') requestAnimationFrame(window.syncSmartAdPosition);
  };

  let _adRaf = 0;
  let _lastSig = '';
  function _doSyncSmartAd(){
    _adRaf = 0;
    try{
      const N = window.LumenNative;
      if(!N || typeof N.syncNativeAdSlot !== 'function') return;
      const onHome = typeof currentEntry === 'function' ? currentEntry().type === 'home' : true;
      const ui = typeof normalizeUiStyle === 'function' ? normalizeUiStyle(state.uiStyle) : 'home';
      const pair = AD_HOSTS[ui] || AD_HOSTS.home;
      const activeSlot = document.getElementById(pair.slot);
      const isDark = screenEl.classList.contains('dark') || (screenEl.classList.contains('has-wallpaper') && screenEl.classList.contains('wp-photo') && !screenEl.classList.contains('wp-light'));
      const modalOpen = !!(document.querySelector('.sheet.show, .tabs-view.show, #pinOverlay.show, #suggestions.show, #findBar.show'));
      const activeHost = document.getElementById(pair.host);
      if(activeHost) activeHost.classList.toggle('ad-paused', _adReady && modalOpen);
      if(!_adReady || !activeSlot || !onHome || modalOpen){
        const sig = 'hide|' + (isDark ? 1 : 0);
        if(_lastSig !== sig){ _lastSig = sig; N.syncNativeAdSlot(ui, isDark, false, 0, 0, 0, 0, 0); }
        return;
      }
      const r = activeSlot.getBoundingClientRect();
      const dockEl = document.querySelector('.dock');
      const dockTop = (dockEl ? dockEl.getBoundingClientRect().top : window.innerHeight) - 6;
      const visible = r.width > 80 && r.height > 80 && r.bottom > 2 && r.top < dockTop;
      const lx = +r.left.toFixed(2), ty = +r.top.toFixed(2), rw = +r.width.toFixed(2), rh = +r.height.toFixed(2), dt = +dockTop.toFixed(2);
      const sig = `${isDark?1:0}|${visible?1:0}|${lx}|${ty}|${rw}|${rh}|${dt}`;
      if(_lastSig !== sig){
        _lastSig = sig;
        N.syncNativeAdSlot(ui, isDark, visible, lx, ty, rw, rh, dt);
      }
    }catch(_){}
  }
  window.syncSmartAdPosition = function(){
    if(_adRaf) return;
    _adRaf = requestAnimationFrame(_doSyncSmartAd);
  };
  window.syncNativeAdSlot = window.syncSmartAdPosition;
  const hv = document.getElementById('homeView');
  if(hv){
    // Immediate same-frame sync on scroll & touchmove removes 1-frame lag jitter!
    hv.addEventListener('scroll', _doSyncSmartAd, { passive: true });
    hv.addEventListener('touchmove', _doSyncSmartAd, { passive: true });
  }
  window.addEventListener('resize', window.syncSmartAdPosition, { passive: true });

  // 2. Live Markets Pulse Card (Switchable IN: NIFTY 50 / SENSEX <-> US: S&P 500 / NASDAQ)
  const MKT_CACHE_KEY = 'smart_market_cache_v1';
  let mktRegion = localStorage.getItem('smart_mkt_region') || 'IN';
  let mktData = null;
  try{ mktData = JSON.parse(localStorage.getItem(MKT_CACHE_KEY) || 'null'); }catch(_){}

  function fmtNum(v){
    if(typeof v !== 'number' || isNaN(v)) return '--';
    return v.toLocaleString('en-US', { maximumFractionDigits: v >= 1000 ? 0 : 2 });
  }
  function renderMarketCard(){
    const d = mktData || {};
    const mainObj = mktRegion === 'IN' ? d.in_main : d.us_main;
    const subObj  = mktRegion === 'IN' ? d.in_sub  : d.us_sub;
    const mainName = mktRegion === 'IN' ? 'NIFTY 50' : 'S&P 500';
    const subName  = mktRegion === 'IN' ? 'SENSEX'   : 'NASDAQ';
    const priceStr = mainObj ? fmtNum(mainObj.price) : '--';
    const pctVal   = mainObj ? mainObj.pct : 0;
    const pctStr   = mainObj ? `${pctVal >= 0 ? '+' : ''}${pctVal.toFixed(2)}%` : 'Live';
    const isUp     = pctVal >= 0;

    _setTxt($('#h1MktStatus'), mktRegion === 'IN' ? 'India Markets' : 'US Markets');
    _setTxt($('#h1MktPct'), pctStr);
    _setTxt($('#h1MktMain'), `${mainName} · ${priceStr}`);
    _setTxt($('#h1MktSub'), subObj ? `${subName} · ${fmtNum(subObj.price)} (${subObj.pct >= 0 ? '+' : ''}${subObj.pct.toFixed(2)}%)` : `${subName} · Tap to view`);
    _setTxt($('#h1MktToggle'), mktRegion === 'IN' ? 'IN ⇄ US' : 'US ⇄ IN');
    const ico = $('#h1MktIco');
    if(ico) ico.setAttribute('stroke', isUp ? 'var(--green)' : 'var(--red)');
  }

  window.onNativeMarketData = function(payload){
    if(!payload || typeof payload !== 'object') return;
    mktData = payload;
    try{ localStorage.setItem(MKT_CACHE_KEY, JSON.stringify(payload)); }catch(_){}
    renderMarketCard();
  };

  const mktToggle = $('#h1MktToggle');
  if(mktToggle){
    mktToggle.addEventListener('click', ev => {
      ev.stopPropagation();
      mktRegion = mktRegion === 'IN' ? 'US' : 'IN';
      try{ localStorage.setItem('smart_mkt_region', mktRegion); }catch(_){}
      renderMarketCard();
      toastMsg(mktRegion === 'IN' ? 'Markets: India (NIFTY 50 / SENSEX)' : 'Markets: US (S&P 500 / NASDAQ)', '#0A84FF');
    });
  }
  const mktCard = $('#h1MarketCard');
  if(mktCard){
    mktCard.addEventListener('click', () => {
      navigateTo(mktRegion === 'IN'
        ? 'https://www.google.com/finance/quote/NIFTY_50:INDEXNSE'
        : 'https://www.google.com/finance/quote/.INX:INDEXSP');
    });
  }
  renderMarketCard();
  if(window.LumenNative && typeof window.LumenNative.fetchMarketQuotes === 'function'){
    setTimeout(() => { try{ window.LumenNative.fetchMarketQuotes(); }catch(_){} }, 500);
  }

  // 3. Personalized "For You" Live News (Google News RSS + On-Device Interests)
  const ALL_TOPICS = ['Tech', 'Finance', 'India', 'Cricket', 'World', 'Science', 'Business', 'Auto'];
  const INT_KEY = 'smart_news_interests_v1';
  const NEWS_CACHE_KEY = 'smart_news_cache_v1';
  let userInterests = ['Tech', 'Finance', 'India'];
  let newsCache = {};
  let activeNewsCat = 'foryou';
  try{
    const saved = JSON.parse(localStorage.getItem(INT_KEY) || 'null');
    if(Array.isArray(saved) && saved.length) userInterests = saved;
    newsCache = JSON.parse(localStorage.getItem(NEWS_CACHE_KEY) || '{}') || {};
  }catch(_){}

  const liveUrlMap = {};
  function applyLiveNewsToUI(catKey, items){
    if(!Array.isArray(items) || !items.length || catKey !== activeNewsCat) return;
    if(items[0]){ _setTxt($('#h1TrendSrc1'), items[0].src || 'Live'); _setTxt($('#h1Trend1'), items[0].title); liveUrlMap.h1Trend1 = items[0].url; }
    if(items[1]){ _setTxt($('#h1TrendSrc2'), items[1].src || 'Live'); _setTxt($('#h1Trend2'), items[1].title); liveUrlMap.h1Trend2 = items[1].url; }
    if(items[2]){ _setTxt($('#h1Read1'), items[2].title); _setTxt($('#h1ReadMeta1'), `${items[2].src || 'News'} · Live`); liveUrlMap.h1Read1 = items[2].url; }
    if(items[3]){ _setTxt($('#h1Read2'), items[3].title); _setTxt($('#h1ReadMeta2'), `${items[3].src || 'News'} · Live`); liveUrlMap.h1Read2 = items[3].url; }
    // Also populate UI 2 (Bento), UI 3 (Shield), UI 4 (Media) with live headlines
    if(catKey === 'foryou'){
      if(items[0]){ _setTxt($('#h2CardSrc1'), items[0].src || 'Live'); _setTxt($('#h2Card1'), items[0].title); _setTxt($('#h4LeadSrc'), `Top Story · ${items[0].src || 'Live'}`); _setTxt($('#h4Lead'), items[0].title); _setTxt($('#h3Row1'), items[0].title); }
      if(items[1]){ _setTxt($('#h2CardSrc2'), items[1].src || 'Live'); _setTxt($('#h2Card2'), items[1].title); _setTxt($('#h3Row2'), items[1].title); }
      if(items[2]){ _setTxt($('#h2Row1'), items[2].title); _setTxt($('#h2RowMeta1'), `${items[2].src || 'News'} · Live`); _setTxt($('#h4Row1'), items[2].title); _setTxt($('#h4RowMeta1'), `${items[2].src || 'News'} · Live`); }
      if(items[3]){ _setTxt($('#h2Row2'), items[3].title); _setTxt($('#h2RowMeta2'), `${items[3].src || 'News'} · Live`); _setTxt($('#h4Row2'), items[3].title); _setTxt($('#h4RowMeta2'), `${items[3].src || 'News'} · Live`); }
    }
  }

  window.onNativeNewsData = function(catKey, items){
    if(!Array.isArray(items) || !items.length) return;
    newsCache[catKey] = items;
    try{ localStorage.setItem(NEWS_CACHE_KEY, JSON.stringify(newsCache)); }catch(_){}
    applyLiveNewsToUI(catKey, items);
  };

  function requestNewsFor(catKey){
    activeNewsCat = catKey;
    if(newsCache[catKey]) applyLiveNewsToUI(catKey, newsCache[catKey]);
    if(window.LumenNative && typeof window.LumenNative.fetchNewsRss === 'function'){
      const q = catKey === 'foryou' ? userInterests.join(',') : '';
      try{ window.LumenNative.fetchNewsRss(catKey, q); }catch(_){}
    }
  }

  // Open direct article URL if live RSS loaded, and boost local interest score in Normal mode
  $('#h1FeedBody')?.addEventListener('click', ev => {
    const card = ev.target.closest('[data-nav-el]');
    if(!card) return;
    const key = card.dataset.navEl;
    if(liveUrlMap[key]){
      ev.stopImmediatePropagation();
      navigateTo(liveUrlMap[key]);
    }
  }, true);

  document.querySelectorAll('[data-h1-cat]').forEach(btn => {
    btn.addEventListener('click', () => requestNewsFor(btn.dataset.h1Cat));
  });

  function renderInterestsGrid(){
    const grid = $('#newsInterestsGrid');
    if(!grid) return;
    grid.innerHTML = '';
    ALL_TOPICS.forEach(topic => {
      const b = document.createElement('button');
      b.type = 'button';
      b.className = 'lg-int-chip' + (userInterests.includes(topic) ? ' active' : '');
      b.textContent = topic;
      b.addEventListener('click', () => {
        if(userInterests.includes(topic)){
          if(userInterests.length > 1) userInterests = userInterests.filter(t => t !== topic);
        } else {
          userInterests.push(topic);
        }
        try{ localStorage.setItem(INT_KEY, JSON.stringify(userInterests)); }catch(_){}
        renderInterestsGrid();
      });
      grid.appendChild(b);
    });
  }
  const openIntBtn = $('#openInterestsBtn');
  if(openIntBtn) openIntBtn.addEventListener('click', () => { renderInterestsGrid(); openSheet('newsInterestsSheet'); });
  const refBtn = $('#refreshNewsNowBtn');
  if(refBtn) refBtn.addEventListener('click', () => {
    closeSheets();
    requestNewsFor('foryou');
    toastMsg('Refreshing personalized For You feed…', '#0A84FF');
  });

  setTimeout(() => requestNewsFor('foryou'), 700);
})();


/* =====================================================================
   SMART BROWSER v11: MATCHED SHORTS, LIVE PINTEREST, DISTINCT GALLERIES
   ===================================================================== */
(function initTrendingV11(){
  const GAMES_URL = 'https://www.crazygames.com/';
  const CACHE_KEY = 'smart_trending_cache_v11';
  const IDX_KEY   = 'smart_trending_idx_v11';
  const TTL_MS    = 90 * 60 * 1000;

  const DEFAULT_SHORTS = [
    { url: 'https://m.youtube.com/shorts/5X60xmwKCRs', img: 'https://i.ytimg.com/vi/5X60xmwKCRs/mqdefault.jpg' },
    { url: 'https://m.youtube.com/shorts/scnX6ha3sVU', img: 'https://i.ytimg.com/vi/scnX6ha3sVU/mqdefault.jpg' },
    { url: 'https://m.youtube.com/shorts/YYm1RWm7mPg', img: 'https://i.ytimg.com/vi/YYm1RWm7mPg/mqdefault.jpg' },
    { url: 'https://m.youtube.com/shorts/jYXZPpvEaa4', img: 'https://i.ytimg.com/vi/jYXZPpvEaa4/mqdefault.jpg' },
    { url: 'https://m.youtube.com/shorts/n403JXX7RXQ', img: 'https://i.ytimg.com/vi/n403JXX7RXQ/mqdefault.jpg' }
  ];

  window.openTrendingTarget = function(url){
    if(url) navigateTo(url);
  };
  const gamesBtn = document.getElementById('trFreeGamesBtn');
  if(gamesBtn){
    gamesBtn.addEventListener('click', () => {
      if(window.LumenNative && typeof window.LumenNative.showInterstitialAndOpen === 'function'){
        try{ window.LumenNative.showInterstitialAndOpen(GAMES_URL); return; }catch(_){}
      }
      navigateTo(GAMES_URL);
    });
  }

  function applyRotatingSet(cacheObj, sessionOffset){
    if(!cacheObj) return;
    const applyOne = (arr, cardId, imgId, offsetAdd, updateUrl) => {
      if(!Array.isArray(arr) || !arr.length) return;
      const pick = arr[(sessionOffset + offsetAdd) % arr.length];
      const card = document.getElementById(cardId);
      const img  = document.getElementById(imgId);
      if(updateUrl && pick.url && card) card.dataset.nav = pick.url;
      if(pick.img && img){
        img.src = pick.img;
        img.hidden = false;
        img.onerror = () => { img.hidden = true; };
      }
    };
    const shortsList = (Array.isArray(cacheObj.shorts) && cacheObj.shorts.length) ? cacheObj.shorts : DEFAULT_SHORTS;
    applyOne(cacheObj.galleries, 'trPhotoGallery', 'trPhotoImg',    0, true);
    applyOne(cacheObj.galleries, 'trMoreGallery',  'trMoreGalImg',  1, false); // Different rotating photo, opens movietalkies.com/photo-gallery
    applyOne(shortsList,         'trShortsBtn',    'trShortsImg',   0, true);  // Exact matched Short URL + thumbnail!
    applyOne(cacheObj.pinterest, 'trPinterestBtn', 'trPinImg',      0, false); // Live rotating Pinterest Pin photo, opens in.pinterest.com/ideas/
    applyOne(cacheObj.playlists, 'trPlaylistBtn',  'trPlaylistImg', 0, true);
    applyOne(cacheObj.movies,    'trFreeMovieBtn', 'trMovieImg',    0, true);
    // UI 4 (Media Stream) Entertainment Spotlight & Visual Strip (reuses same live cache, zero extra fetches!)
    applyOne(shortsList,         'm4ShortsCard',   'm4ShortsImg',   0, true);
    applyOne(cacheObj.movies,    'm4MovieCard',    'm4MovieImg',    0, true);
    applyOne(cacheObj.playlists, 'm4PlaylistCard', 'm4PlaylistImg', 0, true);
    applyOne(cacheObj.galleries, 'm4PhotoCard',    'm4PhotoImg',    0, true);
    applyOne(cacheObj.galleries, 'm4CelebCard',    'm4CelebImg',    1, false);
    applyOne(cacheObj.pinterest, 'm4PinCard',      'm4PinImg',      0, false);
  }
  const m4GamesBtn = document.getElementById('m4GamesCard');
  if(m4GamesBtn){
    m4GamesBtn.addEventListener('click', () => {
      if(window.LumenNative && typeof window.LumenNative.showInterstitialAndOpen === 'function'){
        try{ window.LumenNative.showInterstitialAndOpen(GAMES_URL); return; }catch(_){}
      }
      navigateTo(GAMES_URL);
    });
  }

  let sessionOffset = 0;
  try{
    const rawIdx = localStorage.getItem(IDX_KEY);
    sessionOffset = (rawIdx === null) ? 0 : ((parseInt(rawIdx, 10) || 0) + 1);
    localStorage.setItem(IDX_KEY, String(sessionOffset));
  }catch(_){}

  let cached = null;
  try{ cached = JSON.parse(localStorage.getItem(CACHE_KEY) || 'null'); }catch(_){}
  if(cached && cached.data){
    applyRotatingSet(cached.data, sessionOffset);
  } else {
    applyRotatingSet({ shorts: DEFAULT_SHORTS }, sessionOffset);
  }

  window.onNativeGalleryData = function(data){
    if(!data || typeof data !== 'object') return;
    const prev = (cached && cached.data) || {};
    const merged = {
      galleries: (Array.isArray(data.galleries) && data.galleries.length) ? data.galleries : (prev.galleries || []),
      playlists: (Array.isArray(data.playlists) && data.playlists.length) ? data.playlists : (prev.playlists || []),
      movies:    (Array.isArray(data.movies)    && data.movies.length)    ? data.movies    : (prev.movies    || []),
      shorts:    (Array.isArray(data.shorts)    && data.shorts.length)    ? data.shorts    : (prev.shorts    || DEFAULT_SHORTS),
      pinterest: (Array.isArray(data.pinterest) && data.pinterest.length) ? data.pinterest : (prev.pinterest || [])
    };
    try{ localStorage.setItem(CACHE_KEY, JSON.stringify({ ts: Date.now(), data: merged })); }catch(_){}
    applyRotatingSet(merged, sessionOffset);
  };

  const stale = !cached || !cached.ts || (Date.now() - cached.ts) > TTL_MS;
  if(stale && window.LumenNative && typeof window.LumenNative.fetchTrendingGallery === 'function'){
    setTimeout(() => { try{ window.LumenNative.fetchTrendingGallery(); }catch(_){} }, 800);
  }
})();


/* =====================================================================
   SMART BROWSER v23:
   1. 6 Automatic Free "Your Day" Cards (Festival, Market, Time+Weather, Cricket, This Day, Gold/Silver)
   2. History "Don't Save History" Toggle (Default ON)
   3. Wallpaper "Auto Day / Night Mode" Toggle (6 AM–6 PM Light / 6 PM–6 AM Dark)
   ===================================================================== */
(function initSmartV23(){
  // 1. History "Don't Save History" (Default ON)
  if(typeof state.dontSaveHistory === 'undefined'){
    state.dontSaveHistory = true;
    saveState();
  }
  const histSw = document.getElementById('histNoSaveSw');
  if(histSw){
    histSw.dataset.on = (state.dontSaveHistory !== false) ? 'true' : 'false';
    histSw.addEventListener('click', () => {
      state.dontSaveHistory = (state.dontSaveHistory === false);
      histSw.dataset.on = state.dontSaveHistory ? 'true' : 'false';
      saveState();
      if(typeof toastMsg === 'function'){
        toastMsg(state.dontSaveHistory ? "History saving paused (Don't Save ON)" : 'History saving enabled');
      }
    });
  }

  // 2. Wallpaper 3-Option Appearance Picker: Day (light) | Night (dark) | Auto (System Default)
  const wpModeRow = document.getElementById('wpThemeModeRow');
  const sysDarkMq = window.matchMedia ? window.matchMedia('(prefers-color-scheme: dark)') : null;
  function getWpMode(){
    if(state.theme === 'light' || state.theme === 'dark' || state.theme === 'auto') return state.theme;
    return state.dark ? 'dark' : 'light';
  }
  function applyWpThemeMode(mode, showToast){
    state.theme = mode;
    if(mode === 'auto'){
      state.dark = !!(sysDarkMq && sysDarkMq.matches);
    } else {
      state.dark = (mode === 'dark');
    }
    saveState();
    if(wpModeRow){
      wpModeRow.querySelectorAll('[data-wpmode]').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.wpmode === mode);
      });
    }
    if(typeof applyTheme === 'function') applyTheme();
    else if(typeof renderAll === 'function') renderAll();
    if(showToast && typeof toastMsg === 'function'){
      const lbl = mode === 'auto' ? 'Auto (System Default)' : (mode === 'dark' ? 'Night Mode' : 'Day Mode');
      toastMsg('Theme: ' + lbl);
    }
  }
  if(wpModeRow){
    const curMode = getWpMode();
    wpModeRow.querySelectorAll('[data-wpmode]').forEach(btn => {
      btn.classList.toggle('active', btn.dataset.wpmode === curMode);
      btn.addEventListener('click', () => applyWpThemeMode(btn.dataset.wpmode, true));
    });
  }
  if(sysDarkMq){
    const onSysChange = () => { if(state.theme === 'auto') applyWpThemeMode('auto', false); };
    if(sysDarkMq.addEventListener) sysDarkMq.addEventListener('change', onSysChange);
    else if(sysDarkMq.addListener) sysDarkMq.addListener(onSysChange);
  }
  if(state.theme === 'auto') setTimeout(() => applyWpThemeMode('auto', false), 200);

  // 3. 6 Automatic "Your Day" Cards + Customize Sheet Toggles
  const YD_PREFS_KEY = 'smart_yourday_6_v23';
  const YD_CACHE_KEY = 'smart_yourday_auto_cache_v23';
  const YD_TTL_MS    = 30 * 60 * 1000;

  const SIX_CARDS = [
    { id: 'yd_fest',    elId: 'h1FestCard',    title: 'Today Festival',       sub: 'Indian festivals & special days',   emo: '🪔' },
    { id: 'yd_market',  elId: 'h1MarketCard',  title: 'Live Market',          sub: 'NIFTY 50, SENSEX & US indices',     emo: '📈' },
    { id: 'yd_timewx',  elId: 'h1ClockCard',   title: 'Local Time + Weather', sub: 'Live clock, date & temperature',    emo: '⛅' },
    { id: 'yd_cricket', elId: 'h1CricketCard', title: 'Live Cricket',         sub: 'Live match scores & commentary',    emo: '🏏' },
    { id: 'yd_thisday', elId: 'h1ThisDayCard', title: 'This Day',             sub: 'Today in world history',            emo: '🌍' },
    { id: 'yd_metal',   elId: 'h1MetalCard',   title: 'Silver And Gold',      sub: 'Live 24K Gold & Silver India rate', emo: '🪙' }
  ];

  // Built-in Indian Festivals & Major Special Days (MM-DD)
  const INDIAN_DAYS = {
    '01-01': ["New Year's Day", 'Wishing you a great year ahead', '🎉'],
    '01-14': ['Makar Sankranti', 'Pongal · Uttarayan · Harvest Festival', '🪁'],
    '01-26': ['Republic Day', 'India Republic Day Celebration', '🇮🇳'],
    '03-08': ["International Women's Day", 'Celebrating women worldwide', '💐'],
    '05-01': ['Labour Day', 'International Workers Day', '🛠️'],
    '06-21': ['International Yoga Day', 'Health, peace & mindfulness', '🧘'],
    '08-15': ['Independence Day', 'India Independence Day', '🇮🇳'],
    '09-05': ["Teachers' Day", 'Dr. Sarvepalli Radhakrishnan Jayanti', '📚'],
    '10-02': ['Gandhi Jayanti', 'International Day of Non-Violence', '🕊️'],
    '11-14': ["Children's Day", 'Bal Diwas Celebration', '🎈'],
    '12-04': ['Indian Navy Day', 'Saluting the Indian Navy', '⚓'],
    '12-05': ['World Soil Day', 'Soil & water — source of life', '🌱'],
    '12-25': ['Christmas Day', 'Merry Christmas & Season Greetings', '🎄']
  };

  function loadPrefs(){
    try{ return JSON.parse(localStorage.getItem(YD_PREFS_KEY) || '{}') || {}; }catch(_){ return {}; }
  }
  function savePrefs(p){
    try{ localStorage.setItem(YD_PREFS_KEY, JSON.stringify(p)); }catch(_){}
  }

  function renderSixCardToggles(){
    const prefs = loadPrefs();
    SIX_CARDS.forEach(c => {
      const el = document.getElementById(c.elId);
      if(el) el.style.display = (prefs[c.id] === false) ? 'none' : '';
    });
    const list = document.getElementById('ydToggleList');
    if(!list) return;
    list.innerHTML = '';
    SIX_CARDS.forEach(c => {
      const isOn = prefs[c.id] !== false;
      const div = document.createElement('div');
      div.className = 'yd-toggle-row';
      div.innerHTML =
        '<div class="yd-toggle-info">' +
          '<span class="yd-toggle-emo">' + c.emo + '</span>' +
          '<div class="yd-toggle-txt"><b>' + c.title + '</b><span>' + c.sub + '</span></div>' +
        '</div>' +
        '<button type="button" class="switch" data-on="' + (isOn ? 'true' : 'false') + '" aria-label="Toggle ' + c.title + '"></button>';
      const sw = div.querySelector('.switch');
      sw.addEventListener('click', () => {
        const cur = loadPrefs();
        const next = cur[c.id] === false;
        cur[c.id] = next;
        savePrefs(cur);
        sw.dataset.on = next ? 'true' : 'false';
        renderSixCardToggles();
      });
      list.appendChild(div);
    });
  }

  function applyAutoData(d){
    const now = new Date();
    const mm = String(now.getMonth() + 1).padStart(2, '0');
    const dd = String(now.getDate()).padStart(2, '0');
    const key = mm + '-' + dd;
    const months = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'];
    const fd = document.getElementById('h1FestDate');
    if(fd) fd.textContent = now.getDate() + ' ' + months[now.getMonth()];

    // 1. Today Festival
    const ft = document.getElementById('h1FestTitle');
    const fs = document.getElementById('h1FestSub');
    const fe = document.getElementById('h1FestEmo');
    if(INDIAN_DAYS[key]){
      if(ft) ft.textContent = INDIAN_DAYS[key][0];
      if(fs) fs.textContent = INDIAN_DAYS[key][1];
      if(fe) fe.textContent = INDIAN_DAYS[key][2];
    } else if(d && d.festTitle){
      if(ft) ft.textContent = d.festTitle;
      if(fs) fs.textContent = 'Observance & Special Day · ' + now.getDate() + ' ' + months[now.getMonth()];
    }

    if(!d) return;
    // 4. Live Cricket
    const ct = document.getElementById('h1CricketTitle');
    const cs = document.getElementById('h1CricketSub');
    const cc = document.getElementById('h1CricketCard');
    if(d.cricketTitle && ct) ct.textContent = d.cricketTitle;
    if(d.cricketSub && cs) cs.textContent = d.cricketSub;
    if(d.cricketUrl && cc) cc.dataset.nav = d.cricketUrl;

    // 5. This Day
    const ty = document.getElementById('h1ThisDayYear');
    const tt = document.getElementById('h1ThisDayTitle');
    const ts = document.getElementById('h1ThisDaySub');
    if(d.thisDayYear && ty) ty.textContent = d.thisDayYear;
    if(d.thisDayText && tt){
      const txt = d.thisDayText;
      tt.textContent = txt.length > 68 ? (txt.slice(0, 65) + '…') : txt;
      if(ts) ts.textContent = 'On this day · ' + now.getDate() + ' ' + months[now.getMonth()];
    }

    // 6. Silver & Gold
    const gv = document.getElementById('h1GoldVal');
    const sv = document.getElementById('h1SilverVal');
    if(d.gold10g && gv) gv.textContent = '24K Gold · ₹' + d.gold10g + '/10g';
    if(d.silver1kg && sv) sv.textContent = 'Silver · ₹' + d.silver1kg + '/kg';
  }

  window.onNativeYourDayAuto = function(data){
    if(!data || typeof data !== 'object') return;
    try{ localStorage.setItem(YD_CACHE_KEY, JSON.stringify({ ts: Date.now(), data })); }catch(_){}
    applyAutoData(data);
  };

  renderSixCardToggles();
  let cached = null;
  try{ cached = JSON.parse(localStorage.getItem(YD_CACHE_KEY) || 'null'); }catch(_){}
  applyAutoData(cached && cached.data);

  const stale = !cached || !cached.ts || (Date.now() - cached.ts) > YD_TTL_MS;
  if(stale && window.LumenNative && typeof window.LumenNative.fetchYourDayAutoData === 'function'){
    setTimeout(() => { try{ window.LumenNative.fetchYourDayAutoData(); }catch(_){} }, 900);
  }
})();


/* =====================================================================
   SMART BROWSER v26: OPERA-STYLE NATIVE ANDROID BOTTOMSHEET MENU BRIDGE
   (Menu opens directly over AdMob Native Ad without hiding the Ad!)
   ===================================================================== */
(function initNativeMenuBridgeV26(){
  window.openNativeMenuNow = function(){
    if(!(window.LumenNative && typeof window.LumenNative.showNativeMenu === 'function')){
      if(typeof openSheet === 'function') openSheet('menuSheet');
      return;
    }
    try{ if(typeof syncMenuBadges === 'function') syncMenuBadges(); }catch(_){}
    const elTxt = (id, def) => { const e = document.getElementById(id); return e ? (e.textContent || def).trim() : def; };
    const elOn  = (id) => { const e = document.getElementById(id); return !!(e && e.classList.contains('on')); };
    const adSw  = document.getElementById('adSwitch2');
    const zSl   = document.getElementById('menuZoomSlider');
    const payload = {
      dark:   screenEl.classList.contains('dark'),
      bm:     elTxt('mBmCount', '0'),
      hist:   elTxt('mHistCount', '0'),
      dl:     elTxt('mDlCount', '0'),
      flt:    !!state.floatBallMode,
      inc:    !!(typeof activeIncognito !== 'undefined' && activeIncognito),
      reader: elOn('mReader'),
      desk:   elOn('mDesktopSite'),
      fdark:  elOn('mForceDark'),
      zap:    elOn('mZapper'),
      ad:     adSw ? (adSw.dataset.on === 'true') : !!state.adblock,
      zoom:   zSl ? (parseInt(zSl.value, 10) || 100) : 100
    };
    try{ window.LumenNative.showNativeMenu(JSON.stringify(payload)); }catch(_){
      if(typeof openSheet === 'function') openSheet('menuSheet');
    }
  };

  window.openMenuSheet = window.openNativeMenuNow;

  // Intercept bottom dock #menuBtn click in capture phase so HTML #menuSheet never opens (keeps AdMob Ad visible behind Native Dialog!)
  const mBtn = document.getElementById('menuBtn');
  if(mBtn){
    mBtn.addEventListener('click', (ev) => {
      if(window.LumenNative && typeof window.LumenNative.showNativeMenu === 'function'){
        ev.preventDefault();
        ev.stopImmediatePropagation();
        window.openNativeMenuNow();
      }
    }, true);
  }

  window.onNativeMenuAction = function(action, val){
    try{
      if(action === 'setZoom'){
        const zSl = document.getElementById('menuZoomSlider');
        if(zSl){
          zSl.value = String(val);
          zSl.dispatchEvent(new Event('input', { bubbles: true }));
          zSl.dispatchEvent(new Event('change', { bubbles: true }));
        }
        return;
      }
      if(action === 'mWallpaper'){
        if(typeof openSheet === 'function') openSheet('wallpaperSheet');
        return;
      }
      const target = document.getElementById(action);
      if(target) target.click();
    }catch(_){}
  };
})();


/* =====================================================================
   SMART BROWSER v27: NATIVE ANDROID TABS SWITCHER BRIDGE (120Hz OVER ADMOB)
   ===================================================================== */
(function initNativeTabsBridgeV27(){
  function mapTabItem(t, isAct){
    const e = (t && t.stack && t.stack[t.idx]) || { type:'home', title:'Start Page', url:'' };
    let host = 'Start Page';
    if(e.type !== 'home' && e.url){
      try{ host = new URL(e.url).hostname.replace(/^www\./, ''); }catch(_){ host = e.url.slice(0, 28); }
    }
    return { id: String(t.id), title: e.title || host || 'Start Page', host, active: !!isAct };
  }

  window.openNativeTabsNow = function(){
    if(!(window.LumenNative && typeof window.LumenNative.showNativeTabs === 'function')) return false;
    const norm = (Array.isArray(state.tabs) ? state.tabs : []).map(t => mapTabItem(t, !activeIncognito && t.id === state.activeTabId));
    const inc  = (typeof incognitoTabs !== 'undefined' && Array.isArray(incognitoTabs) ? incognitoTabs : [])
      .map(t => mapTabItem(t, !!activeIncognito && t.id === activeIncognitoTabId));
    const payload = {
      dark: screenEl.classList.contains('dark'),
      incognito: !!activeIncognito,
      normal: norm,
      inc: inc
    };
    try{ window.LumenNative.showNativeTabs(JSON.stringify(payload)); return true; }catch(_){ return false; }
  };

  const tBtn = document.getElementById('tabsBtn');
  if(tBtn){
    tBtn.addEventListener('click', (ev) => {
      if(window.LumenNative && typeof window.LumenNative.showNativeTabs === 'function'){
        ev.preventDefault();
        ev.stopImmediatePropagation();
        window.openNativeTabsNow();
      }
    }, true);
  }

  window.onNativeTabsAction = function(action, arg){
    try{
      if(action === 'newNorm'){ openNewTab(false); return; }
      if(action === 'newInc'){ openNewTab(true); return; }
      if(action === 'selectNorm'){
        activeIncognito = false;
        state.activeTabId = isNaN(Number(arg)) ? arg : Number(arg);
        const found = state.tabs.find(t => String(t.id) === String(arg));
        if(found) state.activeTabId = found.id;
        saveState();
        renderActiveTab(false);
        return;
      }
      if(action === 'selectInc'){
        if(typeof incognitoTabs !== 'undefined'){
          const found = incognitoTabs.find(t => String(t.id) === String(arg));
          if(found){ activeIncognito = true; activeIncognitoTabId = found.id; renderActiveTab(false); }
        }
        return;
      }
      if(action === 'closeNorm'){
        try{
          const ct = (state.tabs || []).find(x => x.id === arg);
          if(ct && ct.history && ct.history[ct.index] && ct.history[ct.index].url){
            window._sbClosedTabs = window._sbClosedTabs || [];
            window._sbClosedTabs.push({ url: ct.history[ct.index].url, title: ct.history[ct.index].title || '' });
            if(window._sbClosedTabs.length > 15) window._sbClosedTabs.shift();
          }
        }catch(_){}
        const idx = state.tabs.findIndex(t => String(t.id) === String(arg));
        if(idx !== -1){
          const removed = state.tabs.splice(idx, 1)[0];
          if(window.LumenNative && window.LumenNative.destroyTab){
            try{ window.LumenNative.destroyTab('reg_' + String(removed.id)); }catch(_){}
          }
          if(!state.tabs.length){ const nt = createRegularTab(); state.tabs.push(nt); state.activeTabId = nt.id; }
          else if(String(state.activeTabId) === String(arg)){ state.activeTabId = state.tabs[0].id; }
          saveState();
          renderActiveTab(false);
        }
        return;
      }
      if(action === 'closeInc'){
        if(typeof incognitoTabs !== 'undefined'){
          const idx = incognitoTabs.findIndex(t => String(t.id) === String(arg));
          if(idx !== -1){
            const removed = incognitoTabs.splice(idx, 1)[0];
            if(window.LumenNative && window.LumenNative.destroyTab){
              try{ window.LumenNative.destroyTab('inc_' + String(removed.id)); }catch(_){}
            }
            if(!incognitoTabs.length){ activeIncognito = false; }
            else if(String(activeIncognitoTabId) === String(arg)){ activeIncognitoTabId = incognitoTabs[0].id; }
            renderActiveTab(false);
          }
        }
        return;
      }
      if(action === 'closeAllNorm' || action === 'closeAllInc'){
        const btn = document.getElementById('closeAllTabsBtn');
        if(btn) btn.click();
      }
    }catch(_){}
  };
})();


/* =====================================================================
   SMART BROWSER v28: PHASE 2 NATIVE SHEETS BRIDGE + SINGLE UI 1 LOCK
   ===================================================================== */
(function initNativePhase2V28(){
  // 1. Lock Home UI strictly to UI 1 (Liquid Home) — UI 2/3/4 removed
  if(state && state.uiStyle !== 'home'){
    state.uiStyle = 'home';
    try{ saveState(); }catch(_){}
    try{ if(typeof applyUiStyle === 'function') applyUiStyle(); }catch(_){}
  }

  function buildBookmarksPayload(){
    const arr = (Array.isArray(state.bookmarks) ? state.bookmarks : []).map(b => ({
      title: b.title || b.name || b.url || 'Bookmark',
      url: b.url || ''
    }));
    return JSON.stringify({ dark: screenEl.classList.contains('dark'), items: arr });
  }
  function buildHistoryPayload(){
    const arr = (Array.isArray(state.history) ? state.history : []).slice(0, 40).map(h => ({
      title: h.title || h.url || 'Page',
      url: h.url || ''
    }));
    return JSON.stringify({
      dark: screenEl.classList.contains('dark'),
      dontSave: (state.dontSaveHistory !== false),
      items: arr
    });
  }
  function buildDownloadsPayload(){
    const arr = (Array.isArray(state.downloads) ? state.downloads : []).map((d, i) => ({
      id: String(d.id || i),
      name: d.name || d.filename || 'Downloaded File',
      meta: [d.size || '', d.date || d.time || 'Saved'].filter(Boolean).join(' · ')
    }));
    return JSON.stringify({ dark: screenEl.classList.contains('dark'), items: arr });
  }
  function buildWallpaperPayload(){
    const wps = (typeof WALLPAPERS !== 'undefined' && Array.isArray(WALLPAPERS) ? WALLPAPERS : [])
      .map(w => ({ id: w.id, name: w.name }));
    const curTheme = (state.theme === 'light' || state.theme === 'dark' || state.theme === 'auto')
      ? state.theme : (state.dark ? 'dark' : 'light');
    return JSON.stringify({
      dark: screenEl.classList.contains('dark'),
      theme: curTheme,
      wpAuto: state.wpAuto || 'off',
      activeWp: state.wallpaper || (wps[0] ? wps[0].id : ''),
      wallpapers: wps
    });
  }
  function buildSettingsPayload(){
    const curTheme = (state.theme === 'light' || state.theme === 'dark' || state.theme === 'auto')
      ? state.theme : (state.dark ? 'dark' : 'light');
    return JSON.stringify({
      dark: screenEl.classList.contains('dark'),
      theme: curTheme,
      engine: state.engineId || state.engine || 'google',
      topBar: !!state.topSearchBar,
      flt: !!state.floatBallMode,
      bgMedia: state.bgPlay !== false,
      desk: !!(state.desktopSite || state.desktopMode),
      ad: state.adblock !== false,
      dontSave: state.dontSaveHistory !== false,
      fdark: !!state.forceWebDark,
      fzoom: !!state.forceZoom,
      showMenuZoom: state.showZoomInMenu !== false,
      zoom: state.pageZoom || 100,
      dns: state.dnsMode || 'off'
    });
  }

  // Wrap global openSheet so Bookmarks, History, Downloads, Wallpaper & Settings open natively over AdMob!
  if(typeof window.openSheet === 'function'){
    const _origOpenSheet = window.openSheet;
    window.openSheet = function(id){
      const N = window.LumenNative;
      if(N){
        if(id === 'menuSheet' && typeof window.openNativeMenuNow === 'function'){ window.openNativeMenuNow(); return; }
        if(id === 'savedSheet' && typeof N.showNativeBookmarks === 'function'){ N.showNativeBookmarks(buildBookmarksPayload()); return; }
        if(id === 'historySheet' && typeof N.showNativeHistory === 'function'){ N.showNativeHistory(buildHistoryPayload()); return; }
        if(id === 'downloadsSheet' && typeof N.showNativeDownloads === 'function'){ N.showNativeDownloads(buildDownloadsPayload()); return; }
        if(id === 'wallpaperSheet' && typeof N.showNativeWallpaper === 'function'){ N.showNativeWallpaper(buildWallpaperPayload()); return; }
        if(id === 'settingsSheet' && typeof N.showNativeSettings === 'function'){ N.showNativeSettings(buildSettingsPayload()); return; }
      }
      return _origOpenSheet.apply(this, arguments);
    };
  }

  // Also intercept native menu actions for these 5 sheets directly
  const _origMenuAct = window.onNativeMenuAction;
  window.onNativeMenuAction = function(action, val){
    const N = window.LumenNative;
    if(N){
      if(action === 'mSaved' && N.showNativeBookmarks){ N.showNativeBookmarks(buildBookmarksPayload()); return; }
      if(action === 'mHistory' && N.showNativeHistory){ N.showNativeHistory(buildHistoryPayload()); return; }
      if(action === 'mDownloads' && N.showNativeDownloads){ N.showNativeDownloads(buildDownloadsPayload()); return; }
      if(action === 'mWallpaper' && N.showNativeWallpaper){ N.showNativeWallpaper(buildWallpaperPayload()); return; }
      if(action === 'mSettings' && N.showNativeSettings){ N.showNativeSettings(buildSettingsPayload()); return; }
    }
    if(typeof _origMenuAct === 'function') _origMenuAct(action, val);
  };

  // Handle callbacks from Phase 2 Native Sheets
  window.onNativeSheetAction = function(action, arg){
    try{
      if(action === 'openUrl' && arg){ navigateTo(arg); return; }
      if(action === 'delBookmark' && arg){
        state.bookmarks = (state.bookmarks || []).filter(b => b.url !== arg);
        saveState();
        if(typeof renderBookmarks === 'function') renderBookmarks();
        if(window.LumenNative && window.LumenNative.showNativeBookmarks) window.LumenNative.showNativeBookmarks(buildBookmarksPayload());
        return;
      }
      if(action === 'clearHistory'){
        state.history = [];
        saveState();
        if(typeof renderHistory === 'function') renderHistory();
        if(typeof toastMsg === 'function') toastMsg('History cleared');
        return;
      }
      if(action === 'setDontSaveHistory'){
        state.dontSaveHistory = (arg === '1');
        const sw = document.getElementById('histNoSaveSw');
        if(sw) sw.dataset.on = state.dontSaveHistory ? 'true' : 'false';
        saveState();
        if(typeof toastMsg === 'function') toastMsg(state.dontSaveHistory ? "History saving paused" : "History saving enabled");
        return;
      }
      if(action === 'clearDownloads'){
        state.downloads = [];
        saveState();
        if(typeof renderDownloads === 'function') renderDownloads();
        if(typeof toastMsg === 'function') toastMsg('Downloads list cleared');
        return;
      }
      if(action === 'openDownload'){
        const d = (state.downloads || []).find((x, i) => String(x.id || i) === String(arg));
        if(d && d.path && window.LumenNative && window.LumenNative.openDownload){
          window.LumenNative.openDownload(d.ref || d.path || '', d.mime || '*/*');
        } else if(d && d.url){
          navigateTo(d.url);
        }
        return;
      }
      if(action === 'nextWallpaper'){
        if(typeof rotateWallpaper === 'function') rotateWallpaper(false);
        return;
      }
      if(action === 'selectWallpaper' && arg){
        state.wallpaper = arg;
        saveState();
        if(typeof applyWallpaper === 'function') applyWallpaper();
        else if(typeof renderAll === 'function') renderAll();
        return;
      }
      if(action === 'setWpAuto' && arg){
        state.wpAuto = arg;
        saveState();
        if(typeof toastMsg === 'function') toastMsg('Auto wallpaper: ' + arg);
        return;
      }
      if(action === 'setThemeMode' && arg){
        const btn = document.querySelector('#wpThemeModeRow [data-wpmode="' + arg + '"]');
        if(btn){ btn.click(); return; }
        state.theme = arg;
        state.dark = (arg === 'dark') || (arg === 'auto' && window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches);
        saveState();
        if(typeof applyTheme === 'function') applyTheme();
        return;
      }
      if(action === 'setEngine' && arg){
        state.engineId = arg;
        state.engine = arg;
        saveState();
        if(typeof renderAll === 'function') renderAll();
        if(typeof toastMsg === 'function') toastMsg('Search engine: ' + arg.toUpperCase());
        return;
      }
      if(action === 'setTopBar'){
        state.topSearchBar = (arg === '1');
        saveState();
        if(typeof window.applyOmniboxPosition === 'function') window.applyOmniboxPosition();
        return;
      }
      if(action === 'setFloatBall'){
        state.floatBallMode = (arg === '1');
        saveState();
        if(typeof window.applyFloatMode === 'function') window.applyFloatMode();
        return;
      }
      if(action === 'setBgMedia'){
        state.bgPlay = (arg === '1');
        state.bgMedia = state.bgPlay;
        saveState();
        if(window.LumenNative && window.LumenNative.setBgPlay){
          try{ window.LumenNative.setBgPlay(state.bgPlay); }catch(_){}
        }
        return;
      }
      if(action === 'setDesktop'){
        const dBtn = document.getElementById('mDesktopSite');
        if(dBtn) dBtn.click();
        return;
      }
      if(action === 'setAdBlock'){
        const aSw = document.getElementById('adSwitch2');
        if(aSw) aSw.click();
        return;
      }
      if(action === 'openWallpaper'){
        if(window.LumenNative && window.LumenNative.showNativeWallpaper) window.LumenNative.showNativeWallpaper(buildWallpaperPayload());
        return;
      }
      if(action === 'openYourDay'){ if(typeof openSheet === 'function') openSheet('yourDaySheet'); return; }
      if(action === 'openDns'){ if(typeof openSheet === 'function') openSheet('dnsSheet'); return; }
      if(action === 'openPin'){ if(typeof openSheet === 'function') openSheet('pinSheet'); return; }
      if(action === 'openClearData'){ if(typeof openClearDataSheet === 'function') openClearDataSheet(); return; }
      if(action === 'importBookmarksJson' && arg){
        try{
          const list = JSON.parse(arg);
          if(Array.isArray(list)){
            state.bookmarks = state.bookmarks || [];
            let added = 0;
            for(const b of list){
              if(b && b.url && !state.bookmarks.some(x => x.url === b.url)){
                state.bookmarks.unshift({ url: b.url, title: b.title || b.url, ts: Date.now() });
                added++;
              }
            }
            saveState();
            if(typeof toastMsg === 'function') toastMsg('Imported ' + added + ' bookmarks');
          }
        }catch(_){}
        return;
      }
    }catch(_){}
  };
})();


/* =====================================================================
   SMART BROWSER v29 (PHASE 3): NATIVE BOTTOM DOCK & OPERA TOP BAR BRIDGE
   ===================================================================== */
(function initNativeToolbarV29(){
  const N = window.LumenNative;
  if(!(N && typeof N.syncNativeToolbar === 'function')) return;

  document.body.classList.add('native-dock-v29');

  function pushToolbarState(){
    try{
      const entry = typeof currentEntry === 'function' ? currentEntry() : { type:'home', url:'' };
      const onHome = !entry || entry.type === 'home';
      const tabCount = (typeof activeIncognito !== 'undefined' && activeIncognito)
        ? ((typeof incognitoTabs !== 'undefined' ? incognitoTabs.length : 1) || 1)
        : ((state && Array.isArray(state.tabs) ? state.tabs.length : 1) || 1);
      const payload = {
        onHome,
        dark: screenEl.classList.contains('dark'),
        inc: !!(typeof activeIncognito !== 'undefined' && activeIncognito),
        topBar: !!(state && state.topSearchBar),
        url: entry && entry.url ? entry.url : '',
        tabCount,
        blocked: (state && state.blocked) ? state.blocked : 0
      };
      N.syncNativeToolbar(JSON.stringify(payload));
    }catch(_){}
  }
  window.pushNativeToolbarState = pushToolbarState;

  // Hook renderActiveTab, applyTheme & applyOmniboxPosition so Native Toolbar stays 100% in sync
  if(typeof window.renderActiveTab === 'function'){
    const _r = window.renderActiveTab;
    window.renderActiveTab = function(){ const out = _r.apply(this, arguments); pushToolbarState(); return out; };
  }
  if(typeof window.applyTheme === 'function'){
    const _t = window.applyTheme;
    window.applyTheme = function(){ const out = _t.apply(this, arguments); pushToolbarState(); return out; };
  }
  if(typeof window.applyOmniboxPosition === 'function'){
    const _p = window.applyOmniboxPosition;
    window.applyOmniboxPosition = function(){ const out = _p.apply(this, arguments); pushToolbarState(); return out; };
  }

  window.onNativeToolbarAction = function(action, arg){
    try{
      if(action === 'navigate' && arg){ navigateTo(arg); return; }
      if(action === 'back'){
        if(N.goBack) N.goBack();
        else { const b = document.getElementById('backBtn'); if(b) b.click(); }
        return;
      }
      if(action === 'forward'){
        if(N.goForward) N.goForward();
        else { const b = document.getElementById('fwdBtn'); if(b) b.click(); }
        return;
      }
      if(action === 'reload'){
        if(N.reload) N.reload();
        else { const b = document.getElementById('reloadBtn'); if(b) b.click(); }
        return;
      }
      if(action === 'home'){
        if(typeof window.goHomeFromNative === 'function') window.goHomeFromNative();
        else { const b = document.getElementById('homeBtn'); if(b) b.click(); }
        pushToolbarState();
        return;
      }
      if(action === 'share'){
        const b = document.getElementById('shareBtn'); if(b) b.click();
        return;
      }
      if(action === 'newTab'){
        if(typeof openNewTab === 'function') openNewTab(activeIncognito);
        pushToolbarState();
        return;
      }
      if(action === 'nextTab' || action === 'prevTab'){
        const arr = (typeof activeIncognito !== 'undefined' && activeIncognito) ? incognitoTabs : (state && state.tabs ? state.tabs : []);
        if(arr && arr.length > 1){
          const curId = (typeof activeIncognito !== 'undefined' && activeIncognito) ? activeIncognitoTabId : state.activeTabId;
          let idx = arr.findIndex(t => t.id === curId);
          if(idx < 0) idx = 0;
          const nextIdx = (idx + (action === 'nextTab' ? 1 : -1) + arr.length) % arr.length;
          const targetId = arr[nextIdx].id;
          if(typeof activeIncognito !== 'undefined' && activeIncognito) activeIncognitoTabId = targetId;
          else { state.activeTabId = targetId; saveState(); }
          if(typeof renderActiveTab === 'function') renderActiveTab();
          pushToolbarState();
        }
        return;
      }
      if(action === 'reopenClosedTab'){
        window._sbClosedTabs = window._sbClosedTabs || [];
        if(window._sbClosedTabs.length > 0){
          const last = window._sbClosedTabs.pop();
          if(typeof openNewTab === 'function') openNewTab(false);
          if(last && last.url && typeof navigateTo === 'function') navigateTo(last.url);
          if(typeof toastMsg === 'function') toastMsg('Reopened: ' + (last.title || last.url || 'Tab'));
        } else {
          if(typeof toastMsg === 'function') toastMsg('No recently closed tabs');
        }
        pushToolbarState();
        return;
      }
      if(action === 'tabs'){
        if(typeof window.openNativeTabsNow === 'function') window.openNativeTabsNow();
        return;
      }
      if(action === 'menu'){
        if(typeof window.openNativeMenuNow === 'function') window.openNativeMenuNow();
        return;
      }
      if(action === 'toggleTopBar'){
        state.topSearchBar = !state.topSearchBar;
        saveState();
        if(typeof window.applyOmniboxPosition === 'function') window.applyOmniboxPosition();
        pushToolbarState();
        if(typeof toastMsg === 'function') toastMsg(state.topSearchBar ? 'Compact Top Search Bar ON' : 'Main Bottom Dock ON');
        return;
      }
    }catch(_){}
  };

  setTimeout(pushToolbarState, 120);
  setTimeout(pushToolbarState, 600);
})();


/* =====================================================================
   SMART BROWSER v32 (2.1.0): 100% COMPLETE NATIVE BRIDGE FOR ALL REMAINING SHEETS
   ===================================================================== */
(function initCompleteNativeV32(){
  const N = window.LumenNative;
  if(!N) return;

  function buildYourDayPayload(){
    let prefs = {};
    try{ prefs = JSON.parse(localStorage.getItem('smart_yourday_6_v23') || '{}') || {}; }catch(_){}
    return JSON.stringify({
      dark: screenEl.classList.contains('dark'),
      yd_fest:    prefs.yd_fest    !== false,
      yd_market:  prefs.yd_market  !== false,
      yd_timewx:  prefs.yd_timewx  !== false,
      yd_cricket: prefs.yd_cricket !== false,
      yd_thisday: prefs.yd_thisday !== false,
      yd_metal:   prefs.yd_metal   !== false
    });
  }

  // Wrap openSheet for ALL remaining secondary sheets
  if(typeof window.openSheet === 'function'){
    const _prevOpen = window.openSheet;
    window.openSheet = function(id){
      if(id === 'yourDaySheet' && N.showNativeYourDay){ N.showNativeYourDay(buildYourDayPayload()); return; }
      if(id === 'dnsSheet'     && N.showNativeDns){ N.showNativeDns(JSON.stringify({ dark: screenEl.classList.contains('dark'), dns: state.dnsMode || 'off' })); return; }
      if(id === 'pinSheet'     && N.showNativePin){ N.showNativePin(JSON.stringify({ dark: screenEl.classList.contains('dark'), hasPin: !!(state.pinCode && String(state.pinCode).length === 4) })); return; }
      if(id === 'clearDataSheet' && N.showNativeClearData){ N.showNativeClearData(JSON.stringify({ dark: screenEl.classList.contains('dark'), hist: String((state.history||[]).length), dl: String((state.downloads||[]).length), tabs: String((state.tabs||[]).length), bm: String((state.bookmarks||[]).length) })); return; }
      return _prevOpen.apply(this, arguments);
    };
  }

  if(typeof window.openClearDataSheet === 'function'){
    const _prevClr = window.openClearDataSheet;
    window.openClearDataSheet = function(){
      if(N.showNativeClearData){ N.showNativeClearData(JSON.stringify({ dark: screenEl.classList.contains('dark'), hist: String((state.history||[]).length), dl: String((state.downloads||[]).length), tabs: String((state.tabs||[]).length), bm: String((state.bookmarks||[]).length) })); return; }
      return _prevClr.apply(this, arguments);
    };
  }

  // Route Find in Page & Clear Data from Native Menu directly to Native Find Bar / Native Clear Data
  const _prevMenu = window.onNativeMenuAction;
  window.onNativeMenuAction = function(action, val){
    if(action === 'mFind' && N.showNativeFindBar){ N.showNativeFindBar(); return; }
    if(action === 'mClearData' && N.showNativeClearData){ N.showNativeClearData(JSON.stringify({ dark: screenEl.classList.contains('dark'), hist: String((state.history||[]).length), dl: String((state.downloads||[]).length), tabs: String((state.tabs||[]).length), bm: String((state.bookmarks||[]).length) })); return; }
    if(typeof _prevMenu === 'function') _prevMenu(action, val);
  };

  // Extend window.onNativeSheetAction with handlers for Your Day, DNS, PIN & Clear Data
  const _prevSheetAct = window.onNativeSheetAction;
  window.onNativeSheetAction = function(action, arg){
    try{
      if(action === 'toggleYourDayCard' && arg){
        const parts = String(arg).split(':');
        let prefs = {};
        try{ prefs = JSON.parse(localStorage.getItem('smart_yourday_6_v23') || '{}') || {}; }catch(_){}
        prefs[parts[0]] = (parts[1] === '1');
        try{ localStorage.setItem('smart_yourday_6_v23', JSON.stringify(prefs)); }catch(_){}
        return;
      }
      if(action === 'setDnsMode' && arg){
        state.dnsMode = arg;
        saveState();
        if(N.setDnsMode){ try{ N.setDnsMode(arg); }catch(_){} }
        if(typeof toastMsg === 'function') toastMsg('Private DNS: ' + arg.toUpperCase());
        return;
      }
      if(action === 'savePin' && arg){
        state.pinCode = String(arg);
        state.pinEnabled = true;
        saveState();
        if(typeof toastMsg === 'function') toastMsg('4-Digit Privacy PIN enabled');
        return;
      }
      if(action === 'removePin'){
        state.pinCode = '';
        state.pinEnabled = false;
        saveState();
        if(typeof toastMsg === 'function') toastMsg('Privacy PIN removed');
        return;
      }
      if(action === 'execClearData' && arg){
        const fl = String(arg).split(',');
        if(fl[0] === '1') state.history = [];
        if(fl[1] === '1' && N && N.clearBrowsingData){ try{ N.clearBrowsingData(true, true); }catch(_){} }
        if(fl[2] === '1') state.downloads = [];
        if(fl[3] === '1'){
          if(Array.isArray(state.tabs) && N && N.destroyTab){
            state.tabs.forEach(t => { try{ N.destroyTab('reg_' + String(t.id)); }catch(_){} });
          }
          if(typeof createRegularTab === 'function'){
            const nt = createRegularTab();
            state.tabs = [nt];
            state.activeTabId = nt.id;
          }
        }
        if(fl[4] === '1') state.bookmarks = [];
        saveState();
        if(typeof renderHistory === 'function') renderHistory();
        if(typeof renderDownloads === 'function') renderDownloads();
        if(typeof renderBookmarks === 'function') renderBookmarks();
        if(fl[3] === '1' && typeof renderActiveTab === 'function') renderActiveTab(false);
        return;
      }
      if(action === 'openBookmarks'){ if(typeof openSheet === 'function') openSheet('savedSheet'); return; }
      if(action === 'openHistory'){ if(typeof openSheet === 'function') openSheet('historySheet'); return; }
      if(action === 'openSettings'){ if(typeof openSheet === 'function') openSheet('settingsSheet'); return; }
      if(action === 'bookmarkCurrent' && arg){
        const cur = typeof currentEntry === 'function' ? currentEntry() : null;
        const u = String(arg);
        const t = (cur && cur.title) ? cur.title : u.replace(/^https?:\/\/(www\.)?/, '').slice(0, 40);
        if(!Array.isArray(state.bookmarks)) state.bookmarks = [];
        if(!state.bookmarks.some(b => b.url === u)){
          state.bookmarks.unshift({ title: t || 'Bookmark', url: u });
          saveState();
          if(typeof renderBookmarks === 'function') renderBookmarks();
        }
        if(typeof toastMsg === 'function') toastMsg('Saved to Bookmarks');
        return;
      }
      if(action === 'pinCurrent' && arg){
        const cur = typeof currentEntry === 'function' ? currentEntry() : null;
        const u = String(arg);
        const t = (cur && cur.title) ? cur.title : u.replace(/^https?:\/\/(www\.)?/, '').slice(0, 32);
        if(!Array.isArray(state.bookmarks)) state.bookmarks = [];
        if(!state.bookmarks.some(b => b.url === u)){
          state.bookmarks.unshift({ title: t || 'Pinned Page', url: u, pinned: true });
          saveState();
          if(typeof renderBookmarks === 'function') renderBookmarks();
        }
        if(typeof toastMsg === 'function') toastMsg('Pinned to Quick Pages & Bookmarks');
        return;
      }
      if(action === 'addCustomEngine' && arg){
        const u = String(arg).trim();
        let host = 'Custom';
        try{ host = new URL(u.replace('%s', 'test')).hostname.replace(/^www\./, ''); }catch(_){}
        if(!Array.isArray(state.customEngines)) state.customEngines = [];
        const id = 'custom_' + Date.now();
        state.customEngines.push({ id, name: host, url: u });
        state.engineId = id;
        state.engine = id;
        saveState();
        if(typeof renderAll === 'function') renderAll();
        if(typeof toastMsg === 'function') toastMsg('Custom Search Engine saved: ' + host);
        return;
      }
      if(action === 'setForceZoom'){
        state.forceZoom = (arg === '1');
        saveState();
        if(N && N.setZoom){ try{ N.setZoom(state.pageZoom || 100, state.forceZoom); }catch(_){} }
        return;
      }
      if(action === 'setShowMenuZoom'){
        state.showZoomInMenu = (arg === '1');
        saveState();
        return;
      }
      if(action === 'setSitePerm' && arg){
        const parts = String(arg).split(':');
        if(parts.length === 2){
          if(!state.sitePerms || typeof state.sitePerms !== 'object') state.sitePerms = {};
          state.sitePerms[parts[0]] = parts[1];
          saveState();
        }
        return;
      }
    }catch(_){}
    if(typeof _prevSheetAct === 'function') _prevSheetAct(action, arg);
  };
})();
