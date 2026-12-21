package com.nexacity.app.ui.market;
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
import com.nexacity.app.model.ProductModel;
import com.nexacity.app.utils.SessionManager;
import org.json.*;
import java.util.*;
public class MarketFragment extends Fragment {
    private static final String TAG = "MarketFragment";
    private MarketProductAdapter adapter;
    private NexaCityDatabase db;
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_market, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        db = NexaCityDatabase.get(requireContext());
        RecyclerView rv = v.findViewById(R.id.rvProducts);
        ProgressBar pb = v.findViewById(R.id.progressBar);
        EditText etSearch = v.findViewById(R.id.etSearch);
        if (rv != null) {
            rv.setLayoutManager(new GridLayoutManager(requireContext(), 2));
            adapter = new MarketProductAdapter(item -> addToCart(item));
            adapter.setOnItemClickListener(item -> {
                ProductDetailBottomSheet sheet = ProductDetailBottomSheet.newInstance(item);
                sheet.show(getChildFragmentManager(), "product");
            });
            rv.setAdapter(adapter);
        }
        loadProducts(null, pb);
        if (etSearch != null) {
            etSearch.setOnEditorActionListener((tv, a, e) -> { loadProducts(tv.getText().toString(), pb); return true; });
        }
    }
    private void addToCart(ProductModel item) {
        long uid = SessionManager.get(requireContext()).getUserId();
        new Thread(() -> {
            CartEntity existing = db.cartDao().getItem(uid, item.id);
            if (existing != null) {
                db.cartDao().setQty(existing.id, existing.quantity + 1);
            } else {
                CartEntity ce = new CartEntity();
                ce.userId = uid; ce.productId = item.id;
                ce.productName = item.title != null ? item.title : item.name;
                ce.productImage = item.imageUrl;
                ce.price = item.price; ce.unitPrice = item.price;
                ce.quantity = 1; ce.addedAt = System.currentTimeMillis();
                db.cartDao().insert(ce);
            }
            if (isAdded()) requireActivity().runOnUiThread(() ->
                Toast.makeText(requireContext(), (item.title != null ? item.title : item.name) + " added!", Toast.LENGTH_SHORT).show());
        }).start();
    }
    private void loadProducts(String q, ProgressBar pb) {
        if (pb != null) pb.setVisibility(View.VISIBLE);
        String token = SessionManager.get(requireContext()).getAccessToken();
        String url = "http://10.0.2.2:8080/api/v1/products?page=1" + (q != null && !q.isEmpty() ? "&q=" + q : "");
        new Thread(() -> {
            try {
                okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
                okhttp3.Request req = new okhttp3.Request.Builder()
                    .url(url).addHeader("Authorization", "Bearer " + token).build();
                okhttp3.Response response = client.newCall(req).execute();
                String body = response.body().string();
                JSONObject json = new JSONObject(body);
                JSONArray data = json.getJSONArray("data");
                List<ProductModel> items = new ArrayList<>();
                for (int i = 0; i < data.length(); i++) {
                    JSONObject obj = data.getJSONObject(i);
                    ProductModel p = new ProductModel();
                    p.id = obj.optLong("id"); p.title = obj.optString("title"); p.name = p.title;
                    p.imageUrl = obj.optString("imageUrl"); p.price = obj.optDouble("price");
                    p.oldPrice = obj.optDouble("oldPrice"); p.brand = obj.optString("brand");
                    items.add(p);
                }
                if (isAdded()) requireActivity().runOnUiThread(() -> {
                    if (pb != null) pb.setVisibility(View.GONE);
                    if (adapter != null) adapter.setItems(items);
                });
            } catch (Exception e) {
                Log.e(TAG, "Error: " + e.getMessage(), e);
                if (isAdded()) requireActivity().runOnUiThread(() -> { if (pb != null) pb.setVisibility(View.GONE); });
            }
        }).start();
    }
}