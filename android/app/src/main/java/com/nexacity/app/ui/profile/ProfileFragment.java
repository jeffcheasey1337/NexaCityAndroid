package com.nexacity.app.ui.profile;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.ui.auth.LoginActivity;
import com.nexacity.app.ui.taxi.TaxiTrackingSheet;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
import java.util.List;
public class ProfileFragment extends Fragment {
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_profile, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        TextView tvName = v.findViewById(R.id.tvProfileName);
        TextView tvEmail = v.findViewById(R.id.tvProfileEmail);
        TextView tvLevel = v.findViewById(R.id.tvProfileLevel);
        TextView tvCoins = v.findViewById(R.id.tvProfileCoins);
        Button btnLogout = v.findViewById(R.id.btnLogout);
        View btnSettings = v.findViewById(R.id.btnSettings);
        View btnNotifications = v.findViewById(R.id.btnNotifications);
        RecyclerView rvOrders = v.findViewById(R.id.rvProfileOrders);
        TextView tvOrdersEmpty = v.findViewById(R.id.tvOrdersEmpty);
        LinearLayout llActiveRide = v.findViewById(R.id.llActiveRide);
        TextView tvActiveRide = v.findViewById(R.id.tvActiveRide);
        // Загрузить профиль
        RetrofitClient.api().getMe().enqueue(new Callback<ApiResponse<UserModel>>() {
            @Override public void onResponse(Call<ApiResponse<UserModel>> c, Response<ApiResponse<UserModel>> r) {
                if (!isAdded() || r.body() == null || r.body().data == null) return;
                UserModel u = r.body().data;
                if (tvName != null) tvName.setText(u.name != null ? u.name : "User");
                if (tvEmail != null) tvEmail.setText(u.email);
                if (tvLevel != null) tvLevel.setText("Level " + u.level);
                if (tvCoins != null) tvCoins.setText(String.valueOf(u.nexaCoins));
            }
            @Override public void onFailure(Call<ApiResponse<UserModel>> c, Throwable t) {}
        });
        // Активная поездка
        SharedPreferences prefs = requireContext().getSharedPreferences("active_ride", 0);
        String rideClass = prefs.getString("class", null);
        if (rideClass != null && llActiveRide != null) {
            llActiveRide.setVisibility(View.VISIBLE);
            float price = prefs.getFloat("price", 0);
            String to = prefs.getString("to", "");
            String from = prefs.getString("from", "My location");
            if (tvActiveRide != null)
                tvActiveRide.setText("🚖 " + rideClass + " → " + to + " • " + (int)price + " ₽");
            llActiveRide.setOnClickListener(b -> {
                TaxiTrackingSheet sheet = TaxiTrackingSheet.newInstance(rideClass, price, from, to);
                sheet.show(getChildFragmentManager(), "tracking");
            });
        }
        // Заказы
        if (rvOrders != null) {
            rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
            rvOrders.setNestedScrollingEnabled(false);
            RetrofitClient.api().getMyOrders().enqueue(new Callback<ApiResponse<List<OrderModel>>>() {
                @Override public void onResponse(Call<ApiResponse<List<OrderModel>>> c, Response<ApiResponse<List<OrderModel>>> r) {
                    if (!isAdded()) return;
                    if (r.isSuccessful() && r.body() != null && r.body().data != null && !r.body().data.isEmpty()) {
                        if (tvOrdersEmpty != null) tvOrdersEmpty.setVisibility(View.GONE);
                        rvOrders.setAdapter(new OrderAdapter(r.body().data, order -> {
                            OrderDetailSheet sheet = OrderDetailSheet.newInstance(order);
                            sheet.show(getChildFragmentManager(), "order_detail");
                        }));
                    } else {
                        if (tvOrdersEmpty != null) tvOrdersEmpty.setVisibility(View.VISIBLE);
                    }
                }
                @Override public void onFailure(Call<ApiResponse<List<OrderModel>>> c, Throwable t) {}
            });
        }
        // Настройки
        if (btnSettings != null) btnSettings.setOnClickListener(b -> {
            try {
                Navigation.findNavController(requireView()).navigate(R.id.settingsFragment);
            } catch (Exception e) {
                Toast.makeText(requireContext(), "Opening settings...", Toast.LENGTH_SHORT).show();
            }
        });
        if (btnNotifications != null) btnNotifications.setOnClickListener(b ->
            Toast.makeText(requireContext(), "Notifications settings coming soon", Toast.LENGTH_SHORT).show());
        // Выход
        if (btnLogout != null) btnLogout.setOnClickListener(b -> {
            SessionManager.get(requireContext()).clear();
            requireContext().getSharedPreferences("active_ride", 0).edit().clear().apply();
            startActivity(new Intent(requireContext(), LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
        });
    }
}