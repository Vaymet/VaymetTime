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

    public static int hintText(Context c) {
        return prefs(c).getInt("hint", Color.GRAY);
    }

    public static int inputText(Context c) {
        return prefs(c).getInt("input_text", text(c));
    }

    public static int inputHint(Context c) {
        return prefs(c).getInt("input_hint", hintText(c));
    }

    private static final String[] PALETTE_KEYS = {
        "background", "surface", "text", "secondary", "hint",
        "input_text", "input_hint", "accent", "user_bubble", "ai_bubble"
    };

    private static String themeKey(String preset, String key) {
        return "theme_" + preset + "_" + key;
    }

    private static int defaultColor(String preset, String key) {
        boolean dark = AMOLED.equals(preset) || MIDNIGHT.equals(preset) || GOLDEN.equals(preset);
        switch (key) {
            case "background":
                if (AMOLED.equals(preset)) return Color.BLACK;
                if (MIDNIGHT.equals(preset)) return Color.rgb(13,23,42);
                if (GOLDEN.equals(preset)) return Color.rgb(25,24,22);
                if (LIGHT.equals(preset)) return Color.rgb(248,249,252);
                return Color.rgb(243,246,250);
            case "surface":
                if (AMOLED.equals(preset)) return Color.rgb(20,20,20);
                if (MIDNIGHT.equals(preset)) return Color.rgb(25,39,65);
                if (GOLDEN.equals(preset)) return Color.rgb(42,40,35);
                return Color.WHITE;
            case "text":
            case "input_text":
                if (dark) return Color.WHITE;
                return LIGHT.equals(preset) ? Color.rgb(30,40,55) : Color.rgb(24,43,66);
            case "secondary":
                if (AMOLED.equals(preset) || GOLDEN.equals(preset)) return Color.LTGRAY;
                if (MIDNIGHT.equals(preset)) return Color.rgb(180,195,215);
                return Color.DKGRAY;
            case "hint":
            case "input_hint":
                return dark ? Color.rgb(175,190,208) : Color.rgb(125,135,148);
            case "accent":
                if (AMOLED.equals(preset) || GOLDEN.equals(preset)) return Color.rgb(255,190,45);
                if (MIDNIGHT.equals(preset)) return Color.rgb(75,150,255);
                if (LIGHT.equals(preset)) return Color.rgb(55,115,210);
                return Color.rgb(32,130,180);
            case "user_bubble":
                if (AMOLED.equals(preset)) return Color.rgb(55,55,55);
                if (MIDNIGHT.equals(preset)) return Color.rgb(40,70,110);
                if (GOLDEN.equals(preset)) return Color.rgb(75,58,30);
                if (LIGHT.equals(preset)) return Color.rgb(220,235,255);
                return Color.rgb(215,235,250);
            case "ai_bubble":
                if (AMOLED.equals(preset)) return Color.rgb(25,25,25);
                if (MIDNIGHT.equals(preset)) return Color.rgb(25,39,65);
                if (GOLDEN.equals(preset)) return Color.rgb(42,40,35);
                return Color.WHITE;
            default:
                return Color.WHITE;
        }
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
        SharedPreferences p = prefs(c);
        String active = p.getString("preset", ORIGINAL);
        p.edit().putInt(key, value).putInt(themeKey(active, key), value).apply();
    }

    public static void saveDarkMode(Context c, boolean value) {
        prefs(c).edit().putBoolean("dark", value).apply();
    }

    public static void savePreset(Context c, String name) {
        SharedPreferences p = prefs(c);
        String previous = p.getString("preset", ORIGINAL);
        SharedPreferences.Editor e = p.edit();

        // Сохраняем индивидуальную палитру предыдущей темы.
        for (String key : PALETTE_KEYS) {
            e.putInt(themeKey(previous, key),
                p.getInt(key, defaultColor(previous, key)));
        }

        // Загружаем сохранённые цвета выбранной темы либо её исходную палитру.
        for (String key : PALETTE_KEYS) {
            String scoped = themeKey(name, key);
            int value = p.contains(scoped)
                ? p.getInt(scoped, defaultColor(name, key))
                : defaultColor(name, key);
            e.putInt(key, value);
        }

        boolean dark = AMOLED.equals(name) || MIDNIGHT.equals(name) || GOLDEN.equals(name);
        e.putBoolean("dark", dark);
        e.putString("preset", name);
        e.apply();
    }

    public static void reset(Context c) {
        prefs(c).edit().clear().apply();
        savePreset(c, ORIGINAL);
    }
}
