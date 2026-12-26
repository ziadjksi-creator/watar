package app.watar;
import android.app.*; import android.content.*; import android.content.pm.ServiceInfo; import android.graphics.Bitmap; import android.graphics.drawable.Icon; import android.os.*; import org.json.*;
public class PlayerService extends Service {
  static volatile PlayerService S; static final String CH="play";
  static volatile long asked; private String shown=""; private Bitmap shownArt;
  /** بيتنادى من خط المشغّل. بنجمّع الطلبات القريبة في إشعار واحد */
  static final Runnable SHOW=new Runnable(){ public void run(){ PlayerService s=S; if(s!=null) s.show(false); } };
  static void refresh(Engine e){ if(S!=null){ e.h.removeCallbacks(SHOW); e.h.postDelayed(SHOW,70); } else if(e.core.want&&SystemClock.elapsedRealtime()-asked>1500){ asked=SystemClock.elapsedRealtime(); try{ e.c.startForegroundService(new Intent(e.c,PlayerService.class)); }catch(Throwable x){} } }
  public IBinder onBind(Intent i){ return null; }
  public void onCreate(){ super.onCreate(); S=this; NotificationChannel n=new NotificationChannel(CH,"المشغّل",NotificationManager.IMPORTANCE_LOW); n.setShowBadge(false); getSystemService(NotificationManager.class).createNotificationChannel(n); }
  public int onStartCommand(Intent i,int f,int id){ show(true); final Engine e=Engine.get(this); final String a=i==null?null:i.getAction(); if(a!=null){ final boolean cl="close".equals(a); e.run(a,new Runnable(){ public void run(){ if(cl) e.pause(); else e.cmd(a,0); } }); if(cl){ S=null; stopForeground(true); stopSelf(); } } return START_NOT_STICKY; }
  public void onTaskRemoved(Intent i){ if(!Engine.get(this).core.want){ stopForeground(true); stopSelf(); } }
  public void onDestroy(){ S=null; asked=0; final Engine e=Engine.get(this); e.run("save",new Runnable(){ public void run(){ e.save(); } }); super.onDestroy(); }
  Notification.Action act(int ic,String t,String a){ Intent i=new Intent(this,PlayerService.class).setAction(a); return new Notification.Action.Builder(Icon.createWithResource(this,ic),t,PendingIntent.getForegroundService(this,a.hashCode(),i,PendingIntent.FLAG_IMMUTABLE)).build(); }
  synchronized void show(boolean force){ Engine e=Engine.get(this); JSONObject o=e.t(e.core.idx); if(o==null) o=new JSONObject(); boolean p=e.core.want; Bitmap art=e.art; String k=o.optString("id")+p+o.optString("t"); if(!force&&k.equals(shown)&&art==shownArt) return; shown=k; shownArt=art;
    Notification.Builder b=new Notification.Builder(this,CH).setSmallIcon(R.drawable.ic_note).setContentTitle(o.optString("t","وتر")).setContentText(o.optString("ar")).setLargeIcon(art).setVisibility(Notification.VISIBILITY_PUBLIC).setOngoing(p).setShowWhen(false).setCategory(Notification.CATEGORY_TRANSPORT)
      .setContentIntent(PendingIntent.getActivity(this,2,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE)).setDeleteIntent(PendingIntent.getService(this,3,new Intent(this,PlayerService.class).setAction("close"),PendingIntent.FLAG_IMMUTABLE))
      .addAction(act(R.drawable.ic_prev,"السابق","prev")).addAction(p?act(R.drawable.ic_pause,"إيقاف","pause"):act(R.drawable.ic_play,"تشغيل","play")).addAction(act(R.drawable.ic_next,"التالي","next"))
      .setStyle(new Notification.MediaStyle().setMediaSession(e.ms.getSessionToken()).setShowActionsInCompactView(0,1,2));
    try{ if(Build.VERSION.SDK_INT>=29) startForeground(7,b.build(),ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK); else startForeground(7,b.build()); }catch(Throwable x){ try{ getSystemService(NotificationManager.class).notify(7,b.build()); }catch(Throwable y){} }
  }
}
