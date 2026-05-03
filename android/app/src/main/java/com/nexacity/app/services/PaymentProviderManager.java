package com.nexacity.app.services;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import retrofit2.*;
public class PaymentProviderManager {
    public interface PaymentCallback {
        void onSuccess(String paymentId);
        void onError(String msg);
    }
    private final Context ctx;
    public PaymentProviderManager(Context ctx) { this.ctx = ctx; }
    public void payWithYooKassa(Activity activity, long orderId, PaymentCallback callback) {
        RetrofitClient.api().createYooKassaPayment(orderId)
            .enqueue(new Callback<ApiResponse<PaymentResult>>() {
                @Override public void onResponse(Call<ApiResponse<PaymentResult>> c, Response<ApiResponse<PaymentResult>> r) {
                    if (r.isSuccessful() && r.body() != null && r.body().data != null) {
                        Intent i = new Intent(ctx, WebPaymentActivity.class);
                        i.putExtra(WebPaymentActivity.EXTRA_URL, r.body().data.paymentUrl);
                        activity.startActivity(i);
                    } else callback.onError("Payment creation failed");
                }
                @Override public void onFailure(Call<ApiResponse<PaymentResult>> c, Throwable t) { callback.onError(t.getMessage()); }
            });
    }
    public void payWithSber(Activity activity, long orderId, PaymentCallback callback) {
        RetrofitClient.api().createSberPayment(orderId)
            .enqueue(new Callback<ApiResponse<PaymentResult>>() {
                @Override public void onResponse(Call<ApiResponse<PaymentResult>> c, Response<ApiResponse<PaymentResult>> r) {
                    if (r.isSuccessful() && r.body() != null && r.body().data != null) {
                        Intent i = new Intent(ctx, WebPaymentActivity.class);
                        i.putExtra(WebPaymentActivity.EXTRA_URL, r.body().data.paymentUrl);
                        activity.startActivity(i);
                    } else callback.onError("SberPay failed");
                }
                @Override public void onFailure(Call<ApiResponse<PaymentResult>> c, Throwable t) { callback.onError(t.getMessage()); }
            });
    }
    public void verifyPayment(long orderId, String paymentId, PaymentCallback callback) {
        RetrofitClient.api().verifyOrderPayment(orderId, paymentId)
            .enqueue(new Callback<ApiResponse<Void>>() {
                @Override public void onResponse(Call<ApiResponse<Void>> c, Response<ApiResponse<Void>> r) {
                    if (r.isSuccessful()) callback.onSuccess(paymentId);
                    else callback.onError("Payment not confirmed");
                }
                @Override public void onFailure(Call<ApiResponse<Void>> c, Throwable t) { callback.onError(t.getMessage()); }
            });
    }
}