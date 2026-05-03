package com.nexacity.app.ui.profile;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.nexacity.app.model.OrderItemModel;
import java.util.*;
public class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.VH> {
    private final List<OrderItemModel> items;
    public OrderItemAdapter(List<OrderItemModel> items) { this.items = items; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        LinearLayout ll = new LinearLayout(p.getContext());
        ll.setOrientation(LinearLayout.HORIZONTAL);
        ll.setPadding(48, 16, 48, 16);
        TextView tvName = new TextView(p.getContext()); tvName.setTextColor(0xFFFFFFFF); tvName.setTextSize(14);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tvName.setLayoutParams(lp); tvName.setTag("name");
        TextView tvQty = new TextView(p.getContext()); tvQty.setTextColor(0xFF888888); tvQty.setTextSize(13);
        tvQty.setTag("qty"); tvQty.setPadding(16, 0, 16, 0);
        TextView tvPrice = new TextView(p.getContext()); tvPrice.setTextColor(0xFF2979FF); tvPrice.setTextSize(14);
        tvPrice.setTypeface(null, android.graphics.Typeface.BOLD); tvPrice.setTag("price");
        ll.addView(tvName); ll.addView(tvQty); ll.addView(tvPrice);
        ll.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return new VH(ll);
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        OrderItemModel m = items.get(pos);
        ((TextView)h.itemView.findViewWithTag("name")).setText(m.productTitle != null ? m.productTitle : "Product #" + m.productId);
        ((TextView)h.itemView.findViewWithTag("qty")).setText("x" + m.quantity);
        ((TextView)h.itemView.findViewWithTag("price")).setText(String.format("%.0f \u20bd", m.price * m.quantity));
    }
    @Override public int getItemCount() { return items == null ? 0 : items.size(); }
    static class VH extends RecyclerView.ViewHolder { VH(View v) { super(v); } }
}