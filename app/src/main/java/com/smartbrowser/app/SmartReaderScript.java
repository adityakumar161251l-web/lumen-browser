package com.smartbrowser.app;

/**
 * Modular Reader Mode script builder (v2.0.5 Ambient Liquid Glass Editorial Redesign).
 */
public final class SmartReaderScript {
    private SmartReaderScript() {}

    public static String buildOffScript() {
        return "(function(){"
            + "if(window.__lumenRdrInt){clearInterval(window.__lumenRdrInt);window.__lumenRdrInt=null;}"
            + "var ids=['lumen_reader_overlay','lumen_rdr_top','lumen_rdr_bar','lumen_rdr_prog','lumen_rdr_style'];"
            + "for(var i=0;i<ids.length;i++){var el=document.getElementById(ids[i]);if(el)el.remove();}"
            + "document.body.style.overflow='';document.documentElement.style.overflow='';"
            + "})();";
    }

    public static String buildOnScript(int fontSize, String mode) {
        String initTheme = ("dark".equals(mode) || "amoled".equals(mode)) ? "dark" : ("sepia".equals(mode) ? "sepia" : "light");
        int safeFont = Math.max(13, Math.min(28, fontSize));
        String js =
            "(function(){" +
            "var baseUrl=function(u){try{var x=new URL(u||location.href);x.hash='';return x.href;}catch(e){return String(u||'');}};" +
            "var curUrl=baseUrl(location.href);" +
            "var ov=document.getElementById('lumen_reader_overlay');" +
            "function cleanup(){if(window.__lumenRdrInt){clearInterval(window.__lumenRdrInt);window.__lumenRdrInt=null;}['lumen_reader_overlay','lumen_rdr_top','lumen_rdr_bar','lumen_rdr_prog','lumen_rdr_style'].forEach(function(id){var e=document.getElementById(id);if(e)e.remove();});document.body.style.overflow='';document.documentElement.style.overflow='';}" +
            "function exitNow(){cleanup();if(window.SmartErr&&SmartErr.exitReaderMode){SmartErr.exitReaderMode();}}" +
            "if(ov && ov.getAttribute('data-url')!==curUrl){cleanup();ov=null;}" +
            "var themes={" +
            "  light:{bg:'#F7F8FB',fg:'#111827',mu:'#64748B',bd:'rgba(15,23,42,0.10)',pillBg:'rgba(255,255,255,0.88)',pillBd:'rgba(15,23,42,0.08)',pillFg:'#0F172A',btnBg:'rgba(15,23,42,0.06)',ring:'#0F172A'}," +
            "  sepia:{bg:'#F4ECD8',fg:'#3B2F23',mu:'#7A644B',bd:'rgba(92,68,42,0.16)',pillBg:'rgba(250,244,230,0.92)',pillBd:'rgba(92,68,42,0.14)',pillFg:'#3B2F23',btnBg:'rgba(92,68,42,0.08)',ring:'#5C442A'}," +
            "  dark: {bg:'#0B1120',fg:'#E2E8F0',mu:'#8FA0B8',bd:'rgba(148,163,184,0.18)',pillBg:'rgba(19,29,48,0.88)',pillBd:'rgba(125,211,252,0.22)',pillFg:'#F1F5F9',btnBg:'rgba(255,255,255,0.08)',ring:'#7DD3FC'}" +
            "};" +
            "function applyTheme(k){" +
            "  var t=themes[k]||themes.light;" +
            "  ov=document.getElementById('lumen_reader_overlay');" +
            "  if(ov){ov.style.background=t.bg;ov.style.color=t.fg;}" +
            "  var meta=document.getElementById('lumen_rdr_meta');if(meta)meta.style.color=t.mu;" +
            "  var sub=document.getElementById('lumen_rdr_sub');if(sub)sub.style.color=t.mu;" +
            "  var h1=document.getElementById('lumen_rdr_h1');if(h1)h1.style.color=t.fg;" +
            "  var div=document.getElementById('lumen_rdr_div');if(div)div.style.background=t.bd;" +
            "  var top=document.getElementById('lumen_rdr_top');" +
            "  if(top){top.style.background=t.pillBg;top.style.border='1px solid '+t.pillBd;top.style.color=t.pillFg;top.style.boxShadow=(k==='dark')?'0 10px 28px rgba(0,0,0,0.45), inset 0 1px 0 rgba(255,255,255,0.12)':'0 10px 26px rgba(15,23,42,0.10), inset 0 1px 0 rgba(255,255,255,0.9)';}" +
            "  var bar=document.getElementById('lumen_rdr_bar');" +
            "  if(bar){bar.style.background=t.pillBg;bar.style.border='1px solid '+t.pillBd;bar.style.color=t.pillFg;bar.style.boxShadow=(k==='dark')?'0 12px 32px rgba(0,0,0,0.52), inset 0 1px 0 rgba(255,255,255,0.12)':'0 12px 30px rgba(15,23,42,0.12), inset 0 1px 0 rgba(255,255,255,0.9)';}" +
            "  ['lr_back','lr_aa','lr_fm','lr_fp','lr_tts','lr_ex'].forEach(function(id){var b=document.getElementById(id);if(b){b.style.background=t.btnBg;b.style.color=t.pillFg;}});" +
            "  ['light','sepia','dark'].forEach(function(sw){var s=document.getElementById('lr_sw_'+sw);if(s){s.style.boxShadow=(sw===k)?('0 0 0 2px '+t.bg+', 0 0 0 3.5px '+t.ring):'0 0 0 1px rgba(148,163,184,0.45)';}});" +
            "  if(window.SmartErr&&SmartErr.setReaderTheme){try{SmartErr.setReaderTheme(k);}catch(e){}}" +
            "}" +
            "if(!ov){" +
            "  var esc=function(s){return String(s||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');};" +
            "  var badSel='nav,header,footer,aside,script,style,noscript,form,iframe,button,.nav,.menu,.sidebar,.comments,.ad,.ads,[role=\"navigation\"],[aria-hidden=\"true\"]';" +
            "  var cands=Array.from(document.querySelectorAll('article,main,[role=\"main\"],.article-body,.post-content,.entry-content,section,div'));" +
            "  var best=null,bestScore=0;" +
            "  for(var i=0;i<cands.length;i++){" +
            "    var c=cands[i];if(c.closest(badSel))continue;" +
            "    var ps=c.querySelectorAll('p');if(ps.length<2)continue;" +
            "    var score=0;for(var j=0;j<ps.length;j++){var t=(ps[j].innerText||'').trim();if(t.length>40)score+=t.length;}" +
            "    var tag=c.tagName.toLowerCase();if(tag==='article'||tag==='main')score*=1.4;" +
            "    if(score>bestScore){bestScore=score;best=c;}" +
            "  }" +
            "  var root=best||document.querySelector('article,main,[role=\"main\"]')||document.body;" +
            "  var nodes=Array.from(root.querySelectorAll('h1,h2,h3,h4,p,blockquote,li,pre,img'));" +
            "  var seen=new Set(),blocks=[],words=0,firstP=true;" +
            "  for(var k=0;k<nodes.length&&blocks.length<220;k++){" +
            "    var el=nodes[k];if(el.closest(badSel))continue;" +
            "    var tg=el.tagName.toLowerCase();" +
            "    if(tg==='img'){" +
            "      var src=el.currentSrc||el.src||'';var nw=el.naturalWidth||el.width||0;" +
            "      if(src&&src.indexOf('http')===0&&nw>=200&&!seen.has(src)){" +
            "        seen.add(src);blocks.push('<figure style=\"margin:20px 0\"><img src=\"'+esc(src)+'\" style=\"max-width:100%;height:auto;border-radius:14px;display:block;margin:0 auto\"></figure>');" +
            "      }continue;" +
            "    }" +
            "    if(el.offsetParent===null&&tg!=='h1')continue;" +
            "    var txt=(el.innerText||'').replace(/\\s+/g,' ').trim();" +
            "    if(txt.length<(tg[0]==='h'?8:24)||seen.has(txt))continue;" +
            "    seen.add(txt);words+=txt.split(' ').length;" +
            "    if(tg==='h1'||tg==='h2')blocks.push('<h2 style=\"font-size:1.28em;line-height:1.3;margin:24px 0 10px;font-weight:700\">'+esc(txt)+'</h2>');" +
            "    else if(tg==='h3'||tg==='h4')blocks.push('<h3 style=\"font-size:1.12em;line-height:1.35;margin:18px 0 8px;font-weight:700\">'+esc(txt)+'</h3>');" +
            "    else if(tg==='blockquote')blocks.push('<blockquote style=\"margin:18px 0;padding:10px 16px;border-left:3px solid #2563EB;opacity:.92;font-style:italic\">'+esc(txt)+'</blockquote>');" +
            "    else if(tg==='pre')blocks.push('<pre style=\"overflow-x:auto;padding:12px 14px;border-radius:12px;background:rgba(127,127,127,.14);font-size:.84em;line-height:1.5\">'+esc(txt)+'</pre>');" +
            "    else if(tg==='li')blocks.push('<p style=\"margin:0 0 11px;padding-left:14px\">• '+esc(txt)+'</p>');" +
            "    else{if(firstP&&txt.length>60){firstP=false;blocks.push('<p class=\"lr-lead\" style=\"margin:0 0 16px\">'+esc(txt)+'</p>');}else{blocks.push('<p style=\"margin:0 0 16px\">'+esc(txt)+'</p>');}}" +
            "  }" +
            "  var mins=Math.max(1,Math.round(words/210));" +
            "  var host=esc(location.hostname.replace(/^www\\./,''));" +
            "  var h1El=document.querySelector('article h1,main h1,h1');" +
            "  var titleTxt=esc((h1El&&h1El.innerText.trim())||document.title||'Reader View');" +
            "  var authorEl=document.querySelector('meta[name=\"author\"],[rel=\"author\"]');" +
            "  var byline=(authorEl?(authorEl.content||authorEl.innerText||''):'').trim();" +
            "  var bodyHtml=blocks.length?blocks.join(''):'<p style=\"opacity:.75\">No readable article text detected on this page.</p>';" +
            "  var stl=document.createElement('style');stl.id='lumen_rdr_style';" +
            "  stl.textContent='#lumen_reader_overlay .lr-lead::first-letter{float:left;font-size:3.1em;line-height:0.86;padding-right:8px;padding-top:3px;font-weight:700;font-family:Georgia,\"Iowan Old Style\",serif;}#lumen_reader_overlay p{word-wrap:break-word;}';" +
            "  (document.head||document.documentElement).appendChild(stl);" +
            "  ov=document.createElement('div');ov.id='lumen_reader_overlay';ov.setAttribute('data-url',curUrl);" +
            "  ov.style.cssText='position:fixed;inset:0;z-index:2147483645;overflow-y:auto;-webkit-overflow-scrolling:touch;padding:max(82px,calc(env(safe-area-inset-top,0px) + 74px)) 24px 120px;font-family:Georgia,\"Iowan Old Style\",serif;line-height:1.72;box-sizing:border-box;transition:background .22s ease,color .22s ease;';" +
            "  ov.innerHTML='<article id=\"lumen_rdr_art\" style=\"max-width:660px;margin:0 auto\">'" +
            "    +'<h1 id=\"lumen_rdr_h1\" style=\"font-family:Georgia,\\\"Iowan Old Style\\\",serif;font-size:1.72em;line-height:1.2;margin:0 0 12px;font-weight:700;letter-spacing:-0.01em\">'+titleTxt+'</h1>'" +
            "    +'<div id=\"lumen_rdr_sub\" style=\"font-family:-apple-system,system-ui,sans-serif;font-size:12px;font-weight:500;margin-bottom:14px;letter-spacing:.1px\">'+(byline?esc(byline)+' · ':'')+host+' · '+mins+' min read</div>'" +
            "    +'<div id=\"lumen_rdr_div\" style=\"height:1px;width:44px;margin:0 0 22px\"></div>'" +
            "    +bodyHtml+'</article>';" +
            "  document.body.appendChild(ov);document.body.style.overflow='hidden';document.documentElement.style.overflow='hidden';" +
            "  var prog=document.createElement('div');prog.id='lumen_rdr_prog';prog.style.cssText='position:fixed;top:0;left:0;height:2.5px;width:0%;background:linear-gradient(90deg,#38BDF8,#2563EB);z-index:2147483647;transition:width .1s linear;';document.body.appendChild(prog);" +
            "  var lastSt=0,chromeHidden=false;" +
            "  function setChromeHidden(h){chromeHidden=!!h;var tp=document.getElementById('lumen_rdr_top');var br=document.getElementById('lumen_rdr_bar');if(tp){tp.style.transform=h?'translateY(-140%)':'translateY(0)';tp.style.opacity=h?'0':'1';tp.style.pointerEvents=h?'none':'auto';}if(br){br.style.transform=h?'translateY(150%)':'translateY(0)';br.style.opacity=h?'0':'1';br.style.pointerEvents=h?'none':'auto';}}" +
            "  ov.addEventListener('scroll',function(){var st=ov.scrollTop;var mh=Math.max(1,ov.scrollHeight-ov.clientHeight);prog.style.width=Math.min(100,Math.round((st/mh)*100))+'%';if(st<36){if(chromeHidden)setChromeHidden(false);}else if(st>lastSt+14){if(!chromeHidden)setChromeHidden(true);}else if(st<lastSt-10){if(chromeHidden)setChromeHidden(false);}lastSt=st;},{passive:true});" +
            "  ov.addEventListener('click',function(ev){if(ev.target&&ev.target.closest&&ev.target.closest('a,button'))return;setChromeHidden(!chromeHidden);});" +
            // Floating Top Liquid Glass Pill (<- | domain · N min read | Aa)
            "  var top=document.createElement('div');top.id='lumen_rdr_top';" +
            "  top.style.cssText='position:fixed;left:16px;right:16px;top:max(12px,calc(env(safe-area-inset-top,0px) + 10px));z-index:2147483647;display:flex;align-items:center;justify-content:space-between;gap:10px;padding:6px 7px;border-radius:999px;backdrop-filter:blur(18px);-webkit-backdrop-filter:blur(18px);font-family:-apple-system,system-ui,sans-serif;box-sizing:border-box;transition:transform .24s cubic-bezier(.22,1,.36,1),opacity .22s ease;';" +
            "  top.innerHTML=" +
            "    '<button id=\"lr_back\" type=\"button\" style=\"border:0;width:36px;height:36px;border-radius:999px;display:flex;align-items:center;justify-content:center;font-size:18px;font-weight:600;cursor:pointer;padding:0\">←</button>'" +
            "    +'<div id=\"lumen_rdr_meta\" style=\"flex:1;text-align:center;font-size:12.5px;font-weight:600;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;letter-spacing:.1px\">'+host+' · '+mins+' min read</div>'" +
            "    +'<button id=\"lr_aa\" type=\"button\" style=\"border:0;height:36px;padding:0 12px;border-radius:999px;font-size:13.5px;font-weight:700;cursor:pointer;font-family:Georgia,serif\">Aa</button>';" +
            "  document.body.appendChild(top);" +
            // Floating Bottom Liquid Glass Reader Dock (A- / A+ | 3 circular swatches | Speaker | X)
            "  var bar=document.createElement('div');bar.id='lumen_rdr_bar';" +
            "  bar.style.cssText='position:fixed;left:16px;right:16px;bottom:max(18px,calc(env(safe-area-inset-bottom,0px) + 14px));z-index:2147483647;display:flex;align-items:center;justify-content:space-between;gap:6px;padding:7px 9px;border-radius:999px;backdrop-filter:blur(18px);-webkit-backdrop-filter:blur(18px);font-family:-apple-system,system-ui,sans-serif;box-sizing:border-box;transition:transform .24s cubic-bezier(.22,1,.36,1),opacity .22s ease;';" +
            "  var spSvg='<svg width=\"17\" height=\"17\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\" stroke-linecap=\"round\" stroke-linejoin=\"round\"><polygon points=\"11 5 6 9 2 9 2 15 6 15 11 19 11 5\" fill=\"currentColor\"></polygon><path d=\"M15.54 8.46a5 5 0 0 1 0 7.07\"></path><path d=\"M19.07 4.93a10 10 0 0 1 0 14.14\"></path></svg>';" +
            "  var xSvg='<svg width=\"16\" height=\"16\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2.2\" stroke-linecap=\"round\"><line x1=\"18\" y1=\"6\" x2=\"6\" y2=\"18\"></line><line x1=\"6\" y1=\"6\" x2=\"18\" y2=\"18\"></line></svg>';" +
            "  bar.innerHTML=" +
            "    '<div style=\"display:flex;align-items:center;gap:4px\">'" +
            "      +'<button id=\"lr_fm\" type=\"button\" style=\"border:0;height:36px;padding:0 12px;border-radius:999px;font-size:13px;font-weight:700;cursor:pointer\">A−</button>'" +
            "      +'<button id=\"lr_fp\" type=\"button\" style=\"border:0;height:36px;padding:0 12px;border-radius:999px;font-size:13px;font-weight:700;cursor:pointer\">A+</button>'" +
            "    +'</div>'" +
            "    +'<div style=\"display:flex;align-items:center;gap:10px\">'" +
            "      +'<button id=\"lr_sw_light\" type=\"button\" aria-label=\"White\" style=\"border:0;width:24px;height:24px;border-radius:999px;background:#FAFBFD;cursor:pointer;padding:0\"></button>'" +
            "      +'<button id=\"lr_sw_sepia\" type=\"button\" aria-label=\"Sepia\" style=\"border:0;width:24px;height:24px;border-radius:999px;background:#DFCEB4;cursor:pointer;padding:0\"></button>'" +
            "      +'<button id=\"lr_sw_dark\" type=\"button\" aria-label=\"Navy\" style=\"border:0;width:24px;height:24px;border-radius:999px;background:#0B1120;cursor:pointer;padding:0\"></button>'" +
            "    +'</div>'" +
            "    +'<div style=\"display:flex;align-items:center;gap:6px\">'" +
            "      +'<button id=\"lr_tts\" type=\"button\" style=\"border:0;width:36px;height:36px;border-radius:999px;display:flex;align-items:center;justify-content:center;cursor:pointer;padding:0\">'+spSvg+'</button>'" +
            "      +'<button id=\"lr_ex\" type=\"button\" style=\"border:0;width:36px;height:36px;border-radius:999px;display:flex;align-items:center;justify-content:center;cursor:pointer;padding:0\">'+xSvg+'</button>'" +
            "    +'</div>';" +
            "  document.body.appendChild(bar);" +
            "  var curFs=" + safeFont + ",isSerif=true;" +
            "  document.getElementById('lr_back').onclick=exitNow;" +
            "  document.getElementById('lr_ex').onclick=exitNow;" +
            "  document.getElementById('lr_fm').onclick=function(){curFs=Math.max(13,curFs-2);ov.style.fontSize=curFs+'px';};" +
            "  document.getElementById('lr_fp').onclick=function(){curFs=Math.min(28,curFs+2);ov.style.fontSize=curFs+'px';};" +
            "  document.getElementById('lr_aa').onclick=function(){isSerif=!isSerif;var f=isSerif?'Georgia,\"Iowan Old Style\",serif':'-apple-system,BlinkMacSystemFont,Roboto,sans-serif';ov.style.fontFamily=f;var h=document.getElementById('lumen_rdr_h1');if(h)h.style.fontFamily=f;};" +
            "  document.getElementById('lr_sw_light').onclick=function(){applyTheme('light');};" +
            "  document.getElementById('lr_sw_sepia').onclick=function(){applyTheme('sepia');};" +
            "  document.getElementById('lr_sw_dark').onclick=function(){applyTheme('dark');};" +
            "  document.getElementById('lr_tts').onclick=function(){var a=document.getElementById('lumen_rdr_art');if(window.SmartErr&&SmartErr.toggleReaderTts){SmartErr.toggleReaderTts(a?a.innerText:'');}};" +
            // Single-page scope guard: auto-exit immediately on SPA URL change!
            "  if(window.__lumenRdrInt)clearInterval(window.__lumenRdrInt);" +
            "  window.__lumenRdrInt=setInterval(function(){if(baseUrl(location.href)!==curUrl){exitNow();}},600);" +
            "}" +
            "ov.style.fontSize='" + safeFont + "px';" +
            "applyTheme('" + initTheme + "');" +
            "})();";
        return js;
    }
}
