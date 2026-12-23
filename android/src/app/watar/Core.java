package app.watar;
/** منطق التشغيل (قائمة، تكرار، دمج، بدون فواصل) — Java خالصة عشان تتختبر من غير موبايل. */
final class Core {
  interface Deck { void start(float speed); void pause(); void seek(int ms); int pos(); int dur(); void vol(float v); void chain(Deck next); void release(); }
  interface Host { Deck open(int index); int size(); boolean live(int index); void changed(); void track(int idx); void heard(int idx, long ms); void failed(int idx); long now(); }
  static final int OFF=0, ALL=1, ONE=2;
  final Host h; Deck cur, next, old;
  volatile boolean want; boolean ready, nextReady, chained, nextFailed, sleepEnd;
  volatile int idx=-1; int nextIdx=-1, startPos, repeat=OFF, xf, errs; float speed=1f;
  long fadeAt, fadeLen, heard, last;
  Core(Host h){ this.h=h; }

  void load(int i, int pos, boolean play){
    if(i<0||i>=h.size()) return;
    flush(); endFade(); dropNext();
    if(cur!=null){ Deck c=cur; cur=null; c.release(); }
    idx=i; startPos=pos; want=play; ready=false; nextFailed=false;
    cur=h.open(i); h.track(i); h.changed();
  }
  void play(){
    if(cur==null){ if(idx>=0&&idx<h.size()) load(idx,startPos,true); return; }
    want=true; errs=0; if(ready) cur.start(speed); last=h.now(); h.changed();
  }
  void pause(){ want=false; endFade(); if(cur!=null&&ready) cur.pause(); h.changed(); }
  void toggle(){ if(want) pause(); else play(); }
  void seek(int ms){ endFade(); if(cur!=null&&ready) cur.seek(ms); else startPos=ms; dropNext(); h.changed(); }
  int after(){ int n=idx+1; if(n<h.size()) return n; return repeat==ALL&&h.size()>0?0:-1; }
  void next(){ errs=0; int n=idx+1<h.size()?idx+1:(h.size()>0?0:-1); if(n>=0) load(n,0,true); }
  void prev(){ errs=0; if(cur!=null&&ready&&cur.pos()>3000){ seek(0); return; } load(idx>0?idx-1:0,0,true); }
  void jump(int i){ errs=0; load(i,0,true); }
  /** القائمة اتغيرت والأغنية الحالية بقت في مكان جديد */
  void moved(int i){ idx=i; dropNext(); nextFailed=false; h.changed(); }
  void setRepeat(int r){ repeat=r; dropNext(); }
  void setXf(int ms){ xf=ms; dropNext(); }
  void setSpeed(float s){ speed=s; dropNext(); if(cur!=null&&ready&&want) cur.start(s); }
  void setSleepEnd(boolean b){ sleepEnd=b; dropNext(); }
  int pos(){ return cur!=null&&ready?Math.max(0,cur.pos()):startPos; }
  int dur(){ return cur!=null&&ready?Math.max(0,cur.dur()):0; }
  boolean fading(){ return old!=null; }

  void prepared(Deck d){
    if(d==cur){ ready=true; if(startPos>0) d.seek(startPos); startPos=0; if(want) d.start(speed); last=h.now(); h.changed(); }
    else if(d==next){ nextReady=true; if(xf==0&&cur!=null&&ready){ cur.chain(next); chained=true; } }
  }
  void completed(Deck d){
    if(d!=cur) return;
    flush();
    if(repeat==ONE&&!sleepEnd){ d.seek(0); d.start(speed); h.track(idx); return; }
    if(sleepEnd){ sleepEnd=false; int n=after(); finish(n<0?0:n); return; }
    if(next!=null&&nextReady){ promote(); return; }
    int n=after();
    if(n>=0) load(n,0,true); else finish(0);
  }
  private void finish(int to){ endFade(); dropNext(); if(cur!=null){ cur.release(); cur=null; } ready=false; want=false; startPos=0; idx=to; h.track(to); h.changed(); }
  private void promote(){
    endFade(); Deck o=cur; cur=next; idx=nextIdx; next=null; nextReady=false; chained=false; nextFailed=false; ready=true; startPos=0;
    cur.vol(1f); cur.start(speed); if(o!=null) o.release(); last=h.now(); h.track(idx); h.changed();
  }
  void error(Deck d){
    if(d==next){ next=null; nextReady=false; chained=false; nextFailed=true; d.release(); return; }
    if(d==old){ old=null; d.release(); return; }
    if(d!=cur) return;
    int bad=idx; boolean wasLive=h.live(bad); cur=null; ready=false; d.release(); errs++; h.failed(bad);
    int n=after();
    if(want&&!wasLive&&errs<=3&&n>=0&&n!=bad){ load(n,0,true); }
    else { want=false; endFade(); dropNext(); h.changed(); }
  }
  /** بيتنادى كل ربع ثانية (وأسرع وقت الدمج) */
  void tick(){
    long now=h.now();
    if(want&&ready&&cur!=null){ long dt=now-last; if(dt>0&&dt<3000) heard+=dt; if(heard>5000) errs=0; }
    last=now;
    if(old!=null){ float p=fadeLen<=0?1f:Math.min(1f,(now-fadeAt)/(float)fadeLen);
      if(p>=1f) endFade(); else { old.vol((float)Math.cos(p*Math.PI/2)); cur.vol((float)Math.sin(p*Math.PI/2)); } }
    if(!want||!ready||cur==null||h.live(idx)||repeat==ONE||sleepEnd) return;
    int du=cur.dur(); if(du<=0) return; int rem=(int)((du-cur.pos())/Math.max(.25f,speed));
    if(next==null&&!nextFailed&&rem<20000+xf){ int n=after(); if(n>=0&&!h.live(n)){ nextIdx=n; nextReady=false; chained=false; next=h.open(n); } }
    if(xf>0&&old==null&&next!=null&&nextReady&&rem<=xf&&rem>300&&du>2*xf){
      flush(); old=cur; cur=next; idx=nextIdx; next=null; nextReady=false; nextFailed=false;
      fadeAt=now; fadeLen=rem; cur.vol(0f); cur.start(speed); h.track(idx); h.changed();
    }
  }
  void endFade(){ if(old!=null){ Deck o=old; old=null; o.release(); if(cur!=null) cur.vol(1f); } }
  void dropNext(){ if(next!=null){ if(chained&&cur!=null) cur.chain(null); Deck n=next; next=null; n.release(); } nextReady=false; chained=false; }
  void flush(){ if(heard>0&&idx>=0) h.heard(idx,heard); heard=0; }
  void stop(){ flush(); startPos=pos(); endFade(); dropNext(); if(cur!=null){ cur.release(); cur=null; } ready=false; want=false; h.changed(); }
}
