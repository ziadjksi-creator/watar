package app.watar;
import android.os.*; import android.webkit.WebView; import org.json.*;
final class Bus {
  static volatile WebView web; static final Handler ui=new Handler(Looper.getMainLooper());
  /** النص بيتجهز على خط اللي بينادي، والشاشة عليها التسليم بس */
  static void emit(final String ev, final Object json){ if(web==null) return; final String s="window.__n&&__n("+JSONObject.quote(ev)+","+(json==null?"null":json.toString())+")"; ui.post(new Runnable(){ public void run(){ WebView w=web; if(w!=null) w.evaluateJavascript(s,null); } }); }
}
