package com.nexacity.app.utils;
import android.content.Context;
import com.nexacity.app.R;

public class ThemeManager {
    private static final String PREFS = "nexacity_theme";
    private static final String KEY = "theme";
    public static final String DARK   = "dark";
    public static final String AMOLED = "amoled";
    public static final String PURPLE = "purple";
    public static final String BLUE   = "blue";
    public static final String GREEN  = "green";
    public static final String ORANGE = "orange";
    public static final String LIGHT  = "light";

    public static int getThemeResId(Context ctx) {
        switch (getTheme(ctx)) {
            case AMOLED: return R.style.Theme_NexaCity_Amoled;
            case PURPLE: return R.style.Theme_NexaCity_Purple;
            case BLUE:   return R.style.Theme_NexaCity_Blue;
            case GREEN:  return R.style.Theme_NexaCity_Green;
            case ORANGE: return R.style.Theme_NexaCity_Orange;
            case LIGHT:  return R.style.Theme_NexaCity_Light;
            default:     return R.style.Theme_NexaCity;
        }
    }
    public static int getBgColor(Context ctx) {
        switch (getTheme(ctx)) {
            case AMOLED: return 0xFF000000;
            case PURPLE: return 0xFF0D0A1A;
            case BLUE:   return 0xFF050D1A;
            case GREEN:  return 0xFF050F0A;
            case ORANGE: return 0xFF150A00;
            case LIGHT:  return 0xFFEEF2FF;
            default:     return 0xFF0A0A0F;
        }
    }
    public static int getSurfaceColor(Context ctx) {
        switch (getTheme(ctx)) {
            case AMOLED: return 0xFF0D0D0D;
            case PURPLE: return 0xFF1A1028;
            case BLUE:   return 0xFF0A1628;
            case GREEN:  return 0xFF0A1F14;
            case ORANGE: return 0xFF1F1208;
            case LIGHT:  return 0xFFF8FAFC;
            default:     return 0xFF16161F;
        }
    }
    public static int getAccentColor(Context ctx) {
        switch (getTheme(ctx)) {
            case PURPLE: return 0xFFA855F7;
            case BLUE:   return 0xFF06B6D4;
            case GREEN:  return 0xFF10B981;
            case ORANGE: return 0xFFF59E0B;
            case LIGHT:  return 0xFF4F8EFF;
            default:     return 0xFF4F8EFF;
        }
    }
    public static int getAccent2Color(Context ctx) {
        switch (getTheme(ctx)) {
            case PURPLE: return 0xFFEC4899;
            case BLUE:   return 0xFF8B5CF6;
            case GREEN:  return 0xFF34D399;
            case ORANGE: return 0xFFEF4444;
            default:     return 0xFF00D4FF;
        }
    }
    public static int getGlassColor(Context ctx) {
        return isLight(ctx) ? 0x15000000 : 0x18FFFFFF;
    }
    public static int getGlassStroke(Context ctx) {
        return isLight(ctx) ? 0x20000000 : 0x25FFFFFF;
    }
    public static int getTextColor(Context ctx) {
        return isLight(ctx) ? 0xFF0F172A : 0xFFF1F5F9;
    }
    public static int getTextSecondaryColor(Context ctx) {
        return isLight(ctx) ? 0xFF64748B : 0xFF94A3B8;
    }
    public static boolean isLight(Context ctx) { return LIGHT.equals(getTheme(ctx)); }
    public static String getTheme(Context ctx) {
        return ctx.getSharedPreferences(PREFS, 0).getString(KEY, DARK);
    }
    public static void setTheme(Context ctx, String theme) {
        ctx.getSharedPreferences(PREFS, 0).edit().putString(KEY, theme).apply();
    }
}