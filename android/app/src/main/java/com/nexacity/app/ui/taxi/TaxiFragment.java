package com.nexacity.app.ui.taxi;
import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.Handler;
import android.text.*;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.utils.SessionManager;
import org.json.*;
import java.net.URLEncoder;
import java.util.*;
public class TaxiFragment extends Fragment {
    private String selectedClass = "Economy";
    private double selectedPrice = 249;
    private double toLat = 0, toLng = 0;
    private TextView tvPrice, tvEta, tvDistance, btnBook;
    private EditText etTo;
    private ListView lvSuggestions;
    private WebView webMap;
    private Handler searchHandler = new Handler();
    private Runnable searchRunnable;
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_taxi, c, false);
    }
    @SuppressLint("SetJavaScriptEnabled")
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        tvPrice = v.findViewById(R.id.tvPrice);
        tvEta = v.findViewById(R.id.tvEta);
        tvDistance = v.findViewById(R.id.tvDistance);
        btnBook = v.findViewById(R.id.btnBook);
        etTo = v.findViewById(R.id.etTo);
        lvSuggestions = v.findViewById(R.id.lvSuggestions);
        webMap = v.findViewById(R.id.webMap);
        setupMap();
        setupCarClasses(v);
        setupAddressSearch();
        if (btnBook != null) btnBook.setOnClickListener(b -> bookRide());
    }
    @SuppressLint("SetJavaScriptEnabled")
    private void setupMap() {
        if (webMap == null) return;
        webMap.getSettings().setJavaScriptEnabled(true);
        webMap.getSettings().setDomStorageEnabled(true);
        webMap.getSettings().setUserAgentString("Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 Chrome/91.0 Mobile Safari/537.36");
        webMap.setWebChromeClient(new WebChromeClient());
        String html = "<!DOCTYPE html><html><head>" +
            "<meta name='viewport' content='width=device-width,initial-scale=1'>" +
            "<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'/>" +
            "<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script>" +
            "<style>*{margin:0;padding:0}#map{width:100vw;height:100vh}</style></head><body>" +
            "<div id='map'></div><script>" +
            "var map=L.map('map').setView([55.7558,37.6173],13);" +
            "L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png',{subdomains:'abcd',maxZoom:19}).addTo(map);" +
            "var fromIcon=L.divIcon({html:'<div style=\"width:14px;height:14px;background:#4CAF50;border-radius:50%;border:2px solid white\"></div>',iconSize:[14,14]});" +
            "var toIcon=L.divIcon({html:'<div style=\"width:14px;height:14px;background:#FF3B30;border-radius:50%;border:2px solid white\"></div>',iconSize:[14,14]});" +
            "L.marker([55.7558,37.6173],{icon:fromIcon}).addTo(map).bindPopup('Your location').openPopup();" +
            "var toM=null,line=null;" +
            "function setDestination(lat,lng,name){" +
            "  if(toM)map.removeLayer(toM);" +
            "  if(line)map.removeLayer(line);" +
            "  toM=L.marker([lat,lng],{icon:toIcon}).addTo(map).bindPopup(name).openPopup();" +
            "  line=L.polyline([[55.7558,37.6173],[lat,lng]],{color:'#2979FF',weight:3,dashArray:'5,10'}).addTo(map);" +
            "  var bounds=L.latLngBounds([[55.7558,37.6173],[lat,lng]]);" +
            "  map.fitBounds(bounds,{padding:[50,50]});" +
            "}" +
            "map.on('click',function(e){" +
            "  Android.onMapClick(e.latlng.lat+'|'+e.latlng.lng);" +
            "  setDestination(e.latlng.lat,e.latlng.lng,'Destination');" +
            "});" +
            "</script></body></html>";
        webMap.addJavascriptInterface(new Object() {
            @JavascriptInterface public void onMapClick(String coords) {
                if (!isAdded()) return;
                String[] p = coords.split("\\|");
                double lat = Double.parseDouble(p[0]);
                double lng = Double.parseDouble(p[1]);
                toLat = lat; toLng = lng;
                reverseGeocode(lat, lng);
            }
        }, "Android");
        webMap.loadDataWithBaseURL("https://nexacity.app", html, "text/html", "UTF-8", null);
    }
    private void reverseGeocode(double lat, double lng) {
        new Thread(() -> {
            try {
                String url = "https://nominatim.openstreetmap.org/reverse?lat="+lat+"&lon="+lng+"&format=json&accept-language=ru";
                okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
                okhttp3.Request req = new okhttp3.Request.Builder().url(url)
                    .addHeader("User-Agent", "NexaCity/1.0").build();
                okhttp3.Response resp = client.newCall(req).execute();
                String body = resp.body().string();
                JSONObject json = new JSONObject(body);
                String address = json.optString("display_name", "");
                // Укоротить адрес
                String[] parts = address.split(", ");
                String shortAddr = parts.length >= 2 ? parts[0] + ", " + parts[1] : address;
                if (isAdded()) requireActivity().runOnUiThread(() -> {
                    if (etTo != null) { etTo.setText(shortAddr); etTo.setSelection(shortAddr.length()); }
                    if (lvSuggestions != null) lvSuggestions.setVisibility(View.GONE);
                    updateDistance(lat, lng);
                });
            } catch (Exception ignored) {}
        }).start();
    }
    private void setupAddressSearch() {
        if (etTo == null) return;
        etTo.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);
                if (s.length() < 3) { if (lvSuggestions != null) lvSuggestions.setVisibility(View.GONE); return; }
                searchRunnable = () -> searchAddress(s.toString());
                searchHandler.postDelayed(searchRunnable, 500); // debounce 500ms
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }
    private void searchAddress(String query) {
        new Thread(() -> {
            try {
                String encoded = URLEncoder.encode(query + " Москва", "UTF-8");
                String url = "https://nominatim.openstreetmap.org/search?q="+encoded+"&format=json&limit=5&accept-language=ru&countrycodes=ru";
                okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
                okhttp3.Request req = new okhttp3.Request.Builder().url(url)
                    .addHeader("User-Agent", "NexaCity/1.0").build();
                okhttp3.Response resp = client.newCall(req).execute();
                JSONArray results = new JSONArray(resp.body().string());
                List<String> names = new ArrayList<>();
                List<double[]> coords = new ArrayList<>();
                for (int i = 0; i < results.length(); i++) {
                    JSONObject obj = results.getJSONObject(i);
                    String name = obj.optString("display_name","");
                    String[] parts = name.split(", ");
                    names.add(parts.length >= 2 ? parts[0]+", "+parts[1] : name);
                    coords.add(new double[]{obj.optDouble("lat"), obj.optDouble("lon")});
                }
                if (isAdded()) requireActivity().runOnUiThread(() -> {
                    if (lvSuggestions == null) return;
                    if (names.isEmpty()) { lvSuggestions.setVisibility(View.GONE); return; }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                        android.R.layout.simple_list_item_1, names);
                    // Тёмный фон для списка
                    lvSuggestions.setBackgroundColor(0xFF1E1E1E);
                    lvSuggestions.setAdapter(adapter);
                    lvSuggestions.setVisibility(View.VISIBLE);
                    lvSuggestions.setOnItemClickListener((parent, v, pos, id) -> {
                        String selected = names.get(pos);
                        double[] coord = coords.get(pos);
                        toLat = coord[0]; toLng = coord[1];
                        if (etTo != null) { etTo.setText(selected); etTo.clearFocus(); }
                        lvSuggestions.setVisibility(View.GONE);
                        updateDistance(coord[0], coord[1]);
                        // Переместить маркер на карте
                        if (webMap != null) webMap.evaluateJavascript(
                            "setDestination("+coord[0]+","+coord[1]+",'"+selected.replace("'","")+"');", null);
                    });
                });
            } catch (Exception ignored) {}
        }).start();
    }
    private void updateDistance(double lat, double lng) {
        double dLat = lat - 55.7558, dLng = lng - 37.6173;
        double dist = Math.sqrt(dLat*dLat + dLng*dLng) * 111;
        int minutes = Math.max(3, (int)(dist * 2));
        if (tvDistance != null) tvDistance.setText(String.format("%.1f km", dist));
        if (tvEta != null) tvEta.setText("Driver in " + minutes + " min");
        // Обновить цену по расстоянию
        double price = selectedPrice + dist * 15;
        if (tvPrice != null) tvPrice.setText(String.format("%.0f ₽", price));
    }
    private void setupCarClasses(View v) {
        RecyclerView rv = v.findViewById(R.id.rvCarClasses);
        if (rv == null) return;
        rv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        String[][] classes = {
            {"🚗","Economy","249"},{"🚙","Comfort","399"},{"🏎️","Business","699"},{"🚐","Minivan","599"}
        };
        rv.setAdapter(new TaxiClassAdapter(classes, (name, price) -> {
            selectedClass = name; selectedPrice = Double.parseDouble(price);
            if (tvPrice != null) tvPrice.setText(price + " ₽");
        }));
    }
    private void bookRide() {
        String dest = etTo != null ? etTo.getText().toString().trim() : "";
        if (dest.isEmpty()) { Toast.makeText(requireContext(), "Enter destination", Toast.LENGTH_SHORT).show(); return; }
        if (btnBook != null) { btnBook.setText("Searching..."); btnBook.setEnabled(false); }
        String token = SessionManager.get(requireContext()).getAccessToken();
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("fromAddress","Moscow, my location");
                body.put("toAddress", dest);
                body.put("carClass", selectedClass);
                body.put("price", selectedPrice);
                okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
                okhttp3.Request req = new okhttp3.Request.Builder()
                    .url("http://10.0.2.2:8080/api/v1/taxi/book")
                    .addHeader("Authorization","Bearer "+token)
                    .post(okhttp3.RequestBody.create(body.toString(),okhttp3.MediaType.parse("application/json")))
                    .build();
                client.newCall(req).execute();
            } catch (Exception ignored) {}
            if (isAdded()) requireActivity().runOnUiThread(() -> {
                if (btnBook!=null){btnBook.setText("Book Taxi");btnBook.setEnabled(true);}
                TaxiFoundSheet sheet = TaxiFoundSheet.newInstance(selectedClass, selectedPrice, "My location", dest);
                sheet.show(getChildFragmentManager(), "taxi_found");
            });
        }).start();
    }
}