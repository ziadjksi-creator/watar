package app.watar;
import android.os.*; import java.util.*;
/** بيسجّل أي وقفة على خط الشاشة أطول من نص ثانية */
final class Slow {
  static final LinkedList<String> log=new LinkedList<String>(); static boolean on; static volatile long beat; static volatile boolean fg;
  static synchronized void add(String s){ log.addFirst(new java.text.SimpleDateFormat("HH:mm:ss",Locale.US).format(new Date())+" "+s); while(log.size()>40) log.removeLast(); }
  static synchronized String text(){ StringBuilder b=new StringBuilder(); for(String s:log) b.append(s).append('\n'); return b.length()==0?"مفيش وقفات":b.toString(); }
  static synchronized void start(){ if(on) return; on=true; final Handler h=new Handler(Looper.getMainLooper()); Thread t=new Thread("watar-watch"){ public void run(){ while(true){ try{ if(!fg){ sleep(1000); continue; } final long s=SystemClock.uptimeMillis(); beat=0; h.post(new Runnable(){ public void run(){ beat=SystemClock.uptimeMillis(); } }); String where=null; while(beat==0&&SystemClock.uptimeMillis()-s<20000){ sleep(50); if(where==null&&beat==0&&SystemClock.uptimeMillis()-s>400){ StringBuilder b=new StringBuilder(); int n=0; for(StackTraceElement x:Looper.getMainLooper().getThread().getStackTrace()){ if(n++>7) break; b.append(' ').append(x.getClassName().replaceAll(".*\\.","")).append('.').append(x.getMethodName()); } where=b.toString(); } } long d=(beat==0?SystemClock.uptimeMillis():beat)-s; if(d>500&&fg) add("شاشة "+d+"ms"+where); sleep(400); }catch(InterruptedException e){ return; } } } }; t.setDaemon(true); t.start(); }
}
