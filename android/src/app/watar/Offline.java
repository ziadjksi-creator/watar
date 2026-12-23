package app.watar;
import android.content.Context; import java.io.*; import java.net.HttpURLConnection; import java.util.*; import java.util.concurrent.ConcurrentHashMap; import org.json.*;
/** حفظ المقاطع المسموح بتنزيلها للاستماع من غير نت */
final class Offline {
  static final Map<String,Boolean> busy=new ConcurrentHashMap<String,Boolean>();
  static File dir(Context c){ File d=c.getExternalFilesDir("offline"); if(d==null) d=new File(c.getFilesDir(),"offline"); d.mkdirs(); return d; }
  static File file(Context c,String id){ return new File(dir(c),Net.sha(id.getBytes(),"SHA-1")+".audio"); }
  static void get(final Context c,final String id,final String url){
    if(busy.putIfAbsent(id,true)!=null) return;
    Net.pool.execute(new Runnable(){ public void run(){ File f=file(c,id), t=new File(f.getPath()+".part"); try{
      HttpURLConnection h=Net.open(url); if(h.getResponseCode()!=200) throw new IOException("HTTP "+h.getResponseCode());
      long len=h.getContentLengthLong(), got=0, at=0; InputStream in=h.getInputStream(); OutputStream o=new FileOutputStream(t); byte[] b=new byte[32768]; int n;
      try{ while((n=in.read(b))>0){ if(!busy.containsKey(id)) throw new IOException("cancel"); o.write(b,0,n); got+=n; long now=System.currentTimeMillis(); if(now-at>400){ at=now; say(id,len>0?(int)(got*100/len):0,false,null); } } } finally{ o.close(); in.close(); h.disconnect(); }
      if(got<20000||(len>0&&got!=len)) throw new IOException("incomplete"); if(!t.renameTo(f)) throw new IOException("rename"); say(id,100,true,null);
    }catch(Throwable e){ t.delete(); say(id,0,false,String.valueOf(e.getMessage())); } finally{ busy.remove(id); } } });
  }
  static void del(Context c,String id){ busy.remove(id); file(c,id).delete(); }
  static void say(String id,int p,boolean done,String err){ try{ Bus.emit("dl",new JSONObject().put("id",id).put("p",p).put("done",done).put("err",err==null?JSONObject.NULL:err)); }catch(JSONException e){} }
}
