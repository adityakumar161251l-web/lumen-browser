package com.smartbrowser.app;

/**
 * Modular Quetta-style Smart Player & Video Assistant script builder (v1.0.84 Pro).
 * 100% Trusted-Types safe (pure DOM createElement / createElementNS, no innerHTML).
 *
 * Improvements over v1.0.83:
 * - YouTube subtitle container reparenting & real aria-pressed state sync
 * - HTML5 subtitle track picker + font size control (S / M / L)
 * - Custom buffered seekbar with floating time tooltip & non-stuttering scrub (seek on release)
 * - HLS (.m3u8) variant detection & <source> metadata-safe quality switching
 * - Same-origin iframe + open Shadow DOM video detection with smarter scoring
 * - Dynamic PiP aspect ratio reporting (videoWidth x videoHeight)
 * - True Background Audio ON/OFF toggle & state sync
 * - Safe-area (notch/cutout) CSS padding + Top bar live Clock & Battery %
 * - Cumulative double-tap seek (+10s/+20s/+30s), duration-proportional swipe seek, % HUD
 * - Continuous pinch-to-zoom (1x-3x), Aspect Ratio cycle, Mirror/Flip, A-B Loop
 * - Volume Boost (100%-200% Web Audio GainNode, safe CORS fallback), Screenshot capture
 * - Double-tap Screen Lock to prevent accidental unlocks
 * - Sleep Timer countdown + "End of video" option
 * - Normalized YouTube resume key (video ID only) & live SPA title/state sync
 */
public final class SmartVideoPlayerScript {
    private SmartVideoPlayerScript() {}

