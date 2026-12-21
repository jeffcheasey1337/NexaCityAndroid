package com.nexacity.app.ui.taxi;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.nexacity.app.R;
public class TaxiFoundSheet extends BottomSheetDialogFragment {
    public static TaxiFoundSheet newInstance(String cls, double price, String from, String to) {
        TaxiFoundSheet f = new TaxiFoundSheet();
        Bundle b = new Bundle();
        b.putString("cls",cls); b.putDouble("price",price);
        b.putString("from",from); b.putString("to",to);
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
        return i.inflate(R.layout.sheet_taxi_found, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        Bundle args = getArguments(); if (args == null) return;
        String cls = args.getString("cls","Economy");
        double price = args.getDouble("price",249);
        String from = args.getString("from","My location");
        String to = args.getString("to","Destination");
        TextView tvClass = v.findViewById(R.id.tvRideClass);
        TextView tvPrice = v.findViewById(R.id.tvRidePrice);
        TextView tvFrom = v.findViewById(R.id.tvRideFrom);
        TextView tvTo = v.findViewById(R.id.tvRideTo);
        TextView tvTimer = v.findViewById(R.id.tvRideTimer);
        TextView btnCancel = v.findViewById(R.id.btnCancelRide);
        TextView btnCall = v.findViewById(R.id.btnCallDriver);
        if (tvClass != null) tvClass.setText(cls);
        if (tvPrice != null) tvPrice.setText(String.format("%.0f ₽", price));
        if (tvFrom != null) tvFrom.setText(from);
        if (tvTo != null) tvTo.setText(to);
        // Сохранить поездку сразу
        SharedPreferences prefs = requireContext().getSharedPreferences("active_ride", 0);
        prefs.edit()
            .putString("class", cls)
            .putFloat("price", (float)price)
            .putString("from", from)
            .putString("to", to)
            .putLong("time", System.currentTimeMillis())
            .apply();
        // Таймер 5 минут
        if (tvTimer != null) {
            long startTime = prefs.getLong("time", System.currentTimeMillis());
        long elapsed = System.currentTimeMillis() - startTime;
        long remaining = Math.max(0, 5*60*1000 - elapsed);
        new CountDownTimer(remaining, 1000) {
                @Override public void onTick(long ms) {
                    if (tvTimer!=null&&isAdded())
                        tvTimer.setText(String.format("%02d:%02d",ms/60000,(ms%60000)/1000));
                }
                @Override public void onFinish() {
                    if (tvTimer!=null&&isAdded()) tvTimer.setText(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.taxi_arrived));
                }
            }.start();
        }
        if (btnCancel != null) btnCancel.setOnClickListener(b -> {
            requireContext().getSharedPreferences("active_ride",0).edit().clear().apply();
            Toast.makeText(requireContext(),com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.taxi_ride_cancelled),Toast.LENGTH_SHORT).show();
            dismiss();
        });
        if (btnCall != null) btnCall.setOnClickListener(b -> {
            // Открыть трекинг
            TaxiTrackingSheet sheet = TaxiTrackingSheet.newInstance(cls, price, from, to);
            sheet.show(getParentFragmentManager(), "tracking");
        });
    }
}