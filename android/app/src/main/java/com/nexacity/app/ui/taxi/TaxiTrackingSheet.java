package com.nexacity.app.ui.taxi;
import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import androidx.annotation.*;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.nexacity.app.R;
import com.nexacity.app.utils.ThemeManager;
public class TaxiTrackingSheet extends BottomSheetDialogFragment {
    private CountDownTimer timer;
    public static TaxiTrackingSheet newInstance(String cls, double price, String from, String to) {
        TaxiTrackingSheet f = new TaxiTrackingSheet();
        Bundle b = new Bundle();
        b.putString("cls",cls); b.putDouble("price",price);
        b.putString("from",from); b.putString("to",to);
        f.setArguments(b); return f;
    }
    @Override public void onStart() {
        super.onStart();
        // Применить цвет темы к BottomSheet
        BottomSheetDialog d = (BottomSheetDialog) getDialog();
        if (d != null) {
            View bs = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bs != null) bs.setBackgroundColor(ThemeManager.getBgColor(requireContext()));
        }
    }
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.sheet_taxi_tracking, c, false);
    }
    @SuppressLint("SetJavaScriptEnabled")
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        Bundle args = getArguments(); if (args == null) return;
        v.setBackgroundColor(ThemeManager.getBgColor(requireContext()));
        WebView webMap = v.findViewById(R.id.webTrackingMap);
        TextView tvStatus = v.findViewById(R.id.tvTrackingStatus);
        TextView tvTimer = v.findViewById(R.id.tvTrackingTimer);
        TextView tvFrom = v.findViewById(R.id.tvTrackingFrom);
        TextView tvTo = v.findViewById(R.id.tvTrackingTo);
        TextView tvPrice = v.findViewById(R.id.tvTrackingPrice);
        TextView tvCar = v.findViewById(R.id.tvTrackingCar);
        TextView btnCancel = v.findViewById(R.id.btnTrackingCancel);
        if (tvFrom != null) tvFrom.setText(args.getString("from","My location"));
        if (tvTo != null) tvTo.setText(args.getString("to","Destination"));
        if (tvPrice != null) tvPrice.setText(String.format("%.0f \u20bd", args.getDouble("price")));
        if (tvCar != null) tvCar.setText(args.getString("cls") + " \u2022 Toyota Camry \u0410123\u0412\u0421777");
        // Вычислить прогресс поездки на основе времени
        SharedPreferences prefs = requireContext().getSharedPreferences("active_ride", 0);
        long startTime = prefs.getLong("time", System.currentTimeMillis());
        long elapsed = System.currentTimeMillis() - startTime;
        long totalMs = 25 * 60 * 1000;
        double progress = Math.min(1.0, (double)elapsed / totalMs);
        // Позиция водителя на основе прогресса
        double fromLat = 55.748, fromLng = 37.610;
        double pickupLat = 55.7558, pickupLng = 37.6173;
        double destLat = 55.762, destLng = 37.625;
        double driverLat, driverLng;
        String currentStatus;
        if (progress < 0.3) {
            // Едет к пассажиру
            double p = progress / 0.3;
            driverLat = fromLat + (pickupLat - fromLat) * p;
            driverLng = fromLng + (pickupLng - fromLng) * p;
            currentStatus = com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.taxi_st_coming);
        } else if (progress < 0.4) {
            // Ждёт у пассажира
            driverLat = pickupLat; driverLng = pickupLng;
            currentStatus = com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.taxi_st_waiting);
        } else {
            // Везёт до назначения
            double p = (progress - 0.4) / 0.6;
            driverLat = pickupLat + (destLat - pickupLat) * p;
            driverLng = pickupLng + (destLng - pickupLng) * p;
            currentStatus = com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.taxi_st_ontheway);
        }
        if (progress >= 1.0) currentStatus = com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.taxi_st_arrived);
        final String statusText = currentStatus;
        final double dLat = driverLat, dLng = driverLng;
        if (tvStatus != null) { tvStatus.setText(statusText); tvStatus.setTextColor(0xFF4CAF50); }
        // Карта с правильной позицией водителя
        if (webMap != null) {
            webMap.getSettings().setJavaScriptEnabled(true);
            webMap.getSettings().setDomStorageEnabled(true);
            webMap.getSettings().setUserAgentString("Mozilla/5.0 Chrome/91.0");
            String html = "<!DOCTYPE html><html><head>" +
                "<meta name='viewport' content='width=device-width,initial-scale=1'>" +
                "<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'/>" +
                "<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script>" +
                "<style>*{margin:0;padding:0}#map{width:100vw;height:250px}</style></head><body>" +
                "<div id='map'></div><script>" +
                "var map=L.map('map',{zoomControl:false}).setView(["+dLat+","+dLng+"],14);" +
                "L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png',{subdomains:'abcd',maxZoom:19}).addTo(map);" +
                "var carIcon=L.divIcon({html:'<div style=\"font-size:22px\">&#x1F697;</div>',iconSize:[28,28]});" +
                "var greenIcon=L.divIcon({html:'<div style=\"width:12px;height:12px;background:#4CAF50;border-radius:50%;border:2px solid white\"></div>',iconSize:[12,12]});" +
                "var redIcon=L.divIcon({html:'<div style=\"width:12px;height:12px;background:#FF3B30;border-radius:50%;border:2px solid white\"></div>',iconSize:[12,12]});" +
                "L.marker(["+pickupLat+","+pickupLng+"],{icon:greenIcon}).addTo(map).bindPopup('Pickup');" +
                "L.marker(["+destLat+","+destLng+"],{icon:redIcon}).addTo(map).bindPopup('Destination');" +
                "L.polyline([["+pickupLat+","+pickupLng+"],["+destLat+","+destLng+"]],{color:'#2979FF',weight:3,dashArray:'5,10'}).addTo(map);" +
                "var car=L.marker(["+dLat+","+dLng+"],{icon:carIcon}).addTo(map);" +
                // Анимировать от текущей позиции
                "var curLat="+dLat+",curLng="+dLng+";" +
                "var tLat="+destLat+",tLng="+destLng+";" +
                "setInterval(function(){" +
                "  curLat+=(tLat-curLat)*0.002;curLng+=(tLng-curLng)*0.002;" +
                "  car.setLatLng([curLat,curLng]);" +
                "},1000);" +
                "</script></body></html>";
            webMap.loadDataWithBaseURL("https://nexacity.app", html, "text/html", "UTF-8", null);
        }
        // Таймер с реальным оставшимся временем
        if (tvTimer != null) {
            long remaining = Math.max(0, totalMs - elapsed);
            if (remaining == 0) {
                tvTimer.setText(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.taxi_arrived));
            } else {
                timer = new CountDownTimer(remaining, 1000) {
                    @Override public void onTick(long ms) {
                        if (tvTimer!=null&&isAdded()) tvTimer.setText(String.format("%02d:%02d",ms/60000,(ms%60000)/1000));
                    }
                    @Override public void onFinish() {
                        if (tvTimer!=null&&isAdded()) tvTimer.setText(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.taxi_arrived));
                        if (tvStatus!=null&&isAdded()) { tvStatus.setText(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.taxi_arrived_check)); tvStatus.setTextColor(0xFF4CAF50); }
                    }
                }.start();
            }
        }
        if (btnCancel != null) btnCancel.setOnClickListener(b -> {
            requireContext().getSharedPreferences("active_ride",0).edit().clear().apply();
            if (timer != null) timer.cancel();
            Toast.makeText(requireContext(),com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.taxi_ride_cancelled),Toast.LENGTH_SHORT).show();
            dismiss();
        });
    }
    @Override public void onDestroyView() { super.onDestroyView(); if (timer!=null){timer.cancel();timer=null;} }
}