package app.watar;
import java.io.*; import java.net.*; import java.util.concurrent.*;
final class Net {
  static final ExecutorService pool=Executors.newFixedThreadPool(5);
  static final String UA="Watar/1.0 (Android; personal music player)";
  static HttpURLConnection open(String url) throws IOException {
    URL u=new URL(url);
    for(int i=0;i<6;i++){ HttpURLConnection c=(HttpURLConnection)u.openConnection(); c.setConnectTimeout(12000); c.setReadTimeout(20000); c.setInstanceFollowRedirects(false); c.setRequestProperty("User-Agent",UA);
      int s=c.getResponseCode(); if(s>=300&&s<400&&c.getHeaderField("Location")!=null){ u=new URL(u,c.getHeaderField("Location")); c.disconnect(); continue; } return c; }
    throw new IOException("redirects");
  }
  static byte[] bytes(InputStream in,int max) throws IOException { ByteArrayOutputStream o=new ByteArrayOutputStream(); byte[] b=new byte[16384]; int n; try{ while((n=in.read(b))>0){ o.write(b,0,n); if(o.size()>max) throw new IOException("too big"); } } finally{ in.close(); } return o.toByteArray(); }
  static byte[] get(String url,int max) throws IOException { HttpURLConnection c=open(url); try{ if(c.getResponseCode()!=200) throw new IOException("HTTP "+c.getResponseCode()); return bytes(c.getInputStream(),max); } finally{ c.disconnect(); } }
  static String sha(byte[] d,String alg){ try{ byte[] h=java.security.MessageDigest.getInstance(alg).digest(d); StringBuilder s=new StringBuilder(); for(byte x:h) s.append(String.format("%02x",x&255)); return s.toString(); }catch(Exception e){ return ""; } }
}
