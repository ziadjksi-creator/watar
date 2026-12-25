package app.watar;
import android.content.*; import java.io.*; import org.json.*;
/** التحديث التلقائي: ينزّل واجهة أحدث من موقع التطبيق، يتأكد من بصمتها، ويرجع للنسخة المدمجة لو فشلت. */
final class Updater {
  static final int SHELL=4; static final String BASE="https://ziadjksi-creator.github.io/watar/";
  static volatile boolean pending; static boolean running; static long lastCheck;
  static SharedPreferences sp(Context c){ return c.getSharedPreferences("ui",0); }
  static int bundled(Context c){ try{ return new JSONObject(new String(Net.bytes(c.getAssets().open("version.json"),100000),"UTF-8")).getInt("build"); }catch(Exception e){ return 0; } }
  static File file(Context c,int b){ return new File(c.getFilesDir(),"ui-"+b+".html"); }
  static int active(Context c){ int b=sp(c).getInt("build",0), a=bundled(c); return b>a&&file(c,b).exists()?b:a; }
  static InputStream page(Context c) throws IOException { int b=active(c); return b>bundled(c)?new FileInputStream(file(c,b)):c.getAssets().open("index.html"); }
  /** بيتنادى قبل كل فتح للصفحة: لو النسخة المنزّلة فتحت مرتين من غير ما تشتغل، نرجع للمدمجة */
  static void guard(Context c){ SharedPreferences s=sp(c); int b=active(c); if(b<=bundled(c)) return; int t=s.getInt("try"+b,0); if(t>=2){ s.edit().putInt("bad",b).remove("build").apply(); file(c,b).delete(); } else s.edit().putInt("try"+b,t+1).commit(); }
  static void booted(Context c){ int b=active(c); sp(c).edit().putInt("try"+b,0).apply(); pending=false; }
  static void check(final Context c,final boolean loud){
    synchronized(Updater.class){ if(running) return; running=true; } lastCheck=System.currentTimeMillis();
    Net.pool.execute(new Runnable(){ public void run(){ JSONObject r=new JSONObject(); try{
      JSONObject v=new JSONObject(new String(Net.get(BASE+"version.json?t="+System.currentTimeMillis(),100000),"UTF-8")); int b=v.getInt("build");
      r.put("name",v.optString("name")).put("notes",v.optJSONArray("notes")).put("build",b).put("loud",loud);
      if(v.optInt("shell",1)>SHELL) r.put("apk",v.optString("apk"));
      if(b>active(c)&&b!=sp(c).getInt("bad",0)&&v.optInt("minShell",1)<=SHELL){
        byte[] h=Net.get(BASE+"index.html?b="+b,12000000); if(!Net.sha(h,"SHA-256").equals(v.getString("sha256"))) throw new IOException("sha");
        File f=file(c,b), t=new File(f.getPath()+".part"); FileOutputStream o=new FileOutputStream(t); o.write(h); o.getFD().sync(); o.close(); if(!t.renameTo(f)) throw new IOException("rename");
        int oldB=sp(c).getInt("build",0); sp(c).edit().putInt("build",b).putInt("try"+b,0).commit(); if(oldB>0&&oldB!=b) file(c,oldB).delete(); pending=true; r.put("ready",true);
      } else r.put("ready",pending);
    }catch(Throwable e){ try{ r.put("err",String.valueOf(e.getMessage())).put("loud",loud); }catch(JSONException x){} } running=false; Bus.emit("update",r); } });
  }
}
