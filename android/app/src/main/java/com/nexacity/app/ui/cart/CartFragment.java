package com.nexacity.app.ui.cart;
import android.os.Bundle;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.db.NexaCityDatabase;
import com.nexacity.app.db.entity.CartEntity;
import com.nexacity.app.utils.SessionManager;
import java.util.*;

public class CartFragment extends Fragment {
    private CartAdapter adapter;
    private TextView tvTotal, tvCount;
    private LinearLayout emptyCart;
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
        tvTotal = v.findViewById(R.id.tvTotal);
        tvCount = v.findViewById(R.id.tvCartCount);
        emptyCart = v.findViewById(R.id.emptyCart);
        TextView btnPlaceOrder = v.findViewById(R.id.btnPlaceOrder);
        RecyclerView rv = v.findViewById(R.id.rvCartItems);

        adapter = new CartAdapter(
            item -> new Thread(() -> {
                if (item.quantity <= 1) db.cartDao().delete(item);
                else db.cartDao().setQty(item.id, item.quantity - 1);
                loadCart(); }).start(),
            item -> new Thread(() -> { db.cartDao().setQty(item.id, item.quantity+1); loadCart(); }).start(),
            item -> new Thread(() -> { db.cartDao().delete(item); loadCart(); }).start()
        );

        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(requireContext()));
            rv.setAdapter(adapter);
        }

        loadCart();

        if (btnPlaceOrder != null) btnPlaceOrder.setOnClickListener(b -> {
            animateClick(btnPlaceOrder);
            openCheckout();
        });
    }

    private void loadCart() {
        new Thread(() -> {
            currentItems = db.cartDao().getCartSync(uid);
            double total = 0;
            for (CartEntity e : currentItems) total += e.price * e.quantity;
            final double t = total;
            if (isAdded()) requireActivity().runOnUiThread(() -> {
                adapter.setItems(currentItems);
                if (emptyCart != null) emptyCart.setVisibility(currentItems.isEmpty() ? View.VISIBLE : View.GONE);
                if (tvTotal != null) tvTotal.setText(String.format("%.0f \u20BD", t));
                if (tvCount != null) tvCount.setText(currentItems.isEmpty() ? "" : currentItems.size() + " items");
            });
        }).start();
    }

    private void openCheckout() {
        if (currentItems.isEmpty()) {
            Toast.makeText(requireContext(), "Cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }
        double total = 0;
        for (CartEntity e : currentItems) total += e.price * e.quantity;
        CheckoutSheet sheet = CheckoutSheet.newInstance(total, currentItems.size());
        sheet.show(getChildFragmentManager(), "checkout");
    }

    private void animateClick(View v) {
        v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80)
            .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(80).start()).start();
    }
}