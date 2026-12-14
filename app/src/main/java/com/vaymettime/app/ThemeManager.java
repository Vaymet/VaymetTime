package com.vaymettime.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

public final class ThemeManager {

    private static final String PREFS = "vaymet_theme";

    public static final String ORIGINAL = "original";
    public static final String AMOLED = "amoled";
    public static final String MIDNIGHT = "midnight";
    public static final String GOLDEN = "golden";
    public static final String LIGHT = "light";
    public static final String CUSTOM = "custom";

    private ThemeManager() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static String preset(Context c) {
        return prefs(c).getString("preset", ORIGINAL);
    }

    public static int background(Context c) {
        return prefs(c).getInt("background", Color.rgb(243,246,250));
    }

    public static int surface(Context c) {
        return prefs(c).getInt("surface", Color.WHITE);
    }

    public static int text(Context c) {
        return prefs(c).getInt("text", Color.rgb(24,43,66));
    }

    public static int secondaryText(Context c) {
        return prefs(c).getInt("secondary", Color.DKGRAY);
    }

    public static int accent(Context c) {
        return prefs(c).getInt("accent", Color.rgb(32,130,180));
    }

    public static int userBubble(Context c) {
        return prefs(c).getInt("user_bubble", Color.rgb(215,235,250));
    }

    public static int aiBubble(Context c) {
        return prefs(c).getInt("ai_bubble", Color.WHITE);
    }

    public static int cornerRadius(Context c) {
        return prefs(c).getInt("radius", 18);
    }

    public static int textSize(Context c) {
        return prefs(c).getInt("text_size", 15);
    }

    public static int opacity(Context c) {
        return prefs(c).getInt("opacity", 100);
    }

    public static boolean darkMode(Context c) {
        return prefs(c).getBoolean("dark", false);
    }

    public static void save(Context c, String key, int value) {
        prefs(c).edit().putInt(key, value)
            .putString("preset", CUSTOM).apply();
    }

    public static void saveDarkMode(Context c, boolean value) {
        prefs(c).edit().putBoolean("dark", value)
            .putString("preset", CUSTOM).apply();
    }

    public static void savePreset(Context c, String name) {
        SharedPreferences.Editor e = prefs(c).edit();

        e.putString("preset", name);

        switch (name) {
            case AMOLED:
                e.putInt("background", Color.BLACK);
                e.putInt("surface", Color.rgb(20,20,20));
                e.putInt("text", Color.WHITE);
                e.putInt("secondary", Color.LTGRAY);
                e.putInt("accent", Color.rgb(255,190,45));
                e.putInt("user_bubble", Color.rgb(55,55,55));
                e.putInt("ai_bubble", Color.rgb(25,25,25));
                e.putBoolean("dark", true);
                break;

            case MIDNIGHT:
                e.putInt("background", Color.rgb(13,23,42));
                e.putInt("surface", Color.rgb(25,39,65));
                e.putInt("text", Color.WHITE);
                e.putInt("secondary", Color.rgb(180,195,215));
                e.putInt("accent", Color.rgb(75,150,255));
                e.putInt("user_bubble", Color.rgb(40,70,110));
                e.putInt("ai_bubble", Color.rgb(25,39,65));
                e.putBoolean("dark", true);
                break;

            case GOLDEN:
                e.putInt("background", Color.rgb(25,24,22));
                e.putInt("surface", Color.rgb(42,40,35));
                e.putInt("text", Color.WHITE);
                e.putInt("secondary", Color.LTGRAY);
                e.putInt("accent", Color.rgb(235,175,55));
                e.putInt("user_bubble", Color.rgb(75,58,30));
                e.putInt("ai_bubble", Color.rgb(42,40,35));
                e.putBoolean("dark", true);
                break;

            case LIGHT:
                e.putInt("background", Color.rgb(248,249,252));
                e.putInt("surface", Color.WHITE);
                e.putInt("text", Color.rgb(30,40,55));
                e.putInt("secondary", Color.DKGRAY);
                e.putInt("accent", Color.rgb(55,115,210));
                e.putInt("user_bubble", Color.rgb(220,235,255));
                e.putInt("ai_bubble", Color.WHITE);
                e.putBoolean("dark", false);
                break;

            default:
                e.putInt("background", Color.rgb(243,246,250));
                e.putInt("surface", Color.WHITE);
                e.putInt("text", Color.rgb(24,43,66));
                e.putInt("secondary", Color.DKGRAY);
                e.putInt("accent", Color.rgb(32,130,180));
                e.putInt("user_bubble", Color.rgb(215,235,250));
                e.putInt("ai_bubble", Color.WHITE);
                e.putBoolean("dark", false);
                break;
        }

        e.apply();
    }

    public static void reset(Context c) {
        prefs(c).edit().clear().apply();
        savePreset(c, ORIGINAL);
    }
}
