package com.vaymettime.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;

public class ScheduleStore {
    public static final String[] DAYS={"Понедельник","Вторник","Среда","Четверг","Пятница","Суббота","Воскресенье"};
    static SharedPreferences p(Context c){ return c.getSharedPreferences("vaymettime",0); }
    public static void saveDay(Context c,int day,List<Lesson> lessons){
        JSONArray a=new JSONArray();
        try { for(Lesson l:lessons){ JSONObject o=new JSONObject(); o.put("s",l.start);o.put("e",l.end);o.put("n",l.subject);o.put("r",l.room);a.put(o);} } catch(Exception ignored){}
        p(c).edit().putString("day_"+day,a.toString()).apply();
    }
    public static List<Lesson> getDay(Context c,int day){
        List<Lesson> out=new ArrayList<>();
        try { JSONArray a=new JSONArray(p(c).getString("day_"+day,"[]")); for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);out.add(new Lesson(o.optString("s"),o.optString("e"),o.optString("n"),o.optString("r")));} }catch(Exception ignored){}
        Collections.sort(out,(x,y)->x.start.compareTo(y.start)); return out;
    }
    public static void saveReminder(Context c,String key,String value){p(c).edit().putString(key,value).apply();}
    public static String reminder(Context c,String key,String def){return p(c).getString(key,def);}
    public static int today(){ Calendar c=Calendar.getInstance(); int d=c.get(Calendar.DAY_OF_WEEK); return (d+5)%7; }
    public static String nextLesson(Context c){
        Calendar now=Calendar.getInstance(); int day=today(); String hm=String.format(Locale.US,"%02d:%02d",now.get(Calendar.HOUR_OF_DAY),now.get(Calendar.MINUTE));
        List<Lesson> ls=getDay(c,day);
        for(Lesson l:ls) if(l.start.compareTo(hm)>0) return l.subject+"|"+l.start+"|"+l.room+"|"+l.end;
        for(int k=1;k<=7;k++){List<Lesson> n=getDay(c,(day+k)%7);if(!n.isEmpty()){Lesson l=n.get(0);return l.subject+"|"+l.start+"|"+l.room+"|"+l.end;}}
        return "";
    }
    public static String allToday(Context c){
        List<Lesson> ls=getDay(c,today()); StringBuilder b=new StringBuilder();
        for(Lesson l:ls){if(b.length()>0)b.append("\n");b.append(l.start).append("  ").append(l.subject);if(!l.room.isEmpty())b.append(" · каб. ").append(l.room);}
        return b.length()==0?"На сегодня уроки не добавлены":b.toString();
    }
}
