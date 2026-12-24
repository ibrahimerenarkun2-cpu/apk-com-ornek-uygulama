package com.ornek.uygulama;
import android.app.Activity;import android.os.Bundle;import android.view.WindowManager;import android.webkit.*;import android.graphics.Color;import android.content.Intent;import android.net.Uri;import android.app.PendingIntent;import android.content.pm.PackageInstaller;import android.os.Build;import android.provider.Settings;import android.util.Base64;import java.io.OutputStream;
public class MainActivity extends Activity{
 WebView w;
 ValueCallback<Uri[]> fc;
 @Override protected void onCreate(Bundle b){super.onCreate(b);
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
  getWindow().setStatusBarColor(Color.parseColor("#000000"));
  w=new WebView(this);setContentView(w);
  WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(true);s.setAllowContentAccess(false);s.setAllowFileAccessFromFileURLs(false);s.setAllowUniversalAccessFromFileURLs(false);
  w.setWebViewClient(new WebViewClient());w.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){
    if(fc!=null)fc.onReceiveValue(null);fc=cb;
    Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");
    if(p.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE)i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);
    try{startActivityForResult(Intent.createChooser(i,null),1);}catch(Exception e){fc=null;return false;}
    return true;}
   @Override public void onPermissionRequest(PermissionRequest r){r.deny();}
  });
  w.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest rq){if("file".equals(rq.getUrl().getScheme()))return false;try{startActivity(new Intent(Intent.ACTION_VIEW,rq.getUrl()));}catch(Exception e){}return true;}});
  w.addJavascriptInterface(new Br(),"AndroidApp");
  w.loadUrl("file:///android_asset/www/index.html");}
 @Override public void onBackPressed(){if(w.canGoBack())w.goBack();else super.onBackPressed();}
 @Override protected void onActivityResult(int q,int c,Intent d){
  if(q==1&&fc!=null){Uri[] r=null;
   if(c==RESULT_OK&&d!=null){if(d.getClipData()!=null){int n=d.getClipData().getItemCount();r=new Uri[n];for(int k=0;k<n;k++)r[k]=d.getClipData().getItemAt(k).getUri();}else if(d.getData()!=null)r=new Uri[]{d.getData()};}
   fc.onReceiveValue(r);fc=null;}
  super.onActivityResult(q,c,d);}

 class Br{
  OutputStream os;PackageInstaller.Session ss;int sid;
  @JavascriptInterface public boolean canInstall(){return Build.VERSION.SDK_INT<26||getPackageManager().canRequestPackageInstalls();}
  @JavascriptInterface public void allow(){try{Intent i=new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName()));i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);}catch(Exception e){}}
  @JavascriptInterface public String begin(){try{PackageInstaller pi=getPackageManager().getPackageInstaller();sid=pi.createSession(new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL));ss=pi.openSession(sid);os=ss.openWrite("a.apk",0,-1);return "";}catch(Exception e){return String.valueOf(e);}}
  @JavascriptInterface public String chunk(String b){try{os.write(Base64.decode(b,Base64.DEFAULT));return "";}catch(Exception e){return String.valueOf(e);}}
  @JavascriptInterface public String finish(){try{ss.fsync(os);os.close();Intent i=new Intent(MainActivity.this,InstReceiver.class);int f=Build.VERSION.SDK_INT>=31?(PendingIntent.FLAG_MUTABLE|PendingIntent.FLAG_UPDATE_CURRENT):PendingIntent.FLAG_UPDATE_CURRENT;PendingIntent pe=PendingIntent.getBroadcast(MainActivity.this,sid,i,f);ss.commit(pe.getIntentSender());return "";}catch(Exception e){return String.valueOf(e);}}
 }
}
