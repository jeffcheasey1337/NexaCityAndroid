package com.nexacity.app.ui.taxi;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
public class TaxiClassAdapter extends RecyclerView.Adapter<TaxiClassAdapter.VH> {
    public interface OnSelect { void onSelect(String name, String price); }
    private final String[][] classes;
    private final OnSelect listener;
    private int selected = 0;
    public TaxiClassAdapter(String[][] classes, OnSelect listener) { this.classes = classes; this.listener = listener; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(com.nexacity.app.R.layout.item_taxi_class, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        h.tvEmoji.setText(classes[pos][0]);
        h.tvName.setText(classes[pos][1]);
        h.tvPrice.setText(classes[pos][2]);
        h.itemView.setBackgroundColor(pos == selected ? 0xFF2979FF : 0xFF2A2A2A);
        h.itemView.setOnClickListener(v -> {
            int prev = selected; selected = pos;
            notifyItemChanged(prev); notifyItemChanged(pos);
            if (listener != null) listener.onSelect(classes[pos][1], classes[pos][2]);
        });
    }
    @Override public int getItemCount() { return classes.length; }
    static class VH extends RecyclerView.ViewHolder {
        TextView tvEmoji, tvName, tvPrice;
        VH(View v) { super(v);
            tvEmoji = v.findViewById(com.nexacity.app.R.id.tvClassEmoji);
            tvName = v.findViewById(com.nexacity.app.R.id.tvClassName);
            tvPrice = v.findViewById(com.nexacity.app.R.id.tvClassPrice);
        }
    }
}