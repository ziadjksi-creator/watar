package app.watar;
import android.app.*; import android.content.*; import android.graphics.Bitmap; import android.media.*; import android.media.audiofx.*; import android.media.session.*; import android.net.Uri; import android.net.wifi.WifiManager; import android.os.*; import java.io.*; import java.util.*; import org.json.*;
final class Engine implements Core.Host, AudioManager.OnAudioFocusChangeListener {
  private static Engine I; static synchronized Engine get(Context c){ if(I==null) I=new Engine(c.getApplicationContext()); return I; }
  final Context c; final Core core; static final HandlerThread TH=new HandlerThread("watar-player",android.os.Process.THREAD_PRIORITY_AUDIO); static { TH.start(); } final Handler h=new Handler(TH.getLooper()); final AudioManager am; final MediaSession ms; final int session;
  volatile List<JSONObject> q=new ArrayList<JSONObject>(); int qv, savedQv=-1; volatile Bitmap art; String artKey=""; AudioFocusRequest fr; boolean hasFocus, resumeOnGain, ticking; long sleepAt; WifiManager.WifiLock wl; boolean noisyOn;
  float[] eq=new float[10]; boolean eqOn; float pre; int bass; Object dp; Equalizer eqz; BassBoost bb;
  final AudioAttributes aa=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
  final BroadcastReceiver noisy=new BroadcastReceiver(){ public void onReceive(Context x,Intent i){ pause(); } };

