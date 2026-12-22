package com.smartbrowser.app;

/**
 * Modular Reader Mode script builder extracted from MainActivity (v1.0.70 Step 1).
 */
public final class SmartReaderScript {
    private SmartReaderScript() {}

    public static String buildOffScript() {
        return "(function(){var r=document.getElementById('lumen_reader_overlay');if(r)r.remove();"
            + "var b=document.getElementById('lumen_rdr_bar');if(b)b.remove();"
            + "var p=document.getElementById('lumen_rdr_prog');if(p)p.remove();"
            + "document.body.style.overflow='';document.documentElement.style.overflow='';})();";
    }

    public static String buildOnScript(int fontSize, String mode) {
        String bg = "amoled".equals(mode) ? "#000000" : ("dark".equals(mode) ? "#11151D" : ("sepia".equals(mode) ? "#F4ECD8" : "#FAFBFD"));
        String fg = ("dark".equals(mode) || "amoled".equals(mode)) ? "#E2E8F0" : ("sepia".equals(mode) ? "#3B2F23" : "#181D27");
        String muted = ("dark".equals(mode) || "amoled".equals(mode)) ? "#94A3B8" : ("sepia".equals(mode) ? "#7A644B" : "#64748B");
        String border = ("dark".equals(mode) || "amoled".equals(mode)) ? "rgba(255,255,255,0.12)" : ("sepia".equals(mode) ? "rgba(92,68,42,0.18)" : "rgba(15,23,42,0.10)");
        int safeFont = Math.max(13, Math.min(28, fontSize));
        String js =
            "(function(){" +
            "var curUrl=location.href;" +
            "var ov=document.getElementById('lumen_reader_overlay');" +
            "if(ov && ov.getAttribute('data-url')!==curUrl){ov.remove();ov=null;var ob=document.getElementById('lumen_rdr_bar');if(ob)ob.remove();var op=document.getElementById('lumen_rdr_prog');if(op)op.remove();}" +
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
            "  var seen=new Set(),blocks=[],words=0;" +
            "  for(var k=0;k<nodes.length&&blocks.length<200;k++){" +
            "    var el=nodes[k];if(el.closest(badSel))continue;" +
            "    var tag=el.tagName.toLowerCase();" +
            "    if(tag==='img'){" +
            "      var src=el.currentSrc||el.src||'';var nw=el.naturalWidth||el.width||0;" +
            "      if(src&&src.indexOf('http')===0&&nw>=200&&!seen.has(src)){" +
            "        seen.add(src);blocks.push('<figure style=\"margin:18px 0\"><img src=\"'+esc(src)+'\" style=\"max-width:100%;height:auto;border-radius:12px;display:block;margin:0 auto\"></figure>');" +
            "      }continue;" +
            "    }" +
            "    if(el.offsetParent===null&&tag!=='h1')continue;" +
            "    var txt=(el.innerText||'').replace(/\\s+/g,' ').trim();" +
            "    if(txt.length<(tag[0]==='h'?8:24)||seen.has(txt))continue;" +
            "    seen.add(txt);words+=txt.split(' ').length;" +
            "    if(tag==='h1'||tag==='h2')blocks.push('<h2 style=\"font-size:1.28em;line-height:1.3;margin:22px 0 10px;font-weight:700\">'+esc(txt)+'</h2>');" +
            "    else if(tag==='h3'||tag==='h4')blocks.push('<h3 style=\"font-size:1.1em;line-height:1.35;margin:18px 0 8px;font-weight:700\">'+esc(txt)+'</h3>');" +
            "    else if(tag==='blockquote')blocks.push('<blockquote style=\"margin:16px 0;padding:10px 14px;border-left:3px solid #0A84FF;opacity:.9;font-style:italic\">'+esc(txt)+'</blockquote>');" +
            "    else if(tag==='pre')blocks.push('<pre style=\"overflow-x:auto;padding:12px;border-radius:10px;background:rgba(127,127,127,.14);font-size:.85em;line-height:1.5\">'+esc(txt)+'</pre>');" +
            "    else if(tag==='li')blocks.push('<p style=\"margin:0 0 10px;padding-left:14px\">• '+esc(txt)+'</p>');" +
            "    else blocks.push('<p style=\"margin:0 0 15px\">'+esc(txt)+'</p>');" +
            "  }" +
            "  var mins=Math.max(1,Math.round(words/210));" +
            "  var host=esc(location.hostname.replace(/^www\\./,''));" +
            "  var h1El=document.querySelector('article h1,main h1,h1');" +
            "  var titleTxt=esc((h1El&&h1El.innerText.trim())||document.title||'Reader View');" +
            "  var bodyHtml=blocks.length?blocks.join(''):'<p style=\"opacity:.75\">No readable article text detected on this page.</p>';" +
            "  ov=document.createElement('div');ov.id='lumen_reader_overlay';ov.setAttribute('data-url',curUrl);" +
            "  ov.style.cssText='position:fixed;inset:0;z-index:2147483646;overflow-y:auto;-webkit-overflow-scrolling:touch;padding:max(26px,env(safe-area-inset-top)) 20px 128px;font-family:Georgia,\"Iowan Old Style\",serif;line-height:1.78;box-sizing:border-box;transition:background .22s ease,color .22s ease;';" +
            "  ov.innerHTML='<article id=\"lumen_rdr_art\" style=\"max-width:660px;margin:0 auto\">'" +
            "    +'<div id=\"lumen_rdr_meta\" style=\"font-family:-apple-system,system-ui,sans-serif;font-size:12px;font-weight:600;margin-bottom:8px;letter-spacing:.2px\">'+host+' · '+mins+' min read · '+words+' words</div>'" +
            "    +'<h1 style=\"font-size:1.55em;line-height:1.25;margin:0 0 16px;padding-bottom:14px;border-bottom:1px solid '+'" + border + "'+';font-weight:700\">'+titleTxt+'</h1>'" +
            "    +bodyHtml+'</article>';" +
            "  document.body.appendChild(ov);document.body.style.overflow='hidden';document.documentElement.style.overflow='hidden';" +
            "  var prog=document.createElement('div');prog.id='lumen_rdr_prog';prog.style.cssText='position:fixed;top:0;left:0;height:3px;width:0%;background:#0A84FF;z-index:2147483647;transition:width .1s linear;';document.body.appendChild(prog);" +
            "  ov.addEventListener('scroll',function(){var mh=Math.max(1,ov.scrollHeight-ov.clientHeight);prog.style.width=Math.min(100,Math.round((ov.scrollTop/mh)*100))+'%';});" +
            "  var bar=document.createElement('div');bar.id='lumen_rdr_bar';" +
            "  bar.style.cssText='position:fixed;left:12px;right:12px;bottom:14px;z-index:2147483647;display:flex;align-items:center;justify-content:space-between;gap:4px;padding:8px 10px;border-radius:999px;background:rgba(15,23,42,0.92);color:#F8FAFC;font-family:-apple-system,system-ui,sans-serif;font-size:12px;font-weight:700;box-shadow:0 8px 24px rgba(0,0,0,0.32);backdrop-filter:blur(12px);overflow-x:auto;';" +
            "  var bCss='border:0;background:rgba(255,255,255,0.12);color:#F8FAFC;border-radius:999px;padding:6px 10px;font-size:12px;font-weight:700;white-space:nowrap;';" +
            "  bar.innerHTML=" +
            "    '<button id=\"lr_fm\" style=\"'+bCss+'\">A-</button>'" +
            "    +'<button id=\"lr_fp\" style=\"'+bCss+'\">A+</button>'" +
            "    +'<button id=\"lr_th\" style=\"'+bCss+'\">Theme</button>'" +
            "    +'<button id=\"lr_ff\" style=\"'+bCss+'\">Serif</button>'" +
            "    +'<button id=\"lr_lh\" style=\"'+bCss+'\">Spacing</button>'" +
            "    +'<button id=\"lr_tts\" style=\"'+bCss+'background:#0A84FF;\">Listen</button>'" +
            "    +'<button id=\"lr_ex\" style=\"'+bCss+'background:#EF4444;\">✕</button>';" +
            "  document.body.appendChild(bar);" +
            "  var curFs=" + safeFont + ",thIdx=0,themes=[{k:'light',bg:'#FAFBFD',fg:'#181D27',mu:'#64748B'},{k:'sepia',bg:'#F4ECD8',fg:'#3B2F23',mu:'#7A644B'},{k:'dark',bg:'#11151D',fg:'#E2E8F0',mu:'#94A3B8'},{k:'amoled',bg:'#000000',fg:'#E2E8F0',mu:'#94A3B8'}];" +
            "  var isSerif=true,lhIdx=1,lhs=['1.52','1.78','2.12'];" +
            "  document.getElementById('lr_fm').onclick=function(){curFs=Math.max(13,curFs-2);ov.style.fontSize=curFs+'px';};" +
            "  document.getElementById('lr_fp').onclick=function(){curFs=Math.min(28,curFs+2);ov.style.fontSize=curFs+'px';};" +
            "  document.getElementById('lr_th').onclick=function(){thIdx=(thIdx+1)%themes.length;var t=themes[thIdx];ov.style.background=t.bg;ov.style.color=t.fg;var m=document.getElementById('lumen_rdr_meta');if(m)m.style.color=t.mu;};" +
            "  document.getElementById('lr_ff').onclick=function(){isSerif=!isSerif;ov.style.fontFamily=isSerif?'Georgia,\"Iowan Old Style\",serif':'-apple-system,BlinkMacSystemFont,Roboto,sans-serif';this.textContent=isSerif?'Serif':'Sans';};" +
            "  document.getElementById('lr_lh').onclick=function(){lhIdx=(lhIdx+1)%lhs.length;ov.style.lineHeight=lhs[lhIdx];};" +
            "  document.getElementById('lr_tts').onclick=function(){var a=document.getElementById('lumen_rdr_art');if(window.SmartErr&&SmartErr.toggleReaderTts){SmartErr.toggleReaderTts(a?a.innerText:'');}};" +
            "  document.getElementById('lr_ex').onclick=function(){if(window.SmartErr&&SmartErr.exitReaderMode){SmartErr.exitReaderMode();}else{ov.remove();bar.remove();prog.remove();document.body.style.overflow='';document.documentElement.style.overflow='';}};" +
            "}" +
            "ov.style.background='" + bg + "';ov.style.color='" + fg + "';ov.style.fontSize='" + safeFont + "px';" +
            "var meta=document.getElementById('lumen_rdr_meta');if(meta)meta.style.color='" + muted + "';" +
            "})();";
        return js;
    }
}
