package com.nexacity.app.ui.rental;
import android.os.Bundle;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.adapter.RentalAdapter;
import com.nexacity.app.model.RentalModel;
import com.nexacity.app.utils.SessionManager;
import org.json.*;
import java.util.*;
public class RentalFragment extends Fragment {
    private RentalAdapter adapter;
    private String selectedType = null;
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_rental, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        RecyclerView rv = v.findViewById(R.id.rvRentals);
        ProgressBar pb = v.findViewById(R.id.progressBar);
        LinearLayout llFilters = v.findViewById(R.id.llFilters);
        adapter = new RentalAdapter(rental -> showRentalDetail(rental));
        if (rv != null) { rv.setLayoutManager(new LinearLayoutManager(requireContext())); rv.setAdapter(adapter); }
        // Фильтры по типу
        String[] types = {"All", "Apartment", "Villa", "House", "Studio"};
        if (llFilters != null) {
            for (String type : types) {
                TextView chip = new TextView(requireContext());
                chip.setText(typeLabel(type)); chip.setTextColor(0xFFFFFFFF); chip.setTextSize(13);
                chip.setPadding(24, 12, 24, 12); chip.setBackground(getChipBg(type.equals("All")));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMarginEnd(8); chip.setLayoutParams(lp);
                chip.setOnClickListener(b -> {
                    selectedType = type.equals("All") ? null : type;
                    for (int i2 = 0; i2 < llFilters.getChildCount(); i2++)
                        llFilters.getChildAt(i2).setBackground(getChipBg(false));
                    chip.setBackground(getChipBg(true));
                    loadRentals(pb);
                });
                llFilters.addView(chip);
            }
        }
        loadRentals(pb);
    }
    private String typeLabel(String type) {
        switch (type) {
            case "Apartment": return getString(R.string.filter_apartment);
            case "Villa":     return getString(R.string.filter_villa);
            case "House":     return getString(R.string.filter_house);
            case "Studio":    return getString(R.string.filter_studio);
            default:          return getString(R.string.filter_all);
        }
    }
    private android.graphics.drawable.GradientDrawable getChipBg(boolean selected) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setCornerRadius(20); d.setColor(selected ? 0xFF2979FF : 0xFF2A2A2A);
        return d;
    }
    private void loadRentals(ProgressBar pb) {
        if (pb != null) pb.setVisibility(View.VISIBLE);
        String token = SessionManager.get(requireContext()).getAccessToken();
        String url = "http://10.0.2.2:8080/api/v1/rentals?page=1" + (selectedType != null ? "&type=" + selectedType : "");
        new Thread(() -> {
            try {
                okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
                okhttp3.Request req = new okhttp3.Request.Builder()
                    .url(url).addHeader("Authorization", "Bearer " + token).build();
                okhttp3.Response response = client.newCall(req).execute();
                String body = response.body().string();
                Log.d("RentalFragment", "Response: " + body.substring(0, Math.min(200, body.length())));
                JSONObject json = new JSONObject(body);
                JSONArray data = json.getJSONArray("data");
                List<RentalModel> items = new ArrayList<>();
                for (int i = 0; i < data.length(); i++) {
                    JSONObject obj = data.getJSONObject(i);
                    RentalModel r = new RentalModel();
                    r.id = obj.optLong("id");
                    r.title = obj.optString("title");
                    r.description = obj.optString("description");
                    r.type = obj.optString("type");
                    r.address = obj.optString("address");
                    r.imageUrl = obj.optString("imageUrl");
                    r.pricePerNight = obj.optDouble("pricePerDay");
                    r.rooms = obj.optInt("rooms", 1);
                    r.areaSqm = obj.optInt("maxGuests", 4) * 10.0;
                    r.isAvailable = obj.optBoolean("available", true);
                    items.add(r);
                }
                if (isAdded()) requireActivity().runOnUiThread(() -> {
                    if (pb != null) pb.setVisibility(View.GONE);
                    adapter.submitList(items);
                });
            } catch (Exception e) {
                Log.e("RentalFragment", e.getMessage(), e);
                if (isAdded()) requireActivity().runOnUiThread(() -> { if (pb != null) pb.setVisibility(View.GONE); });
            }
        }).start();
    }
    private void showRentalDetail(RentalModel rental) {
        RentalDetailSheet sheet = RentalDetailSheet.newInstance(rental);
        sheet.show(getChildFragmentManager(), "rental_detail");
    }
}