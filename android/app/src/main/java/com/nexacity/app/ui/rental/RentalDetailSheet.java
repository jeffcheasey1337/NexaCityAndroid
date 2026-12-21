package com.nexacity.app.ui.rental;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import androidx.annotation.*;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.nexacity.app.R;
import com.nexacity.app.model.RentalModel;
import com.nexacity.app.utils.SessionManager;
import org.json.JSONObject;
import java.util.Calendar;
public class RentalDetailSheet extends BottomSheetDialogFragment {
    private static final String ARG_ID="id",ARG_TITLE="title",ARG_DESC="desc",
        ARG_IMG="img",ARG_PRICE="price",ARG_ROOMS="rooms",ARG_TYPE="type",ARG_ADDR="addr";
    private String checkinDate="", checkoutDate="";
    private double pricePerNight;
    public static RentalDetailSheet newInstance(RentalModel r) {
        RentalDetailSheet f = new RentalDetailSheet();
        Bundle b = new Bundle();
        b.putLong(ARG_ID, r.id);
        b.putString(ARG_TITLE, r.title);
        b.putString(ARG_DESC, r.description);
        b.putString(ARG_IMG, r.imageUrl);
        b.putDouble(ARG_PRICE, r.pricePerNight > 0 ? r.pricePerNight : r.pricePerDay > 0 ? r.pricePerDay : r.pricePerMonth);
        b.putInt(ARG_ROOMS, r.rooms);
        b.putString(ARG_TYPE, r.type);
        b.putString(ARG_ADDR, r.address != null ? r.address : "Moscow, Russia");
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
        return i.inflate(R.layout.sheet_rental_detail, c, false);
    }
    @SuppressLint("SetJavaScriptEnabled")
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        Bundle args = getArguments(); if (args == null) return;
        pricePerNight = args.getDouble(ARG_PRICE);
        ImageView ivPhoto = v.findViewById(R.id.ivRentalDetailPhoto);
        TextView tvTitle = v.findViewById(R.id.tvRentalDetailTitle);
        TextView tvType = v.findViewById(R.id.tvRentalDetailType);
        TextView tvDesc = v.findViewById(R.id.tvRentalDetailDesc);
        TextView tvPrice = v.findViewById(R.id.tvRentalDetailPrice);
        TextView tvRooms = v.findViewById(R.id.tvRentalDetailRooms);
        TextView tvCheckin = v.findViewById(R.id.tvCheckin);
        TextView tvCheckout = v.findViewById(R.id.tvCheckout);
        TextView tvTotal = v.findViewById(R.id.tvRentalTotal);
        TextView btnBook = v.findViewById(R.id.btnRentalDetailBook);
        WebView webMap = v.findViewById(R.id.webRentalMap);
        if (tvTitle != null) tvTitle.setText(args.getString(ARG_TITLE));
        if (tvType != null) tvType.setText(args.getString(ARG_TYPE));
        if (tvDesc != null) tvDesc.setText(args.getString(ARG_DESC));
        if (tvPrice != null) tvPrice.setText(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.rental_price_night, String.format("%.0f", pricePerNight)));
        if (tvRooms != null) tvRooms.setText(args.getInt(ARG_ROOMS) + " rooms");
        if (ivPhoto != null && args.getString(ARG_IMG) != null)
            Glide.with(this).load(args.getString(ARG_IMG)).centerCrop().into(ivPhoto);
        // OpenStreetMap
        if (webMap != null) {
            webMap.getSettings().setJavaScriptEnabled(true);
            String html = "<!DOCTYPE html><html><head>" +
                "<meta name='viewport' content='width=device-width,initial-scale=1'>" +
                "<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'/>" +
                "<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script>" +
                "<style>body,html,#map{margin:0;padding:0;width:100%;height:180px;}</style></head><body>" +
                "<div id='map'></div><script>" +
                "var map=L.map('map',{zoomControl:false,dragging:false}).setView([55.7558,37.6173],13);" +
                "L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png',{maxZoom:19,subdomains:'abcd'}).addTo(map);" +
                "L.marker([55.7558,37.6173]).addTo(map).bindPopup('" + args.getString(ARG_TITLE) + "').openPopup();" +
                "</script></body></html>";
            webMap.loadDataWithBaseURL("https://openstreetmap.org", html, "text/html", "UTF-8", null);
        }
        // Даты
        if (tvCheckin != null) tvCheckin.setOnClickListener(b -> showDatePicker(true, tvCheckin, tvTotal));
        if (tvCheckout != null) tvCheckout.setOnClickListener(b -> showDatePicker(false, tvCheckout, tvTotal));
        if (btnBook != null) btnBook.setOnClickListener(b -> {
            if (checkinDate.isEmpty() || checkoutDate.isEmpty()) {
                Toast.makeText(requireContext(), com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.msg_select_dates), Toast.LENGTH_SHORT).show();
                return;
            }
            bookRental(args.getLong(ARG_ID), args.getString(ARG_TITLE));
        });
    }
    private void showDatePicker(boolean isCheckin, TextView tv, TextView tvTotal) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (view, y, m, d) -> {
            String date = String.format("%02d.%02d.%d", d, m+1, y);
            tv.setText("📅 " + date);
            tv.setTextColor(0xFFFFFFFF);
            if (isCheckin) checkinDate = date; else checkoutDate = date;
            updateTotal(tvTotal);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }
    private void updateTotal(TextView tvTotal) {
        if (!checkinDate.isEmpty() && !checkoutDate.isEmpty() && tvTotal != null) {
            tvTotal.setText(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.rental_total_nights, String.format("%.0f", pricePerNight * 3)));
        }
    }
    private void bookRental(long id, String title) {
        String token = SessionManager.get(requireContext()).getAccessToken();
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("checkIn", checkinDate); body.put("checkOut", checkoutDate);
                okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
                okhttp3.Request req = new okhttp3.Request.Builder()
                    .url("http://10.0.2.2:8080/api/v1/rentals/" + id + "/book")
                    .addHeader("Authorization", "Bearer " + token)
                    .post(okhttp3.RequestBody.create(body.toString(), okhttp3.MediaType.parse("application/json")))
                    .build();
                client.newCall(req).execute();
            } catch (Exception ignored) {}
            if (isAdded()) requireActivity().runOnUiThread(() -> showBookingConfirmation(title));
        }).start();
    }
    private void showBookingConfirmation(String title) {
        new android.app.AlertDialog.Builder(requireContext())
            .setTitle(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.rental_booking_title))
            .setMessage(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.rental_booking_message, title, checkinDate, checkoutDate))
            .setPositiveButton("OK", (d, w) -> dismiss())
            .show();
    }
}