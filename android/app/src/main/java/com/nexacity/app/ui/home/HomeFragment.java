package com.nexacity.app.ui.home;
import android.os.Bundle;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.SessionManager;
import org.json.*;
import java.util.*;
public class HomeFragment extends Fragment {
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_home, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        // Приветствие
        TextView tvGreeting = v.findViewById(R.id.tvGreeting);
        TextView tvName = v.findViewById(R.id.tvUserName);
        String name = SessionManager.get(requireContext()).getUserName();
        if (tvName != null) tvName.setText(name != null && !name.isEmpty() ? name : "NexaCity");
        if (tvGreeting != null) {
            int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
            tvGreeting.setText(hour < 12 ? "Good morning! ☀️" : hour < 18 ? "Good afternoon! 👋" : "Good evening! 🌙");
        }
        // Quick actions
        View qaFood = v.findViewById(R.id.qaFood);
        View qaMarket = v.findViewById(R.id.qaMarket);
        View qaTaxi = v.findViewById(R.id.qaTaxi);
        View qaRental = v.findViewById(R.id.qaRental);
        if (qaFood!=null) qaFood.setOnClickListener(b -> Navigation.findNavController(v).navigate(R.id.foodFragment));
        if (qaMarket!=null) qaMarket.setOnClickListener(b -> Navigation.findNavController(v).navigate(R.id.marketFragment));
        if (qaTaxi!=null) qaTaxi.setOnClickListener(b -> Navigation.findNavController(v).navigate(R.id.taxiFragment));
        if (qaRental!=null) qaRental.setOnClickListener(b -> Navigation.findNavController(v).navigate(R.id.rentalFragment));
        // See all
        TextView tvSeeAllProducts = v.findViewById(R.id.tvSeeAllProducts);
        TextView tvSeeAllRest = v.findViewById(R.id.tvSeeAllRest);
        TextView tvSeeAllRental = v.findViewById(R.id.tvSeeAllRental);
        if (tvSeeAllProducts!=null) tvSeeAllProducts.setOnClickListener(b -> Navigation.findNavController(v).navigate(R.id.marketFragment));
        if (tvSeeAllRest!=null) tvSeeAllRest.setOnClickListener(b -> Navigation.findNavController(v).navigate(R.id.foodFragment));
        if (tvSeeAllRental!=null) tvSeeAllRental.setOnClickListener(b -> Navigation.findNavController(v).navigate(R.id.rentalFragment));
        // RecyclerViews
        RecyclerView rvProducts = v.findViewById(R.id.rvFeaturedProducts);
        RecyclerView rvRestaurants = v.findViewById(R.id.rvRestaurants);
        RecyclerView rvRentals = v.findViewById(R.id.rvHomeRentals);
        if (rvProducts!=null) rvProducts.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        if (rvRestaurants!=null) rvRestaurants.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        if (rvRentals!=null) rvRentals.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        String token = SessionManager.get(requireContext()).getAccessToken();
        loadProducts(rvProducts, token);
        loadRestaurants(rvRestaurants, token);
        loadRentals(rvRentals, token);
    }
    private void loadProducts(RecyclerView rv, String token) {
        if (rv == null) return;
        new Thread(() -> {
            try {
                okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
                okhttp3.Request req = new okhttp3.Request.Builder()
                    .url("http://10.0.2.2:8080/api/v1/products?page=1")
                    .addHeader("Authorization","Bearer "+token).build();
                String body = client.newCall(req).execute().body().string();
                JSONArray data = new JSONObject(body).getJSONArray("data");
                List<ProductModel> items = new ArrayList<>();
                for (int i=0;i<Math.min(data.length(),6);i++) {
                    JSONObject o = data.getJSONObject(i);
                    ProductModel p = new ProductModel();
                    p.id=o.optLong("id"); p.title=o.optString("title"); p.name=p.title;
                    p.imageUrl=o.optString("imageUrl"); p.price=o.optDouble("price");
                    items.add(p);
                }
                if (isAdded()) requireActivity().runOnUiThread(() -> rv.setAdapter(new HomeProductAdapter(items)));
            } catch (Exception e) { Log.e("Home",e.getMessage()); }
        }).start();
    }
    private void loadRestaurants(RecyclerView rv, String token) {
        if (rv == null) return;
        new Thread(() -> {
            try {
                okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
                okhttp3.Request req = new okhttp3.Request.Builder()
                    .url("http://10.0.2.2:8080/api/v1/restaurants")
                    .addHeader("Authorization","Bearer "+token).build();
                String body = client.newCall(req).execute().body().string();
                JSONArray data = new JSONObject(body).getJSONArray("data");
                List<RestaurantModel> items = new ArrayList<>();
                for (int i=0;i<Math.min(data.length(),5);i++) {
                    JSONObject o = data.getJSONObject(i);
                    RestaurantModel r = new RestaurantModel();
                    r.id=o.optLong("id"); r.name=o.optString("name");
                    r.imageUrl=o.optString("imageUrl"); r.rating=o.optDouble("rating",4.5);
                    r.deliveryTimeMin=o.optInt("deliveryTimeMin",20); r.deliveryTimeMax=o.optInt("deliveryTimeMax",35);
                    items.add(r);
                }
                if (isAdded()) requireActivity().runOnUiThread(() -> rv.setAdapter(new HomeRestaurantAdapter(items)));
            } catch (Exception e) { Log.e("Home",e.getMessage()); }
        }).start();
    }
    private void loadRentals(RecyclerView rv, String token) {
        if (rv == null) return;
        new Thread(() -> {
            try {
                okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
                okhttp3.Request req = new okhttp3.Request.Builder()
                    .url("http://10.0.2.2:8080/api/v1/rentals")
                    .addHeader("Authorization","Bearer "+token).build();
                String body = client.newCall(req).execute().body().string();
                JSONArray data = new JSONObject(body).getJSONArray("data");
                List<RentalModel> items = new ArrayList<>();
                for (int i=0;i<Math.min(data.length(),5);i++) {
                    JSONObject o = data.getJSONObject(i);
                    RentalModel r = new RentalModel();
                    r.id=o.optLong("id"); r.title=o.optString("title");
                    r.imageUrl=o.optString("imageUrl"); r.pricePerDay=o.optDouble("pricePerDay",0);
                    items.add(r);
                }
                if (isAdded()) requireActivity().runOnUiThread(() -> rv.setAdapter(new HomeRentalAdapter(items)));
            } catch (Exception e) { Log.e("Home",e.getMessage()); }
        }).start();
    }
}