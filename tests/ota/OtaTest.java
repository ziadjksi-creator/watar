package app.watar; import java.io.*; import java.nio.file.*;
public class OtaTest { static int f=0; static void ok(boolean b,String m){ System.out.println((b?"ok   ":"FAIL ")+m); if(!b) f++; }
 static void srv(int b,String html,String sha) throws Exception { Files.write(Paths.get("/tmp/ota/srv/index.html"),html.getBytes("UTF-8")); Files.write(Paths.get("/tmp/ota/srv/version.json"),("{\"build\":"+b+",\"name\":\"n"+b+"\",\"notes\":[],\"shell\":1,\"minShell\":1,\"sha256\":\""+(sha==null?Net.sha(html.getBytes("UTF-8"),"SHA-256"):sha)+"\"}").getBytes()); }
 static String chk(android.content.Context c) throws Exception { Bus.last=null; Updater.check(c,false); for(int i=0;i<200&&Bus.last==null;i++) Thread.sleep(25); return Bus.last; }
 static String page(android.content.Context c) throws Exception { return new String(Net.bytes(Updater.page(c),9999999),"UTF-8"); }
 public static void main(String[] a) throws Exception { android.content.Context c=new android.content.Context();
  srv(1,"x",null); chk(c); ok(page(c).equals("BUNDLED")&&!Updater.pending,"same build: nothing downloaded");
  srv(2,"نسخة ٢",null); chk(c); ok(Updater.pending&&page(c).equals("نسخة ٢"),"new build downloads and opens by itself"); Updater.guard(c); Updater.booted(c); ok(Updater.active(c)==2,"stays after restart");
  srv(3,"مقطوع","00"); String r=chk(c); ok(page(c).equals("نسخة ٢")&&r.contains("err"),"corrupt download refused, old version kept");
  srv(4,"معطوبة",null); chk(c); ok(Updater.active(c)==4,"build 4 in"); Updater.guard(c); Updater.guard(c); Updater.guard(c); ok(page(c).equals("BUNDLED"),"version that never starts is rolled back"); chk(c); ok(Updater.active(c)==1,"bad version not downloaded again");
  srv(5,"سليمة",null); chk(c); ok(page(c).equals("سليمة"),"next fixed version arrives"); Updater.guard(c); Updater.booted(c);
  Files.delete(Paths.get("/tmp/ota/srv/version.json")); r=chk(c); ok(r.contains("err")&&page(c).equals("سليمة"),"server down: app keeps working");
  System.out.println(f==0?"ALL PASS":"FAILED"); System.exit(f); } }
