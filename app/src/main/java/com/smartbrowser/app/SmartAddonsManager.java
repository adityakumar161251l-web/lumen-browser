package com.smartbrowser.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Log;
import android.webkit.WebView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Locale;

/**
 * Modular Smart Add-ons & Page Script Manager (v1.0.71 Step 2).
 * Handles YouTube SponsorBlock + Return Dislike, Userscripts, Force Dark, Zapper, and Force Zoom.
 */
public final class SmartAddonsManager {
    private SmartAddonsManager() {}

    public static boolean isAddonEnabled(Context ctx, String key, boolean defVal) {
        if (ctx == null || key == null) return defVal;
        return ctx.getSharedPreferences("smart_native_prefs", Context.MODE_PRIVATE).getBoolean(key, defVal);
    }

    public static boolean isUserscriptHostMatch(String rawUrlHost, String rawMatch) {
        return SmartSecurityUtils.isUserscriptHostMatch(rawUrlHost, rawMatch);
    }

    public static String buildSponsorBlockScript() {
                String ytJs =
                    "(function(){"
                    + "if(window.__smartYtAddon) return; window.__smartYtAddon=true;"
                    + "var lastVid='', segs=[], lastSkip=0;"
                    + "function showPill(msg){"
                    + "  var p=document.getElementById('__smartSbPill');"
                    + "  if(!p){p=document.createElement('div');p.id='__smartSbPill';"
                    + "  p.style.cssText='position:fixed;bottom:86px;left:50%;transform:translateX(-50%);background:rgba(15,23,42,0.92);color:#fff;padding:7px 15px;border-radius:20px;font:600 12px sans-serif;z-index:2147483647;box-shadow:0 4px 16px rgba(0,0,0,.35);pointer-events:none;transition:opacity .3s';document.body.appendChild(p);}"
                    + "  p.textContent=msg; p.style.opacity='1';"
                    + "  clearTimeout(p.__t); p.__t=setTimeout(function(){p.style.opacity='0';},2200);"
                    + "}"
                    + "function getVid(){"
                    + "  try{var u=new URL(location.href); if(u.searchParams.get('v')) return u.searchParams.get('v');"
                    + "  var m=location.pathname.match(/\\/shorts\\/([a-zA-Z0-9_-]{11})/); return m?m[1]:'';}catch(e){return '';}"
                    + "}"
                    + "function fmt(n){if(n>=1e6)return (n/1e6).toFixed(1)+'M';if(n>=1e3)return (n/1e3).toFixed(1)+'K';return ''+n;}"
                    + "function loadVid(vid){"
                    + "  segs=[];"
                    + "  fetch('https://sponsor.ajay.app/api/skipSegments?videoID='+encodeURIComponent(vid)+'&categories='+encodeURIComponent('[\"sponsor\",\"selfpromo\",\"intro\",\"outro\"]'))"
                    + "  .then(function(r){return r.ok?r.json():[];}).then(function(d){if(Array.isArray(d)) segs=d;}).catch(function(){});"
                    + "  fetch('https://returnyoutubedislikeapi.com/votes?videoId='+encodeURIComponent(vid))"
                    + "  .then(function(r){return r.ok?r.json():null;}).then(function(d){"
                    + "    if(!d||typeof d.dislikes!=='number') return;"
                    + "    setTimeout(function(){"
                    + "      var btn=document.querySelector('dislike-button-view-model button, button[aria-label*=\"Dislike\"], button[aria-label*=\"dislike\"]');"
                    + "      if(btn && !btn.querySelector('.__smartRyd')){"
                    + "        var sp=document.createElement('span'); sp.className='__smartRyd'; sp.style.cssText='margin-left:5px;font-size:12px;font-weight:600;';"
                    + "        sp.textContent=fmt(d.dislikes); btn.appendChild(sp);"
                    + "      }"
                    + "    },1200);"
                    + "  }).catch(function(){});"
                    + "}"
                    + "setInterval(function(){"
                    + "  var vid=getVid(); if(vid && vid!==lastVid){lastVid=vid; loadVid(vid);}"
                    + "  var v=(window.__smartActiveVideo&&document.contains(window.__smartActiveVideo))?window.__smartActiveVideo:document.querySelector('video'); if(!v || !segs.length) return;"
                    + "  var ct=v.currentTime;"
                    + "  for(var i=0;i<segs.length;i++){"
                    + "    var s=segs[i].segment; if(!s) continue;"
                    + "    if(ct>=s[0] && ct<s[1]-0.4 && Date.now()-lastSkip>1500){"
                    + "      v.currentTime=s[1]; lastSkip=Date.now();"
                    + "      showPill('Skipped '+(segs[i].category||'sponsor')); break;"
                    + "    }"
                    + "  }"
                    + "},700);"
                    + "})();";
        return ytJs;
    }

