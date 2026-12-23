package app.watar;
import android.content.Context; import java.io.*; import java.net.HttpURLConnection; import java.util.*; import java.util.concurrent.ConcurrentHashMap; import org.json.*;
/** حفظ المقاطع المسموح بتنزيلها للاستماع من غير نت */
final class Offline {
  static final ConcurrentHashMap<String,Object> busy=new ConcurrentHashMap<String,Object>();
  static File dir(Context c){ File d=c.getExternalFilesDir("offline"); if(d==null) d=new File(c.getFilesDir(),"offline"); d.mkdirs(); return d; }
  static File file(Context c,String id){ return new File(dir(c),Net.sha(id.getBytes(),"SHA-1")+".audio"); }
  static void get(final Context c,final String id,final String url){
    final Object tk=new Object(); if(busy.putIfAbsent(id,tk)!=null) return;
    Net.pool.execute(new Runnable(){ public void run(){ File f=file(c,id), t=new File(f.getPath()+"."+System.nanoTime()+".part"); try{
      HttpURLConnection h=Net.open(url); if(h.getResponseCode()!=200) throw new IOException("HTTP "+h.getResponseCode());
      long len=h.getContentLengthLong(), got=0, at=0; InputStream in=h.getInputStream(); OutputStream o=new FileOutputStream(t); byte[] b=new byte[32768]; int n;
      try{ while((n=in.read(b))>0){ if(busy.get(id)!=tk) throw new IOException("cancel"); o.write(b,0,n); got+=n; long now=System.currentTimeMillis(); if(now-at>400){ at=now; say(id,len>0?(int)(got*100/len):0,false,null); } } } finally{ o.close(); in.close(); h.disconnect(); }
      if(got<20000||(len>0&&got!=len)) throw new IOException("incomplete"); if(busy.get(id)!=tk) throw new IOException("cancel"); if(!t.renameTo(f)) throw new IOException("rename"); say(id,100,true,null);
    }catch(Throwable e){ t.delete(); if(busy.get(id)==tk) say(id,0,false,String.valueOf(e.getMessage())); } finally{ busy.remove(id,tk); } } });
  }
  /** نسخة كملف عادي في Music/Watar تشوفها كل البرامج (أندرويد 10+) */
  static void export(final Context c,final String id,final String title,final String artist){ Net.pool.execute(new Runnable(){ public void run(){ android.net.Uri u=null; android.content.ContentResolver r=c.getContentResolver(); try{
      if(android.os.Build.VERSION.SDK_INT<29) throw new IOException("old"); File f=file(c,id); if(!f.exists()) throw new IOException("missing");
      byte[] h=new byte[12]; InputStream p=new FileInputStream(f); int k=p.read(h); p.close(); String[] m=kind(h);
      String n=(artist.length()>0?artist+" - ":"")+title; n=n.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]"," ").replaceAll("\\s+"," ").trim(); if(n.length()>90) n=n.substring(0,90).trim(); if(n.length()==0) n="Watar";
      android.content.ContentValues v=new android.content.ContentValues(); v.put("_display_name",n+m[0]); v.put("mime_type",m[1]); v.put("relative_path","Music/Watar"); v.put("is_pending",1);
      u=r.insert(android.provider.MediaStore.Audio.Media.getContentUri("external_primary"),v); InputStream in=new FileInputStream(f); OutputStream o=r.openOutputStream(u); byte[] b=new byte[65536]; int x; try{ while((x=in.read(b))>0) o.write(b,0,x); } finally{ o.close(); in.close(); }
      v.clear(); v.put("is_pending",0); r.update(u,v,null,null); Bus.emit("exported",new JSONObject().put("id",id));
    }catch(Throwable e){ try{ if(u!=null) r.delete(u,null,null); }catch(Throwable y){} try{ Bus.emit("exported",new JSONObject().put("id",id).put("err",String.valueOf(e.getMessage()))); }catch(JSONException y){} } } }); }
  static String[] kind(byte[] h){ String s; try{ s=new String(h,"ISO-8859-1"); }catch(Exception e){ s=""; } if(s.startsWith("OggS")) return new String[]{".ogg","audio/ogg"}; if(s.startsWith("fLaC")) return new String[]{".flac","audio/flac"}; if(s.startsWith("RIFF")) return new String[]{".wav","audio/x-wav"}; if(s.length()>8&&s.substring(4,8).equals("ftyp")) return new String[]{".m4a","audio/mp4"}; if((h[0]&255)==255&&(h[1]&0xF6)==0xF0) return new String[]{".aac","audio/aac"}; return new String[]{".mp3","audio/mpeg"}; }
  static void del(Context c,String id){ busy.remove(id); file(c,id).delete(); }
  static void say(String id,int p,boolean done,String err){ try{ Bus.emit("dl",new JSONObject().put("id",id).put("p",p).put("done",done).put("err",err==null?JSONObject.NULL:err)); }catch(JSONException e){} }
}
