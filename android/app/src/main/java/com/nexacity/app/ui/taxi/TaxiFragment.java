package com.nexacity.app.ui.taxi;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.webkit.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.nexacity.app.R;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.Executors;

public class TaxiFragment extends Fragment {

    private WebView taxiMap;
    private EditText etFrom, etTo;
    private LinearLayout btnBookTaxi, taxiClassContainer;
    private TextView tvBookPrice, tvBtnPrice, tvEta;
    private View taxiTopPanel, taxiBottomCard;
    private ImageButton btnLocateMe, btnSwapPoints;

    private int selectedClassIdx = 0;
    private double fromLat = 55.7558, fromLon = 37.6173;
    private double toLat, toLon;
    private boolean fromSet = false, toSet = false;

    private static final String[] CLASS_NAMES  = {"Economy",  "Comfort", "Business", "Minivan"};
    private static final String[] CLASS_ICONS  = {"\uD83D\uDE97", "\uD83D\uDE99", "\uD83C\uDFCE\uFE0F", "\uD83D\uDE90"};
    private static final int[]    CLASS_PRICES = {249, 399, 699, 599};
    private static final int[]    CLASS_ETA    = {5,   7,   10,  8};

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        return i.inflate(R.layout.fragment_taxi, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        setupMap();
        buildClassCards();
        setupListeners();
        startEntranceAnimations();
    }

    private void bindViews(View v) {
        taxiMap          = v.findViewById(R.id.taxiMap);
        etFrom           = v.findViewById(R.id.etTaxiFrom);
        etTo             = v.findViewById(R.id.etTaxiTo);
        btnBookTaxi      = v.findViewById(R.id.btnBookTaxi);
        taxiClassContainer = v.findViewById(R.id.taxiClassContainer);
        tvBookPrice      = v.findViewById(R.id.tvBookPrice);
        tvBtnPrice       = v.findViewById(R.id.tvBtnPrice);
        tvEta            = v.findViewById(R.id.tvEta);
        taxiTopPanel     = v.findViewById(R.id.taxiTopPanel);
        taxiBottomCard   = v.findViewById(R.id.taxiBottomCard);
        btnLocateMe      = v.findViewById(R.id.btnLocateMe);
        btnSwapPoints    = v.findViewById(R.id.btnSwapPoints);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setupMap() {
        WebSettings ws = taxiMap.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        taxiMap.addJavascriptInterface(new MapInterface(), "Android");
        taxiMap.loadDataWithBaseURL("https://nexacity.app", buildMapHtml(), "text/html", "UTF-8", null);
    }

    private String buildMapHtml() {
        return "<!DOCTYPE html><html><head>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'/>"
            + "<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script>"
            + "<style>*{margin:0;padding:0}#map{width:100vw;height:100vh}"
            + ".leaflet-tile{filter:brightness(0.5) saturate(0.6)}</style></head><body>"
            + "<div id='map'></div><script>"
            + "var map=L.map('map',{zoomControl:false,attributionControl:false}).setView([55.7558,37.6173],12);"
            + "L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png').addTo(map);"
            + "var fromIcon=L.divIcon({html:'<div style=\"width:14px;height:14px;background:#10B981;border-radius:50%;border:3px solid #fff;box-shadow:0 0 10px #10B981\"></div>',iconSize:[14,14],iconAnchor:[7,7]});"
            + "var toIcon=L.divIcon({html:'<div style=\"width:14px;height:14px;background:#4F8EFF;border-radius:50%;border:3px solid #fff;box-shadow:0 0 10px #4F8EFF\"></div>',iconSize:[14,14],iconAnchor:[7,7]});"
            + "var fromM=L.marker([55.7558,37.6173],{icon:fromIcon}).addTo(map).bindPopup('Your location').openPopup();"
            + "var toM=null,routeLine=null;"
            + "map.on('click',function(e){Android.onMapClick(e.latlng.lat,e.latlng.lng)});"
            + "function setTo(lat,lng){"
            + "  if(toM)map.removeLayer(toM);"
            + "  toM=L.marker([lat,lng],{icon:toIcon}).addTo(map);"
            + "  if(routeLine)map.removeLayer(routeLine);"
            + "  routeLine=L.polyline([[55.7558,37.6173],[lat,lng]],{color:'#4F8EFF',weight:4,opacity:0.9,dashArray:'10,6'}).addTo(map);"
            + "  map.fitBounds(routeLine.getBounds(),{padding:[60,60]});"
            + "}"
            + "</script></body></html>";
    }

    private void buildClassCards() {
        taxiClassContainer.removeAllViews();
        for (int i = 0; i < CLASS_NAMES.length; i++) {
            final int idx = i;
            View card = buildCard(i, i == selectedClassIdx);
            card.setOnClickListener(v -> {
                selectedClassIdx = idx;
                buildClassCards();
                updatePriceUI();
                animatePress(card);
            });
            taxiClassContainer.addView(card);
            card.setAlpha(0f); card.setTranslationY(20f);
            card.animate().alpha(1f).translationY(0f)
                .setDuration(300).setStartDelay(300L + i * 60L)
                .setInterpolator(new OvershootInterpolator(1.5f)).start();
        }
    }

    private View buildCard(int idx, boolean selected) {
        LinearLayout card = new LinearLayout(requireContext());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dpToPx(80), dpToPx(90));
        lp.setMarginEnd(dpToPx(10));
        card.setLayoutParams(lp);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(android.view.Gravity.CENTER);
        card.setPadding(dpToPx(8), dpToPx(10), dpToPx(8), dpToPx(10));
        card.setBackground(requireContext().getDrawable(
            selected ? R.drawable.bg_button_gradient : R.drawable.bg_glass_card));

        TextView icon = new TextView(requireContext());
        icon.setText(CLASS_ICONS[idx]);
        icon.setTextSize(24f);
        icon.setGravity(android.view.Gravity.CENTER);
        card.addView(icon);

        TextView name = new TextView(requireContext());
        name.setText(getResources().getStringArray(com.nexacity.app.R.array.taxi_classes)[idx]);
        name.setTextSize(11f);
        name.setGravity(android.view.Gravity.CENTER);
        name.setTextColor(selected ? 0xFFFFFFFF : requireContext().getColor(R.color.textPrimary));
        card.addView(name);

        TextView price = new TextView(requireContext());
        price.setText(CLASS_PRICES[idx] + " ₽");
        price.setTextSize(10f);
        price.setGravity(android.view.Gravity.CENTER);
        price.setTextColor(selected ? 0xAAFFFFFF : requireContext().getColor(R.color.accentBlue));
        card.addView(price);

        return card;
    }

