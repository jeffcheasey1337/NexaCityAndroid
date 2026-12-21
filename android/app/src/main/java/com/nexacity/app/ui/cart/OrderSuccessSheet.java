package com.nexacity.app.ui.cart;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.nexacity.app.R;
import com.nexacity.app.model.OrderItemModel;
import com.nexacity.app.model.OrderModel;
import com.nexacity.app.ui.profile.OrderItemAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.List;
public class OrderSuccessSheet extends BottomSheetDialogFragment {
    private static final String ARG_ID = "id";
    private static final String ARG_ADDR = "addr";
    private static final String ARG_PAY = "pay";
    private static final String ARG_TOTAL = "total";
    private static final String ARG_TITLE = "title";
    private static final String ARG_ITEMS = "items";
    private static final String ARG_CREATED = "created";
    private CountDownTimer timer;
    public static OrderSuccessSheet newInstance(OrderModel order, String address, String pay, double total) {
        OrderSuccessSheet f = new OrderSuccessSheet();
        Bundle b = new Bundle();
        b.putLong(ARG_ID, order.id);
        b.putString(ARG_TITLE, order.getTitle());
        b.putString(ARG_ITEMS, new Gson().toJson(order.items));
        b.putLong(ARG_CREATED, order.getCreatedMillis());
        b.putString(ARG_ADDR, address);
        b.putString(ARG_PAY, pay);
        b.putDouble(ARG_TOTAL, total);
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
        return i.inflate(R.layout.sheet_order_success, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        Bundle args = getArguments();
        if (args == null) return;
        TextView tvOrderId = v.findViewById(R.id.tvSuccessOrderId);
        TextView tvAddress = v.findViewById(R.id.tvSuccessAddress);
        TextView tvPay = v.findViewById(R.id.tvSuccessPay);
        TextView tvTotal = v.findViewById(R.id.tvSuccessTotal);
        TextView tvTimer = v.findViewById(R.id.tvSuccessTimer);
        TextView tvStatus = v.findViewById(R.id.tvSuccessStatus);
        TextView btnClose = v.findViewById(R.id.btnSuccessClose);
        if (tvOrderId != null) tvOrderId.setText(args.getString(ARG_TITLE, com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.order_no, args.getLong(ARG_ID))));
        if (tvAddress != null) tvAddress.setText(args.getString(ARG_ADDR));
        if (tvPay != null) tvPay.setText(com.nexacity.app.utils.Labels.pay(args.getString(ARG_PAY)));
        if (tvTotal != null) tvTotal.setText(String.format("%.0f ₽", args.getDouble(ARG_TOTAL)));
        // Таймер доставки 35 минут
        if (tvTimer != null) {
            long orderTime = args.getLong(ARG_CREATED, 0); if (orderTime == 0) orderTime = System.currentTimeMillis();
        long elapsed = System.currentTimeMillis() - orderTime;
        long remaining = Math.max(0, 35*60*1000 - elapsed);
        timer = new CountDownTimer(remaining, 1000) {
                @Override public void onTick(long ms) {
                    long min = ms / 60000; long sec = (ms % 60000) / 1000;
                    tvTimer.setText(String.format("%02d:%02d", min, sec));
                }
                @Override public void onFinish() { tvTimer.setText(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.delivered_excl)); }
            }.start();
        }
        // Анимация статусов
        if (tvStatus != null) {
            String[] statuses = {com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.success_st1), com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.success_st2), com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.success_st3), com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.success_st4)};
            tvStatus.setText(statuses[0]);
            new android.os.Handler().postDelayed(() -> { if (isAdded() && tvStatus != null) tvStatus.setText(statuses[1]); }, 3000);
            new android.os.Handler().postDelayed(() -> { if (isAdded() && tvStatus != null) tvStatus.setText(statuses[2]); }, 8000);
            new android.os.Handler().postDelayed(() -> { if (isAdded() && tvStatus != null) tvStatus.setText(statuses[3]); }, 15000);
        }
        RecyclerView rvItems = v.findViewById(R.id.rvSuccessItems);
        if (rvItems != null) {
            List<OrderItemModel> its = new Gson().fromJson(args.getString(ARG_ITEMS, "[]"), new TypeToken<List<OrderItemModel>>(){}.getType());
            rvItems.setLayoutManager(new LinearLayoutManager(requireContext()));
            rvItems.setAdapter(new OrderItemAdapter(its));
        }
        if (btnClose != null) btnClose.setOnClickListener(b -> dismiss());
    }
    @Override public void onDestroyView() {
        super.onDestroyView();
        if (timer != null) { timer.cancel(); timer = null; }
    }
}
