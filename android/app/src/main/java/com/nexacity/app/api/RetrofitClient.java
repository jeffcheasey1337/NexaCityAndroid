package com.nexacity.app.api;
import com.google.gson.*;
import com.nexacity.app.utils.SessionManager;
import android.content.Context;
import okhttp3.*;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
public class RetrofitClient {
    private static final String BASE_URL = "http://10.0.2.2:8080/api/v1/";
    private static NexaCityApi INSTANCE;
    private static Context appContext;
    public static void init(Context ctx) {
        appContext = ctx.getApplicationContext();
        INSTANCE = null; // сбросить при реинициализации
    }
    public static NexaCityApi api() {
        if (INSTANCE == null) {
            Gson gson = new GsonBuilder()
                .setLenient()
                .serializeNulls()
                .create();
            OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .addInterceptor(chain -> {
                    Request.Builder rb = chain.request().newBuilder();
                    rb.addHeader("Content-Type", "application/json");
                    rb.addHeader("Accept", "application/json");
                    if (appContext != null) {
                        String token = SessionManager.get(appContext).getAccessToken();
                        if (token != null) rb.addHeader("Authorization", "Bearer " + token);
                    }
                    return chain.proceed(rb.build());
                })
                .addInterceptor(chain -> {
                    Response response = chain.proceed(chain.request());
                    android.util.Log.d("RetrofitClient", "URL: " + chain.request().url() + " Code: " + response.code());
                    return response;
                })
                .build();
            INSTANCE = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
                .create(NexaCityApi.class);
        }
        return INSTANCE;
    }
}