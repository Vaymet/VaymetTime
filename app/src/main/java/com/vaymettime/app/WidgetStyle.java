package com.vaymettime.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

public final class WidgetStyle {
    public static final String GLASS_LIQUID = "liquid";
    public static final String GLASS_FROSTED = "frosted";
    private static final String PREFS = "widget_style";
    private WidgetStyle() {}
    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE); }
    public static int color(Context c) { return prefs(c).getInt("color", Color.rgb(32,45,64)); }
    public static int opacity(Context c) { return prefs(c).getInt("opacity", 72); }
    public static String photo(Context c) { return prefs(c).getString("photo", ""); }
    public static String glass(Context c) { return prefs(c).getString("glass", GLASS_LIQUID); }
    public static int radius(Context c) { return prefs(c).getInt("radius", 30); }
    public static int padding(Context c) { return prefs(c).getInt("padding", 12); }
    public static void save(Context c, int color, int opacity) { prefs(c).edit().putInt("color", color).putInt("opacity", opacity).apply(); }
    public static void saveGlass(Context c, String mode) { prefs(c).edit().putString("glass", mode).apply(); }
    public static void saveShape(Context c, int radius, int padding) { prefs(c).edit().putInt("radius", radius).putInt("padding", padding).apply(); }
    public static void savePhoto(Context c, String uri) { prefs(c).edit().putString("photo", uri == null ? "" : uri).apply(); }
    public static int overlayColor(Context c) { return Color.argb(Math.max(0, Math.min(100, opacity(c))) * 255 / 100, Color.red(color(c)), Color.green(color(c)), Color.blue(color(c))); }
}
