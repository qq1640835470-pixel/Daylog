package life.xyy.daylog;
import android.app.job.*;
import android.content.*;
import javax.net.ssl.*;
import java.security.cert.*;
import java.security.MessageDigest;
import java.net.*;
import java.util.*;
import java.io.*;
public class Sync extends JobService {
 public boolean onStartJob(JobParameters j){ new Thread(()->jobFinished(j,!push(getSharedPreferences("data",0)))).start();return true;}
 public boolean onStopJob(JobParameters j){return true;}
 static synchronized boolean push(SharedPreferences p){
  String pair=p.getString("pair","");if(pair.isEmpty())return true;
  try{
   String[] a=pair.split(":");boolean test=p.getBoolean("test",false);List<String> keys=new ArrayList<>();
   if(test)keys.add("ping");
   for(String k:p.getAll().keySet())if(k.startsWith("d20"))keys.add(k.substring(1));
   if(keys.isEmpty())return true;
   p.edit().putString("status","同步中").apply();
   SSLContext sc=SSLContext.getInstance("TLS");
   sc.init(null,new TrustManager[]{new X509TrustManager(){
    public X509Certificate[] getAcceptedIssuers(){return new X509Certificate[0];}
    public void checkClientTrusted(X509Certificate[] c,String s)throws CertificateException{throw new CertificateException();}
    public void checkServerTrusted(X509Certificate[] c,String s)throws CertificateException{
     try{StringBuilder hex=new StringBuilder();for(byte b:MessageDigest.getInstance("SHA-256").digest(c[0].getEncoded()))hex.append(String.format(Locale.ROOT,"%02x",b&255));if(!hex.toString().equals(a[1]))throw new CertificateException();}catch(Exception e){throw new CertificateException(e);}
    }
   }},null);
   for(String k:keys){
    if(!pair.equals(p.getString("pair","")))return true;
    String v=p.getString(k,"{}");byte[] b=v.getBytes("UTF-8");
    try(SSLSocket socket=(SSLSocket)sc.getSocketFactory().createSocket()){
     socket.connect(new InetSocketAddress(a[0],43672),5000);socket.setSoTimeout(8000);socket.startHandshake();
     OutputStream o=socket.getOutputStream();
     o.write(("POST /"+k+" HTTP/1.1\r\nHost: "+a[0]+"\r\nAuthorization: Bearer "+a[2]+"\r\nContent-Length: "+b.length+"\r\nConnection: close\r\n\r\n").getBytes("UTF-8"));o.write(b);o.flush();
     String line=new BufferedReader(new InputStreamReader(socket.getInputStream())).readLine();
     if(line==null||!line.contains(" 204 "))throw new IOException();
    }
    if(pair.equals(p.getString("pair",""))){
     if(k.equals("ping"))p.edit().remove("test").commit();
     else synchronized(Main.class){if(v.equals(p.getString(k,"")))p.edit().remove("d"+k).commit();}
    }
   }
   p.edit().putString("status","电脑已接收 "+new java.text.SimpleDateFormat("MM-dd HH:mm",Locale.CHINA).format(new Date())).commit();return true;
  }catch(Exception ex){p.edit().putString("status","连接失败，检查网络与配对码").commit();return false;}
 }
}