  Engine(Context c){
    this.c=c; core=new Core(this); am=(AudioManager)c.getSystemService(Context.AUDIO_SERVICE); session=am.generateAudioSessionId();
    ms=new MediaSession(c,"watar"); ms.setCallback(new MediaSession.Callback(){
      public void onPlay(){ play(); } public void onPause(){ pause(); } public void onStop(){ pause(); } public void onSkipToNext(){ core.next(); after(); } public void onSkipToPrevious(){ core.prev(); after(); } public void onSeekTo(long p){ core.seek((int)p); } },h);
    ms.setSessionActivity(PendingIntent.getActivity(c,1,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE));
    try{ wl=((WifiManager)c.getSystemService(Context.WIFI_SERVICE)).createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF,"watar"); wl.setReferenceCounted(false); }catch(Throwable e){}
    h.post(new Runnable(){ public void run(){ restore(); push(); } });
  }
  /** أي أمر من الشاشة بيتنفذ على خط المشغّل */
  void run(final String name,final Runnable r){ h.post(new Runnable(){ public void run(){ long t=now(); try{ r.run(); }catch(Throwable e){ Slow.add("خطأ "+name+": "+e); } long d=now()-t; if(d>300) Slow.add("مشغّل "+name+" "+d+"ms"); } }); }
  private static String read(File f) throws IOException { return new String(Net.bytes(new FileInputStream(f),20000000),"UTF-8"); }
  private void restore(){
    try{ File f=new File(c.getFilesDir(),"queue.json"), g=new File(c.getFilesDir(),"pos.json"); if(!f.exists()||q.size()>0) return; JSONObject o=new JSONObject(read(f)), p=g.exists()?new JSONObject(read(g)):o; JSONArray a=o.getJSONArray("q"); List<JSONObject> n=new ArrayList<JSONObject>(); for(int i=0;i<a.length();i++) n.add(a.getJSONObject(i)); q=n; int i=p.optInt("i"); String id=p.optString("id"); if(id.length()>0&&(i>=n.size()||!id.equals(n.get(i).optString("id")))){ i=0; for(int k=0;k<n.size();k++) if(id.equals(n.get(k).optString("id"))){ i=k; break; } } core.idx=Math.min(i,n.size()-1); core.startPos=p.optInt("pos"); savedQv=qv; if(p.has("set")) settings(p.getJSONObject("set")); }catch(Throwable e){ q=new ArrayList<JSONObject>(); core.idx=-1; }
    if(core.idx>=0) meta();
  }
  // ---------- Host
  public long now(){ return SystemClock.elapsedRealtime(); }
  public int size(){ return q.size(); }
  JSONObject t(int i){ return i>=0&&i<q.size()?q.get(i):null; }
  public boolean live(int i){ JSONObject o=t(i); return o!=null&&"radio".equals(o.optString("src")); }
  public Core.Deck open(int i){ JSONObject o=t(i); return "sc".equals(o.optString("src"))?new ScDeck(this,o):new MP(o); }
  /** ساوندكلاود بيمسك تركيز الصوت بنفسه من جوه المتصفح (webFocus). أول ما نرجع لأغنية عادية بناخده إحنا */
  boolean webFocus, scWaiting; ScDeck sc(){ Core.Deck d=core.cur; return d instanceof ScDeck?(ScDeck)d:null; }
  public void track(int i){ scWaiting=false; if(webFocus&&sc()==null){ webFocus=false; if(core.want) focus(); } meta(); save(); }
  public void heard(int i,long ms){ JSONObject o=t(i); if(o==null||ms<15000) return; try{ JSONObject p=new JSONObject().put("t",System.currentTimeMillis()).put("ms",ms).put("track",o); FileWriter w=new FileWriter(new File(c.getFilesDir(),"plays.log"),true); w.write(p.toString()+"\n"); w.close(); Bus.emit("plays",null); }catch(Throwable e){} }
  public void failed(int i){ JSONObject o=t(i); Bus.emit("playerr",JSONObject.quote(o==null?"":o.optString("t"))); }
  public void changed(){ playback(); push(); if(core.want) startTick(); PlayerService.refresh(this); }

  final class MP implements Core.Deck, MediaPlayer.OnPreparedListener, MediaPlayer.OnCompletionListener, MediaPlayer.OnErrorListener {
    MediaPlayer m=new MediaPlayer(); boolean dead;
    MP(JSONObject o){ m.setAudioAttributes(aa); m.setAudioSessionId(session); m.setWakeMode(c,PowerManager.PARTIAL_WAKE_LOCK); m.setOnPreparedListener(this); m.setOnCompletionListener(this); m.setOnErrorListener(this);
      try{ String id=o.optString("id"), url=o.optString("url"); File f=Offline.file(c,id); if(id.startsWith("p:")) f=Offline.party(c,id); if(f.exists()) m.setDataSource(f.getPath()); else if(url.startsWith("content:")) m.setDataSource(c,Uri.parse(url)); else { Map<String,String> hd=new HashMap<String,String>(); hd.put("User-Agent",Net.UA); m.setDataSource(c,Uri.parse(url),hd); } m.prepareAsync(); }
      catch(Throwable e){ h.post(new Runnable(){ public void run(){ if(!dead) core.error(MP.this); after(); } }); } }
    public void onPrepared(MediaPlayer x){ if(!dead) core.prepared(this); }
    public void onCompletion(MediaPlayer x){ if(!dead){ core.completed(this); after(); } }
    public boolean onError(MediaPlayer x,int a,int b){ if(!dead){ core.error(this); after(); } return true; }
    public void start(float sp){ try{ m.start(); if(sp!=1f||m.getPlaybackParams().getSpeed()!=1f) m.setPlaybackParams(new PlaybackParams().setSpeed(sp).setPitch(1f)); }catch(Throwable e){} }
    public void pause(){ try{ if(m.isPlaying()) m.pause(); }catch(Throwable e){} }
    public void seek(int p){ try{ m.seekTo((long)p,MediaPlayer.SEEK_CLOSEST); }catch(Throwable e){} }
    public int pos(){ try{ return m.getCurrentPosition(); }catch(Throwable e){ return 0; } }
    public int dur(){ try{ return m.getDuration(); }catch(Throwable e){ return 0; } }
    public void vol(float v){ try{ m.setVolume(v,v); }catch(Throwable e){} }
    public void chain(Core.Deck n){ try{ m.setNextMediaPlayer(n instanceof MP?((MP)n).m:null); }catch(Throwable e){} }
    public void release(){ if(dead) return; dead=true; final MediaPlayer x=m; try{ x.setOnPreparedListener(null); x.setOnCompletionListener(null); x.setOnErrorListener(null); x.setVolume(0f,0f); }catch(Throwable e){} REL.execute(new Runnable(){ public void run(){ try{ x.reset(); }catch(Throwable e){} try{ x.release(); }catch(Throwable e){} } }); }
  }
  // ---------- أوامر
  void setQueue(JSONArray a,int i,int pos,boolean play) throws JSONException { core.flush(); List<JSONObject> n=new ArrayList<JSONObject>(); for(int k=0;k<a.length();k++) n.add(a.getJSONObject(k)); q=n; qv++; core.errs=0; if(play&&!focus()) play=false; core.load(i,pos,play); after(); }
  void updateQueue(JSONArray a,int i) throws JSONException { List<JSONObject> n=new ArrayList<JSONObject>(); for(int k=0;k<a.length();k++) n.add(a.getJSONObject(k)); core.dropNext(); q=n; qv++; core.moved(i); save(); }
  void play(){ if(!focus()) return; core.play(); after(); }
  void pause(){ resumeOnGain=false; scWaiting=false; core.pause(); save(); after(); }
  void cmd(String n,double v){
    if("play".equals(n)) play(); else if("pause".equals(n)) pause(); else if("toggle".equals(n)){ if(core.want) pause(); else play(); }
    else if("next".equals(n)){ if(focus()) core.next(); } else if("prev".equals(n)){ if(focus()) core.prev(); } else if("jump".equals(n)){ if(focus()) core.jump((int)v); }
    else if("seek".equals(n)) core.seek((int)v);
    else if("sleep".equals(n)){ core.setSleepEnd(v==-1); sleepAt=v>0?now()+(long)v:0; push(); if(v>0) startTick(); }
    after(); }
  void after(){ playback(); push(); if(core.want) startTick(); lock(); PlayerService.refresh(this); }
  JSONObject set;
  void settings(JSONObject s){ set=s; core.setRepeat(s.optInt("repeat")); core.setXf(s.optInt("xf")*1000); core.setSpeed((float)s.optDouble("speed",1)); eqOn=s.optBoolean("eqOn"); JSONArray e=s.optJSONArray("eq"); for(int i=0;i<10;i++) eq[i]=e==null?0:(float)e.optDouble(i,0); pre=(float)s.optDouble("pre",0); bass=s.optInt("bass"); fx(); save(); }
  void fx(){
    try{ if(bb==null&&bass>0&&eqOn) bb=new BassBoost(0,session); if(bb!=null){ bb.setStrength((short)Math.min(1000,bass*10)); bb.setEnabled(eqOn&&bass>0); } }catch(Throwable e){ bb=null; }
    if(Build.VERSION.SDK_INT>=28){ try{ dyn(); return; }catch(Throwable e){ dp=null; } }
    try{ if(eqz==null){ if(!eqOn) return; eqz=new Equalizer(0,session); } short[] r=eqz.getBandLevelRange(); for(short b=0;b<eqz.getNumberOfBands();b++){ double f=eqz.getCenterFreq(b)/1000.0; double x=Math.log(f/31.25)/Math.log(2); int lo=(int)Math.max(0,Math.min(9,Math.floor(x))), hi=Math.min(9,lo+1); double k=Math.max(0,Math.min(1,x-lo)); double g=(eq[lo]*(1-k)+eq[hi]*k)*100; eqz.setBandLevel(b,(short)Math.max(r[0],Math.min(r[1],g))); } eqz.setEnabled(eqOn); }catch(Throwable e){ eqz=null; }
  }
  static final float[] EDGE={44,88,177,354,707,1414,2828,5657,11314,20000};
  void dyn(){
    DynamicsProcessing d=(DynamicsProcessing)dp;
    if(d==null){ if(!eqOn) return; DynamicsProcessing.Config.Builder b=new DynamicsProcessing.Config.Builder(DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,2,true,10,false,0,false,0,true); d=new DynamicsProcessing(0,session,b.build()); dp=d; }
    DynamicsProcessing.Eq q=new DynamicsProcessing.Eq(true,true,10); for(int i=0;i<10;i++) q.setBand(i,new DynamicsProcessing.EqBand(true,EDGE[i],eq[i]));
    d.setPreEqAllChannelsTo(q); d.setLimiterAllChannelsTo(new DynamicsProcessing.Limiter(true,true,0,1f,60f,10f,-1f,0f)); d.setInputGainAllChannelsTo(pre); d.setEnabled(eqOn);
  }
  // ---------- التركيز الصوتي
  boolean focus(){ if(hasFocus||webFocus) return true; if(fr==null) fr=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(aa).setOnAudioFocusChangeListener(this,h).build(); hasFocus=am.requestAudioFocus(fr)==AudioManager.AUDIOFOCUS_REQUEST_GRANTED; return hasFocus; }
  public void onAudioFocusChange(int f){ ScDeck s=sc(); if(s!=null&&f<0&&s.mineFocus()){ if(f==AudioManager.AUDIOFOCUS_LOSS) hasFocus=false; webFocus=true; return; } if(f==AudioManager.AUDIOFOCUS_LOSS){ hasFocus=false; pause(); } else if(f==AudioManager.AUDIOFOCUS_LOSS_TRANSIENT){ boolean w=core.want; pause(); resumeOnGain=w; } else if(f==AudioManager.AUDIOFOCUS_GAIN){ hasFocus=true; if(resumeOnGain){ resumeOnGain=false; play(); } } }
  void lock(){ try{ JSONObject o=t(core.idx); boolean net=core.want&&o!=null&&o.optString("url").startsWith("http"); if(net) wl.acquire(); else wl.release(); }catch(Throwable e){}
    try{ if(core.want&&!noisyOn){ c.registerReceiver(noisy,new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),null,h); noisyOn=true; } else if(!core.want&&noisyOn){ c.unregisterReceiver(noisy); noisyOn=false; } }catch(Throwable e){} }
  final Runnable tick=new Runnable(){ int n; public void run(){ core.tick(); if(sleepAt>0&&now()>=sleepAt){ sleepAt=0; pause(); } if(++n%4==0||core.fading()) push(); if(n%40==0) save(); if(core.want||sleepAt>0) h.postDelayed(this,core.fading()?40:250); else ticking=false; } };
  void startTick(){ if(!ticking){ ticking=true; h.postDelayed(tick,250); } }
  // ---------- الحالة
  JSONObject state(){ JSONObject s=new JSONObject(); try{ JSONObject o=t(core.idx); s.put("i",core.idx).put("id",o==null?"":o.optString("id")).put("pos",core.pos()).put("dur",live(core.idx)?0:core.dur()).put("play",core.want).put("buf",core.want&&!core.ready).put("qv",qv).put("sleep",core.sleepEnd?-1:sleepAt>0?Math.max(1,sleepAt-now()):0); }catch(JSONException e){} return s; }
  void push(){ if(Bus.web!=null) Bus.emit("state",state()); }
  void playback(){ int st=core.want?(core.ready?PlaybackState.STATE_PLAYING:PlaybackState.STATE_BUFFERING):PlaybackState.STATE_PAUSED; long ac=PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_SKIP_TO_NEXT|PlaybackState.ACTION_SKIP_TO_PREVIOUS|PlaybackState.ACTION_STOP; if(!live(core.idx)) ac|=PlaybackState.ACTION_SEEK_TO;
    ms.setPlaybackState(new PlaybackState.Builder().setActions(ac).setState(st,core.pos(),core.want?core.speed:0f).build()); if(core.want&&!ms.isActive()) ms.setActive(true); if(core.ready&&core.dur()!=metaDur) setMeta(); }
  int metaDur=-1;
  void setMeta(){ JSONObject o=t(core.idx); if(o==null) return; metaDur=core.dur(); long d=live(core.idx)?-1:metaDur>0?metaDur:o.optLong("dur")*1000; MediaMetadata.Builder b=new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,o.optString("t")).putString(MediaMetadata.METADATA_KEY_ARTIST,o.optString("ar")).putString(MediaMetadata.METADATA_KEY_ALBUM,o.optString("al")).putLong(MediaMetadata.METADATA_KEY_DURATION,d); if(art!=null) b.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART,art); ms.setMetadata(b.build()); }
  void meta(){ JSONObject o=t(core.idx); if(o==null) return; final String a=o.optString("art"); metaDur=-1; if(!a.equals(artKey)){ artKey=a; art=null; Net.pool.execute(new Runnable(){ public void run(){ final Bitmap b=Art.load(c,a); h.post(new Runnable(){ public void run(){ if(a.equals(artKey)){ art=b; setMeta(); PlayerService.refresh(Engine.this); } } }); } }); } setMeta(); }
  /** القائمة تتكتب بس لما تتغير، والمكان لوحده في ملف صغير، وكله بعيد عن المشغّل */
  void save(){ final List<JSONObject> l=q; final boolean full=savedQv!=qv; savedQv=qv; final int i=core.idx; final int p=live(i)?0:core.pos(); final JSONObject o=t(i), st=set;
    IO.execute(new Runnable(){ public void run(){ try{ if(full){ JSONArray a=new JSONArray(); for(JSONObject x:l) a.put(x); write("queue.json",new JSONObject().put("q",a).toString()); } write("pos.json",new JSONObject().put("i",i).put("id",o==null?"":o.optString("id")).put("pos",p).put("set",st==null?new JSONObject():st).toString()); }catch(Throwable e){} } }); }
  void write(String n,String s) throws IOException { File f=new File(c.getFilesDir(),n), t=new File(c.getFilesDir(),n+".tmp"); FileOutputStream o=new FileOutputStream(t); try{ o.write(s.getBytes("UTF-8")); } finally{ o.close(); } t.renameTo(f); }
  static final java.util.concurrent.ExecutorService REL=java.util.concurrent.Executors.newCachedThreadPool();
  static final java.util.concurrent.ExecutorService IO=java.util.concurrent.Executors.newSingleThreadExecutor();
}
