package com.nexacity.app.utils;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import java.util.Locale;

/** Выбор языка интерфейса: "ru" (по умолчанию) или "en". */
public final class LocaleManager {
    private static final String PREFS = "nexacity_locale";
    private static final String KEY = "app_lang";
    public static final String RU = "ru", EN = "en";
    private LocaleManager() {}

    public static String get(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, RU);
    }

    /** Вызывается из Application.onCreate: применяет сохранённый язык. */
    public static void apply(Context appCtx) {
        applyLanguage(appCtx, get(appCtx));
    }

    /** Сохраняет выбор и применяет язык (Activity пересоздаются автоматически). */
    public static void set(Context ctx, String lang) {
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        p.edit().putString(KEY, lang).apply();
        applyLanguage(ctx.getApplicationContext(), lang);
    }

    private static void applyLanguage(Context appCtx, String lang) {
        Locale loc = new Locale(lang);
        Locale.setDefault(loc);
        // ресурсы Application (строки для ViewModel/адаптеров) — тоже на выбранном языке
        Configuration c = new Configuration(appCtx.getResources().getConfiguration());
        c.setLocale(loc);
        appCtx.getResources().updateConfiguration(c, appCtx.getResources().getDisplayMetrics());
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(lang));
    }

    public static Locale locale(Context ctx) { return new Locale(get(ctx)); }
}
