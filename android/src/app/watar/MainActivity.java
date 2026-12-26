package app.watar;
import android.*; import android.app.Activity; import android.content.*; import android.content.pm.PackageManager; import android.content.res.*; import android.database.Cursor; import android.graphics.*; import android.net.Uri; import android.os.*; import android.provider.*; import android.view.*; import android.webkit.*; import android.widget.FrameLayout; import java.io.*; import java.util.*; import org.json.*;
public class MainActivity extends Activity {
  /** غلاف أغنية محلية: بيتجهز وقت القراءة بعيد عن الشاشة، ويتحفظ على الموبايل للمرة الجاية */
  static final class Thumb extends InputStream { static final java.util.concurrent.Semaphore two=new java.util.concurrent.Semaphore(3); final Context c; final long id; final int size; InputStream in;
    Thumb(Context c,long id,int size){ this.c=c; this.id=id; this.size=size; }
    InputStream get() throws IOException { if(in!=null) return in; File d=new File(c.getCacheDir(),"art"); d.mkdirs(); File f=new File(d,id+"_"+size); if(!f.exists()||(f.length()==0&&System.currentTimeMillis()-f.lastModified()>7*86400000L)){ two.acquireUninterruptibly(); try{ Bitmap b=Art.local(c,id,size); File t=new File(d,id+"_"+size+"."+System.nanoTime()); FileOutputStream o=new FileOutputStream(t); try{ if(b!=null) b.compress(Bitmap.CompressFormat.JPEG,82,o); } finally{ o.close(); } t.renameTo(f); }catch(Throwable e){} finally{ two.release(); } } return in=f.exists()?new FileInputStream(f):new ByteArrayInputStream(new byte[0]); }
    public int read() throws IOException { return get().read(); } public int read(byte[] b,int o,int n) throws IOException { return get().read(b,o,n); } public int available() throws IOException { return in==null?0:in.available(); } public void close() throws IOException { if(in!=null) in.close(); } }
  static final String ORIGIN="https://app.watar.local"; WebView w; FrameLayout root; Engine e; ValueCallback<Uri[]> pick; String saving; float insT,insB; Intent pendingOpen;
  protected void onCreate(Bundle b){
    super.onCreate(b); e=Engine.get(this); final Window win=getWindow(); setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC);
    win.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION); if(Build.VERSION.SDK_INT>=29) win.setNavigationBarContrastEnforced(false);
    root=new FrameLayout(this); root.setBackgroundColor(0xFF000000); w=new WebView(this); w.setBackgroundColor(0xFF000000); root.addView(w,new FrameLayout.LayoutParams(-1,-1)); setContentView(root);
    root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener(){ public WindowInsets onApplyWindowInsets(View v,WindowInsets i){ float d=getResources().getDisplayMetrics().density; int bt=i.getSystemWindowInsetBottom(); boolean kb=bt>120*d; root.setPadding(0,0,0,kb?bt:0); insT=i.getSystemWindowInsetTop()/d; insB=kb?0:bt/d; Bus.emit("insets",ins()); return i.consumeSystemWindowInsets(); } });
    WebSettings s=w.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setMediaPlaybackRequiresUserGesture(false); s.setTextZoom(100); s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW); w.setOverScrollMode(View.OVER_SCROLL_NEVER);
    w.addJavascriptInterface(new Api(),"N");
    w.setWebChromeClient(new WebChromeClient(){ public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){ if(pick!=null) pick.onReceiveValue(null); pick=cb; try{ startActivityForResult(p.createIntent(),21); }catch(Throwable x){ pick=null; return false; } return true; } });
    w.setWebViewClient(new WebViewClient(){
      public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){ if(r.getUrl().toString().startsWith(ORIGIN+"/")) return false; if(r.isForMainFrame()) ext(r.getUrl().toString()); return true; }
      public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){ Uri u=r.getUrl(); if(!"app.watar.local".equals(u.getHost())) return null; String p=u.getPath(); try{
          if(p==null||p.equals("/")||p.equals("/index.html")) return res("text/html",Updater.page(MainActivity.this));
          if(p.equals("/song")) return res("application/octet-stream",Offline.song(MainActivity.this,u.getQueryParameter("id")));
          if(p.startsWith("/art/")) return res("image/jpeg",new Thumb(getApplicationContext(),Long.parseLong(p.substring(5)),"1".equals(u.getQueryParameter("big"))?640:160));
        }catch(Throwable x){} return new WebResourceResponse("text/plain","utf-8",404,"Not Found",new HashMap<String,String>(),new ByteArrayInputStream(new byte[0])); }
      public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail d){ Bus.web=null; recreate(); return true; }
    });
    Bus.web=w; Updater.guard(this); w.loadUrl(ORIGIN+"/"); Updater.check(this,false); open(getIntent());
  }
  /** صفحة يوتيوب جوه التطبيق، في متصفح منفصل من غير أي صلاحيات على وتر. لما تختار فيديو بناخد رقمه ونقفلها */
  WebView yw; static final java.util.regex.Pattern VID=java.util.regex.Pattern.compile("^https://(?:[a-z]+\\.)?youtube\\.com/(?:watch\\?(?:[^#]*&)?v=|shorts/)([\\w-]{11})");
  static String vid(String u){ if(u==null) return null; java.util.regex.Matcher m=VID.matcher(u); return m.find()?m.group(1):null; }
  static boolean ytHost(Uri u){ String h=u.getHost(); return "https".equals(u.getScheme())&&h!=null&&(h.equals("youtube.com")||h.endsWith(".youtube.com")||h.equals("soundcloud.com")||h.endsWith(".soundcloud.com")); }
  static final java.util.regex.Pattern SCP=java.util.regex.Pattern.compile("^https://(?:m\\.|www\\.)?soundcloud\\.com/([\\w-]+)/([\\w-]+)/?(?:[?#].*)?$"); static final Set<String> NOU=new HashSet<String>(Arrays.asList("search discover stream you charts feed library settings upload pages terms-of-use popular tags mobile signin login logout jobs imprint legal people messages notifications stations go pro press directory community-guidelines artists connect oauth player".split(" "))), NOT=new HashSet<String>(Arrays.asList("sets tracks albums reposts likes followers following popular-tracks comments toptracks spotlight stations".split(" ")));
  /** لينك أغنية ساوندكلاود (صاحبها/اسمها)، أو null لو صفحة بحث أو حساب */
  static String scTrack(String u){ if(u==null) return null; java.util.regex.Matcher m=SCP.matcher(u); return m.find()&&!NOU.contains(m.group(1))&&!NOT.contains(m.group(2))?"/"+m.group(1)+"/"+m.group(2):null; }
  /** نتايج ساوندكلاود: الضغطة على أي حتة في الأغنية بتختارها */
  static final String SCJS="(function(){if(window.__w)return;window.__w=1;var R=/^\\/(?!search|discover|stream|you|charts|feed|library|settings|upload|pages|tags|popular|signin|people|stations|go\\/|pro\\/)[\\w-]+\\/(?!sets$|tracks$|albums$|reposts$|likes$|followers$|following$|popular-tracks$|comments$)[\\w-]+$/,p=function(a){try{var u=new URL(a.href);return/(^|\\.)soundcloud\\.com$/.test(u.hostname)&&R.test(u.pathname)?u.pathname:''}catch(e){return''}};document.addEventListener('click',function(e){var a=e.target.closest&&e.target.closest('a[href]'),t=a?p(a):'',n=e.target;if(a&&!t&&!/play/i.test(a.className))return;for(var i=0;!t&&i<7&&n;i++,n=n.parentElement){var l={},c=0;if(n.querySelectorAll)n.querySelectorAll('a[href]').forEach(function(x){var y=p(x);if(y&&!l[y]){l[y]=1;c++}});if(c===1)t=Object.keys(l)[0];else if(c>1)break}if(t){e.preventDefault();e.stopImmediatePropagation();location.href='https://soundcloud.com'+t}},true)})()";
  String ywUrl;
  void place(View y,int top){ float d=getResources().getDisplayMetrics().density; FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-1,-1); p.topMargin=Math.round(top*d); p.bottomMargin=Math.round(insB*d); y.setLayoutParams(p); }
  /** js من الواجهة: بينضّف صفحة النتايج ويسيب الأغاني بس، ويرجّع حالتها. الصفحة ما بتظهرش غير لما تجهز */
  void ytOpen(String url,int top,final boolean free,final String js){ if(yw!=null&&url.equals(ywUrl)){ place(yw,top); return; } ytOpen(url,top,free); final WebView y=yw; if(y==null) return; ywUrl=url; if(js==null||js.length()==0) return; y.setAlpha(0f); final long t0=SystemClock.elapsedRealtime(); final String[] last={""};
    root.postDelayed(new Runnable(){ public void run(){ if(yw!=y) return; y.evaluateJavascript(js,new ValueCallback<String>(){ public void onReceiveValue(String v){ if(yw!=y||v==null) return; if(v.equals("\"ok\"")||SystemClock.elapsedRealtime()-t0>8000&&!v.equals("\"empty\"")) y.setAlpha(1f); if(!v.equals(last[0])){ last[0]=v; Bus.emit("ysinfo",v); } } }); root.postDelayed(this,300); } },250); }
  void ytOpen(String url,int top,final boolean free){ ytClose(); Uri u=Uri.parse(url); if(!ytHost(u)) return; final WebView y=new WebView(this); yw=y; y.setBackgroundColor(0xFF000000); WebSettings s=y.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setMediaPlaybackRequiresUserGesture(!free);
    y.setWebViewClient(new WebViewClient(){
      boolean pick(String x){ final String v0=vid(x), id=free?null:v0!=null?v0:scTrack(x); if(id==null||yw!=y) return false; y.stopLoading(); root.post(new Runnable(){ public void run(){ if(yw!=y) return; ytClose(); try{ Bus.emit(id.startsWith("/")?"scpick":"ytpick",new JSONObject().put("id",id)); }catch(JSONException e){} } }); return true; }
      public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){ if(!r.isForMainFrame()) return false; return pick(r.getUrl().toString())||!ytHost(r.getUrl()); }
      public void doUpdateVisitedHistory(WebView v,String x,boolean re){ pick(x); }
      public void onPageFinished(WebView v,String x){ if(x!=null&&x.contains("soundcloud.com")) v.evaluateJavascript(SCJS,null); }
      public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail d){ if(yw==y) ytClose(); return true; } });
    float d=getResources().getDisplayMetrics().density; FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-1,-1); p.topMargin=Math.round(top*d); p.bottomMargin=Math.round(insB*d); root.addView(y,p); y.loadUrl(url); }
  void ytClose(){ WebView y=yw; yw=null; ywUrl=null; if(y!=null){ root.removeView(y); y.stopLoading(); y.destroy(); } }
  static WebResourceResponse res(String t,InputStream in){ WebResourceResponse r=new WebResourceResponse(t,t.startsWith("text")?"utf-8":null,in); Map<String,String> h=new HashMap<String,String>(); h.put("Cache-Control",t.startsWith("image")?"max-age=86400":"no-store"); r.setResponseHeaders(h); return r; }
  JSONObject ins(){ JSONObject o=new JSONObject(); try{ o.put("t",insT).put("b",insB); }catch(JSONException x){} return o; }
  void ext(String u){ try{ if(u.startsWith("https://")) startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(u)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }catch(Throwable x){} }
  protected void onNewIntent(Intent i){ super.onNewIntent(i); open(i); }
  void open(Intent i){ if(i==null||!Intent.ACTION_VIEW.equals(i.getAction())||i.getData()==null) return; String n="ملف صوتي"; try{ Cursor c=getContentResolver().query(i.getData(),new String[]{OpenableColumns.DISPLAY_NAME},null,null,null); if(c!=null){ if(c.moveToFirst()&&c.getString(0)!=null) n=c.getString(0); c.close(); } }catch(Throwable x){}
    try{ JSONObject t=new JSONObject().put("id","f:"+i.getData()).put("src","file").put("t",n.replaceAll("\\.[A-Za-z0-9]{2,4}$","")).put("ar","").put("al","").put("art","").put("url",i.getData().toString()).put("dur",0); final JSONArray one=new JSONArray().put(t); e.run("open",new Runnable(){ public void run(){ try{ e.setQueue(one,0,0,true); }catch(JSONException x){} } }); }catch(Throwable x){} setIntent(new Intent()); }
  protected void onResume(){ super.onResume(); if(yw!=null) yw.onResume(); Slow.fg=true; Slow.start(); push(); if(System.currentTimeMillis()-Updater.lastCheck>1800000) Updater.check(this,false); Bus.emit("resume",null); }
  void push(){ e.run("push",new Runnable(){ public void run(){ e.push(); } }); }
  protected void onStop(){ super.onStop(); Slow.fg=false; if(Updater.pending&&w!=null){ Updater.pending=false; Updater.guard(this); w.loadUrl(ORIGIN+"/"); } }
  protected void onPause(){ super.onPause(); if(yw!=null) yw.onPause(); }
  protected void onDestroy(){ ytClose(); if(Bus.web==w) Bus.web=null; if(root!=null) root.removeAllViews(); if(w!=null) w.destroy(); super.onDestroy(); }
  public void onBackPressed(){ w.evaluateJavascript("!!(window.__back&&__back())",new ValueCallback<String>(){ public void onReceiveValue(String v){ if(!"true".equals(v)) moveTaskToBack(true); } }); }
  static String perm(){ return Build.VERSION.SDK_INT>=33?"android.permission.READ_MEDIA_AUDIO":Manifest.permission.READ_EXTERNAL_STORAGE; }
  boolean granted(){ return checkSelfPermission(perm())==PackageManager.PERMISSION_GRANTED; }
  public void onRequestPermissionsResult(int r,String[] p,int[] g){ if(r==11){ boolean ok=granted(); if(ok) scan(); else Bus.emit("denied",String.valueOf(!shouldShowRequestPermissionRationale(perm()))); } }
  protected void onActivityResult(int r,int k,Intent d){ if(r==21&&pick!=null){ pick.onReceiveValue(k==RESULT_OK&&d!=null&&d.getData()!=null?new Uri[]{d.getData()}:null); pick=null; }
    if(r==22&&k==RESULT_OK&&d!=null&&saving!=null){ boolean ok=false; try{ OutputStream o=getContentResolver().openOutputStream(d.getData(),"wt"); o.write(saving.getBytes("UTF-8")); o.close(); ok=true; }catch(Throwable x){} saving=null; Bus.emit("saved",String.valueOf(ok)); } }
  void scan(){ scan(null); }
  void scan(final String sig){ Net.pool.execute(new Runnable(){ public void run(){ JSONArray a=new JSONArray(); try{ boolean q=Build.VERSION.SDK_INT>=29; String path=q?MediaStore.MediaColumns.RELATIVE_PATH:MediaStore.MediaColumns.DATA; String[] p={"_id","title","artist","album","duration","date_added","track","year",path};
      Cursor c=getContentResolver().query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,p,"is_music!=0 AND duration>=20000",null,"title COLLATE NOCASE");
      if(c!=null){ while(c.moveToNext()){ long id=c.getLong(0); String ar=c.getString(2), f=c.getString(8); if(ar==null||ar.equals("<unknown>")) ar=""; if(f==null) f=""; if(!q){ int x=f.lastIndexOf('/'); f=x>0?f.substring(0,x):f; } if(f.endsWith("/")) f=f.substring(0,f.length()-1);
        a.put(new JSONObject().put("id","l:"+id).put("src","local").put("t",c.getString(1)).put("ar",ar).put("al",c.getString(3)==null?"":c.getString(3)).put("dur",c.getLong(4)/1000).put("add",c.getLong(5)).put("n",c.getInt(6)).put("y",c.getInt(7)).put("dir",f.substring(f.lastIndexOf('/')+1)).put("art","/art/"+id).put("url",ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,id).toString())); } c.close(); } }catch(Throwable x){} String g=Net.sha(a.toString().getBytes(),"SHA-1"); if(sig!=null&&sig.equals(g)) Bus.emit("libsame",null); else try{ Bus.emit("library",new JSONObject().put("sig",g).put("a",a)); }catch(JSONException x){} } }); }

  final class Api {
    void ui(Runnable r){ runOnUiThread(r); }
    @JavascriptInterface public String info(){ try{ return new JSONObject().put("shell",Updater.SHELL).put("build",Updater.active(MainActivity.this)).put("ins",ins()).put("audio",granted()).put("sdk",Build.VERSION.SDK_INT).toString(); }catch(JSONException x){ return "{}"; } }
    @JavascriptInterface public void booted(){ Updater.booted(MainActivity.this); push(); }
    @JavascriptInterface public String slow(){ return Slow.text(); }
    @JavascriptInterface public void askQueue(){ e.run("queue",new Runnable(){ public void run(){ Bus.emit("queue",new JSONArray(e.q)); e.push(); } }); }
    @JavascriptInterface public void scanIf(final String sig){ if(granted()) MainActivity.this.scan(sig); }
    @JavascriptInterface public String queue(){ final String[] o={"[]"}; final java.util.concurrent.CountDownLatch l=new java.util.concurrent.CountDownLatch(1); e.h.post(new Runnable(){ public void run(){ o[0]=new JSONArray(e.q).toString(); l.countDown(); } }); try{ l.await(3,java.util.concurrent.TimeUnit.SECONDS); }catch(InterruptedException x){} return o[0]; }
    @JavascriptInterface public void setQueue(final String j,final int i,final int pos,final boolean play){ e.run("setQueue",new Runnable(){ public void run(){ try{ e.setQueue(new JSONArray(j),i,pos,play); }catch(JSONException x){} } }); }
    @JavascriptInterface public void updateQueue(final String j,final int i){ e.run("updateQueue",new Runnable(){ public void run(){ try{ e.updateQueue(new JSONArray(j),i); }catch(JSONException x){} } }); }
    @JavascriptInterface public void cmd(final String n,final double v){ e.run(n,new Runnable(){ public void run(){ e.cmd(n,v); } }); }
    @JavascriptInterface public void settings(final String j){ e.run("settings",new Runnable(){ public void run(){ try{ e.settings(new JSONObject(j)); }catch(JSONException x){} } }); }
    @JavascriptInterface public void scan(){ ui(new Runnable(){ public void run(){ if(granted()) MainActivity.this.scan(); else requestPermissions(new String[]{perm()},11); } }); }
    @JavascriptInterface public void appSettings(){ startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName()))); }
    @JavascriptInterface public void http(final int id,final String url){ Net.pool.execute(new Runnable(){ public void run(){ JSONObject r=new JSONObject(); try{ r.put("id",id); if(!url.startsWith("https://")) throw new IOException("https only"); r.put("body",new String(Net.get(url,6000000),"UTF-8")); }catch(Throwable x){ try{ r.put("err",String.valueOf(x.getMessage())); }catch(JSONException y){} } Bus.emit("http",r); } }); }
    @JavascriptInterface public void download(String id,String url){ Offline.get(MainActivity.this,id,url); }
    @JavascriptInterface public boolean put(String id,String b64,boolean first,boolean last){ return Offline.put(MainActivity.this,id,android.util.Base64.decode(b64,android.util.Base64.DEFAULT),first,last); }
    @JavascriptInterface public void putClear(){ Offline.partyClear(MainActivity.this); }
    @JavascriptInterface public void yt(final String url,final int top,final boolean free){ ui(new Runnable(){ public void run(){ MainActivity.this.ytOpen(url,top,free); } }); }
    @JavascriptInterface public void ytx(final String url,final int top,final boolean free,final String js){ ui(new Runnable(){ public void run(){ MainActivity.this.ytOpen(url,top,free,js); } }); }
    @JavascriptInterface public void ytClose(){ ui(new Runnable(){ public void run(){ MainActivity.this.ytClose(); } }); }
    @JavascriptInterface public void exportFile(String id,String t,String ar){ Offline.export(MainActivity.this,id,t,ar); }
    @JavascriptInterface public void undownload(String id){ Offline.del(MainActivity.this,id); }
    @JavascriptInterface public String plays(){ JSONArray a=new JSONArray(); File f=new File(getFilesDir(),"plays.log"), g=new File(getFilesDir(),"plays.read"); try{ if(f.renameTo(g)){ BufferedReader r=new BufferedReader(new FileReader(g)); String s; while((s=r.readLine())!=null) try{ a.put(new JSONObject(s)); }catch(JSONException x){} r.close(); g.delete(); } }catch(Throwable x){} return a.toString(); }
    @JavascriptInterface public void share(final String text,final String uri){ ui(new Runnable(){ public void run(){ try{ Intent i=new Intent(Intent.ACTION_SEND); if(uri!=null&&uri.startsWith("content://media/")){ i.setType("audio/*").putExtra(Intent.EXTRA_STREAM,Uri.parse(uri)).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); } else i.setType("text/plain").putExtra(Intent.EXTRA_TEXT,text); startActivity(Intent.createChooser(i,"مشاركة")); }catch(Throwable x){} } }); }
    @JavascriptInterface public void openUrl(final String u){ ui(new Runnable(){ public void run(){ ext(u); } }); }
    @JavascriptInterface public void saveText(final String name,final String text){ ui(new Runnable(){ public void run(){ saving=text; try{ startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE,name),22); }catch(Throwable x){ saving=null; } } }); }
    @JavascriptInterface public void checkUpdate(){ Updater.check(MainActivity.this,true); }
    @JavascriptInterface public void applyUpdate(){ ui(new Runnable(){ public void run(){ Updater.pending=false; Updater.guard(MainActivity.this); w.loadUrl(ORIGIN+"/"); } }); }
    @JavascriptInterface public void haptic(){ ui(new Runnable(){ public void run(){ w.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); } }); }
  }
}
