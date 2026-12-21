package com.nexacity.app.ui.profile;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import retrofit2.*;
public class OrderDetailSheet extends BottomSheetDialogFragment {
    private static final String ARG_ID="id",ARG_STATUS="status",ARG_TOTAL="total",ARG_METHOD="method",ARG_ADDR="addr",ARG_TITLE="title";
    private CountDownTimer timer;
    public static OrderDetailSheet newInstance(OrderModel o) {
        OrderDetailSheet f = new OrderDetailSheet();
        Bundle b = new Bundle();
        b.putLong(ARG_ID, o.id);
        b.putString(ARG_STATUS, o.status != null ? o.status : "PENDING");
        b.putDouble(ARG_TOTAL, o.getTotal());
        b.putString(ARG_METHOD, o.paymentMethod != null ? o.paymentMethod : "Cash");
        b.putString(ARG_ADDR, o.getAddress());
        b.putString(ARG_TITLE, o.getTitle());
        f.setArguments(b);
        return f;
    }
    @Override public void onStart() {
        super.onStart();
        com.google.android.material.bottomsheet.BottomSheetDialog d = (com.google.android.material.bottomsheet.BottomSheetDialog) getDialog();
        if (d != null) {
            android.view.View bs = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bs != null) bs.setBackgroundColor(com.nexacity.app.utils.ThemeManager.getBgColor(requireContext()));
        }
    }
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.sheet_order_detail, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        Bundle args = getArguments(); if (args == null) return;
        long orderId = args.getLong(ARG_ID);
        String status = args.getString(ARG_STATUS, "PENDING");
        boolean isActive = !status.equals("DELIVERED") && !status.equals("CANCELLED");
        TextView tvOrderId = v.findViewById(R.id.tvDetailOrderId);
        TextView tvStatus = v.findViewById(R.id.tvDetailStatus);
        TextView tvTotal = v.findViewById(R.id.tvDetailTotal);
        TextView tvMethod = v.findViewById(R.id.tvDetailMethod);
        TextView tvAddr = v.findViewById(R.id.tvDetailAddr);
        TextView tvTimer = v.findViewById(R.id.tvDetailTimer);
        LinearLayout llTimer = v.findViewById(R.id.llDetailTimer);
        TextView btnClose = v.findViewById(R.id.btnDetailClose);
        RecyclerView rvItems = v.findViewById(R.id.rvDetailItems);
        if (tvOrderId != null) tvOrderId.setText(args.getString(ARG_TITLE, com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.order_no, orderId)));
        if (tvStatus != null) {
            tvStatus.setText(com.nexacity.app.utils.Labels.status(status));
            int color = isActive ? 0xFF2979FF : ("DELIVERED".equals(status) ? 0xFF4CAF50 : 0xFFFF3B30);
            tvStatus.setTextColor(color);
        }
        if (tvTotal != null) tvTotal.setText(String.format("%.0f \u20bd", args.getDouble(ARG_TOTAL)));
        if (tvMethod != null) tvMethod.setText(com.nexacity.app.utils.Labels.pay(args.getString(ARG_METHOD)));
        if (tvAddr != null) tvAddr.setText(args.getString(ARG_ADDR));
        if (llTimer != null) llTimer.setVisibility(isActive ? View.VISIBLE : View.GONE);
        if (isActive && tvTimer != null) {
            // Получить или сохранить время начала для этого заказа
            SharedPreferences prefs = requireContext().getSharedPreferences("order_timers", 0);
            String key = "order_" + orderId;
            long startTime = prefs.getLong(key, 0);
            if (startTime == 0) {
                // Первый раз открываем — сохранить время
                startTime = System.currentTimeMillis();
                prefs.edit().putLong(key, startTime).apply();
            }
            long elapsed = System.currentTimeMillis() - startTime;
            long remaining = Math.max(0, 35 * 60 * 1000 - elapsed);
            if (remaining == 0) {
                tvTimer.setText(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.delivered_excl));
                if (tvStatus != null) { tvStatus.setText(com.nexacity.app.utils.Labels.status("DELIVERED")); tvStatus.setTextColor(0xFF4CAF50); }
            } else {
                timer = new CountDownTimer(remaining, 1000) {
                    @Override public void onTick(long ms) {
                        if (tvTimer != null && isAdded())
                            tvTimer.setText(String.format("%02d:%02d", ms/60000, (ms%60000)/1000));
                    }
                    @Override public void onFinish() {
                        if (tvTimer != null && isAdded()) tvTimer.setText(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.delivered_excl));
                        if (tvStatus != null && isAdded()) { tvStatus.setText(com.nexacity.app.utils.Labels.status("DELIVERED")); tvStatus.setTextColor(0xFF4CAF50); }
                    }
                }.start();
            }
        }
        // Загрузить items
        if (rvItems != null) {
            rvItems.setLayoutManager(new LinearLayoutManager(requireContext()));
            rvItems.setNestedScrollingEnabled(false);
            RetrofitClient.api().getOrder(orderId).enqueue(new Callback<ApiResponse<OrderModel>>() {
                @Override public void onResponse(Call<ApiResponse<OrderModel>> c, Response<ApiResponse<OrderModel>> r) {
                    if (!isAdded() || r.body() == null || r.body().data == null) return;
                    OrderModel order = r.body().data;
                    if (order.items != null && !order.items.isEmpty())
                        rvItems.setAdapter(new OrderItemAdapter(order.items));
                }
                @Override public void onFailure(Call<ApiResponse<OrderModel>> c, Throwable t) {}
            });
        }
        if (btnClose != null) btnClose.setOnClickListener(b -> dismiss());
    }
    @Override public void onDestroyView() {
        super.onDestroyView();
        if (timer != null) { timer.cancel(); timer = null; }
    }
}