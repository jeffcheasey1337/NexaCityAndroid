package com.nexacity.app.utils;
import com.nexacity.app.NexaCityApp;

/** Доступ к строкам из любого места (ViewModel, адаптеры, таймеры) с учётом выбранного языка. */
public final class Str {
    private Str() {}
    public static String s(int resId, Object... args) {
        return NexaCityApp.get().getString(resId, args);
    }
}
