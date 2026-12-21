package com.nexacity.app.ui.cart;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.db.entity.CartEntity;
import java.util.*;
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {
    public interface OnAction { void on(CartEntity item); }
    private List<CartEntity> items = new ArrayList<>();
    private final OnAction minus, plus, delete;
    public CartAdapter(OnAction minus, OnAction plus, OnAction delete) {
        this.minus = minus; this.plus = plus; this.delete = delete;
    }
    public void setItems(List<CartEntity> list) { items = list; notifyDataSetChanged(); }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_cart, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        CartEntity m = items.get(pos);
        if (h.tvName != null) h.tvName.setText(m.productName != null && !m.productName.isEmpty() ? m.productName : "Product #" + m.productId);
        ImageView iv = h.itemView.findViewById(R.id.ivCartItem);
        if (iv != null && m.productImage != null && !m.productImage.isEmpty())
            com.bumptech.glide.Glide.with(iv).load(m.productImage).centerCrop().into(iv);
        if (h.tvPrice != null) h.tvPrice.setText(String.format("%.0f ₽", m.price));
        if (h.tvQty != null) h.tvQty.setText(String.valueOf(m.quantity));
        if (h.tvSubtotal != null) h.tvSubtotal.setText(String.format("%.0f ₽", m.price * m.quantity));
        if (h.btnMinus != null) h.btnMinus.setOnClickListener(v -> minus.on(m));
        if (h.btnPlus != null) h.btnPlus.setOnClickListener(v -> plus.on(m));
        if (h.btnDelete != null) h.btnDelete.setOnClickListener(v -> delete.on(m));
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvQty, tvSubtotal;
        TextView btnMinus, btnPlus, btnDelete;
        VH(View v) { super(v);
            tvName = v.findViewById(R.id.tvCartItemName);
            tvPrice = v.findViewById(R.id.tvCartItemPrice);
            tvQty = v.findViewById(R.id.tvCartItemQty);
            tvSubtotal = v.findViewById(R.id.tvCartItemSubtotal);
            btnMinus = v.findViewById(R.id.btnCartMinus);
            btnPlus = v.findViewById(R.id.btnCartPlus);
            btnDelete = v.findViewById(R.id.btnCartDelete);
        }
    }
}