package com.vaymettime.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.widget.RemoteViews;
import java.io.InputStream;

public class WidgetUpdater {
 public static void update(Context c){
  AppWidgetManager m=AppWidgetManager.getInstance(c);
  updateType(c,m,SmallWidgetProvider.class,true);updateType(c,m,LargeWidgetProvider.class,false);
 }
 static void updateType(Context c,AppWidgetManager m,Class<?> cls,boolean small){
  android.content.ComponentName cn=new android.content.ComponentName(c,cls);int[] ids=m.getAppWidgetIds(cn);
  for(int id:ids){
   RemoteViews v=new RemoteViews(c.getPackageName(),small?R.layout.widget_small:R.layout.widget_large);String n=ScheduleStore.nextLesson(c);
   if(small){if(n.isEmpty()){v.setTextViewText(R.id.w_subject,"Нет уроков");v.setTextViewText(R.id.w_time,"");v.setTextViewText(R.id.w_room,"Открой VaymetTime");}
   else{String[] a=n.split("\\|",-1);v.setTextViewText(R.id.w_subject,a[0]);v.setTextViewText(R.id.w_time,a[1]);v.setTextViewText(R.id.w_room,(a[2].isEmpty()?"": "Кабинет "+a[2])+" · "+a[3]);}}
   else{if(n.isEmpty()){v.setTextViewText(R.id.l_next,"Сегодня занятий больше нет");v.setTextViewText(R.id.l_time,"");}
   else{String[] a=n.split("\\|",-1);v.setTextViewText(R.id.l_next,"Следующий урок: "+a[0]);v.setTextViewText(R.id.l_time,a[1]+" · "+(a[2].isEmpty()?"кабинет не указан":"каб. "+a[2]));}v.setTextViewText(R.id.l_list,ScheduleStore.allToday(c));}
   int widthDp=180, heightDp=180;
   try {
    android.os.Bundle options=m.getAppWidgetOptions(id);
    widthDp=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,180);
    heightDp=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,180);
   } catch(Exception ignored) {}
   float density=c.getResources().getDisplayMetrics().density;
   int bitmapWidth=Math.max(1,(int)(widthDp*density));
   int bitmapHeight=Math.max(1,(int)(heightDp*density));
   Bitmap background=createBackground(c,bitmapWidth,bitmapHeight);
   v.setImageViewBitmap(R.id.widget_background,background);
   v.setViewVisibility(R.id.widget_background,android.view.View.VISIBLE);
   int p=(int)(WidgetStyle.padding(c)*c.getResources().getDisplayMetrics().density);
   v.setViewPadding(R.id.widget_surface,p,p,p,p);
   Intent i=new Intent(c,MainActivity.class);PendingIntent pi=PendingIntent.getActivity(c,0,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);v.setOnClickPendingIntent(R.id.widget_root,pi);m.updateAppWidget(id,v);
  }
 }
 static Bitmap createBackground(Context c,int width,int height){
  Bitmap out=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(out);float radius=Math.max(0f,Math.min(WidgetStyle.radius(c)*2f,Math.min(width,height)/2f));
  Path clip=new Path();RectF bounds=new RectF(0,0,width,height);clip.addRoundRect(bounds,radius,radius,Path.Direction.CW);canvas.save();canvas.clipPath(clip);
  Bitmap photo=null;String uri=WidgetStyle.photo(c);
  if(uri!=null&&!uri.isEmpty())photo=loadPhoto(c,Uri.parse(uri));
  if(photo!=null){
   Bitmap source=photo;
   if(WidgetStyle.GLASS_FROSTED.equals(WidgetStyle.glass(c)))source=softBlur(photo,70);
   drawCrop(canvas,source,width,height);
   if(source!=photo)source.recycle();
  } else {Paint base=new Paint(Paint.ANTI_ALIAS_FLAG);base.setColor(Color.argb(WidgetStyle.opacity(c)*255/100,Color.red(WidgetStyle.color(c)),Color.green(WidgetStyle.color(c)),Color.blue(WidgetStyle.color(c))));canvas.drawRect(0,0,width,height,base);}
  int alpha=WidgetStyle.opacity(c)*255/100;Paint tint=new Paint(Paint.ANTI_ALIAS_FLAG);int color=WidgetStyle.color(c);
  if(WidgetStyle.GLASS_FROSTED.equals(WidgetStyle.glass(c))){tint.setColor(Color.argb(photo==null?0:Math.min(235,Math.max(105,alpha+65)),Color.red(color),Color.green(color),Color.blue(color)));canvas.drawRect(0,0,width,height,tint);Paint veil=new Paint(Paint.ANTI_ALIAS_FLAG);veil.setColor(Color.argb(28,255,255,255));canvas.drawRect(0,0,width,height,veil);}
  else {tint.setColor(Color.argb(photo==null?0:Math.min(220,alpha),Color.red(color),Color.green(color),Color.blue(color)));canvas.drawRect(0,0,width,height,tint);Paint shine=new Paint(Paint.ANTI_ALIAS_FLAG);shine.setShader(new LinearGradient(0,0,width,height, new int[]{0x55FFFFFF,0x08FFFFFF,0x00FFFFFF},null,Shader.TileMode.CLAMP));canvas.drawRect(0,0,width,height,shine);}
  Paint edge=new Paint(Paint.ANTI_ALIAS_FLAG);edge.setStyle(Paint.Style.STROKE);edge.setStrokeWidth(2);edge.setColor(WidgetStyle.GLASS_FROSTED.equals(WidgetStyle.glass(c))?0x66FFFFFF:0x88FFFFFF);canvas.drawRoundRect(new RectF(2,2,width-2,height-2),radius,radius,edge);
  canvas.restore();if(photo!=null)photo.recycle();return out;
 }
 static void drawCrop(Canvas canvas,Bitmap bitmap,int width,int height){float scale=Math.max((float)width/bitmap.getWidth(),(float)height/bitmap.getHeight());float w=bitmap.getWidth()*scale,h=bitmap.getHeight()*scale;RectF dst=new RectF((width-w)/2,(height-h)/2,(width+w)/2,(height+h)/2);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);canvas.drawBitmap(bitmap,null,dst,p);}
 static Bitmap softBlur(Bitmap source,int size){try{float scale=Math.min((float)size/source.getWidth(),(float)size/source.getHeight());int w=Math.max(1,(int)(source.getWidth()*scale)),h=Math.max(1,(int)(source.getHeight()*scale));Bitmap tiny=Bitmap.createScaledBitmap(source,w,h,true);Bitmap blurred=Bitmap.createScaledBitmap(tiny,source.getWidth(),source.getHeight(),true);tiny.recycle();return blurred;}catch(Exception e){return source;}}
 static Bitmap loadPhoto(Context c, Uri uri){
  try {BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;try(InputStream in=c.getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,bounds);}int sample=1;while(bounds.outWidth/sample>700||bounds.outHeight/sample>700)sample*=2;BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=sample;Bitmap decoded;try(InputStream in=c.getContentResolver().openInputStream(uri)){decoded=BitmapFactory.decodeStream(in,null,opts);}if(decoded==null)return null;int max=700;float scale=Math.min(1f,Math.min((float)max/decoded.getWidth(),(float)max/decoded.getHeight()));if(scale<1f){Bitmap scaled=Bitmap.createScaledBitmap(decoded,Math.max(1,(int)(decoded.getWidth()*scale)),Math.max(1,(int)(decoded.getHeight()*scale)),true);if(scaled!=decoded)decoded.recycle();return scaled;}return decoded;}catch(Exception e){return null;}
 }
}
