package com.vaymettime.app;
import android.app.*;import android.content.*;import android.os.Build;
public class ReminderReceiver extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){
  String title=i.getStringExtra("title");if(title==null)title="Напоминание";
  NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
  if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("vaymettime_reminders","Напоминания VaymetTime",NotificationManager.IMPORTANCE_HIGH));
  Intent open=new Intent(c,MainActivity.class);PendingIntent pi=PendingIntent.getActivity(c,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"vaymettime_reminders"):new Notification.Builder(c);
  b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("VaymetTime").setContentText(title).setAutoCancel(true).setContentIntent(pi);
  nm.notify((int)(System.currentTimeMillis()%100000),b.build());
  ReminderScheduler.scheduleAll(c);
  WidgetUpdater.update(c);
 }
}
