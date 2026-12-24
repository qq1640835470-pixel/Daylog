package life.xyy.daylog;
import android.app.*;
import android.app.job.*;
import android.content.*;
import android.os.*;
import android.webkit.*;
import org.json.*;
import java.util.*;
public class Main extends Activity {
 SharedPreferences p; WebView w; Handler h=new Handler(Looper.getMainLooper());
 Runnable send=()->new Thread(()->Sync.push(p)).start();
 public void onCreate(Bundle b){
  super.onCreate(b);p=getSharedPreferences("data",0);
  getWindow().setStatusBarColor(0xff123d36);
  w=new WebView(this);WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setBlockNetworkLoads(true);s.setAllowContentAccess(false);s.setAllowFileAccess(false);
  w.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest r){return true;}});
  w.setWebChromeClient(new WebChromeClient());w.addJavascriptInterface(new Bridge(),"Phone");setContentView(w);
  w.loadUrl("file:///android_asset/index.html");
  if(!p.getString("pair","").isEmpty())schedule();
 }
 void schedule(){
  JobScheduler j=getSystemService(JobScheduler.class);
  if(j.getPendingJob(42)==null)j.schedule(new JobInfo.Builder(42,new ComponentName(this,Sync.class)).setPersisted(true).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPeriodic(6*3600000L).build());
 }
 protected void onPause(){super.onPause();h.removeCallbacks(send);if(!p.getString("pair","").isEmpty())h.post(send);}
 public class Bridge {
  @JavascriptInterface public String load(){JSONObject o=new JSONObject();try{for(String k:p.getAll().keySet())if(k.startsWith("20"))o.put(k,new JSONObject(p.getString(k,"")));}catch(Exception e){}return o.toString();}
  @JavascriptInterface public boolean save(String k,String v){
   if(!k.matches("20[0-9]{2}-[0-9]{2}-[0-9]{2}")||v.length()>100000)return false;
   boolean ok;synchronized(Main.class){ok=p.edit().putString(k,v).putBoolean("d"+k,true).commit();}
   h.removeCallbacks(send);if(!p.getString("pair","").isEmpty())h.postDelayed(send,12000);return ok;
  }
  @JavascriptInterface public String state(){
   int n=0;for(String k:p.getAll().keySet())if(k.startsWith("d20"))n++;
   return (p.getString("pair","").isEmpty()?"未连接电脑":p.getString("status","等待连接"))+" · "+n+" 天待传";
  }
  @JavascriptInterface public void now(){h.removeCallbacks(send);h.post(send);}
  @JavascriptInterface public boolean pair(String a){
   if(a.isEmpty()){p.edit().remove("pair").remove("status").commit();getSystemService(JobScheduler.class).cancel(42);return true;}
   if(!a.matches("(10|192|172|100)([.][0-9]{1,3}){3}:[a-f0-9]{64}:[a-f0-9]{32}"))return false;
   SharedPreferences.Editor e=p.edit().putString("pair",a).putString("status","正在配对");
   for(String k:p.getAll().keySet())if(k.startsWith("20"))e.putBoolean("d"+k,true);
   e.putBoolean("test",true).commit();schedule();now();return true;
  }
 }
}
