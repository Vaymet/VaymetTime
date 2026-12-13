package com.vaymettime.app;
import android.app.*;import android.content.*;import android.os.Build;import java.util.*;
public class ReminderScheduler {
 public static void scheduleAll(Context c){
  AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
  String[] keys={"wake","ready","leave"};String[] titles={"Пора просыпаться","Пора начинать собираться","Пора выходить из дома"};
  for(int x=0;x<keys.length;x++){Intent i=new Intent(c,ReminderReceiver.class);i.putExtra("title",titles[x]);PendingIntent pi=PendingIntent.getBroadcast(c,100+x,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);am.cancel(pi);String t=ScheduleStore.reminder(c,keys[x],"");if(t.isEmpty())continue;String[] p=t.split(":");Calendar cal=Calendar.getInstance();cal.set(Calendar.HOUR_OF_DAY,Integer.parseInt(p[0]));cal.set(Calendar.MINUTE,Integer.parseInt(p[1]));cal.set(Calendar.SECOND,0);cal.set(Calendar.MILLISECOND,0);if(cal.getTimeInMillis()<=System.currentTimeMillis())cal.add(Calendar.DAY_OF_YEAR,1);
   if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()) {am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),pi);}
   else if(Build.VERSION.SDK_INT>=23)am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),pi);else am.setExact(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),pi);
  }
 }
}
