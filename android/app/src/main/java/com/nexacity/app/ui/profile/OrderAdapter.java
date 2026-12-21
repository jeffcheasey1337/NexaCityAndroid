package com.nexacity.app.ui.profile;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.OrderModel;
import com.nexacity.app.model.OrderItemModel;
import java.util.*;
public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.VH> {
    public interface OnClick { void onClick(OrderModel o); }
    private final List<OrderModel> items;
    private final OnClick listener;
    public OrderAdapter(List<OrderModel> items, OnClick listener) { this.items = items; this.listener = listener; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_order, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        OrderModel m = items.get(pos);
        if (h.tvOrderId != null) h.tvOrderId.setText(m.getTitle());
        if (h.tvOrderStatus != null) {
            String status = m.status != null ? m.status : "PENDING";
            h.tvOrderStatus.setText(getEmoji(status) + " " + com.nexacity.app.utils.Labels.status(status));
            int color = 0xFF2979FF;
            if ("DELIVERED".equals(status)) color = 0xFF4CAF50;
            else if ("CANCELLED".equals(status)) color = 0xFFFF3B30;
            else if ("PREPARING".equals(status)||"DELIVERING".equals(status)) color = 0xFFFF9500;
            h.tvOrderStatus.setTextColor(color);
        }
        if (h.tvOrderTotal != null) h.tvOrderTotal.setText(String.format("%.0f \u20bd", m.getTotal()));
        // Миниатюры товаров (до 4) + "+N"
        h.llThumbs.removeAllViews();
        int shown = 0, size = (int) (48 * h.itemView.getResources().getDisplayMetrics().density);
        int gap = (int) (8 * h.itemView.getResources().getDisplayMetrics().density);
        List<OrderItemModel> its = m.items != null ? m.items : new ArrayList<>();
        StringBuilder names = new StringBuilder();
        for (OrderItemModel it : its) {
            if (names.length() > 0) names.append(", ");
            names.append(it.productTitle != null ? it.productTitle : "Product #" + it.productId);
            if (it.quantity > 1) names.append(" ×").append(it.quantity);
            if (shown < 4) {
                ImageView iv = new ImageView(h.itemView.getContext());
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
                lp.setMarginEnd(gap); iv.setLayoutParams(lp);
                iv.setBackgroundResource(R.drawable.bg_thumb);
                iv.setClipToOutline(true);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                if (it.productImageUrl != null && !it.productImageUrl.isEmpty())
                    Glide.with(iv).load(it.productImageUrl).placeholder(R.drawable.ic_cart).error(R.drawable.ic_cart).into(iv);
                else iv.setImageResource(R.drawable.ic_cart);
                h.llThumbs.addView(iv);
                shown++;
            }
        }
        if (its.size() > shown) {
            TextView more = new TextView(h.itemView.getContext());
            more.setLayoutParams(new LinearLayout.LayoutParams(size, size));
            more.setGravity(Gravity.CENTER);
            more.setText("+" + (its.size() - shown));
            more.setTextColor(0xFFFFFFFF); more.setTextSize(14);
            more.setBackgroundResource(R.drawable.bg_thumb);
            h.llThumbs.addView(more);
        }
        h.llThumbs.setVisibility(its.isEmpty() ? View.GONE : View.VISIBLE);
        if (h.tvOrderItems != null) { h.tvOrderItems.setText(names); h.tvOrderItems.setVisibility(its.isEmpty() ? View.GONE : View.VISIBLE); }
        if (h.tvOrderDate != null) h.tvOrderDate.setText("№" + m.id + (its.isEmpty() ? "" : " · " + OrderModel.pluralItems(m.getItemsCount())));
        if (h.tvOrderAddress != null) h.tvOrderAddress.setText("📍 " + m.getAddress());
        h.itemView.setOnClickListener(v -> { if (listener != null) listener.onClick(m); });
    }
    private String getEmoji(String s) {
        switch(s) {
            case "PENDING": return "⏳";
            case "CONFIRMED": return "✅";
            case "PREPARING": return "👨\u200d🍳";
            case "DELIVERING": return "🛵";
            case "DELIVERED": return "📦";
            case "CANCELLED": return "❌";
            default: return "⏳";
        }
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvOrderStatus, tvOrderTotal, tvOrderAddress, tvOrderItems, tvOrderDate;
        LinearLayout llThumbs;
        VH(View v) { super(v);
            tvOrderId = v.findViewById(R.id.tvOrderId);
            tvOrderStatus = v.findViewById(R.id.tvOrderStatus);
            tvOrderTotal = v.findViewById(R.id.tvOrderTotal);
            tvOrderAddress = v.findViewById(R.id.tvOrderAddress);
            tvOrderItems = v.findViewById(R.id.tvOrderItems);
            tvOrderDate = v.findViewById(R.id.tvOrderDate);
            llThumbs = v.findViewById(R.id.llOrderThumbs);
        }
    }
}