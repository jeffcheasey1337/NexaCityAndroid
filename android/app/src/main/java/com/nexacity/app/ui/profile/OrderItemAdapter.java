package com.nexacity.app.ui.profile;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.OrderItemModel;
import java.util.*;
public class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.VH> {
    private final List<OrderItemModel> items;
    public OrderItemAdapter(List<OrderItemModel> items) { this.items = items; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_order_line, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        OrderItemModel m = items.get(pos);
        int qty = Math.max(1, m.quantity);
        h.tvName.setText(m.productTitle != null && !m.productTitle.isEmpty() ? m.productTitle : "Product #" + m.productId);
        h.tvQty.setText(String.format("%d × %.0f \u20bd", qty, m.price));
        h.tvPrice.setText(String.format("%.0f \u20bd", m.price * qty));
        if (m.productImageUrl != null && !m.productImageUrl.isEmpty())
            Glide.with(h.iv).load(m.productImageUrl).placeholder(R.drawable.ic_cart).error(R.drawable.ic_cart).into(h.iv);
        else h.iv.setImageResource(R.drawable.ic_cart);
    }
    @Override public int getItemCount() { return items == null ? 0 : items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        ImageView iv; TextView tvName, tvQty, tvPrice;
        VH(View v) { super(v);
            iv = v.findViewById(R.id.ivLineImage);
            tvName = v.findViewById(R.id.tvLineName);
            tvQty = v.findViewById(R.id.tvLineQty);
            tvPrice = v.findViewById(R.id.tvLinePrice);
        }
    }
}