    public static String buildForceDarkScript(boolean on) {
        String js = on
            ? "(function(){try{" +
              "var html=document.documentElement,body=document.body;" +
              "var alreadyDark=false;" +
              "if(html&&html.hasAttribute('dark'))alreadyDark=true;" +
              "var cls=((html&&html.className&&typeof html.className==='string')?html.className:'')+' '+((body&&body.className&&typeof body.className==='string')?body.className:'');" +
              "if(/(^|\\s)(dark|dark-theme|theme-dark|darkmode|dark-mode|night|night-mode|yt-dark|skin-theme-clientpref-night)(\\s|$)/i.test(cls))alreadyDark=true;" +
              "if(html){var cs=(getComputedStyle(html).colorScheme||'').toLowerCase().trim();if(cs==='dark'||(cs.indexOf('dark')>=0&&cs.indexOf('light')<0))alreadyDark=true;}" +
              "var meta=document.querySelector('meta[name=\"color-scheme\"]');" +
              "if(meta){var mc=(meta.getAttribute('content')||'').toLowerCase().trim();if(mc==='dark'||(mc.indexOf('dark')>=0&&mc.indexOf('light')<0))alreadyDark=true;}" +
              "var nodes=[body,html,document.querySelector('ytm-app'),document.querySelector('ytd-app'),document.querySelector('#app'),document.querySelector('main')];" +
              "for(var i=0;i<nodes.length&&!alreadyDark;i++){var n=nodes[i];if(!n)continue;var bg=getComputedStyle(n).backgroundColor||'';" +
              "var m=bg.match(/rgba?\\((\\d+),\\s*(\\d+),\\s*(\\d+)(?:,\\s*([\\d.]+))?\\)/);" +
              "if(m){var a=m[4]!==undefined?parseFloat(m[4]):1;var lum=(0.299*+m[1]+0.587*+m[2]+0.114*+m[3]);" +
              "if(a>0.5&&lum<95){alreadyDark=true;break;}}}" +
              "var ex=document.getElementById('lumen_dark');" +
              "if(alreadyDark){if(ex)ex.remove();return;}" +
              "if(!ex){var s=document.createElement('style');s.id='lumen_dark';s.textContent='html{filter:invert(1) hue-rotate(180deg)!important;background:#121212!important}img,video,picture,svg,iframe,canvas,#__smart_va_pill,#__smart_player_ov{filter:invert(1) hue-rotate(180deg)!important}#__smart_player_ov video,#__smart_player_ov svg,#__smart_va_pill svg{filter:none!important}';(document.head||html).appendChild(s);}" +
              "}catch(e){}})();"
            : "(function(){var s=document.getElementById('lumen_dark');if(s)s.remove();})();";
        return js;
    }

