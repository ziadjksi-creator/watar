package app.watar;
import android.os.*; import android.webkit.WebView; import org.json.*;
final class Bus {
  static WebView web; static final Handler ui=new Handler(Looper.getMainLooper());
  static void emit(final String ev, final Object json){ ui.post(new Runnable(){ public void run(){ if(web!=null) web.evaluateJavascript("window.__n&&__n("+JSONObject.quote(ev)+","+(json==null?"null":json.toString())+")",null); } }); }
}
