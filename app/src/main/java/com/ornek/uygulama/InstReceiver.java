package com.ornek.uygulama;
import android.content.*;import android.content.pm.PackageInstaller;
public class InstReceiver extends BroadcastReceiver{
 @Override public void onReceive(Context c,Intent i){
  if(i.getIntExtra(PackageInstaller.EXTRA_STATUS,-1)==PackageInstaller.STATUS_PENDING_USER_ACTION){
   Intent a=i.getParcelableExtra(Intent.EXTRA_INTENT);
   if(a!=null){a.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);c.startActivity(a);}}}}