    public static String buildZapperScript(boolean on) {
        String js = on
            ? "(function(){" +
              "window._lzapStack=window._lzapStack||[];" +
              "var hl=document.getElementById('lumen_zap_hl');" +
              "if(!hl){hl=document.createElement('div');hl.id='lumen_zap_hl';hl.style.cssText='position:fixed;pointer-events:none;z-index:2147483646;border:2px dashed #f59e0b;background:rgba(245,158,11,0.16);border-radius:8px;display:none;transition:all .1s ease;';document.documentElement.appendChild(hl);}" +
              "if(window._lzap)return;" +
              "function pickTarget(el){" +
              "  if(!el||el===document.body||el===document.documentElement||el.id==='lumen_zap_hl')return null;" +
              "  var cur=el;" +
              "  while(cur&&cur.parentElement&&cur.parentElement!==document.body&&cur.parentElement!==document.documentElement){" +
              "    var r=cur.getBoundingClientRect();" +
              "    if(r.width>=36&&r.height>=24)break;" +
              "    cur=cur.parentElement;" +
              "  }" +
              "  if(!cur||cur===document.body||cur===document.documentElement)return null;" +
              "  var rect=cur.getBoundingClientRect();" +
              "  if(rect.width>window.innerWidth*0.98&&rect.height>window.innerHeight*0.92)return null;" +
              "  return cur;" +
              "}" +
              "function showHl(el){" +
              "  var t=pickTarget(el);" +
              "  if(!t){hl.style.display='none';return;}" +
              "  var r=t.getBoundingClientRect();" +
              "  hl.style.display='block';hl.style.left=r.left+'px';hl.style.top=r.top+'px';hl.style.width=r.width+'px';hl.style.height=r.height+'px';" +
              "}" +
              "window._lzapHover=function(e){showHl(e.target);};" +
              "window._lzap=function(e){" +
              "  e.preventDefault();e.stopPropagation();e.stopImmediatePropagation();" +
              "  var t=pickTarget(e.target);" +
              "  if(!t)return;" +
              "  hl.style.display='none';" +
              "  window._lzapStack.push({el:t,disp:t.style.display,op:t.style.opacity,tr:t.style.transition});" +
              "  t.style.transition='opacity .16s ease,transform .16s ease';t.style.opacity='0';" +
              "  setTimeout(function(){t.style.display='none';},150);" +
              "};" +
              "document.addEventListener('pointerdown',window._lzapHover,true);" +
              "document.addEventListener('mouseover',window._lzapHover,true);" +
              "document.addEventListener('click',window._lzap,true);" +
              "})();"
            : "(function(){" +
              "if(window._lzap){document.removeEventListener('click',window._lzap,true);window._lzap=null;}" +
              "if(window._lzapHover){document.removeEventListener('pointerdown',window._lzapHover,true);document.removeEventListener('mouseover',window._lzapHover,true);window._lzapHover=null;}" +
              "var hl=document.getElementById('lumen_zap_hl');if(hl)hl.remove();" +
              "})();";
        return js;
    }

    public static String buildForceZoomScript() {
        String js = "(function(){var m=document.querySelector('meta[name=\"viewport\"]');" +
            "if(!m){m=document.createElement('meta');m.name='viewport';document.head.appendChild(m);}" +
            "m.setAttribute('content','width=device-width,initial-scale=1,maximum-scale=5,user-scalable=yes');})();";
        return js;
    }

    public static void injectPageAddons(Context ctx, WebView view, String url) {
        if (ctx == null || view == null || url == null || url.isEmpty()) return;
        try {
            String low = url.toLowerCase(Locale.US);
            // 1. YouTube SponsorBlock + Return YouTube Dislike
            if (isAddonEnabled(ctx, "addon_yt_sponsorblock", true)
                    && (low.contains("youtube.com/") || low.contains("youtu.be/"))) {
                view.evaluateJavascript(buildSponsorBlockScript(), null);
            }
            // 2. Custom Userscripts (Violentmonkey-lite) with exact/subdomain host matching
            SharedPreferences sp = ctx.getSharedPreferences("smart_native_prefs", Context.MODE_PRIVATE);
            String rawScripts = sp.getString("addon_userscripts_json", "[]");
            if (rawScripts != null && rawScripts.length() > 2) {
                String host = "";
                try {
                    String h = Uri.parse(url).getHost();
                    if (h != null) host = h.toLowerCase(Locale.US);
                } catch (Throwable ignored) {}
                JSONArray arr = new JSONArray(rawScripts);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject sc = arr.optJSONObject(i);
                    if (sc == null || !sc.optBoolean("enabled", true)) continue;
                    String match = sc.optString("match", "*");
                    String body = sc.optString("code", "");
                    if (body.isEmpty()) continue;
                    if (isUserscriptHostMatch(host, match)) {
                        view.evaluateJavascript("(function(){try{\n" + body + "\n}catch(e){}})();", null);
                    }
                }
            }
        } catch (Throwable t) {
            Log.w("SmartAddons", "injectPageAddons failed", t);
        }
    }
}
