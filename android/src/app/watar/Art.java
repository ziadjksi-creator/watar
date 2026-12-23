package app.watar;
import android.content.*; import android.graphics.*; import android.media.MediaMetadataRetriever; import android.net.Uri; import android.os.Build; import android.provider.MediaStore; import android.util.*; import java.io.*;
final class Art {
  static final LruCache<String,Bitmap> cache=new LruCache<String,Bitmap>(12);
  static Bitmap local(Context c,long id,int size){
    Uri u=ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,id);
    if(Build.VERSION.SDK_INT>=29){ try{ return c.getContentResolver().loadThumbnail(u,new Size(size,size),null); }catch(Throwable e){} }
    MediaMetadataRetriever r=new MediaMetadataRetriever();
    try{ r.setDataSource(c,u); byte[] b=r.getEmbeddedPicture(); return b==null?null:decode(b,size); }catch(Throwable e){ return null; } finally{ try{ r.release(); }catch(Throwable e){} }
  }
  static Bitmap decode(byte[] b,int size){ BitmapFactory.Options o=new BitmapFactory.Options(); o.inJustDecodeBounds=true; BitmapFactory.decodeByteArray(b,0,b.length,o); int s=1; while(Math.min(o.outWidth,o.outHeight)/(s*2)>=size) s*=2; o=new BitmapFactory.Options(); o.inSampleSize=s; return BitmapFactory.decodeByteArray(b,0,b.length,o); }
  static Bitmap load(Context c,String art){
    if(art==null||art.length()==0) return null; Bitmap k=cache.get(art); if(k!=null) return k;
    try{ Bitmap b; if(art.startsWith("/art/")) b=local(c,Long.parseLong(art.substring(5)),512); else if(art.startsWith("https://")) b=decode(Net.get(art,8000000),512); else return null; if(b!=null) cache.put(art,b); return b; }catch(Throwable e){ return null; }
  }
}
