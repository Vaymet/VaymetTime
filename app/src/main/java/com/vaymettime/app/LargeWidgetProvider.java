package com.vaymettime.app;
import android.appwidget.AppWidgetManager;import android.appwidget.AppWidgetProvider;import android.content.Context;
public class LargeWidgetProvider extends AppWidgetProvider { public void onUpdate(Context c,AppWidgetManager m,int[] ids){WidgetUpdater.update(c);} }
