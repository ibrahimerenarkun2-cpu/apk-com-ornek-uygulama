package com.ornek.uygulama;
import android.app.Activity;import android.os.Bundle;import android.view.WindowManager;import android.webkit.*;import android.graphics.Color;import android.content.Intent;import android.net.Uri;import android.app.PendingIntent;import android.content.pm.PackageInstaller;import android.os.Build;import android.provider.Settings;import android.util.Base64;import java.io.OutputStream;
public class MainActivity extends Activity{
 WebView w;
 ValueCallback<Uri[]> fc;
 @Override protected void onCreate(Bundle b){super.onCreate(b);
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
  w.loadUrl("file:///android_asset/www/index.html");}
 @Override public void onBackPressed(){if(w.canGoBack())w.goBack();else super.onBackPressed();}
 @Override protected void onActivityResult(int q,int c,Intent d){
  if(q==1&&fc!=null){Uri[] r=null;
   if(c==RESULT_OK&&d!=null){if(d.getClipData()!=null){int n=d.getClipData().getItemCount();r=new Uri[n];for(int k=0;k<n;k++)r[k]=d.getClipData().getItemAt(k).getUri();}else if(d.getData()!=null)r=new Uri[]{d.getData()};}
   fc.onReceiveValue(r);fc=null;}
  super.onActivityResult(q,c,d);}
}
