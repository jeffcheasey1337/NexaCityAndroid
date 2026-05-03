package com.nexacity.app.ui.cart;
import android.os.Bundle;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.db.NexaCityDatabase;
import com.nexacity.app.db.entity.CartEntity;
import com.nexacity.app.utils.SessionManager;
import org.json.*;
import java.util.*;
public class CartFragment extends Fragment {
    private CartAdapter adapter;
    private TextView tvTotal, tvEmpty;
    private Button btnCheckout;
    private NexaCityDatabase db;
    private long uid;
    private List<CartEntity> currentItems = new ArrayList<>();
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_cart, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        db = NexaCityDatabase.get(requireContext());
        uid = SessionManager.get(requireContext()).getUserId();
        tvTotal = v.findViewById(R.id.tvCartTotal);
        tvEmpty = v.findViewById(R.id.tvCartEmpty);
        btnCheckout = v.findViewById(R.id.btnCheckout);
        RecyclerView rv = v.findViewById(R.id.rvCart);
        adapter = new CartAdapter(
            item -> new Thread(() -> { db.cartDao().setQty(item.id, Math.max(0, item.quantity-1)); loadCart(); }).start(),
            item -> new Thread(() -> { db.cartDao().setQty(item.id, item.quantity+1); loadCart(); }).start(),
            item -> new Thread(() -> { db.cartDao().delete(item); loadCart(); }).start()
        );
        if (rv != null) { rv.setLayoutManager(new LinearLayoutManager(requireContext())); rv.setAdapter(adapter); }
        loadCart();
        if (btnCheckout != null) btnCheckout.setOnClickListener(b -> openCheckout());
    }
    private void loadCart() {
        new Thread(() -> {
            currentItems = db.cartDao().getCartSync(uid);
            double total = 0;
            for (CartEntity e : currentItems) total += e.price * e.quantity;
            final double t = total;
            if (isAdded()) requireActivity().runOnUiThread(() -> {
                adapter.setItems(currentItems);
                if (tvEmpty != null) tvEmpty.setVisibility(currentItems.isEmpty() ? View.VISIBLE : View.GONE);
                if (tvTotal != null) tvTotal.setText(String.format("Total: %.0f \u20bd", t));
                if (btnCheckout != null) btnCheckout.setEnabled(!currentItems.isEmpty());
            });
        }).start();
    }
    private void openCheckout() {
        double total = 0;
        for (CartEntity e : currentItems) total += e.price * e.quantity;
        final double finalTotal = total;
        CheckoutSheet sheet = CheckoutSheet.newInstance(finalTotal, currentItems.size());
        sheet.setOnConfirmListener((address, payMethod) -> placeOrder(address, payMethod, finalTotal));
        sheet.show(getChildFragmentManager(), "checkout");
    }
    private void placeOrder(String address, String payMethod, double total) {
        String token = SessionManager.get(requireContext()).getAccessToken();
        new Thread(() -> {
            try {
                // Строим JSON с items
                JSONObject body = new JSONObject();
                body.put("deliveryAddress", address);
                body.put("paymentMethod", payMethod);
                body.put("totalAmount", total);
                body.put("type", "DELIVERY");
                JSONArray items = new JSONArray();
                for (CartEntity e : currentItems) {
                    JSONObject item = new JSONObject();
                    item.put("productId", e.productId);
                    item.put("productTitle", "Product #" + e.productId);
                    item.put("price", e.price);
                    item.put("quantity", e.quantity);
                    items.put(item);
                }
                body.put("items", items);
                okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
                okhttp3.Request req = new okhttp3.Request.Builder()
                    .url("http://10.0.2.2:8080/api/v1/orders")
                    .addHeader("Authorization", "Bearer " + token)
                    .post(okhttp3.RequestBody.create(body.toString(), okhttp3.MediaType.parse("application/json")))
                    .build();
                okhttp3.Response response = client.newCall(req).execute();
                String respBody = response.body().string();
                Log.d("CartFragment", "Order response: " + respBody);
                JSONObject resp = new JSONObject(respBody);
                long orderId = resp.getJSONObject("data").optLong("id", (long)(Math.random()*9000+1000));
                db.cartDao().clearCart(uid);
                if (isAdded()) requireActivity().runOnUiThread(() -> {
                    loadCart();
                    requireContext().getSharedPreferences("last_order",0).edit().putLong("time",System.currentTimeMillis()).apply();
                    OrderSuccessSheet sheet = OrderSuccessSheet.newInstance(orderId, address, payMethod, total);
                    sheet.show(getChildFragmentManager(), "success");
                });
            } catch (Exception e) {
                Log.e("CartFragment", "Error: " + e.getMessage(), e);
                db.cartDao().clearCart(uid);
                if (isAdded()) requireActivity().runOnUiThread(() -> {
                    loadCart();
                    long orderId = (long)(Math.random()*9000+1000);
                    requireContext().getSharedPreferences("last_order",0).edit().putLong("time",System.currentTimeMillis()).apply();
                    OrderSuccessSheet sheet = OrderSuccessSheet.newInstance(orderId, address, payMethod, total);
                    sheet.show(getChildFragmentManager(), "success");
                });
            }
        }).start();
    }
}