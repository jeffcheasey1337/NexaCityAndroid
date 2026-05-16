package com.nexacity.app.ui.market;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.ProductModel;
import java.util.*;
public class MarketProductAdapter extends RecyclerView.Adapter<MarketProductAdapter.VH> {
    public interface OnAddToCart { void onAdd(ProductModel item); }
    public interface OnItemClick { void onClick(ProductModel item); }
    private List<ProductModel> items = new ArrayList<>();
    private final OnAddToCart addListener;
    private OnItemClick clickListener;
    public MarketProductAdapter(OnAddToCart addListener) { this.addListener = addListener; }
    public void setOnItemClickListener(OnItemClick l) { this.clickListener = l; }
    public void setItems(List<ProductModel> list) { items = list; notifyDataSetChanged(); }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_market_product, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        ProductModel m = items.get(pos);
        String name = m.title != null ? m.title : m.name;
        if (h.tvName != null) h.tvName.setText(name);
        if (h.tvPrice != null) h.tvPrice.setText(String.format("%.0f ₽", m.price));
        if (h.tvOldPrice != null && m.oldPrice > 0 && m.oldPrice > m.price)
            h.tvOldPrice.setText(String.format("%.0f ₽", m.oldPrice));
        if (m.imageUrl != null && !m.imageUrl.isEmpty())
            Glide.with(h.ivPhoto).load(m.imageUrl).centerCrop().into(h.ivPhoto);
        if (h.btnAdd != null) h.btnAdd.setOnClickListener(v -> { if (addListener != null) addListener.onAdd(m); });
        h.itemView.setOnClickListener(v -> { if (clickListener != null) clickListener.onClick(m); });
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        ImageView ivPhoto; TextView tvName, tvPrice, tvOldPrice; ImageButton btnAdd;
        VH(View v) { super(v);
            ivPhoto = v.findViewById(R.id.ivProductPhoto);
            tvName = v.findViewById(R.id.tvProductTitle);
            tvPrice = v.findViewById(R.id.tvProductPrice);
            tvOldPrice = v.findViewById(R.id.tvProductOldPrice);
            btnAdd = v.findViewById(R.id.btnAddToCart);
        }
    }
}