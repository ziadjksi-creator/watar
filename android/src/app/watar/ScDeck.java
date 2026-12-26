package app.watar;
import android.content.Context; import android.net.Uri; import android.os.*; import android.view.View; import android.webkit.*; import org.json.*;
/** أغنية ساوندكلاود جوه المشغّل الأصلي: مشغّلهم الرسمي في متصفح ملوش علاقة بالشاشة، فبتكمّل والتطبيق مقفول.
    أوامر المشغّل بتيجي على خط المشغّل، والمتصفح نفسه لازم يتكلّم على الخط الرئيسي. */
final class ScDeck implements Core.Deck {
  static final String PAGE="https://ziadjksi-creator.github.io/watar/sc.html"; static final Handler ui=new Handler(Looper.getMainLooper());
  final Engine e; final JSONObject o; WebView w; volatile boolean dead; boolean prep,on,playing,ended; int p,d; long at,cmdAt,playAt; float vol=1f; PowerManager.WakeLock wk;
  static boolean ok(String u){ return u!=null&&u.matches("https://soundcloud\\.com/[\\w-]+/[\\w-]+"); }
  final Runnable late=new Runnable(){ public void run(){ if(!prep) fail(); } };
  ScDeck(Engine e,JSONObject o){ this.e=e; this.o=o; final String u=o.optString("url");
    try{ wk=((PowerManager)e.c.getSystemService(Context.POWER_SERVICE)).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"watar:sc"); wk.setReferenceCounted(false); }catch(Throwable x){}
    if(!ok(u)){ e.h.post(new Runnable(){ public void run(){ fail(); } }); return; }
    e.h.postDelayed(late,20000); ui.post(new Runnable(){ public void run(){ make(u); } }); }
  void make(String u){ if(dead) return; try{ w=new WebView(e.c); WebSettings s=w.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setMediaPlaybackRequiresUserGesture(false);
      w.measure(View.MeasureSpec.makeMeasureSpec(800,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(400,View.MeasureSpec.EXACTLY)); w.layout(0,0,800,400);
      w.addJavascriptInterface(new Object(){ @JavascriptInterface public void ev(final String j){ e.h.post(new Runnable(){ public void run(){ if(!dead) try{ on(new JSONObject(j)); }catch(JSONException x){} } }); } },"D");
      w.setWebViewClient(new WebViewClient(){
        public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){ return r.isForMainFrame(); }
        public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError x){ if(r.isForMainFrame()) lost(); }
        public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail x){ lost(); return true; } });
      w.loadUrl(PAGE+"#"+Uri.encode(u)); }catch(Throwable x){ lost(); } }
  void lost(){ e.h.post(new Runnable(){ public void run(){ fail(); } }); }
  void fail(){ if(dead) return; e.core.error(this); e.after(); }
  long now(){ return SystemClock.elapsedRealtime(); }
  void on(JSONObject x){ String k=x.optString("sc"); long t=now();
    if(k.equals("ready")){ if(prep) return; d=x.optInt("d"); prep=true; e.h.removeCallbacks(late); try{ x.put("id",o.optString("id")); if(o.optInt("nt")==1){ o.put("t",x.optString("t")).put("ar",x.optString("ar")).put("art",x.optString("art")).put("nt",0); if(e.core.cur==this) e.meta(); } }catch(JSONException y){} Bus.emit("scinfo",x); cmd("vol",vol); e.core.prepared(this); e.after(); }
    else if(k.equals("err")) fail();
    else if(k.equals("pos")){ p=x.optInt("p"); at=t; if(on) playing=true; }
    else if(k.equals("play")){ playing=true; at=t; if(playAt==0) playAt=t; if(!on&&t-cmdAt>900){ if(e.scWaiting){ e.scWaiting=false; e.play(); } else cmd("pause",0); } }
    else if(k.equals("pause")){ playing=false; if(on&&!ended&&t-cmdAt>900) e.h.postDelayed(new Runnable(){ public void run(){ if(!dead&&on&&!playing&&!ended&&(d<=0||d-p>1800)&&e.core.cur==ScDeck.this){ e.pause(); e.scWaiting=true; } } },500); }
    else if(k.equals("end")){ playing=false; ended=true; if(on){ p=d; e.core.completed(this); e.after(); } } }
  void cmd(final String c,final double v){ ui.post(new Runnable(){ public void run(){ if(w!=null) w.evaluateJavascript("window.cmd&&cmd('"+c+"',"+v+")",null); } }); }
  void lock(boolean b){ try{ if(b) wk.acquire(6*3600000L); else if(wk.isHeld()) wk.release(); }catch(Throwable x){} }
  /** المتصفح لسه بيمسك الصوت لنفسه: الإشارة دي مننا إحنا مش من تطبيق تاني */
  boolean mineFocus(){ return on&&(playAt==0||now()-playAt<2500); }
  public void start(float sp){ if(on&&playing) return; on=true; ended=false; playAt=0; cmdAt=now(); lock(true); cmd("play",0); }
  public void pause(){ on=false; playing=false; cmdAt=now(); lock(false); cmd("pause",0); }
  public void seek(int ms){ p=ms; at=now(); ended=false; cmd("seek",ms); }
  public int pos(){ long g=now()-at; return playing?(int)Math.min(d>0?d:Integer.MAX_VALUE,p+Math.min(1500,g)):p; }
  public int dur(){ return d; }
  public void vol(float v){ if(Math.abs(v-vol)<.02f&&v!=0f&&v!=1f) return; vol=v; cmd("vol",v); }
  public void chain(Core.Deck n){}
  public void release(){ if(dead) return; dead=true; on=false; e.h.removeCallbacks(late); lock(false); ui.post(new Runnable(){ public void run(){ WebView x=w; w=null; if(x!=null){ x.loadUrl("about:blank"); x.destroy(); } } }); }
}