    public static String buildScript() {
        String js =
            "(function(){try{"
            + "if(window.__smartVaInit){if(window.__smartVaScan)window.__smartVaScan();return;} window.__smartVaInit=1;"
            + "var activeV=null, inPlayer=false, pipOpenedPlayer=false, lockOn=false, hideT=null, hudT=null;"
            + "var sleepT=null, sleepInt=null, sleepEndAt=0, sleepMins=0, sleepEndVid=false, selQual='Auto';"
            + "var origParent=null, origNext=null, origCss='', origControls=false;"
            + "var ytCapEl=null, ytCapParent=null, ytCapNext=null, ytCapCss='';"
            + "var pillIdleT=null, lastPosSave=0, resumedKey='', ccOn=false, subSize='M';"
            + "var aspectIdx=0, aspectModes=['fit','cover','stretch','16:9','4:3'], aspectLabels=['Fit','Fill','Stretch','16:9','4:3'];"
            + "var zoomScale=1.0, flipOn=false, bgAudioOn=false;"
            + "var abA=null, abB=null, lastTitle='', lastYtVid='', hlsQualCache={};"
            + "var audioCtx=null, gainNode=null, boostVal=1.0, boostNodeMap=new WeakMap();"
            + "var isScrubbing=false, scrubFrac=0;"
            + "var isYT=/youtube\\.com|youtu\\.be/i.test(location.hostname);"
            + "var NS='http://www.w3.org/2000/svg';"
            + "function clr(el){while(el&&el.firstChild)el.removeChild(el.firstChild);}"
            + "function mkSvg(sz,shapes){var s=document.createElementNS(NS,'svg');s.setAttribute('width',String(sz||20));s.setAttribute('height',String(sz||20));s.setAttribute('viewBox','0 0 24 24');s.setAttribute('fill','none');s.setAttribute('stroke','currentColor');s.setAttribute('stroke-width','2');s.setAttribute('stroke-linecap','round');s.setAttribute('stroke-linejoin','round');"
            + "for(var i=0;i<shapes.length;i++){var sh=shapes[i];var el=document.createElementNS(NS,sh[0]);var attrs=sh[1];for(var k in attrs){el.setAttribute(k,attrs[k]);}if(sh[2]!=null)el.textContent=sh[2];s.appendChild(el);}return s;}"
            + "function icBack(){return mkSvg(22,[['polyline',{points:'15 18 9 12 15 6'}]]);}"
            + "function icArrowLeft(){return mkSvg(20,[['line',{x1:'19',y1:'12',x2:'5',y2:'12'}],['polyline',{points:'12 19 5 12 12 5'}]]);}"
            + "function icChevR(){return mkSvg(15,[['polyline',{points:'9 18 15 12 9 6'}]]);}"
            + "function icMore(){return mkSvg(20,[['circle',{cx:'12',cy:'5',r:'1.5',fill:'currentColor'}],['circle',{cx:'12',cy:'12',r:'1.5',fill:'currentColor'}],['circle',{cx:'12',cy:'19',r:'1.5',fill:'currentColor'}]]);}"
            + "function icPlay(){return mkSvg(38,[['polygon',{points:'6 4 20 12 6 20 6 4',fill:'currentColor'}]]);}"
            + "function icPause(){return mkSvg(38,[['rect',{x:'6',y:'4',width:'4',height:'16',fill:'currentColor'}],['rect',{x:'14',y:'4',width:'4',height:'16',fill:'currentColor'}]]);}"
            + "function icSkipPrev(){return mkSvg(22,[['polygon',{points:'19 20 9 12 19 4 19 20',fill:'currentColor'}],['line',{x1:'5',y1:'19',x2:'5',y2:'5'}]]);}"
            + "function icSkipNext(){return mkSvg(22,[['polygon',{points:'5 4 15 12 5 20 5 4',fill:'currentColor'}],['line',{x1:'19',y1:'5',x2:'19',y2:'19'}]]);}"
            + "function icRew10(){return mkSvg(30,[['path',{d:'M3 12a9 9 0 1 0 3-6.7L3 8'}],['polyline',{points:'3 3 3 8 8 8'}],['text',{x:'12',y:'15.5','text-anchor':'middle',fill:'currentColor',stroke:'none','font-size':'8.5','font-weight':'700','font-family':'system-ui,sans-serif'},'10']]);}"
            + "function icFwd10(){return mkSvg(30,[['path',{d:'M21 12a9 9 0 1 1-3-6.7L21 8'}],['polyline',{points:'21 3 21 8 16 8'}],['text',{x:'12',y:'15.5','text-anchor':'middle',fill:'currentColor',stroke:'none','font-size':'8.5','font-weight':'700','font-family':'system-ui,sans-serif'},'10']]);}"
            + "function icLockOpen(){return mkSvg(19,[['rect',{x:'3',y:'11',width:'18',height:'11',rx:'2'}],['path',{d:'M7 11V7a5 5 0 0 1 9.9-1'}]]);}"
            + "function icLockClosed(){return mkSvg(19,[['rect',{x:'3',y:'11',width:'18',height:'11',rx:'2'}],['path',{d:'M7 11V7a5 5 0 0 1 10 0v4'}]]);}"
            + "function icPip(){return mkSvg(20,[['rect',{x:'2',y:'4',width:'20',height:'16',rx:'2'}],['rect',{x:'12',y:'11',width:'8',height:'6',rx:'1',fill:'currentColor'}]]);}"
            + "function icFit(){return mkSvg(20,[['rect',{x:'3',y:'5',width:'18',height:'14',rx:'2'}],['polyline',{points:'9 10 7 12 9 14'}],['polyline',{points:'15 10 17 12 15 14'}]]);}"
            + "function icCc(){return mkSvg(20,[['rect',{x:'2',y:'5',width:'20',height:'14',rx:'2'}],['path',{d:'M10 9.5a2.5 2.5 0 1 0 0 5'}],['path',{d:'M16.5 9.5a2.5 2.5 0 1 0 0 5'}]]);}"
            + "function icAudio(){return mkSvg(20,[['path',{d:'M3 18v-6a9 9 0 0 1 18 0v6'}],['path',{d:'M21 19a2 2 0 0 1-2 2h-1a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2h3zM3 19a2 2 0 0 0 2 2h1a2 2 0 0 0 2-2v-3a2 2 0 0 0-2-2H3z'}]]);}"
            + "function icRot(){return mkSvg(20,[['polyline',{points:'23 4 23 10 17 10'}],['polyline',{points:'1 20 1 14 7 14'}],['path',{d:'M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15'}]]);}"
            + "function icFull(){return mkSvg(18,[['polyline',{points:'15 3 21 3 21 9'}],['polyline',{points:'9 21 3 21 3 15'}],['line',{x1:'21',y1:'3',x2:'14',y2:'10'}],['line',{x1:'3',y1:'21',x2:'10',y2:'14'}]]);}"
            + "function icDl(){return mkSvg(18,[['path',{d:'M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4'}],['polyline',{points:'7 10 12 15 17 10'}],['line',{x1:'12',y1:'15',x2:'12',y2:'3'}]]);}"
            + "function icSun(){return mkSvg(18,[['circle',{cx:'12',cy:'12',r:'4'}],['line',{x1:'12',y1:'2',x2:'12',y2:'5'}],['line',{x1:'12',y1:'19',x2:'12',y2:'22'}],['line',{x1:'4.2',y1:'4.2',x2:'6.3',y2:'6.3'}],['line',{x1:'17.7',y1:'17.7',x2:'19.8',y2:'19.8'}],['line',{x1:'2',y1:'12',x2:'5',y2:'12'}],['line',{x1:'19',y1:'12',x2:'22',y2:'12'}]]);}"
            + "function icVol(){return mkSvg(18,[['polygon',{points:'11 5 6 9 2 9 2 15 6 15 11 19 11 5'}],['path',{d:'M15.54 8.46a5 5 0 0 1 0 7.07'}]]);}"
            + "function icHd(){return mkSvg(19,[['rect',{x:'2',y:'5',width:'20',height:'14',rx:'2'}],['path',{d:'M6 9v6M10 9v6M6 12h4M14 9v6h2a2 2 0 0 0 2-2v-2a2 2 0 0 0-2-2h-2z'}]]);}"
            + "function icSpeed(){return mkSvg(19,[['path',{d:'M12 14l4-4'}],['path',{d:'M3.34 19a10 10 0 1 1 17.32 0'}]]);}"
            + "function icRepeat(){return mkSvg(19,[['polyline',{points:'17 1 21 5 17 9'}],['path',{d:'M3 11V9a4 4 0 0 1 4-4h14'}],['polyline',{points:'7 23 3 19 7 15'}],['path',{d:'M21 13v2a4 4 0 0 1-4 4H3'}]]);}"
            + "function icSleep(){return mkSvg(19,[['path',{d:'M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z'}]]);}"
            + "function icFlip(){return mkSvg(19,[['path',{d:'M12 3v18'}],['polygon',{points:'8 7 3 12 8 17 8 7'}],['polygon',{points:'16 7 21 12 16 17 16 7'}]]);}"
            + "function icCam(){return mkSvg(19,[['path',{d:'M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z'}],['circle',{cx:'12',cy:'13',r:'4'}]]);}"
            + "function icLoopAB(){return mkSvg(19,[['path',{d:'M4 7h12a3 3 0 0 1 3 3v1'}],['polyline',{points:'13 4 16 7 13 10'}],['path',{d:'M20 17H8a3 3 0 0 1-3-3v-1'}],['polyline',{points:'11 14 8 17 11 20'}]]);}"
            + "function fmt(s){if(!isFinite(s)||s<0)return '00:00';var h=Math.floor(s/3600),m=Math.floor((s%3600)/60),sc=Math.floor(s%60);if(h>0)return h+':'+(m<10?'0':'')+m+':'+(sc<10?'0':'')+sc;return (m<10?'0':'')+m+':'+(sc<10?'0':'')+sc;}"
            + "function setIcon(el,svgNode){clr(el);el.appendChild(svgNode);}"
            + "function mkPillBtn(svgFn,fn){var b=document.createElement('button');b.type='button';b.appendChild(svgFn());b.style.cssText='border:0;background:transparent;color:#fff;width:38px;height:36px;display:flex;align-items:center;justify-content:center;border-radius:99px;padding:0;cursor:pointer;transition:background .15s,color .15s;';b.onclick=function(e){e.stopPropagation();e.preventDefault();fn();};return b;}"

            // LocalStorage helpers (normalized YouTube key by video ID!)
            + "function getYtVidId(){if(!isYT)return '';try{var u=new URL(location.href);var v=u.searchParams.get('v');if(v)return v;var m=location.pathname.match(/\\/(shorts|embed|live)\\/([a-zA-Z0-9_-]{6,})/);return m?m[2]:'';}catch(e){return '';}}"
            + "function getVidKey(){if(isYT){var id=getYtVidId();if(id)return 'yt:'+id;}return location.origin+location.pathname;}"
            + "function loadSavedSpeed(){try{var v=parseFloat(localStorage.getItem('__smart_va_spd')||'');if(isFinite(v)&&v>=0.5&&v<=3.0)return v;}catch(e){}return 1.0;}"
            + "function saveSpeed(v){try{localStorage.setItem('__smart_va_spd',String(v));}catch(e){}}"
            + "function saveVidPos(v){if(!v||!isFinite(v.duration)||v.duration<60)return;var now=Date.now();if(now-lastPosSave<4000)return;lastPosSave=now;try{var k=getVidKey();var raw=localStorage.getItem('__smart_va_pos');var map=raw?JSON.parse(raw):{};if(v.currentTime>10&&v.currentTime<v.duration-15){map[k]=Math.floor(v.currentTime);}else{delete map[k];}var keys=Object.keys(map);if(keys.length>40){for(var i=0;i<keys.length-40;i++)delete map[keys[i]];}localStorage.setItem('__smart_va_pos',JSON.stringify(map));}catch(e){}}"
            + "function maybeResumeVid(v){if(!v||!isFinite(v.duration)||v.duration<60)return;var k=getVidKey();if(resumedKey===k)return;resumedKey=k;try{var raw=localStorage.getItem('__smart_va_pos');if(!raw)return;var map=JSON.parse(raw);var pos=map[k];if(typeof pos==='number'&&pos>10&&pos<v.duration-15&&v.currentTime<5){v.currentTime=pos;if(inPlayer)showHudTxt('Resumed '+fmt(pos));}}catch(e){}}"
            + "function applySavedSpeed(v){if(!v||v.__smartSpdApplied)return;v.__smartSpdApplied=1;var sp=loadSavedSpeed();if(Math.abs(sp-1.0)>0.02){try{v.playbackRate=sp;}catch(e){}}}"

            // CSS: keep video centered inside stage, support aspect modes + safe subtitles
            + "var stEl=document.getElementById('__smart_va_css');"
            + "if(!stEl){stEl=document.createElement('style');stEl.id='__smart_va_css';}"
            + "stEl.textContent='#__smart_player_stage video{position:static!important;inset:auto!important;left:auto!important;top:auto!important;right:auto!important;bottom:auto!important;width:100%!important;height:100%!important;max-width:100%!important;max-height:100%!important;margin:0!important;padding:0!important;object-fit:contain!important;background:#000!important;opacity:1!important;visibility:visible!important;display:block!important;transition:transform .12s ease-out;}'"
            + "+'#__smart_player_stage.ar-cover video{object-fit:cover!important;}'"
            + "+'#__smart_player_stage.ar-stretch video{object-fit:fill!important;}'"
            + "+'#__smart_player_stage.ar-16-9 video{width:100%!important;height:auto!important;aspect-ratio:16/9!important;object-fit:fill!important;}'"
            + "+'#__smart_player_stage.ar-4-3 video{width:100%!important;height:auto!important;aspect-ratio:4/3!important;object-fit:fill!important;}'"
            + "+'#__smart_player_sub .ytp-caption-window-container{position:absolute!important;inset:0!important;pointer-events:none!important;z-index:8!important;}'"
            + "+'#__smart_player_sub .caption-window{pointer-events:none!important;bottom:14%!important;}'"
            + "+'#__smart_player_sub .ytp-caption-segment{background:rgba(0,0,0,0.68)!important;color:#fff!important;border-radius:4px!important;padding:2px 6px!important;}'"
            + "+'#__smart_player_sub.sub-s .ytp-caption-segment,#__smart_player_sub.sub-s .__smart_cue_txt{font-size:13px!important;}'"
            + "+'#__smart_player_sub.sub-m .ytp-caption-segment,#__smart_player_sub.sub-m .__smart_cue_txt{font-size:17px!important;}'"
            + "+'#__smart_player_sub.sub-l .ytp-caption-segment,#__smart_player_sub.sub-l .__smart_cue_txt{font-size:22px!important;}'"
            + "+'#__smart_seek_inp{-webkit-appearance:none;appearance:none;background:transparent;width:100%;height:26px;margin:0;cursor:pointer;}'"
            + "+'#__smart_seek_inp::-webkit-slider-thumb{-webkit-appearance:none;appearance:none;width:14px;height:14px;border-radius:99px;background:#fff;box-shadow:0 1px 4px rgba(0,0,0,.55);border:0;}';"
            + "if(!stEl.parentNode)(document.head||document.documentElement).appendChild(stEl);"

            // Helper: apply transform (zoom + mirror)
            + "function applyVideoTransform(){if(!activeV)return;var sx=flipOn?-zoomScale:zoomScale;var sy=zoomScale;activeV.style.setProperty('transform','scale('+sx.toFixed(3)+','+sy.toFixed(3)+')','important');}"
            + "function applyAspectClass(){stage.classList.remove('ar-cover','ar-stretch','ar-16-9','ar-4-3');var m=aspectModes[aspectIdx];if(m==='cover')stage.classList.add('ar-cover');else if(m==='stretch')stage.classList.add('ar-stretch');else if(m==='16:9')stage.classList.add('ar-16-9');else if(m==='4:3')stage.classList.add('ar-4-3');}"

            // Helper: find best HLS (.m3u8) URL from resource timing (for generic/Xmaster sites only)
            + "function findRecentHlsUrl(){if(isYT)return '';try{var s=activeV?(activeV.currentSrc||activeV.src||''):'';if(s&&/^https?:/i.test(s)&&/\\.m3u8/i.test(s))return s;var ents=performance.getEntriesByType('resource')||[];for(var i=ents.length-1;i>=0;i--){var n=ents[i].name||'';if(/^https?:/i.test(n)&&/\\.m3u8/i.test(n)&&!/googlevideo|youtube/i.test(n))return n;}}catch(e){}return '';}"

            // 1. Floating Dark-Glass Trigger Dock
            + "var pill=document.createElement('div');"
            + "pill.id='__smart_va_pill';"
            + "pill.style.cssText='position:fixed;right:12px;top:240px;z-index:2147483640;display:none;align-items:center;gap:4px;padding:4px 7px;border-radius:99px;background:rgba(15,23,42,0.86);backdrop-filter:blur(12px);color:#fff;box-shadow:0 6px 20px rgba(0,0,0,0.38);border:1px solid rgba(255,255,255,0.18);user-select:none;transition:top 0.12s ease-out,opacity 0.35s ease;';"
            + "function wakePill(){pill.style.opacity='1';clearTimeout(pillIdleT);pillIdleT=setTimeout(function(){if(!inPlayer&&pill.style.display==='flex')pill.style.opacity='0.34';},5000);}"
            + "pill.addEventListener('touchstart',wakePill,{passive:true});"
            + "function triggerDownloadNow(){var s=activeV?(activeV.currentSrc||activeV.src||''):'';if(!s||/^blob:/i.test(s)){var hls=findRecentHlsUrl();if(hls)s=hls;}if(window.SmartErr&&window.SmartErr.downloadActiveVideo)window.SmartErr.downloadActiveVideo(s);}"
            + "if(!isYT){pill.appendChild(mkPillBtn(icDl,function(){wakePill();triggerDownloadNow();}));}"
            + "pill.appendChild(mkPillBtn(icPip,function(){wakePill();enterPureVideoPip();}));"
            + "pill.appendChild(mkPillBtn(icFull,function(){wakePill();openSmartPlayer(false);}));"
            + "function positionPill(){if(inPlayer||!activeV||!activeV.ownerDocument||!activeV.ownerDocument.contains(activeV)){pill.style.display='none';return;}var r=activeV.getBoundingClientRect();if(activeV.ownerDocument!==document){try{var fe=activeV.ownerDocument.defaultView&&activeV.ownerDocument.defaultView.frameElement;if(fe){var fr=fe.getBoundingClientRect();r={left:r.left+fr.left,right:r.right+fr.left,top:r.top+fr.top,bottom:r.bottom+fr.top,width:r.width,height:r.height};}}catch(e){}}if(r.width<100||r.height<60||r.bottom<24||r.top>window.innerHeight-20){pill.style.display='none';return;}var t=Math.round(r.bottom+6);if(t>window.innerHeight-56)t=Math.max(8,Math.round(r.bottom-46));var rt=Math.max(10,Math.round(window.innerWidth-r.right+10));pill.style.top=t+'px';pill.style.right=rt+'px';pill.style.display='flex';wakePill();}"

            // 2. Fullscreen Smart Player Overlay
            + "var ov=document.createElement('div');"
            + "ov.id='__smart_player_ov';"
            + "ov.style.cssText='position:fixed;inset:0;width:100vw;height:100vh;z-index:2147483645;display:none;background:#000;color:#fff;font-family:system-ui,-apple-system,sans-serif;user-select:none;touch-action:none;overflow:hidden;';"
            + "var stage=document.createElement('div');"
            + "stage.id='__smart_player_stage';"
            + "stage.style.cssText='position:absolute;inset:0;width:100%;height:100%;display:flex;align-items:center;justify-content:center;background:#000;overflow:hidden;';"
            + "ov.appendChild(stage);"

            // Subtitle layer (sits above video, below controls; hosts reparented YT caption container or custom HTML5 cues)
            + "var subLayer=document.createElement('div');"
            + "subLayer.id='__smart_player_sub';"
            + "subLayer.className='sub-m';"
            + "subLayer.style.cssText='position:absolute;inset:0;z-index:8;pointer-events:none;display:flex;align-items:flex-end;justify-content:center;padding:0 16px 14%;box-sizing:border-box;';"
            + "var cueBox=document.createElement('div');"
            + "cueBox.className='__smart_cue_txt';"
            + "cueBox.style.cssText='display:none;max-width:90%;text-align:center;color:#fff;background:rgba(0,0,0,0.68);padding:4px 10px;border-radius:6px;line-height:1.35;font-weight:500;text-shadow:0 1px 2px #000;';"
            + "subLayer.appendChild(cueBox);"
            + "ov.appendChild(subLayer);"

            // HUD Pill (Brightness % / Volume % / Seek / 2x Speed / Toast)
            + "var hud=document.createElement('div');"
            + "hud.style.cssText='position:absolute;top:12%;left:50%;transform:translateX(-50%);z-index:20;display:none;align-items:center;gap:10px;padding:9px 16px;border-radius:12px;background:rgba(24,26,32,0.92);color:#fff;font:600 13px system-ui,sans-serif;pointer-events:none;min-width:170px;justify-content:center;white-space:nowrap;border:1px solid rgba(255,255,255,0.12);';"
            + "ov.appendChild(hud);"
            + "function showHudBar(iconFn,pct){clr(hud);hud.appendChild(iconFn());var tr=document.createElement('div');tr.style.cssText='width:108px;height:4px;border-radius:99px;background:rgba(255,255,255,0.28);overflow:hidden;';var fl=document.createElement('div');var p=Math.max(0,Math.min(100,Math.round(pct)));fl.style.cssText='height:100%;width:'+p+'%;background:#fff;border-radius:99px;';tr.appendChild(fl);hud.appendChild(tr);var lb=document.createElement('span');lb.textContent=p+'%';lb.style.cssText='min-width:34px;text-align:right;font-variant-numeric:tabular-nums;';hud.appendChild(lb);hud.style.display='flex';clearTimeout(hudT);hudT=setTimeout(function(){hud.style.display='none';},1000);}"
            + "function showHudTxt(txt,sticky){clr(hud);hud.textContent=txt;hud.style.display='flex';clearTimeout(hudT);if(!sticky){hudT=setTimeout(function(){hud.style.display='none';},1150);}}"
            + "function hideHudNow(){clearTimeout(hudT);hud.style.display='none';}"

            // Controls layer
            + "var ui=document.createElement('div');"
            + "ui.style.cssText='position:absolute;inset:0;z-index:10;display:flex;flex-direction:column;justify-content:space-between;background:linear-gradient(180deg,rgba(0,0,0,0.74) 0%,rgba(0,0,0,0) 24%,rgba(0,0,0,0) 70%,rgba(0,0,0,0.82) 100%);transition:opacity 0.2s;';"
            + "ov.appendChild(ui);"

            // Top bar with safe-area padding + Clock / Battery
            + "var topBar=document.createElement('div');"
            + "topBar.style.cssText='display:flex;align-items:center;gap:8px;padding:calc(12px + env(safe-area-inset-top,0px)) calc(12px + env(safe-area-inset-right,0px)) 8px calc(8px + env(safe-area-inset-left,0px));';"
            + "var bBack=mkPillBtn(icBack,function(){closeSmartPlayer();});"
            + "var titleEl=document.createElement('div');"
            + "titleEl.style.cssText='flex:1;font:500 15px system-ui,sans-serif;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;color:#fff;';"
            + "var statusEl=document.createElement('div');"
            + "statusEl.style.cssText='font:600 11.5px system-ui,sans-serif;color:rgba(255,255,255,0.82);white-space:nowrap;padding:0 4px;font-variant-numeric:tabular-nums;';"
            + "function updateStatusClock(){try{var d=new Date();var hh=d.getHours(),mm=d.getMinutes();var t=(hh<10?'0':'')+hh+':'+(mm<10?'0':'')+mm;if(statusEl.dataset.bat)t+='  '+statusEl.dataset.bat;statusEl.textContent=t;}catch(e){}}"
            + "try{if(navigator.getBattery){navigator.getBattery().then(function(b){var upd=function(){statusEl.dataset.bat=Math.round(b.level*100)+'%';updateStatusClock();};upd();b.addEventListener('levelchange',upd);}).catch(function(){});}}catch(e){}"
            + "var bMenu=mkPillBtn(icMore,function(){clearTimeout(hideT);renderQual();renderSpds();renderSubMenu();syncDrawerVals();drawer.style.display='flex';});"
            + "topBar.appendChild(bBack);topBar.appendChild(titleEl);topBar.appendChild(statusEl);topBar.appendChild(bMenu);"
            + "ui.appendChild(topBar);"

            // Center controls: [Prev] [↺10s] [▶/⏸] [↻10s] [Next]
            + "function clickSiteNav(dir){try{var sel=dir==='next'?'.ytp-next-button,a[aria-label*=\"Next\" i],button[aria-label*=\"Next\" i]':'.ytp-prev-button,a[aria-label*=\"Previous\" i],button[aria-label*=\"Previous\" i]';var b=document.querySelector(sel);if(b){b.click();showHudTxt(dir==='next'?'Next Video':'Previous Video');setTimeout(refreshMetaAndQual,700);return true;}}catch(e){}showHudTxt(dir==='next'?'No Next Video':'No Previous Video');return false;}"
            + "var midBar=document.createElement('div');"
            + "midBar.style.cssText='display:flex;align-items:center;justify-content:center;gap:22px;';"
            + "var bSkipPrev=document.createElement('button');bSkipPrev.type='button';bSkipPrev.appendChild(icSkipPrev());"
            + "bSkipPrev.style.cssText='border:0;background:transparent;color:rgba(255,255,255,0.88);width:40px;height:40px;border-radius:99px;display:flex;align-items:center;justify-content:center;filter:drop-shadow(0 2px 6px rgba(0,0,0,0.65));';"
            + "bSkipPrev.onclick=function(e){e.stopPropagation();clickSiteNav('prev');resetHide();};"
            + "var bPrev=document.createElement('button');bPrev.type='button';"
            + "bPrev.appendChild(icRew10());bPrev.style.cssText='border:0;background:transparent;color:#fff;width:48px;height:48px;border-radius:99px;display:flex;align-items:center;justify-content:center;filter:drop-shadow(0 2px 8px rgba(0,0,0,0.65));';"
            + "bPrev.onclick=function(e){e.stopPropagation();if(!activeV)return;activeV.currentTime=Math.max(0,activeV.currentTime-10);showHudTxt('-10s');syncUi();resetHide();};"
            + "var bPlay=document.createElement('button');bPlay.type='button';"
            + "bPlay.style.cssText='border:0;background:transparent;color:#fff;width:62px;height:62px;border-radius:99px;display:flex;align-items:center;justify-content:center;filter:drop-shadow(0 2px 8px rgba(0,0,0,0.65));';"
            + "function togglePlayNow(){if(!activeV)return;if(activeV.paused){window.__lumenManualPause=false;activeV.__lumenWasPlaying=true;try{var p=activeV.play();if(p&&p.catch)p.catch(function(){});}catch(err){}setTimeout(function(){if(activeV&&activeV.paused&&!window.__lumenManualPause&&!activeV.ended){try{var p2=activeV.play();if(p2&&p2.catch)p2.catch(function(){});}catch(err){}}syncUi();},180);}else{window.__lumenManualPause=true;activeV.__lumenWasPlaying=false;activeV.pause();}syncUi();}"
            + "bPlay.onclick=function(e){e.stopPropagation();togglePlayNow();resetHide();};"
            + "var bFwd=document.createElement('button');bFwd.type='button';"
            + "bFwd.appendChild(icFwd10());bFwd.style.cssText='border:0;background:transparent;color:#fff;width:48px;height:48px;border-radius:99px;display:flex;align-items:center;justify-content:center;filter:drop-shadow(0 2px 8px rgba(0,0,0,0.65));';"
            + "bFwd.onclick=function(e){e.stopPropagation();if(!activeV)return;activeV.currentTime=Math.min(activeV.duration||99999,activeV.currentTime+10);showHudTxt('+10s');syncUi();resetHide();};"
            + "var bSkipNext=document.createElement('button');bSkipNext.type='button';bSkipNext.appendChild(icSkipNext());"
            + "bSkipNext.style.cssText='border:0;background:transparent;color:rgba(255,255,255,0.88);width:40px;height:40px;border-radius:99px;display:flex;align-items:center;justify-content:center;filter:drop-shadow(0 2px 6px rgba(0,0,0,0.65));';"
            + "bSkipNext.onclick=function(e){e.stopPropagation();clickSiteNav('next');resetHide();};"
            + "midBar.appendChild(bSkipPrev);midBar.appendChild(bPrev);midBar.appendChild(bPlay);midBar.appendChild(bFwd);midBar.appendChild(bSkipNext);"
            + "ui.appendChild(midBar);"

            // Screen lock button (requires double-tap to unlock!)
            + "var lastLockTap=0;"
            + "var bLock=document.createElement('button');bLock.type='button';"
            + "bLock.appendChild(icLockOpen());"
            + "bLock.style.cssText='position:absolute;right:calc(16px + env(safe-area-inset-right,0px));top:50%;transform:translateY(-50%);z-index:15;width:42px;height:42px;border-radius:99px;border:1px solid rgba(255,255,255,0.22);background:rgba(0,0,0,0.46);color:#fff;display:flex;align-items:center;justify-content:center;';"
            + "bLock.onclick=function(e){e.stopPropagation();if(!lockOn){lockOn=true;setIcon(bLock,icLockClosed());ui.style.display='none';showHudTxt('Locked (Double-tap to unlock)');}else{var now=Date.now();if(now-lastLockTap<650){lockOn=false;lastLockTap=0;setIcon(bLock,icLockOpen());ui.style.display='flex';showHudTxt('Unlocked');resetHide();}else{lastLockTap=now;showHudTxt('Tap lock again to unlock');}}};"
            + "ov.appendChild(bLock);"

            // Subtitles helpers (YouTube real DOM container + HTML5 textTracks + custom cue box)
            + "function attachYtCaptions(){if(!isYT)return;try{var cap=document.querySelector('.ytp-caption-window-container');if(cap&&cap!==ytCapEl&&!subLayer.contains(cap)){ytCapEl=cap;ytCapParent=cap.parentNode;ytCapNext=cap.nextSibling;ytCapCss=cap.style.cssText;subLayer.appendChild(cap);}var btn=document.querySelector('.ytp-subtitles-button');if(btn){ccOn=(btn.getAttribute('aria-pressed')==='true');bCc.style.opacity=ccOn?'1':'0.68';bCc.style.color=ccOn?'#38BDF8':'#fff';}}catch(e){}}"
            + "function restoreYtCaptions(){if(ytCapEl&&ytCapParent){try{ytCapEl.style.cssText=ytCapCss;if(ytCapNext&&ytCapNext.parentNode===ytCapParent)ytCapParent.insertBefore(ytCapEl,ytCapNext);else ytCapParent.appendChild(ytCapEl);}catch(e){}}ytCapEl=null;ytCapParent=null;ytCapNext=null;ytCapCss='';}"
            + "function syncHtml5Cues(){if(!activeV||isYT){cueBox.style.display='none';return;}try{var tt=activeV.textTracks;if(!tt||!tt.length){cueBox.style.display='none';return;}var txt='';for(var i=0;i<tt.length;i++){if(tt[i].mode==='showing'){var ac=tt[i].activeCues;if(ac&&ac.length){for(var j=0;j<ac.length;j++){if(ac[j].text)txt+=(txt?'\\n':'')+ac[j].text.replace(/<[^>]+>/g,'');}}}}if(txt){cueBox.textContent=txt;cueBox.style.display='block';}else{cueBox.style.display='none';}}catch(e){cueBox.style.display='none';}}"
            + "function applySubSize(){subLayer.classList.remove('sub-s','sub-m','sub-l');subLayer.classList.add(subSize==='S'?'sub-s':(subSize==='L'?'sub-l':'sub-m'));}"
            + "function setTrackIdx(idx){if(!activeV)return;try{var tt=activeV.textTracks;if(!tt||!tt.length)return;for(var i=0;i<tt.length;i++){tt[i].mode=(i===idx?'hidden':'disabled');}if(idx>=0&&idx<tt.length){tt[idx].mode='showing';ccOn=true;showHudTxt('CC: '+(tt[idx].label||tt[idx].language||'Track '+(idx+1)));}else{ccOn=false;cueBox.style.display='none';showHudTxt('Subtitles OFF');}syncHtml5Cues();bCc.style.opacity=ccOn?'1':'0.68';bCc.style.color=ccOn?'#38BDF8':'#fff';}catch(e){}}"
            + "function toggleSubtitles(){if(!activeV)return;var handled=false;try{var tt=activeV.textTracks;if(tt&&tt.length>0){var anyOn=false;for(var i=0;i<tt.length;i++){if(tt[i].mode==='showing'){anyOn=true;break;}}setTrackIdx(anyOn?-1:0);handled=true;}}catch(e){}if(!handled&&isYT){try{attachYtCaptions();var btn=document.querySelector('.ytp-subtitles-button,button[aria-label*=Captions],button[aria-label*=Subtitles]');if(btn){btn.click();setTimeout(function(){attachYtCaptions();showHudTxt(ccOn?'Subtitles ON':'Subtitles OFF');},160);handled=true;}}catch(e){}}if(!handled){showHudTxt('No Subtitles Available');}bCc.style.opacity=ccOn?'1':'0.68';bCc.style.color=ccOn?'#38BDF8':'#fff';}"

            // Bottom bar: Custom Buffered Seekbar + Floating Tooltip + Time + Actions
            + "var botWrap=document.createElement('div');"
            + "botWrap.style.cssText='padding:8px calc(16px + env(safe-area-inset-right,0px)) calc(16px + env(safe-area-inset-bottom,0px)) calc(16px + env(safe-area-inset-left,0px));display:flex;flex-direction:column;gap:8px;';"
            + "var seekBox=document.createElement('div');"
            + "seekBox.style.cssText='position:relative;width:100%;height:26px;display:flex;align-items:center;';"
            + "var seekTip=document.createElement('div');"
            + "seekTip.style.cssText='position:absolute;bottom:28px;left:0;transform:translateX(-50%);padding:3px 8px;border-radius:6px;background:rgba(15,23,42,0.92);color:#fff;font:600 11.5px system-ui,sans-serif;pointer-events:none;display:none;white-space:nowrap;border:1px solid rgba(255,255,255,0.18);';"
            + "var seekBg=document.createElement('div');"
            + "seekBg.style.cssText='position:absolute;left:0;right:0;height:4px;border-radius:99px;background:rgba(255,255,255,0.24);pointer-events:none;overflow:hidden;';"
            + "var seekBuf=document.createElement('div');"
            + "seekBuf.style.cssText='position:absolute;left:0;top:0;height:100%;width:0%;background:rgba(255,255,255,0.44);border-radius:99px;';"
            + "var seekFill=document.createElement('div');"
            + "seekFill.style.cssText='position:absolute;left:0;top:0;height:100%;width:0%;background:#fff;border-radius:99px;';"
            + "seekBg.appendChild(seekBuf);seekBg.appendChild(seekFill);"
            + "var seek=document.createElement('input');"
            + "seek.id='__smart_seek_inp';seek.type='range';seek.min=0;seek.max=1000;seek.value=0;"
            + "seek.style.cssText='position:relative;z-index:2;width:100%;touch-action:pan-x;';"
            + "function updateSeekVisual(frac){var p=Math.max(0,Math.min(100,frac*100));seekFill.style.width=p+'%';if(isScrubbing&&activeV&&isFinite(activeV.duration)){seekTip.style.left=Math.max(6,Math.min(94,p))+'%';seekTip.textContent=fmt(frac*activeV.duration);seekTip.style.display='block';}else{seekTip.style.display='none';}}"
            + "seek.addEventListener('touchstart',function(e){e.stopPropagation();isScrubbing=true;clearTimeout(hideT);},false);"
            + "seek.addEventListener('touchmove',function(e){e.stopPropagation();},false);"
            + "seek.oninput=function(e){e.stopPropagation();isScrubbing=true;scrubFrac=(Number(seek.value)||0)/1000;updateSeekVisual(scrubFrac);if(activeV&&isFinite(activeV.duration)){timeEl.textContent=fmt(scrubFrac*activeV.duration)+' / '+fmt(activeV.duration);}clearTimeout(hideT);};"
            + "function commitScrub(){if(!isScrubbing)return;isScrubbing=false;seekTip.style.display='none';if(activeV&&isFinite(activeV.duration)&&activeV.duration>0){activeV.currentTime=scrubFrac*activeV.duration;syncUi();}resetHide();}"
            + "seek.onchange=function(e){e.stopPropagation();commitScrub();};"
            + "seek.addEventListener('touchend',function(e){e.stopPropagation();commitScrub();},false);"
            + "seek.addEventListener('touchcancel',function(){isScrubbing=false;seekTip.style.display='none';resetHide();},false);"
            + "seekBox.appendChild(seekTip);seekBox.appendChild(seekBg);seekBox.appendChild(seek);"

            + "var botRow=document.createElement('div');"
            + "botRow.style.cssText='display:flex;align-items:center;justify-content:space-between;gap:6px;';"
            + "var timeEl=document.createElement('div');"
            + "timeEl.style.cssText='font:500 13px system-ui,sans-serif;color:rgba(255,255,255,0.92);font-variant-numeric:tabular-nums;white-space:nowrap;';"
            + "timeEl.textContent='00:00 / 00:00';"
            + "var actRow=document.createElement('div');"
            + "actRow.style.cssText='display:flex;align-items:center;gap:4px;';"
            + "var bCc=mkPillBtn(icCc,function(){toggleSubtitles();resetHide();});bCc.style.opacity='0.68';"
            + "var bFit=mkPillBtn(icFit,function(){aspectIdx=(aspectIdx+1)%aspectModes.length;zoomScale=1.0;applyAspectClass();applyVideoTransform();showHudTxt('Aspect: '+aspectLabels[aspectIdx]);resetHide();});"
            + "var bPip=mkPillBtn(icPip,function(){enterPureVideoPip();});"
            + "var bAudio=mkPillBtn(icAudio,function(){if(window.SmartErr&&window.SmartErr.toggleBackgroundAudio){var res=window.SmartErr.toggleBackgroundAudio(document.title||'Smart Player');if(typeof res==='boolean')setBgAudioUi(res);}});"
            + "function setBgAudioUi(on){bgAudioOn=!!on;bAudio.style.color=bgAudioOn?'#38BDF8':'#fff';bAudio.style.background=bgAudioOn?'rgba(56,189,248,0.22)':'transparent';}"
            + "window.__smartSetBgState=function(on){setBgAudioUi(on);};"
            + "var bRot=mkPillBtn(icRot,function(){if(window.SmartErr&&window.SmartErr.toggleVideoOrientation)window.SmartErr.toggleVideoOrientation();resetHide();});"
            + "actRow.appendChild(bCc);actRow.appendChild(bFit);actRow.appendChild(bPip);actRow.appendChild(bAudio);actRow.appendChild(bRot);"
            + "botRow.appendChild(timeEl);botRow.appendChild(actRow);"
            + "botWrap.appendChild(seekBox);botWrap.appendChild(botRow);"
            + "ui.appendChild(botWrap);"

            // 3. Translucent Side Settings Drawer
            + "var drawer=document.createElement('div');"
            + "drawer.style.cssText='position:absolute;top:0;right:0;bottom:0;width:min(360px,84vw);z-index:25;display:none;flex-direction:column;gap:4px;padding:calc(16px + env(safe-area-inset-top,0px)) calc(16px + env(safe-area-inset-right,0px)) calc(18px + env(safe-area-inset-bottom,0px)) 18px;background:rgba(10,12,16,0.90);backdrop-filter:blur(18px);border-left:1px solid rgba(255,255,255,0.10);overflow-y:auto;touch-action:pan-y;box-sizing:border-box;';"
            + "drawer.addEventListener('touchstart',function(e){e.stopPropagation();},false);"
            + "drawer.addEventListener('touchmove',function(e){e.stopPropagation();},false);"
            + "drawer.addEventListener('touchend',function(e){e.stopPropagation();},false);"
            + "drawer.onclick=function(e){e.stopPropagation();};"
            + "var dHdr=document.createElement('div');"
            + "dHdr.style.cssText='display:flex;align-items:center;justify-content:space-between;padding-bottom:10px;margin-bottom:4px;border-bottom:1px solid rgba(255,255,255,0.08);';"
            + "dHdr.appendChild(mkPillBtn(icArrowLeft,function(){drawer.style.display='none';resetHide();}));"
            + "var dTtl=document.createElement('span');dTtl.textContent='Smart Player';dTtl.style.cssText='font:600 17px system-ui,sans-serif;flex:1;text-align:center;margin-right:36px;';dHdr.appendChild(dTtl);"
            + "drawer.appendChild(dHdr);"

            // Row 1: Quality (YouTube + multi-<source> + HLS master playlist detection)
            + "var qRow=document.createElement('div');"
            + "qRow.style.cssText='display:flex;flex-direction:column;align-items:stretch;gap:8px;padding:10px 2px;';"
            + "var qLeft=document.createElement('div');qLeft.style.cssText='display:flex;align-items:center;gap:10px;font:500 14.5px system-ui,sans-serif;';qLeft.appendChild(icHd());var qLbl=document.createElement('span');qLbl.textContent='Quality';qLeft.appendChild(qLbl);"
            + "var qChips=document.createElement('div');qChips.style.cssText='display:flex;flex-wrap:wrap;align-items:center;gap:7px;padding:0 2px;';"
            + "var qMap={'Auto':'default','2160p':'highres','1440p':'hd1440','1080p':'hd1080','720p':'hd720','480p':'large','360p':'medium'};"
            + "var qRev={'highres':'2160p','hd1440':'1440p','hd1080':'1080p','hd720':'720p','large':'480p','medium':'360p','default':'Auto'};"
            + "function parseHlsMaster(url,cb){if(hlsQualCache[url]){cb(hlsQualCache[url]);return;}try{fetch(url,{credentials:'include'}).then(function(r){return r.ok?r.text():'';}).then(function(txt){var out=[];if(txt&&txt.indexOf('#EXT-X-STREAM-INF')>=0){var lines=txt.split(/\\r?\\n/),cur='';for(var i=0;i<lines.length;i++){var ln=lines[i].trim();if(ln.indexOf('#EXT-X-STREAM-INF')===0){var m=ln.match(/RESOLUTION=\\d+x(\\d+)/i);cur=m?(m[1]+'p'):'';}else if(ln&&ln.charAt(0)!=='#'){var ab=ln;try{ab=new URL(ln,url).href;}catch(e){}if(cur){var dup=false;for(var k=0;k<out.length;k++){if(out[k].label===cur)dup=true;}if(!dup)out.push({label:cur,src:ab});}cur='';}}}out.sort(function(a,b){return parseInt(b.label,10)-parseInt(a.label,10);});hlsQualCache[url]=out;cb(out);}).catch(function(){hlsQualCache[url]=[];cb([]);});}catch(e){cb([]);}}"
            + "function getSwitchableQuals(){try{var mp=document.getElementById('movie_player')||document.querySelector('.html5-video-player');if(mp&&(mp.setPlaybackQualityRange||mp.setPlaybackQuality)){var avail=(mp.getAvailableQualityLevels?mp.getAvailableQualityLevels():null);var out=[];var curQ=mp.getPlaybackQuality?mp.getPlaybackQuality():'';var playingLbl=(curQ&&qRev[curQ])?qRev[curQ]:'';if(avail&&avail.length>0){for(var i=0;i<avail.length;i++){var lb=qRev[avail[i]];if(lb&&out.indexOf(lb)<0)out.push(lb);}if(out.indexOf('Auto')<0)out.push('Auto');return {mode:'yt',items:out,mp:mp,playing:playingLbl};}return {mode:'yt',items:['1080p','720p','480p','360p','Auto'],mp:mp,playing:playingLbl};}}catch(e){}try{if(activeV){var srcs=activeV.querySelectorAll('source');var srcList=[];for(var i=0;i<srcs.length;i++){var u=srcs[i].src;var lb=srcs[i].getAttribute('label')||srcs[i].getAttribute('size')||srcs[i].getAttribute('title')||'';if(!lb&&u){var m=u.match(/(2160|1440|1080|720|480|360|240)p/i);if(m)lb=m[1]+'p';}if(u&&lb)srcList.push({label:lb,src:u});}if(srcList.length>1)return {mode:'src',items:srcList,playing:''};}}catch(e){}var hls=findRecentHlsUrl();if(hls&&hlsQualCache[hls]&&hlsQualCache[hls].length>1)return {mode:'src',items:hlsQualCache[hls],playing:''};if(hls&&!hlsQualCache[hls]){parseHlsMaster(hls,function(items){if(items&&items.length>1&&drawer.style.display!=='none')renderQual();});}return {mode:'none',items:[],playing:''};}"
            + "function switchSrcPreservingTime(newSrc,lbl){if(!activeV)return;var t=activeV.currentTime||0,wasP=!activeV.paused;selQual=lbl;renderQual();var onMeta=function(){activeV.removeEventListener('loadedmetadata',onMeta);try{if(t>0&&isFinite(activeV.duration)&&t<activeV.duration-1)activeV.currentTime=t;}catch(e){}if(wasP){try{var p=activeV.play();if(p&&p.catch)p.catch(function(){});}catch(e){}}syncUi();};activeV.addEventListener('loadedmetadata',onMeta);activeV.src=newSrc;try{activeV.load();}catch(e){}showHudTxt('Quality: '+lbl);}"
            + "function applyQuality(lbl,info){if(!info||info.mode==='none'){showHudTxt('Quality managed by site');return;}if(info.mode==='yt'&&info.mp){selQual=lbl;renderQual();try{var code=qMap[lbl]||'default';if(info.mp.setPlaybackQualityRange)info.mp.setPlaybackQualityRange(code,code);if(info.mp.setPlaybackQuality)info.mp.setPlaybackQuality(code);showHudTxt('Quality: '+lbl);}catch(e){showHudTxt('Quality unavailable');}}else if(info.mode==='src'&&activeV){for(var i=0;i<info.items.length;i++){if(info.items[i].label===lbl){switchSrcPreservingTime(info.items[i].src,lbl);return;}}}}"
            + "function renderQual(){clr(qChips);var info=getSwitchableQuals();qLbl.textContent=(selQual==='Auto'&&info.playing&&info.playing!=='Auto')?('Quality · Playing: '+info.playing):'Quality';if(info.mode==='none'){var note=document.createElement('span');note.textContent='Auto (Controlled by site)';note.style.cssText='font:500 12.5px system-ui,sans-serif;color:rgba(255,255,255,0.62);padding:4px 2px;';qChips.appendChild(note);return;}var labels=(info.mode==='src')?info.items.map(function(x){return x.label;}):info.items;labels.forEach(function(lbl){var b=document.createElement('button');b.type='button';b.textContent=lbl;var act=(selQual===lbl);b.style.cssText='flex-shrink:0;border:0;border-radius:99px;padding:6px 12px;font:500 12.5px system-ui,sans-serif;cursor:pointer;background:'+(act?'rgba(255,255,255,0.92)':'rgba(255,255,255,0.14)')+';color:'+(act?'#0F172A':'#fff')+';';b.onclick=function(e){e.stopPropagation();applyQuality(lbl,info);};qChips.appendChild(b);});}"
            + "qRow.appendChild(qLeft);qRow.appendChild(qChips);drawer.appendChild(qRow);"

            // Helper for drawer rows
            + "function mkQRow(iconFn,lbl,valTxt,fn){var r=document.createElement('div');r.style.cssText='display:flex;align-items:center;justify-content:space-between;padding:12px 2px;cursor:pointer;';var l=document.createElement('div');l.style.cssText='display:flex;align-items:center;gap:12px;font:500 14.5px system-ui,sans-serif;color:#fff;';l.appendChild(iconFn());var ls=document.createElement('span');ls.textContent=lbl;l.appendChild(ls);var rg=document.createElement('div');rg.style.cssText='display:flex;align-items:center;gap:6px;color:rgba(255,255,255,0.76);font:500 13px system-ui,sans-serif;';var vs=document.createElement('span');vs.textContent=valTxt;rg.appendChild(vs);rg.appendChild(icChevR());r.appendChild(l);r.appendChild(rg);r.onclick=function(e){e.stopPropagation();fn(vs);};return {row:r,val:vs};}"
            + "function mkChip(txt,act,fn){var b=document.createElement('button');b.type='button';b.textContent=txt;b.style.cssText='border:0;border-radius:99px;padding:6px 11px;font:600 12px system-ui,sans-serif;cursor:pointer;background:'+(act?'rgba(255,255,255,0.92)':'rgba(255,255,255,0.14)')+';color:'+(act?'#0F172A':'#fff')+';';b.onclick=function(e){e.stopPropagation();fn();};return b;}"

            // Row 2: Playback Speed
            + "var spPanel=document.createElement('div');spPanel.style.cssText='display:none;flex-wrap:wrap;gap:6px;padding:2px 0 8px 30px;';"
            + "var spList=[0.5,0.75,1.0,1.25,1.5,1.75,2.0,3.0];"
            + "var spRowObj=mkQRow(icSpeed,'Playback Speed','1.0x',function(){spPanel.style.display=(spPanel.style.display==='none')?'flex':'none';});"
            + "function renderSpds(){clr(spPanel);var cur=activeV?activeV.playbackRate:loadSavedSpeed();spRowObj.val.textContent=cur.toFixed(cur%1===0?1:2)+'x';spList.forEach(function(v){spPanel.appendChild(mkChip(v+'x',Math.abs(cur-v)<0.05,function(){if(activeV){activeV.playbackRate=v;saveSpeed(v);renderSpds();showHudTxt('Speed '+v+'x');}}));});}"
            + "drawer.appendChild(spRowObj.row);drawer.appendChild(spPanel);"

            // Row 3: Volume Boost (100% - 200% via Web Audio GainNode)
            + "function applyVolumeBoost(mult){if(!activeV)return false;try{if(mult===1.0&&!boostNodeMap.has(activeV)){boostVal=1.0;return true;}if(!audioCtx){var AC=window.AudioContext||window.webkitAudioContext;if(!AC)return false;audioCtx=new AC();}if(audioCtx.state==='suspended')audioCtx.resume().catch(function(){});var entry=boostNodeMap.get(activeV);if(!entry){var src=audioCtx.createMediaElementSource(activeV);var gn=audioCtx.createGain();src.connect(gn);gn.connect(audioCtx.destination);entry={src:src,gn:gn};boostNodeMap.set(activeV,entry);}entry.gn.gain.value=mult;boostVal=mult;return true;}catch(e){boostVal=1.0;return false;}}"
            + "var boostOpts=[1.0,1.25,1.5,2.0];"
            + "var boostObj=mkQRow(icVol,'Volume Boost','100%',function(vEl){var ni=(boostOpts.indexOf(boostVal)+1)%boostOpts.length;var nxt=boostOpts[ni];var ok=applyVolumeBoost(nxt);if(ok){vEl.textContent=Math.round(nxt*100)+'%';showHudTxt('Volume Boost: '+Math.round(nxt*100)+'%');}else{vEl.textContent='100%';showHudTxt('Boost blocked by site CORS');}});"
            + "drawer.appendChild(boostObj.row);"

            // Row 4: Aspect Ratio
            + "var arObj=mkQRow(icFit,'Aspect Ratio','Fit',function(vEl){aspectIdx=(aspectIdx+1)%aspectModes.length;zoomScale=1.0;applyAspectClass();applyVideoTransform();vEl.textContent=aspectLabels[aspectIdx];showHudTxt('Aspect: '+aspectLabels[aspectIdx]);});"
            + "drawer.appendChild(arObj.row);"

            // Row 5: Subtitles (panel with language tracks + size)
            + "var subPanel=document.createElement('div');subPanel.style.cssText='display:none;flex-direction:column;gap:8px;padding:2px 0 8px 30px;';"
            + "var ccRowObj=mkQRow(icCc,'Subtitles','Off',function(){subPanel.style.display=(subPanel.style.display==='none')?'flex':'none';renderSubMenu();});"
            + "function renderSubMenu(){clr(subPanel);ccRowObj.val.textContent=ccOn?'On ('+subSize+')':'Off';var trkRow=document.createElement('div');trkRow.style.cssText='display:flex;flex-wrap:wrap;gap:6px;';var hasTracks=false;try{if(activeV&&activeV.textTracks&&activeV.textTracks.length>0){hasTracks=true;trkRow.appendChild(mkChip('Off',!ccOn,function(){setTrackIdx(-1);renderSubMenu();}));for(var i=0;i<activeV.textTracks.length;i++){(function(idx){var tk=activeV.textTracks[idx];var nm=tk.label||tk.language||('Track '+(idx+1));trkRow.appendChild(mkChip(nm,tk.mode==='showing',function(){setTrackIdx(idx);renderSubMenu();}));})(i);}}}catch(e){}if(!hasTracks){trkRow.appendChild(mkChip(ccOn?'Turn Off':'Toggle CC',ccOn,function(){toggleSubtitles();setTimeout(renderSubMenu,200);}));}subPanel.appendChild(trkRow);var szRow=document.createElement('div');szRow.style.cssText='display:flex;align-items:center;gap:6px;';var szL=document.createElement('span');szL.textContent='Size:';szL.style.cssText='font:500 12px system-ui,sans-serif;color:rgba(255,255,255,0.68);margin-right:4px;';szRow.appendChild(szL);['S','M','L'].forEach(function(s){szRow.appendChild(mkChip(s,subSize===s,function(){subSize=s;applySubSize();renderSubMenu();showHudTxt('Subtitle Size: '+s);}));});subPanel.appendChild(szRow);}"
            + "drawer.appendChild(ccRowObj.row);drawer.appendChild(subPanel);"

            // Row 6: Mirror / Flip
            + "var flipObj=mkQRow(icFlip,'Mirror / Flip','Off',function(vEl){flipOn=!flipOn;applyVideoTransform();vEl.textContent=flipOn?'On':'Off';showHudTxt(flipOn?'Mirror ON':'Mirror OFF');});"
            + "drawer.appendChild(flipObj.row);"

            // Row 7: A-B Loop
            + "var abObj=mkQRow(icLoopAB,'A-B Loop','Off',function(vEl){if(!activeV)return;if(abA===null){abA=activeV.currentTime;abB=null;vEl.textContent='A: '+fmt(abA);showHudTxt('Loop A set at '+fmt(abA));}else if(abB===null){if(activeV.currentTime<=abA+1){abA=null;vEl.textContent='Off';showHudTxt('A-B Loop Cleared');}else{abB=activeV.currentTime;vEl.textContent=fmt(abA)+' - '+fmt(abB);showHudTxt('A-B Loop ON');}}else{abA=null;abB=null;vEl.textContent='Off';showHudTxt('A-B Loop OFF');}});"
            + "drawer.appendChild(abObj.row);"

            // Row 8: Repeat
            + "var repObj=mkQRow(icRepeat,'Repeat','Turn off',function(vEl){if(!activeV)return;activeV.loop=!activeV.loop;vEl.textContent=activeV.loop?'On':'Turn off';showHudTxt(activeV.loop?'Repeat ON':'Repeat OFF');});"
            + "drawer.appendChild(repObj.row);"

            // Row 9: Sleep Timer (with live countdown + End of Video)
            + "function clearSleepTimer(){clearTimeout(sleepT);clearInterval(sleepInt);sleepT=null;sleepInt=null;sleepEndAt=0;sleepMins=0;sleepEndVid=false;}"
            + "function updSleepLabel(){if(sleepEndVid){slpObj.val.textContent='End of video';return;}if(sleepEndAt>0){var rem=Math.max(0,Math.ceil((sleepEndAt-Date.now())/60000));slpObj.val.textContent=rem+' min left';return;}slpObj.val.textContent='Turn off';}"
            + "var sleepOpts=[0,15,30,45,60,-1];"
            + "var slpObj=mkQRow(icSleep,'Sleep Timer','Turn off',function(){var curKey=sleepEndVid?-1:sleepMins;var ni=(sleepOpts.indexOf(curKey)+1)%sleepOpts.length;var nxt=sleepOpts[ni];clearSleepTimer();if(nxt===-1){sleepEndVid=true;updSleepLabel();showHudTxt('Sleep: End of video');}else if(nxt>0){sleepMins=nxt;sleepEndAt=Date.now()+nxt*60000;sleepT=setTimeout(function(){clearSleepTimer();updSleepLabel();if(activeV){window.__lumenManualPause=true;activeV.pause();showHudTxt('Sleep Timer: Paused');}},nxt*60000);sleepInt=setInterval(updSleepLabel,15000);updSleepLabel();showHudTxt('Sleep Timer: '+nxt+'m');}else{updSleepLabel();showHudTxt('Sleep Timer OFF');}});"
            + "drawer.appendChild(slpObj.row);"

            // Row 10: Screenshot / Frame capture
            + "var snapObj=mkQRow(icCam,'Screenshot','Save',function(){if(!activeV||!activeV.videoWidth){showHudTxt('Frame unavailable');return;}try{var c=document.createElement('canvas');c.width=activeV.videoWidth;c.height=activeV.videoHeight;var ctx=c.getContext('2d');if(flipOn){ctx.translate(c.width,0);ctx.scale(-1,1);}ctx.drawImage(activeV,0,0,c.width,c.height);var d=c.toDataURL('image/png');if(window.SmartErr&&window.SmartErr.saveBase64Download){window.SmartErr.saveBase64Download(d,'SmartFrame_'+Date.now()+'.png','image/png');showHudTxt('Screenshot ready');}else{showHudTxt('Save unavailable');}}catch(e){showHudTxt('Blocked by site DRM/CORS');}});"
            + "drawer.appendChild(snapObj.row);"

            // Row 11: Save Video (non-YT only)
            + "if(!isYT){var dlObj=mkQRow(icDl,'Save Video','Download',function(){triggerDownloadNow();});drawer.appendChild(dlObj.row);}"
            + "ov.appendChild(drawer);"

            + "function syncDrawerVals(){arObj.val.textContent=aspectLabels[aspectIdx];boostObj.val.textContent=Math.round(boostVal*100)+'%';flipObj.val.textContent=flipOn?'On':'Off';if(activeV)repObj.val.textContent=activeV.loop?'On':'Turn off';updSleepLabel();}"
            + "function notifyPipState(){try{if(!activeV)return;var pl=!activeV.paused;var vw=activeV.videoWidth||0,vh=activeV.videoHeight||0;if(window.SmartErr&&window.SmartErr.notifyPipPlayStateEx){window.SmartErr.notifyPipPlayStateEx(pl,vw,vh);}else if(window.SmartErr&&window.SmartErr.notifyPipPlayState){window.SmartErr.notifyPipPlayState(pl);}}catch(e){}}"
            + "function syncUi(){if(!activeV)return;setIcon(bPlay,activeV.paused?icPlay():icPause());if(isFinite(activeV.duration)&&activeV.duration>0){if(!isScrubbing){var frac=Math.max(0,Math.min(1,activeV.currentTime/activeV.duration));seek.value=Math.round(frac*1000);updateSeekVisual(frac);timeEl.textContent=fmt(activeV.currentTime)+' / '+fmt(activeV.duration);}try{var bf=activeV.buffered;if(bf&&bf.length>0){var end=bf.end(bf.length-1);seekBuf.style.width=Math.max(0,Math.min(100,(end/activeV.duration)*100))+'%';}}catch(e){}}}"
            + "function refreshMetaAndQual(){var t=document.title||'Smart Player';if(t!==lastTitle){lastTitle=t;titleEl.textContent=t;}var yid=getYtVidId();if(isYT&&yid&&yid!==lastYtVid){lastYtVid=yid;selQual='Auto';abA=null;abB=null;abObj.val.textContent='Off';attachYtCaptions();renderQual();}}"
            + "function resetHide(){clearTimeout(hideT);if(lockOn)return;updateStatusClock();ui.style.opacity='1';ui.style.pointerEvents='auto';bLock.style.opacity='1';hideT=setTimeout(function(){if(drawer.style.display==='none'){ui.style.opacity='0';ui.style.pointerEvents='none';bLock.style.opacity='0';}},3400);}"

            + "function openSmartPlayer(forPip){if(!activeV)scanVideos();if(!activeV||inPlayer)return;inPlayer=true;lockOn=false;zoomScale=1.0;setIcon(bLock,icLockOpen());ui.style.display='flex';drawer.style.display='none';spPanel.style.display='none';subPanel.style.display='none';pill.style.display='none';"
            + "var wasPlaying=(!activeV.paused&&!activeV.ended)||!!activeV.__lumenWasPlaying;"
            + "origParent=activeV.parentNode;origNext=activeV.nextSibling;origCss=activeV.style.cssText;origControls=activeV.controls;"
            + "activeV.controls=false;"
            + "applySavedSpeed(activeV);maybeResumeVid(activeV);"
            + "applyAspectClass();applySubSize();applyVideoTransform();"
            + "clr(stage);stage.appendChild(activeV);attachYtCaptions();"
            + "lastTitle=document.title||'Smart Player';lastYtVid=getYtVidId();titleEl.textContent=lastTitle;"
            + "try{if(window.SmartErr&&window.SmartErr.isBackgroundAudioOn)setBgAudioUi(!!window.SmartErr.isBackgroundAudioOn());}catch(e){}"
            + "renderQual();renderSpds();renderSubMenu();syncDrawerVals();syncUi();updateStatusClock();notifyPipState();ov.style.display='block';"
            + "if(wasPlaying&&!window.__lumenManualPause){var keepV=activeV;var tryPlay=function(){if(keepV&&keepV.paused&&!window.__lumenManualPause&&!keepV.ended){try{var p=keepV.play();if(p&&p.catch)p.catch(function(){});}catch(e){}}syncUi();};tryPlay();setTimeout(tryPlay,140);setTimeout(tryPlay,380);}"
            + "if(forPip){ui.style.opacity='0';ui.style.pointerEvents='none';bLock.style.opacity='0';}else{resetHide();if(window.SmartErr&&window.SmartErr.setVideoImmersive)window.SmartErr.setVideoImmersive(true);if(activeV.videoWidth>activeV.videoHeight&&window.innerHeight>window.innerWidth&&window.SmartErr&&window.SmartErr.toggleVideoOrientation)window.SmartErr.toggleVideoOrientation();}}"

            + "function enterPureVideoPip(){if(!activeV)scanVideos();if(!activeV)return;var wasP=(!activeV.paused&&!activeV.ended)||!!activeV.__lumenWasPlaying;if(wasP){window.__lumenManualPause=false;activeV.__lumenWasPlaying=true;}if(!inPlayer){pipOpenedPlayer=true;openSmartPlayer(true);}else{pipOpenedPlayer=false;drawer.style.display='none';ui.style.opacity='0';ui.style.pointerEvents='none';bLock.style.opacity='0';}notifyPipState();if(window.SmartErr&&window.SmartErr.triggerVideoPiP)window.SmartErr.triggerVideoPiP();if(wasP&&!window.__lumenManualPause){var pv=activeV;var rp=function(){if(pv&&pv.paused&&!window.__lumenManualPause&&!pv.ended){try{var p=pv.play();if(p&&p.catch)p.catch(function(){});}catch(e){}notifyPipState();}};setTimeout(rp,180);setTimeout(rp,480);setTimeout(rp,900);}}"
            + "window.__smartPrepPip=function(){if(activeV&&!activeV.paused&&!activeV.ended){activeV.__lumenWasPlaying=true;window.__lumenManualPause=false;}if(inPlayer){drawer.style.display='none';ui.style.opacity='0';ui.style.pointerEvents='none';bLock.style.opacity='0';notifyPipState();}};"
            + "window.__smartPipCtrl=function(cmd){if(!activeV)scanVideos();if(!activeV)return;if(cmd==='toggle'){togglePlayNow();notifyPipState();}else if(cmd==='rew'){activeV.currentTime=Math.max(0,activeV.currentTime-10);syncUi();}else if(cmd==='fwd'){activeV.currentTime=Math.min(activeV.duration||99999,activeV.currentTime+10);syncUi();}};"
            + "window.__smartExitPip=function(){if(pipOpenedPlayer){pipOpenedPlayer=false;closeSmartPlayer();}else if(inPlayer){resetHide();}};"

            + "window.__smartClosePlayer=closeSmartPlayer;"
            + "function closeSmartPlayer(){if(!inPlayer)return;inPlayer=false;pipOpenedPlayer=false;ov.style.display='none';drawer.style.display='none';isScrubbing=false;seekTip.style.display='none';cueBox.style.display='none';"
            + "restoreYtCaptions();"
            + "if(activeV&&origParent){saveVidPos(activeV);var wasP=!activeV.paused&&!activeV.ended;activeV.style.cssText=origCss;activeV.controls=origControls;if(origNext&&origNext.parentNode===origParent)origParent.insertBefore(activeV,origNext);else origParent.appendChild(activeV);if(wasP&&!window.__lumenManualPause){var rv=activeV;setTimeout(function(){if(rv&&rv.paused&&!window.__lumenManualPause&&!rv.ended){try{var p=rv.play();if(p&&p.catch)p.catch(function(){});}catch(e){}}},120);}}"
            + "if(window.SmartErr&&window.SmartErr.setVideoImmersive)window.SmartErr.setVideoImmersive(false);"
            + "setTimeout(positionPill,120);}"

            // Gestures: Cumulative Double-Tap ±10s, Duration-proportional Swipe Seek, Brightness/Volume %, Long-Press 2x, Continuous Pinch Zoom
            + "function isCtrl(t){return !!(t&&(drawer.contains(t)||topBar.contains(t)||midBar.contains(t)||botWrap.contains(t)||bLock.contains(t)||(t.closest&&t.closest('button,input'))));}"
            + "var sy=0,sx=0,startY=0,startX=0,gMode='',ignoreTouch=false,lastTap=0,tapAccum=0,tapAccumDir=0,tapResetT=null;"
            + "var seekBase=0,seekTarget=0,lpTimer=null,lpActive=false,preLpRate=1.0,pinchDist=0,pinchStartScale=1.0;"
            + "function cancelLp(){clearTimeout(lpTimer);lpTimer=null;if(lpActive){lpActive=false;if(activeV){try{activeV.playbackRate=preLpRate;}catch(e){}}hideHudNow();}}"
            + "ov.addEventListener('touchstart',function(e){if(drawer.style.display!=='none'){if(!drawer.contains(e.target)){drawer.style.display='none';resetHide();}ignoreTouch=true;return;}if(isCtrl(e.target)){ignoreTouch=true;return;}if(e.touches.length===2&&!lockOn){cancelLp();ignoreTouch=false;gMode='pinch';var dx=e.touches[0].clientX-e.touches[1].clientX,dy=e.touches[0].clientY-e.touches[1].clientY;pinchDist=Math.max(1,Math.sqrt(dx*dx+dy*dy));pinchStartScale=zoomScale;return;}if(e.touches.length!==1){cancelLp();ignoreTouch=true;return;}ignoreTouch=false;gMode='';sy=startY=e.touches[0].clientY;sx=startX=e.touches[0].clientX;if(!lockOn&&activeV&&!activeV.paused){clearTimeout(lpTimer);lpTimer=setTimeout(function(){if(!gMode&&activeV&&!activeV.paused){preLpRate=activeV.playbackRate||1.0;activeV.playbackRate=2.0;lpActive=true;gMode='lp';showHudTxt('2x Speed >>',true);}},450);}},false);"
            + "ov.addEventListener('touchmove',function(e){if(ignoreTouch||lockOn||drawer.style.display!=='none')return;if(gMode==='pinch'&&e.touches.length===2){var dx=e.touches[0].clientX-e.touches[1].clientX,dy=e.touches[0].clientY-e.touches[1].clientY;var nd=Math.sqrt(dx*dx+dy*dy);zoomScale=Math.max(1.0,Math.min(3.0,pinchStartScale*(nd/pinchDist)));applyVideoTransform();showHudTxt('Zoom '+Math.round(zoomScale*100)+'%',true);return;}if(e.touches.length!==1||lpActive)return;var cy=e.touches[0].clientY,cx=e.touches[0].clientX;var totalDy=startY-cy,totalDx=cx-startX;if(!gMode){if(Math.abs(totalDx)>14||Math.abs(totalDy)>14)clearTimeout(lpTimer);if(Math.abs(totalDx)>=18&&Math.abs(totalDx)>Math.abs(totalDy)*1.25){if(activeV&&isFinite(activeV.duration)&&activeV.duration>0){gMode='h';seekBase=activeV.currentTime;seekTarget=seekBase;}else return;}else if(Math.abs(totalDy)>=18&&Math.abs(totalDy)>Math.abs(totalDx)*1.25){gMode='v';}else return;}if(gMode==='h'&&activeV){var w=Math.max(240,window.innerWidth);var maxSpan=Math.max(60,Math.min(180,activeV.duration*0.18));var dSec=Math.round(((cx-startX)/w)*maxSpan);seekTarget=Math.max(0,Math.min(activeV.duration,seekBase+dSec));var sign=dSec>=0?'+':'-';showHudTxt(sign+fmt(Math.abs(dSec))+'  ('+fmt(seekTarget)+' / '+fmt(activeV.duration)+')',true);return;}if(gMode==='v'){var dy=sy-cy;if(Math.abs(dy)<14)return;sy=cy;var isL=startX<(window.innerWidth*0.5);if(isL&&window.SmartErr&&window.SmartErr.adjustVideoBrightness){var bp=window.SmartErr.adjustVideoBrightness(dy>0?0.05:-0.05);showHudBar(icSun,bp);}else if(!isL&&window.SmartErr&&window.SmartErr.adjustVideoVolume){var vp=window.SmartErr.adjustVideoVolume(dy>0?1:-1);showHudBar(icVol,vp);}}},false);"
            + "ov.addEventListener('touchend',function(e){if(lpActive){cancelLp();gMode='';return;}clearTimeout(lpTimer);if(ignoreTouch){ignoreTouch=false;return;}if(gMode==='pinch'){hideHudNow();gMode='';return;}if(gMode==='h'&&activeV){activeV.currentTime=seekTarget;syncUi();hideHudNow();gMode='';return;}if(gMode==='v'||drawer.style.display!=='none'){gMode='';return;}if(lockOn){bLock.style.opacity='1';clearTimeout(hideT);hideT=setTimeout(function(){bLock.style.opacity='0';},2400);return;}var now=Date.now();var isL=startX<(window.innerWidth*0.5);var dir=isL?-1:1;if(now-lastTap<320&&activeV){if(tapAccumDir===dir)tapAccum+=10;else{tapAccumDir=dir;tapAccum=10;}activeV.currentTime=Math.max(0,Math.min(activeV.duration||99999,activeV.currentTime+(dir*10)));showHudTxt((dir>0?'+':'-')+tapAccum+'s');syncUi();clearTimeout(tapResetT);tapResetT=setTimeout(function(){tapAccum=0;tapAccumDir=0;},850);lastTap=now;return;}lastTap=now;if(ui.style.opacity==='0')resetHide();else{ui.style.opacity='0';ui.style.pointerEvents='none';bLock.style.opacity='0';}},false);"
            + "ov.addEventListener('touchcancel',function(){cancelLp();gMode='';},false);"

            // Lightweight video discovery: main document + safe same-origin iframes (NO querySelectorAll('*')!)
            + "var adRe=/stripchat|xlirdr|magsrv|pemsrv|exosrv|realsrv|tsyndicate|trafficjunky|trafficstars|bongacams|chaturbate|livejasmin|vast|preroll|pre-roll|ad-player|ad_player|promo-video|cam-widget/i;"
            + "function isAdLikeVideo(v){if(!v||isYT)return false;try{var src=(v.currentSrc||v.src||'');if(adRe.test(src))return true;var p=v.parentElement;var depth=0;while(p&&depth<5){var tag=(p.id||'')+' '+(p.className&&typeof p.className==='string'?p.className:'')+' '+(p.getAttribute&&p.getAttribute('data-role')||'');if(adRe.test(tag))return true;if(p.querySelector&&depth<=2){var a=p.querySelector('a[href*=\"stripchat\" i],a[href*=\"xlirdr\" i],a[href*=\"magsrv\" i],a[href*=\"mnaspm\" i]');if(a&&p.getBoundingClientRect().height<520)return true;}p=p.parentElement;depth++;}}catch(e){}return false;}"
            + "function collectVideos(doc,out){if(!doc)return;try{var vs=doc.querySelectorAll('video');for(var i=0;i<vs.length;i++)out.push(vs[i]);}catch(e){}try{var ifs=doc.querySelectorAll('iframe');for(var k=0;k<ifs.length;k++){try{var fd=ifs[k].contentDocument;if(fd){var fvs=fd.querySelectorAll('video');for(var m=0;m<fvs.length;m++)out.push(fvs[m]);}}catch(e){}}}catch(e){}}"
            + "function mount(){var root=document.body||document.documentElement;if(!root)return;if(!pill.parentNode)root.appendChild(pill);if(!ov.parentNode)root.appendChild(ov);}"
            + "function bindVideo(v){if(!v)return;activeV=v;window.__smartActiveVideo=v;applySavedSpeed(v);mount();positionPill();syncUi();}"
            + "function scanVideos(){var vs=[];collectVideos(document,vs);var best=null,bestScore=-1;for(var i=0;i<vs.length;i++){var v=vs[i];if(isAdLikeVideo(v))continue;var r=v.getBoundingClientRect();var isMainSize=(r.width>=220&&r.height>=120)||(r.width>=window.innerWidth*0.58&&r.height>=100);var isTinyPreview=(v.muted&&v.loop&&isFinite(v.duration)&&v.duration>0&&v.duration<15&&r.width<window.innerWidth*0.75);if(!isMainSize||isTinyPreview)continue;var sc=(!v.paused?1000000:0)+(!v.muted?50000:0)+(r.width*r.height);if(sc>bestScore){bestScore=sc;best=v;}}if(best){bindVideo(best);}else if(!inPlayer){pill.style.display='none';if(activeV&&(!activeV.ownerDocument||!activeV.ownerDocument.contains(activeV)))activeV=null;}}"
            + "var pillRaf=0;function schedPosPill(){if(pillRaf||inPlayer)return;pillRaf=requestAnimationFrame(function(){pillRaf=0;positionPill();});}"
            + "function autoStart(v){if(!v||v!==activeV||v.ended||v.readyState<2)return;var src=v.currentSrc||v.src||'';if(!src||v.__sbAutoSrc===src)return;v.__sbAutoSrc=src;if(v.currentTime>1&&v.paused)return;window.__lumenManualPause=false;var t0=Date.now();var go=function(){if(v.paused&&!v.ended&&!window.__lumenManualPause&&(window.__lumenLastUserAct||0)<=t0){var p=v.play();if(p&&p.catch)p.catch(function(){});}};go();setTimeout(go,600);setTimeout(go,1500);}"
            + "document.addEventListener('canplay',function(e){var v=e.target;if(v&&v.tagName==='VIDEO'){scanVideos();autoStart(v);}},true);"
            + "window.__smartVaScan=scanVideos;"
            + "window.__smartVaTeardown=function(){try{clearSleepTimer();closeSmartPlayer();if(pill.parentNode)pill.parentNode.removeChild(pill);if(ov.parentNode)ov.parentNode.removeChild(ov);window.__smartVaInit=0;}catch(e){}};"
            + "window.addEventListener('scroll',schedPosPill,{passive:true});"
            + "window.addEventListener('resize',schedPosPill,{passive:true});"
            + "document.addEventListener('play',function(e){if(e.target&&e.target.tagName==='VIDEO'&&!isAdLikeVideo(e.target)){e.target.__lumenWasPlaying=true;bindVideo(e.target);maybeResumeVid(e.target);notifyPipState();}},true);"
            + "document.addEventListener('playing',function(e){if(e.target&&e.target.tagName==='VIDEO'&&!isAdLikeVideo(e.target)){bindVideo(e.target);maybeResumeVid(e.target);notifyPipState();}},true);"
            + "document.addEventListener('loadedmetadata',function(e){if(e.target&&e.target.tagName==='VIDEO'){scanVideos();if(!isAdLikeVideo(e.target))maybeResumeVid(e.target);if(inPlayer){refreshMetaAndQual();notifyPipState();}}},true);"
            + "document.addEventListener('pause',function(e){if(e.target===activeV){saveVidPos(activeV);syncUi();notifyPipState();}},true);"
            + "document.addEventListener('timeupdate',function(e){if(e.target===activeV){if(abA!==null&&abB!==null&&activeV.currentTime>=abB){activeV.currentTime=abA;}saveVidPos(activeV);if(inPlayer){syncUi();syncHtml5Cues();}}},true);"
            + "document.addEventListener('ended',function(e){if(e.target===activeV){if(sleepEndVid){clearSleepTimer();updSleepLabel();window.__lumenManualPause=true;showHudTxt('Sleep: Video Ended');}saveVidPos(activeV);syncUi();notifyPipState();}},true);"
            + "scanVideos();"
            + "setInterval(function(){if(!window.__smartVaInit)return;if(!inPlayer){scanVideos();autoStart(activeV);}else{refreshMetaAndQual();updateStatusClock();}},2000);"
            + "}catch(e){}})();";
        return js;
    }
}
