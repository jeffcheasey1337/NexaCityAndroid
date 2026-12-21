package com.nexacity.app.utils;
import com.nexacity.app.R;

/** Локализованные подписи для значений, которые приходят с сервера в виде кодов. */
public final class Labels {
    private Labels() {}
    public static String status(String code) {
        if (code == null) code = "PENDING";
        switch (code) {
            case "CONFIRMED":  return Str.s(R.string.status_confirmed);
            case "PREPARING":  return Str.s(R.string.status_preparing);
            case "DELIVERING": return Str.s(R.string.status_delivering);
            case "DELIVERED":  return Str.s(R.string.status_delivered);
            case "CANCELLED":  return Str.s(R.string.status_cancelled);
            default:           return Str.s(R.string.status_pending);
        }
    }
    public static String pay(String code) {
        if (code == null) return "";
        switch (code) {
            case "Cash":   return Str.s(R.string.pay_cash);
            case "Card":   return Str.s(R.string.pay_card);
            case "Online": return Str.s(R.string.pay_online);
            default:       return code;
        }
    }
}
