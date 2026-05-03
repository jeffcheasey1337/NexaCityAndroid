package com.nexacity.app.utils;
import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import com.nexacity.app.R;
public class ThemeManager {
    private static final String PREFS = "nexacity_theme";
    private static final String KEY = "theme";
    public static final String DARK   = "dark";
    public static final String AMOLED = "amoled";
    public static final String BLUE   = "blue";
    public static final String PURPLE = "purple";
    public static final String LIGHT  = "light";
    public static int getThemeResId(Context ctx) {
        switch (getTheme(ctx)) {
            case AMOLED: return R.style.Theme_NexaCity_Amoled;
            case BLUE:   return R.style.Theme_NexaCity_Blue;
            case PURPLE: return R.style.Theme_NexaCity_Purple;
            case LIGHT:  return R.style.Theme_NexaCity_Light;
            default:     return R.style.Theme_NexaCity;
        }
    }
    public static int getBgColor(Context ctx) {
        switch (getTheme(ctx)) {
            case AMOLED: return 0xFF000000;
            case BLUE:   return 0xFF0A1628;
            case PURPLE: return 0xFF12001A;
            case LIGHT:  return 0xFFFFFFFF;
            default:     return 0xFF121212;
        }
    }
    public static int getSurfaceColor(Context ctx) {
        switch (getTheme(ctx)) {
            case AMOLED: return 0xFF0A0A0A;
            case BLUE:   return 0xFF0F2040;
            case PURPLE: return 0xFF1E0030;
            case LIGHT:  return 0xFFF5F5F5;
            default:     return 0xFF1E1E1E;
        }
    }
    public static int getAccentColor(Context ctx) {
        switch (getTheme(ctx)) {
            case BLUE:   return 0xFF0091EA;
            case PURPLE: return 0xFF7C4DFF;
            case LIGHT:  return 0xFF2979FF;
            default:     return 0xFF2979FF;
        }
    }
    public static boolean isLight(Context ctx) { return LIGHT.equals(getTheme(ctx)); }
    public static String getTheme(Context ctx) { return ctx.getSharedPreferences(PREFS,0).getString(KEY,DARK); }
    public static void setTheme(Context ctx, String theme) { ctx.getSharedPreferences(PREFS,0).edit().putString(KEY,theme).apply(); }
    // Применить цвета ко всем View рекурсивно
    public static void applyColors(Context ctx, View root) {
        int bg = getBgColor(ctx);
        int surface = getSurfaceColor(ctx);
        int accent = getAccentColor(ctx);
        int text = isLight(ctx) ? 0xFF000000 : 0xFFFFFFFF;
        int textSec = isLight(ctx) ? 0xFF555555 : 0xFF888888;
        applyToView(root, bg, surface, accent, text, textSec);
    }
    private static void applyToView(View v, int bg, int surface, int accent, int text, int textSec) {
        if (v == null) return;
        String tag = v.getTag() != null ? v.getTag().toString() : "";
        if (tag.equals("surface")) v.setBackgroundColor(surface);
        else if (tag.equals("accent")) v.setBackgroundColor(accent);
        else if (v instanceof ViewGroup && !(v instanceof android.widget.ScrollView)) {
            // Рекурсивно применить к дочерним
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) applyToView(vg.getChildAt(i), bg, surface, accent, text, textSec);
        }
    }
}