    private void updatePriceUI() {
        String p = CLASS_PRICES[selectedClassIdx] + " ₽";
        if (tvBookPrice != null) tvBookPrice.setText(p);
        if (tvBtnPrice  != null) tvBtnPrice.setText(p);
        if (tvEta != null) tvEta.setText(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.taxi_eta, CLASS_ETA[selectedClassIdx]));
    }

    private void setupListeners() {
        if (btnBookTaxi != null) btnBookTaxi.setOnClickListener(v -> {
            animatePress(v);
            bookTaxi();
        });
        if (btnLocateMe != null) btnLocateMe.setOnClickListener(v -> {
            animatePress(v);
            taxiMap.evaluateJavascript("map.setView([55.7558,37.6173],14)", null);
        });
        if (btnSwapPoints != null) btnSwapPoints.setOnClickListener(v -> {
            animatePress(v);
            String tmp = etFrom.getText().toString();
            etFrom.setText(etTo.getText());
            etTo.setText(tmp);
        });
        if (etTo != null) etTo.setOnEditorActionListener((v, a, e) -> {
            geocodeTo(etTo.getText().toString()); return false;
        });
    }

    private void geocodeTo(String address) {
        if (address.isEmpty()) return;
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                String q = URLEncoder.encode(address, "UTF-8");
                URL url = new URL("https://nominatim.openstreetmap.org/search?q=" + q + "&format=json&limit=1");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestProperty("User-Agent", "NexaCityApp/1.0");
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();
                String resp = sb.toString();
                int li = resp.indexOf("\"lat\":\"") + 7, le = resp.indexOf("\"", li);
                int oi = resp.indexOf("\"lon\":\"") + 7, oe = resp.indexOf("\"", oi);
                if (li > 7) {
                    double lat = Double.parseDouble(resp.substring(li, le));
                    double lon = Double.parseDouble(resp.substring(oi, oe));
                    toLat = lat; toLon = lon; toSet = true;
                    requireActivity().runOnUiThread(() -> {
                        taxiMap.evaluateJavascript("setTo(" + lat + "," + lon + ")", null);
                        updatePriceUI();
                    });
                }
            } catch (Exception ignored) {}
        });
    }

    private void bookTaxi() {
        String from = etFrom.getText().toString().trim();
        String to   = etTo.getText().toString().trim();
        if (to.isEmpty()) {
            Toast.makeText(requireContext(), com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.taxi_enter_dest), Toast.LENGTH_SHORT).show();
            return;
        }
        TaxiFoundSheet sheet = TaxiFoundSheet.newInstance(
            CLASS_NAMES[selectedClassIdx],
            CLASS_PRICES[selectedClassIdx],
            from.isEmpty() ? com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.taxi_my_location) : from, to);
        sheet.show(getChildFragmentManager(), "taxi_found");
    }

    private void startEntranceAnimations() {
        if (taxiTopPanel != null) {
            taxiTopPanel.setAlpha(0f); taxiTopPanel.setTranslationY(-20f);
            taxiTopPanel.animate().alpha(1f).translationY(0f)
                .setDuration(500).setStartDelay(200)
                .setInterpolator(new DecelerateInterpolator(2f)).start();
        }
        if (taxiBottomCard != null) {
            taxiBottomCard.setAlpha(0f); taxiBottomCard.setTranslationY(60f);
            taxiBottomCard.animate().alpha(1f).translationY(0f)
                .setDuration(500).setStartDelay(300)
                .setInterpolator(new DecelerateInterpolator(2f)).start();
        }
    }

    private class MapInterface {
        @JavascriptInterface
        public void onMapClick(double lat, double lng) {
            toLat = lat; toLon = lng; toSet = true;
            requireActivity().runOnUiThread(() -> {
                taxiMap.evaluateJavascript("setTo(" + lat + "," + lng + ")", null);
                if (etTo != null && etTo.getText().toString().isEmpty())
                    etTo.setText(String.format("%.4f, %.4f", lat, lng));
                updatePriceUI();
            });
        }
    }

    private void animatePress(View v) {
        v.animate().scaleX(0.94f).scaleY(0.94f).setDuration(80)
            .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(150)
                .setInterpolator(new OvershootInterpolator(2f)).start()).start();
    }

    private int dpToPx(int dp) {
        return (int)(dp * requireContext().getResources().getDisplayMetrics().density);
    }
}