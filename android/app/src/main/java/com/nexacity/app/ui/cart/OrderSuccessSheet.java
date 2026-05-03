package com.nexacity.app.ui.cart;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.nexacity.app.R;
public class OrderSuccessSheet extends BottomSheetDialogFragment {
    private static final String ARG_ID = "id";
    private static final String ARG_ADDR = "addr";
    private static final String ARG_PAY = "pay";
    private static final String ARG_TOTAL = "total";
    public static OrderSuccessSheet newInstance(long orderId, String address, String pay, double total) {
        OrderSuccessSheet f = new OrderSuccessSheet();
        Bundle b = new Bundle();
        b.putLong(ARG_ID, orderId);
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
        if (tvOrderId != null) tvOrderId.setText("Order #" + args.getLong(ARG_ID));
        if (tvAddress != null) tvAddress.setText(args.getString(ARG_ADDR));
        if (tvPay != null) tvPay.setText(args.getString(ARG_PAY));
        if (tvTotal != null) tvTotal.setText(String.format("%.0f ₽", args.getDouble(ARG_TOTAL)));
        // Таймер доставки 35 минут
        if (tvTimer != null) {
            long orderTime = requireContext().getSharedPreferences("last_order",0).getLong("time",System.currentTimeMillis());
        long elapsed = System.currentTimeMillis() - orderTime;
        long remaining = Math.max(0, 35*60*1000 - elapsed);
        new CountDownTimer(remaining, 1000) {
                @Override public void onTick(long ms) {
                    long min = ms / 60000; long sec = (ms % 60000) / 1000;
                    tvTimer.setText(String.format("%02d:%02d", min, sec));
                }
                @Override public void onFinish() { tvTimer.setText("Delivered!"); }
            }.start();
        }
        // Анимация статусов
        if (tvStatus != null) {
            String[] statuses = {"Order accepted ✓", "Preparing your order... 👨‍🍳", "Courier picked up 🛵", "On the way to you 📍"};
            tvStatus.setText(statuses[0]);
            new android.os.Handler().postDelayed(() -> { if (isAdded() && tvStatus != null) tvStatus.setText(statuses[1]); }, 3000);
            new android.os.Handler().postDelayed(() -> { if (isAdded() && tvStatus != null) tvStatus.setText(statuses[2]); }, 8000);
            new android.os.Handler().postDelayed(() -> { if (isAdded() && tvStatus != null) tvStatus.setText(statuses[3]); }, 15000);
        }
        if (btnClose != null) btnClose.setOnClickListener(b -> dismiss());
    }
}