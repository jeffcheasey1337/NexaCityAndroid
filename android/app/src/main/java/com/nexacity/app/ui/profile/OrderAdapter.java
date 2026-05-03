package com.nexacity.app.ui.profile;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.model.OrderModel;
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
        if (h.tvOrderId != null) h.tvOrderId.setText("Order #" + m.id);
        if (h.tvOrderStatus != null) {
            String status = m.status != null ? m.status : "PENDING";
            h.tvOrderStatus.setText(getEmoji(status) + " " + status);
            int color = 0xFF2979FF;
            if ("DELIVERED".equals(status)) color = 0xFF4CAF50;
            else if ("CANCELLED".equals(status)) color = 0xFFFF3B30;
            else if ("PREPARING".equals(status)||"DELIVERING".equals(status)) color = 0xFFFF9500;
            h.tvOrderStatus.setTextColor(color);
        }
        if (h.tvOrderTotal != null) h.tvOrderTotal.setText(String.format("%.0f \u20bd", m.getTotal()));
        if (h.tvOrderAddress != null) h.tvOrderAddress.setText(m.getAddress());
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
        TextView tvOrderId, tvOrderStatus, tvOrderTotal, tvOrderAddress;
        VH(View v) { super(v);
            tvOrderId = v.findViewById(R.id.tvOrderId);
            tvOrderStatus = v.findViewById(R.id.tvOrderStatus);
            tvOrderTotal = v.findViewById(R.id.tvOrderTotal);
            tvOrderAddress = v.findViewById(R.id.tvOrderAddress);
        }
    }
}