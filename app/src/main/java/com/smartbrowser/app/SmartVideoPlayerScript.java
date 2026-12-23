package com.smartbrowser.app;

/**
 * Modular Quetta-style Smart Player & Video Assistant script builder (v1.0.70 Step 1).
 * 100% Trusted-Types safe (pure DOM createElement / createElementNS).
 */
public final class SmartVideoPlayerScript {
    private SmartVideoPlayerScript() {}

    public static String buildScript() {
        String js =
            "(function(){try{"
            + "if(window.__smartVaInit){if(window.__smartVaScan)window.__smartVaScan();return;} window.__smartVaInit=1;"
            + "var activeV=null, inPlayer=false, pipOpenedPlayer=false, lockOn=false, fitCover=false, hideT=null, hudT=null, sleepT=null, sleepMins=0, selQual='Auto';"
            + "var origParent=null, origNext=null, origCss='', origControls=false;"
            + "var isYT=/youtube\\.com|youtu\\.be/i.test(location.hostname);"
            + "var NS='http://www.w3.org/2000/svg';"
            + "function clr(el){while(el&&el.firstChild)el.removeChild(el.firstChild);}"
            + "function mkSvg(sz,shapes){var s=document.createElementNS(NS,'svg');s.setAttribute('width',String(sz||20));s.setAttribute('height',String(sz||20));s.setAttribute('viewBox','0 0 24 24');s.setAttribute('fill','none');s.setAttribute('stroke','currentColor');s.setAttribute('stroke-width','2');s.setAttribute('stroke-linecap','round');s.setAttribute('stroke-linejoin','round');"
            + "for(var i=0;i<shapes.length;i++){var sh=shapes[i];var el=document.createElementNS(NS,sh[0]);var attrs=sh[1];for(var k in attrs){el.setAttribute(k,attrs[k]);}s.appendChild(el);}return s;}"
            + "function icBack(){return mkSvg(22,[['polyline',{points:'15 18 9 12 15 6'}]]);}"
            + "function icArrowLeft(){return mkSvg(20,[['line',{x1:'19',y1:'12',x2:'5',y2:'12'}],['polyline',{points:'12 19 5 12 12 5'}]]);}"
            + "function icChevR(){return mkSvg(15,[['polyline',{points:'9 18 15 12 9 6'}]]);}"
            + "function icMore(){return mkSvg(20,[['circle',{cx:'12',cy:'5',r:'1.5',fill:'currentColor'}],['circle',{cx:'12',cy:'12',r:'1.5',fill:'currentColor'}],['circle',{cx:'12',cy:'19',r:'1.5',fill:'currentColor'}]]);}"
            + "function icPlay(){return mkSvg(38,[['polygon',{points:'6 4 20 12 6 20 6 4',fill:'currentColor'}]]);}"
            + "function icPause(){return mkSvg(38,[['rect',{x:'6',y:'4',width:'4',height:'16',fill:'currentColor'}],['rect',{x:'14',y:'4',width:'4',height:'16',fill:'currentColor'}]]);}"
            + "function icPrev(){return mkSvg(28,[['polygon',{points:'19 4 9 12 19 20 19 4',fill:'currentColor'}],['line',{x1:'5',y1:'5',x2:'5',y2:'19'}]]);}"
            + "function icFwd(){return mkSvg(28,[['polygon',{points:'5 4 15 12 5 20 5 4',fill:'currentColor'}],['line',{x1:'19',y1:'5',x2:'19',y2:'19'}]]);}"
            + "function icLockOpen(){return mkSvg(19,[['rect',{x:'3',y:'11',width:'18',height:'11',rx:'2'}],['path',{d:'M7 11V7a5 5 0 0 1 9.9-1'}]]);}"
            + "function icLockClosed(){return mkSvg(19,[['rect',{x:'3',y:'11',width:'18',height:'11',rx:'2'}],['path',{d:'M7 11V7a5 5 0 0 1 10 0v4'}]]);}"
            + "function icPip(){return mkSvg(20,[['rect',{x:'2',y:'4',width:'20',height:'16',rx:'2'}],['rect',{x:'12',y:'11',width:'8',height:'6',rx:'1',fill:'currentColor'}]]);}"
            + "function icFit(){return mkSvg(20,[['rect',{x:'3',y:'5',width:'18',height:'14',rx:'2'}],['polyline',{points:'9 10 7 12 9 14'}],['polyline',{points:'15 10 17 12 15 14'}]]);}"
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
            + "function fmt(s){if(!isFinite(s)||s<0)return '00:00';var m=Math.floor(s/60),sc=Math.floor(s%60);return (m<10?'0':'')+m+':'+(sc<10?'0':'')+sc;}"
            + "function setIcon(el,svgNode){clr(el);el.appendChild(svgNode);}"
            + "function mkPillBtn(svgFn,fn){var b=document.createElement('button');b.type='button';b.appendChild(svgFn());b.style.cssText='border:0;background:transparent;color:#fff;width:38px;height:36px;display:flex;align-items:center;justify-content:center;border-radius:99px;padding:0;cursor:pointer;';b.onclick=function(e){e.stopPropagation();e.preventDefault();fn();};return b;}"

            // Inject !important CSS so YouTube ResizeObserver can NEVER push video off-center!
            + "var stEl=document.getElementById('__smart_va_css');"
            + "if(!stEl){stEl=document.createElement('style');stEl.id='__smart_va_css';stEl.textContent='#__smart_player_stage video{position:static!important;inset:auto!important;left:auto!important;top:auto!important;right:auto!important;bottom:auto!important;width:100%!important;height:100%!important;max-width:100%!important;max-height:100%!important;margin:0!important;padding:0!important;transform:none!important;object-fit:contain!important;background:#000!important;opacity:1!important;visibility:visible!important;display:block!important;}#__smart_player_stage.fit-cover video{object-fit:cover!important;}';(document.head||document.documentElement).appendChild(stEl);}"

            // 1. Floating Dark-Glass Trigger Dock positioned right BELOW the active video
            + "var pill=document.createElement('div');"
            + "pill.id='__smart_va_pill';"
            + "pill.style.cssText='position:fixed;right:12px;top:240px;z-index:2147483640;display:none;align-items:center;gap:4px;padding:4px 7px;border-radius:99px;background:rgba(15,23,42,0.86);backdrop-filter:blur(12px);color:#fff;box-shadow:0 6px 20px rgba(0,0,0,0.38);border:1px solid rgba(255,255,255,0.18);user-select:none;transition:top 0.12s ease-out;';"
            + "if(!isYT){pill.appendChild(mkPillBtn(icDl,function(){var s=activeV?(activeV.currentSrc||activeV.src||''):'';if(window.SmartErr&&window.SmartErr.downloadActiveVideo)window.SmartErr.downloadActiveVideo(s);}));}"
            + "pill.appendChild(mkPillBtn(icPip,function(){enterPureVideoPip();}));"
            + "pill.appendChild(mkPillBtn(icFull,function(){openSmartPlayer(false);}));"
            + "function positionPill(){if(inPlayer||!activeV||!document.contains(activeV)){pill.style.display='none';return;}var r=activeV.getBoundingClientRect();if(r.width<100||r.height<60||r.bottom<24||r.top>window.innerHeight-20){pill.style.display='none';return;}var t=Math.round(r.bottom+6);if(t>window.innerHeight-56)t=Math.max(8,Math.round(r.bottom-46));var rt=Math.max(10,Math.round(window.innerWidth-r.right+10));pill.style.top=t+'px';pill.style.right=rt+'px';pill.style.display='flex';}"

            // 2. Fullscreen Quetta-style Smart Player Overlay
            + "var ov=document.createElement('div');"
            + "ov.id='__smart_player_ov';"
            + "ov.style.cssText='position:fixed;inset:0;width:100vw;height:100vh;z-index:2147483645;display:none;background:#000;color:#fff;font-family:system-ui,-apple-system,sans-serif;user-select:none;touch-action:none;';"
            + "var stage=document.createElement('div');"
            + "stage.id='__smart_player_stage';"
            + "stage.style.cssText='position:absolute;inset:0;width:100%;height:100%;display:flex;align-items:center;justify-content:center;background:#000;overflow:hidden;';"
            + "ov.appendChild(stage);"

            // HUD Pill (Brightness / Volume / Seek / Toast)
            + "var hud=document.createElement('div');"
            + "hud.style.cssText='position:absolute;top:12%;left:50%;transform:translateX(-50%);z-index:20;display:none;align-items:center;gap:12px;padding:10px 18px;border-radius:12px;background:rgba(32,34,40,0.90);color:#fff;font:600 13px system-ui,sans-serif;pointer-events:none;min-width:170px;justify-content:center;';"
            + "ov.appendChild(hud);"
            + "function showHudBar(iconFn,pct){clr(hud);hud.appendChild(iconFn());var tr=document.createElement('div');tr.style.cssText='width:124px;height:4px;border-radius:99px;background:rgba(255,255,255,0.28);overflow:hidden;';var fl=document.createElement('div');fl.style.cssText='height:100%;width:'+Math.max(0,Math.min(100,pct))+'%;background:#fff;border-radius:99px;';tr.appendChild(fl);hud.appendChild(tr);hud.style.display='flex';clearTimeout(hudT);hudT=setTimeout(function(){hud.style.display='none';},1000);}"
            + "function showHudTxt(txt){clr(hud);hud.textContent=txt;hud.style.display='flex';clearTimeout(hudT);hudT=setTimeout(function(){hud.style.display='none';},1000);}"

            // Controls layer
            + "var ui=document.createElement('div');"
            + "ui.style.cssText='position:absolute;inset:0;z-index:10;display:flex;flex-direction:column;justify-content:space-between;background:linear-gradient(180deg,rgba(0,0,0,0.72) 0%,rgba(0,0,0,0) 24%,rgba(0,0,0,0) 72%,rgba(0,0,0,0.78) 100%);transition:opacity 0.2s;';"
            + "ov.appendChild(ui);"

            // Top bar: < | Title | ⋮
            + "var topBar=document.createElement('div');"
            + "topBar.style.cssText='display:flex;align-items:center;gap:10px;padding:16px 14px 8px 10px;';"
            + "var bBack=mkPillBtn(icBack,function(){closeSmartPlayer();});"
            + "var titleEl=document.createElement('div');"
            + "titleEl.style.cssText='flex:1;font:500 15px system-ui,sans-serif;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;color:#fff;';"
            + "var bMenu=mkPillBtn(icMore,function(){clearTimeout(hideT);drawer.style.display='flex';});"
            + "topBar.appendChild(bBack);topBar.appendChild(titleEl);topBar.appendChild(bMenu);"
            + "ui.appendChild(topBar);"

            // Center controls: [⏮ -10s]  [▶/⏸ Play/Pause]  [⏭ +10s]
            + "var midBar=document.createElement('div');"
            + "midBar.style.cssText='display:flex;align-items:center;justify-content:center;gap:34px;';"
            + "var bPrev=document.createElement('button');bPrev.type='button';"
            + "bPrev.appendChild(icPrev());bPrev.style.cssText='border:0;background:transparent;color:#fff;width:48px;height:48px;border-radius:99px;display:flex;align-items:center;justify-content:center;filter:drop-shadow(0 2px 8px rgba(0,0,0,0.65));';"
            + "bPrev.onclick=function(e){e.stopPropagation();if(!activeV)return;activeV.currentTime=Math.max(0,activeV.currentTime-10);showHudTxt('-10s');syncUi();resetHide();};"
            + "var bPlay=document.createElement('button');bPlay.type='button';"
            + "bPlay.style.cssText='border:0;background:transparent;color:#fff;width:60px;height:60px;border-radius:99px;display:flex;align-items:center;justify-content:center;filter:drop-shadow(0 2px 8px rgba(0,0,0,0.65));';"
            + "bPlay.onclick=function(e){e.stopPropagation();if(!activeV)return;if(activeV.paused){window.__lumenManualPause=false;activeV.__lumenWasPlaying=true;try{var p=activeV.play();if(p&&p.catch)p.catch(function(){});}catch(err){}setTimeout(function(){if(activeV&&activeV.paused&&!window.__lumenManualPause&&!activeV.ended){try{var p2=activeV.play();if(p2&&p2.catch)p2.catch(function(){});}catch(err){}}syncUi();},180);}else{window.__lumenManualPause=true;activeV.__lumenWasPlaying=false;activeV.pause();}syncUi();resetHide();};"
            + "var bFwd=document.createElement('button');bFwd.type='button';"
            + "bFwd.appendChild(icFwd());bFwd.style.cssText='border:0;background:transparent;color:#fff;width:48px;height:48px;border-radius:99px;display:flex;align-items:center;justify-content:center;filter:drop-shadow(0 2px 8px rgba(0,0,0,0.65));';"
            + "bFwd.onclick=function(e){e.stopPropagation();if(!activeV)return;activeV.currentTime=Math.min(activeV.duration||99999,activeV.currentTime+10);showHudTxt('+10s');syncUi();resetHide();};"
            + "midBar.appendChild(bPrev);midBar.appendChild(bPlay);midBar.appendChild(bFwd);"
            + "ui.appendChild(midBar);"

            // Screen lock button (right middle edge)
            + "var bLock=document.createElement('button');bLock.type='button';"
            + "bLock.appendChild(icLockOpen());"
            + "bLock.style.cssText='position:absolute;right:16px;top:50%;transform:translateY(-50%);z-index:15;width:42px;height:42px;border-radius:99px;border:1px solid rgba(255,255,255,0.20);background:rgba(0,0,0,0.42);color:#fff;display:flex;align-items:center;justify-content:center;';"
            + "bLock.onclick=function(e){e.stopPropagation();lockOn=!lockOn;setIcon(bLock,lockOn?icLockClosed():icLockOpen());ui.style.display=lockOn?'none':'flex';showHudTxt(lockOn?'Screen Locked':'Unlocked');if(!lockOn)resetHide();};"
            + "ov.appendChild(bLock);"

            // Bottom bar: White Seekbar + Time + [PiP, Fill/Fit, Headphones, Rotate]
            + "var botWrap=document.createElement('div');"
            + "botWrap.style.cssText='padding:8px 18px 20px 18px;display:flex;flex-direction:column;gap:10px;';"
            + "var seek=document.createElement('input');"
            + "seek.type='range';seek.min=0;seek.max=1000;seek.value=0;"
            + "seek.style.cssText='width:100%;accent-color:#fff;height:6px;cursor:pointer;touch-action:pan-x;';"
            + "seek.addEventListener('touchstart',function(e){e.stopPropagation();clearTimeout(hideT);},false);"
            + "seek.addEventListener('touchmove',function(e){e.stopPropagation();},false);"
            + "seek.addEventListener('touchend',function(e){e.stopPropagation();resetHide();},false);"
            + "seek.oninput=function(e){e.stopPropagation();if(activeV&&isFinite(activeV.duration)){activeV.currentTime=(seek.value/1000)*activeV.duration;timeEl.textContent=fmt(activeV.currentTime)+' / '+fmt(activeV.duration);}resetHide();};"
            + "var botRow=document.createElement('div');"
            + "botRow.style.cssText='display:flex;align-items:center;justify-content:space-between;';"
            + "var timeEl=document.createElement('div');"
            + "timeEl.style.cssText='font:500 13px system-ui,sans-serif;color:rgba(255,255,255,0.92);';"
            + "timeEl.textContent='00:00 / 00:00';"
            + "var actRow=document.createElement('div');"
            + "actRow.style.cssText='display:flex;align-items:center;gap:12px;';"
            + "actRow.appendChild(mkPillBtn(icPip,function(){enterPureVideoPip();}));"
            + "actRow.appendChild(mkPillBtn(icFit,function(){if(!activeV)return;fitCover=!fitCover;if(fitCover)stage.classList.add('fit-cover');else stage.classList.remove('fit-cover');showHudTxt(fitCover?'Fill Screen':'Fit Screen');resetHide();}));"
            + "actRow.appendChild(mkPillBtn(icAudio,function(){if(window.SmartErr&&window.SmartErr.toggleBackgroundAudio)window.SmartErr.toggleBackgroundAudio(document.title||'Smart Player');showHudTxt('Background Audio ON');}));"
            + "actRow.appendChild(mkPillBtn(icRot,function(){if(window.SmartErr&&window.SmartErr.toggleVideoOrientation)window.SmartErr.toggleVideoOrientation();resetHide();}));"
            + "botRow.appendChild(timeEl);botRow.appendChild(actRow);"
            + "botWrap.appendChild(seek);botWrap.appendChild(botRow);"
            + "ui.appendChild(botWrap);"

            // 3. Quetta-style Translucent Side Settings Drawer (isolated touch so tapping inside NEVER closes drawer!)
            + "var drawer=document.createElement('div');"
            + "drawer.style.cssText='position:absolute;top:0;right:0;bottom:0;width:min(360px,80vw);z-index:25;display:none;flex-direction:column;gap:8px;padding:18px 18px;background:rgba(10,12,16,0.86);backdrop-filter:blur(18px);border-left:1px solid rgba(255,255,255,0.10);overflow-y:auto;touch-action:pan-y;';"
            + "drawer.addEventListener('touchstart',function(e){e.stopPropagation();},false);"
            + "drawer.addEventListener('touchmove',function(e){e.stopPropagation();},false);"
            + "drawer.addEventListener('touchend',function(e){e.stopPropagation();},false);"
            + "drawer.onclick=function(e){e.stopPropagation();};"
            + "var dHdr=document.createElement('div');"
            + "dHdr.style.cssText='display:flex;align-items:center;justify-content:space-between;padding-bottom:10px;margin-bottom:4px;';"
            + "dHdr.appendChild(mkPillBtn(icArrowLeft,function(){drawer.style.display='none';resetHide();}));"
            + "var dTtl=document.createElement('span');dTtl.textContent='Smart Player';dTtl.style.cssText='font:600 17px system-ui,sans-serif;flex:1;text-align:center;margin-right:36px;';dHdr.appendChild(dTtl);"
            + "drawer.appendChild(dHdr);"

            // Row 1: [HD] Quality + wrapped full-width chips (never clips left edge!)
            + "var qRow=document.createElement('div');"
            + "qRow.style.cssText='display:flex;flex-direction:column;align-items:stretch;gap:9px;padding:10px 2px;';"
            + "var qLeft=document.createElement('div');qLeft.style.cssText='display:flex;align-items:center;gap:10px;flex-shrink:0;font:500 14.5px system-ui,sans-serif;';qLeft.appendChild(icHd());var qLbl=document.createElement('span');qLbl.textContent='Quality';qLeft.appendChild(qLbl);"
            + "var qChips=document.createElement('div');qChips.style.cssText='display:flex;flex-wrap:wrap;align-items:center;gap:7px;padding:0 2px;';"
            + "var qMap={'Auto':'default','2160p':'highres','1440p':'hd1440','1080p':'hd1080','720p':'hd720','480p':'large','360p':'medium'};"
            + "var qList=['2160p','1440p','1080p','720p','480p','360p','Auto'];"
            + "function applyQuality(lbl){selQual=lbl;renderQual();try{var mp=document.getElementById('movie_player')||document.querySelector('.html5-video-player');var code=qMap[lbl]||'default';if(mp){if(mp.setPlaybackQualityRange)mp.setPlaybackQualityRange(code,code);if(mp.setPlaybackQuality)mp.setPlaybackQuality(code);}}catch(e){}showHudTxt('Quality: '+lbl);}"
            + "function renderQual(){clr(qChips);qList.forEach(function(lbl){var b=document.createElement('button');b.type='button';b.textContent=lbl;var act=(selQual===lbl);b.style.cssText='flex-shrink:0;border:0;border-radius:99px;padding:6px 12px;font:500 12.5px system-ui,sans-serif;cursor:pointer;background:'+(act?'rgba(255,255,255,0.92)':'rgba(255,255,255,0.14)')+';color:'+(act?'#0F172A':'#fff')+';';b.onclick=function(e){e.stopPropagation();applyQuality(lbl);};qChips.appendChild(b);});}"
            + "qRow.appendChild(qLeft);qRow.appendChild(qChips);drawer.appendChild(qRow);"

            // Helper for Quetta-style icon rows
            + "function mkQRow(iconFn,lbl,valTxt,fn){var r=document.createElement('div');r.style.cssText='display:flex;align-items:center;justify-content:space-between;padding:13px 2px;cursor:pointer;';var l=document.createElement('div');l.style.cssText='display:flex;align-items:center;gap:12px;font:500 14.5px system-ui,sans-serif;color:#fff;';l.appendChild(iconFn());var ls=document.createElement('span');ls.textContent=lbl;l.appendChild(ls);var rg=document.createElement('div');rg.style.cssText='display:flex;align-items:center;gap:6px;color:rgba(255,255,255,0.75);font:500 13.5px system-ui,sans-serif;';var vs=document.createElement('span');vs.textContent=valTxt;rg.appendChild(vs);rg.appendChild(icChevR());r.appendChild(l);r.appendChild(rg);r.onclick=function(e){e.stopPropagation();fn(vs);};return {row:r,val:vs};}"

            // Row 2: Playback Speed
            + "var spPanel=document.createElement('div');spPanel.style.cssText='display:none;flex-wrap:wrap;gap:6px;padding:4px 0 10px 30px;';"
            + "var spList=[0.5,0.75,1.0,1.25,1.5,1.75,2.0,3.0];"
            + "var spRowObj=mkQRow(icSpeed,'Playback Speed','1.0x',function(){spPanel.style.display=(spPanel.style.display==='none')?'flex':'none';});"
            + "function renderSpds(){clr(spPanel);var cur=activeV?activeV.playbackRate:1;spRowObj.val.textContent=cur.toFixed(cur%1===0?1:2)+'x';spList.forEach(function(v){var b=document.createElement('button');b.type='button';b.textContent=v+'x';var act=Math.abs(cur-v)<0.05;b.style.cssText='border:0;border-radius:99px;padding:6px 12px;font:600 12px system-ui,sans-serif;background:'+(act?'rgba(255,255,255,0.92)':'rgba(255,255,255,0.14)')+';color:'+(act?'#0F172A':'#fff')+';';b.onclick=function(e){e.stopPropagation();if(activeV){activeV.playbackRate=v;renderSpds();showHudTxt('Speed '+v+'x');}};spPanel.appendChild(b);});}"
            + "drawer.appendChild(spRowObj.row);drawer.appendChild(spPanel);"

            // Row 3: Repeat
            + "var repObj=mkQRow(icRepeat,'Repeat','Turn off',function(vEl){if(!activeV)return;activeV.loop=!activeV.loop;vEl.textContent=activeV.loop?'On':'Turn off';showHudTxt(activeV.loop?'Repeat ON':'Repeat OFF');});"
            + "drawer.appendChild(repObj.row);"

            // Row 4: Sleep Timer
            + "var sleepOpts=[0,15,30,45,60];"
            + "var slpObj=mkQRow(icSleep,'Sleep Timer','Turn off',function(vEl){var ni=(sleepOpts.indexOf(sleepMins)+1)%sleepOpts.length;sleepMins=sleepOpts[ni];clearTimeout(sleepT);if(sleepMins>0){vEl.textContent=sleepMins+' min';sleepT=setTimeout(function(){if(activeV){window.__lumenManualPause=true;activeV.pause();showHudTxt('Sleep Timer: Paused');}},sleepMins*60000);showHudTxt('Sleep Timer: '+sleepMins+'m');}else{vEl.textContent='Turn off';showHudTxt('Sleep Timer OFF');}});"
            + "drawer.appendChild(slpObj.row);"

            + "if(!isYT){var dlObj=mkQRow(icDl,'Save Video','Download',function(){var s=activeV?(activeV.currentSrc||activeV.src||''):'';if(window.SmartErr&&window.SmartErr.downloadActiveVideo)window.SmartErr.downloadActiveVideo(s);});drawer.appendChild(dlObj.row);}"
            + "ov.appendChild(drawer);"

            + "function syncUi(){if(!activeV)return;setIcon(bPlay,activeV.paused?icPlay():icPause());if(isFinite(activeV.duration)&&activeV.duration>0){seek.value=Math.round((activeV.currentTime/activeV.duration)*1000);timeEl.textContent=fmt(activeV.currentTime)+' / '+fmt(activeV.duration);}}"
            + "function resetHide(){clearTimeout(hideT);if(lockOn)return;ui.style.opacity='1';ui.style.pointerEvents='auto';bLock.style.opacity='1';hideT=setTimeout(function(){if(drawer.style.display==='none'){ui.style.opacity='0';ui.style.pointerEvents='none';bLock.style.opacity='0';}},3400);}"

            + "function openSmartPlayer(forPip){if(!activeV)scanVideos();if(!activeV||inPlayer)return;inPlayer=true;lockOn=false;setIcon(bLock,icLockOpen());ui.style.display='flex';drawer.style.display='none';spPanel.style.display='none';pill.style.display='none';"
            + "var wasPlaying=(!activeV.paused&&!activeV.ended)||!!activeV.__lumenWasPlaying;"
            + "origParent=activeV.parentNode;origNext=activeV.nextSibling;origCss=activeV.style.cssText;origControls=activeV.controls;"
            + "activeV.controls=false;"
            + "if(fitCover)stage.classList.add('fit-cover');else stage.classList.remove('fit-cover');"
            + "clr(stage);stage.appendChild(activeV);titleEl.textContent=document.title||'Smart Player';renderQual();renderSpds();syncUi();ov.style.display='block';"
            + "if(wasPlaying&&!window.__lumenManualPause){var keepV=activeV;var tryPlay=function(){if(keepV&&keepV.paused&&!window.__lumenManualPause&&!keepV.ended){try{var p=keepV.play();if(p&&p.catch)p.catch(function(){});}catch(e){}}syncUi();};tryPlay();setTimeout(tryPlay,140);setTimeout(tryPlay,380);}"
            + "if(forPip){ui.style.opacity='0';ui.style.pointerEvents='none';bLock.style.opacity='0';}else{resetHide();if(window.SmartErr&&window.SmartErr.setVideoImmersive)window.SmartErr.setVideoImmersive(true);if(activeV.videoWidth>activeV.videoHeight&&window.innerHeight>window.innerWidth&&window.SmartErr&&window.SmartErr.toggleVideoOrientation)window.SmartErr.toggleVideoOrientation();}}"

            + "function enterPureVideoPip(){if(!activeV)scanVideos();if(!activeV)return;if(!inPlayer){pipOpenedPlayer=true;openSmartPlayer(true);}else{pipOpenedPlayer=false;drawer.style.display='none';ui.style.opacity='0';ui.style.pointerEvents='none';bLock.style.opacity='0';}if(window.SmartErr&&window.SmartErr.triggerVideoPiP)window.SmartErr.triggerVideoPiP();}"
            + "window.__smartExitPip=function(){if(pipOpenedPlayer){pipOpenedPlayer=false;closeSmartPlayer();}else if(inPlayer){resetHide();}};"

            + "window.__smartClosePlayer=closeSmartPlayer;"
            + "function closeSmartPlayer(){if(!inPlayer)return;inPlayer=false;pipOpenedPlayer=false;ov.style.display='none';drawer.style.display='none';"
            + "if(activeV&&origParent){var wasP=!activeV.paused&&!activeV.ended;activeV.style.cssText=origCss;activeV.controls=origControls;if(origNext&&origNext.parentNode===origParent)origParent.insertBefore(activeV,origNext);else origParent.appendChild(activeV);if(wasP&&!window.__lumenManualPause){var rv=activeV;setTimeout(function(){if(rv&&rv.paused&&!window.__lumenManualPause&&!rv.ended){try{var p=rv.play();if(p&&p.catch)p.catch(function(){});}catch(e){}}},120);}}"
            + "if(window.SmartErr&&window.SmartErr.setVideoImmersive)window.SmartErr.setVideoImmersive(false);"
            + "setTimeout(positionPill,120);}"

            // Clean bubble-phase gesture handling: NEVER interferes with buttons, seekbar, or drawer!
            + "function isCtrl(t){return !!(t&&(drawer.contains(t)||topBar.contains(t)||midBar.contains(t)||botWrap.contains(t)||bLock.contains(t)||(t.closest&&t.closest('button,input'))));}"
            + "var sy=0,sx=0,startY=0,startX=0,swiped=false,ignoreTouch=false,lastTap=0;"
            + "ov.addEventListener('touchstart',function(e){if(drawer.style.display!=='none'){if(!drawer.contains(e.target)){drawer.style.display='none';resetHide();}ignoreTouch=true;return;}if(isCtrl(e.target)||e.touches.length!==1){ignoreTouch=true;return;}ignoreTouch=false;sy=startY=e.touches[0].clientY;sx=startX=e.touches[0].clientX;swiped=false;},false);"
            + "ov.addEventListener('touchmove',function(e){if(ignoreTouch||lockOn||drawer.style.display!=='none'||e.touches.length!==1)return;var cy=e.touches[0].clientY,cx=e.touches[0].clientX;var totalDy=startY-cy,totalDx=Math.abs(startX-cx);if(!swiped&&(Math.abs(totalDy)<18||Math.abs(totalDy)<totalDx*1.3))return;var dy=sy-cy;if(Math.abs(dy)<14)return;swiped=true;sy=cy;var isL=startX<(window.innerWidth*0.5);if(isL&&window.SmartErr&&window.SmartErr.adjustVideoBrightness){var bp=window.SmartErr.adjustVideoBrightness(dy>0?0.05:-0.05);showHudBar(icSun,bp);}else if(!isL&&window.SmartErr&&window.SmartErr.adjustVideoVolume){var vp=window.SmartErr.adjustVideoVolume(dy>0?1:-1);showHudBar(icVol,vp);}},false);"
            + "ov.addEventListener('touchend',function(e){if(ignoreTouch){ignoreTouch=false;return;}if(swiped||drawer.style.display!=='none')return;if(lockOn){bLock.style.opacity='1';clearTimeout(hideT);hideT=setTimeout(function(){bLock.style.opacity='0';},2200);return;}var now=Date.now();if(now-lastTap<280&&activeV){var isL=startX<(window.innerWidth*0.5);activeV.currentTime=Math.max(0,Math.min(activeV.duration||99999,activeV.currentTime+(isL?-10:10)));showHudTxt(isL?'-10s':'+10s');syncUi();lastTap=0;return;}lastTap=now;if(ui.style.opacity==='0')resetHide();else{ui.style.opacity='0';ui.style.pointerEvents='none';bLock.style.opacity='0';}},false);"

            + "function mount(){var root=document.body||document.documentElement;if(!root)return;if(!pill.parentNode)root.appendChild(pill);if(!ov.parentNode)root.appendChild(ov);}"
            + "function bindVideo(v){if(!v)return;activeV=v;window.__smartActiveVideo=v;mount();positionPill();syncUi();}"
            + "function scanVideos(){var vs=document.querySelectorAll('video');var best=null;for(var i=0;i<vs.length;i++){var v=vs[i];var r=v.getBoundingClientRect();var isMainSize=(r.width>=240&&r.height>=130)||(r.width>=window.innerWidth*0.62&&r.height>=110);var isTinyPreview=(v.muted&&v.loop&&isFinite(v.duration)&&v.duration>0&&v.duration<15&&r.width<window.innerWidth*0.75);if(isMainSize&&!isTinyPreview){if(!v.paused){best=v;break;}if(!best)best=v;}}if(best){bindVideo(best);}else if(!inPlayer){pill.style.display='none';if(activeV&&!document.contains(activeV))activeV=null;}}"
            + "window.__smartVaScan=scanVideos;"
            + "window.__smartVaTeardown=function(){try{closeSmartPlayer();if(pill.parentNode)pill.parentNode.removeChild(pill);if(ov.parentNode)ov.parentNode.removeChild(ov);window.__smartVaInit=0;}catch(e){}};"
            + "window.addEventListener('scroll',positionPill,{passive:true});"
            + "window.addEventListener('resize',positionPill,{passive:true});"
            + "document.addEventListener('play',function(e){if(e.target&&e.target.tagName==='VIDEO'){e.target.__lumenWasPlaying=true;bindVideo(e.target);}},true);"
            + "document.addEventListener('playing',function(e){if(e.target&&e.target.tagName==='VIDEO'){bindVideo(e.target);}},true);"
            + "document.addEventListener('loadedmetadata',function(e){if(e.target&&e.target.tagName==='VIDEO'){scanVideos();}},true);"
            + "document.addEventListener('pause',function(e){if(e.target===activeV){syncUi();}},true);"
            + "document.addEventListener('timeupdate',function(e){if(inPlayer&&e.target===activeV)syncUi();},true);"
            + "document.addEventListener('ended',function(e){if(e.target===activeV){syncUi();}},true);"
            + "scanVideos();"
            + "setInterval(function(){if(window.__smartVaInit&&!inPlayer)scanVideos();},1500);"
            + "}catch(e){}})();";
        return js;
    }
}
