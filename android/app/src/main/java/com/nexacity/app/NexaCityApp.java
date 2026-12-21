package com.nexacity.app;
import android.app.*;
import android.os.Build;
import com.google.firebase.FirebaseApp;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.utils.SessionManager;
public class NexaCityApp extends Application {
    public static final String CH_ORDERS = "orders";
    public static final String CH_TAXI   = "taxi";
    public static final String CH_CHAT   = "chat";
    public static final String CH_PROMO  = "promo";
    public static final String CH_SOCIAL = "social";
    private static NexaCityApp instance;
    @Override public void onCreate() {
        super.onCreate();
        instance = this;
        com.nexacity.app.utils.LocaleManager.apply(this);
        // Инициализация RetrofitClient с контекстом
        RetrofitClient.init(this);
        // Инициализация SessionManager
        SessionManager.get(this);
        try { FirebaseApp.initializeApp(this); } catch (Exception ignored) {}
        createChannels();
    }
    public static NexaCityApp get() { return instance; }
    private void createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CH_ORDERS, "Orders", NotificationManager.IMPORTANCE_HIGH));
        nm.createNotificationChannel(new NotificationChannel(CH_TAXI,   "Taxi",   NotificationManager.IMPORTANCE_HIGH));
        nm.createNotificationChannel(new NotificationChannel(CH_CHAT,   "Chat",   NotificationManager.IMPORTANCE_HIGH));
        nm.createNotificationChannel(new NotificationChannel(CH_PROMO,  "Promo",  NotificationManager.IMPORTANCE_DEFAULT));
        nm.createNotificationChannel(new NotificationChannel(CH_SOCIAL, "Social", NotificationManager.IMPORTANCE_DEFAULT));
    }
}